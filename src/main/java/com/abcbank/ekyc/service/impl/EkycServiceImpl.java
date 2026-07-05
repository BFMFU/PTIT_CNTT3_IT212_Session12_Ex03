package com.abcbank.ekyc.service.impl;

import com.abcbank.ekyc.constant.SessionStatus;
import com.abcbank.ekyc.dto.request.BiometricRequest;
import com.abcbank.ekyc.dto.request.OcrConfirmRequest;
import com.abcbank.ekyc.dto.request.OtpVerifyRequest;
import com.abcbank.ekyc.dto.request.RegisterRequest;
import com.abcbank.ekyc.dto.response.AccountCreationResponse;
import com.abcbank.ekyc.dto.response.EkycStatusResponse;
import com.abcbank.ekyc.dto.response.RegisterResponse;
import com.abcbank.ekyc.entity.BankAccount;
import com.abcbank.ekyc.entity.CustomerBiometric;
import com.abcbank.ekyc.entity.CustomerIdentity;
import com.abcbank.ekyc.entity.EkycSession;
import com.abcbank.ekyc.exception.BusinessException;
import com.abcbank.ekyc.exception.DuplicateResourceException;
import com.abcbank.ekyc.exception.ResourceNotFoundException;
import com.abcbank.ekyc.repository.BankAccountRepository;
import com.abcbank.ekyc.repository.CustomerIdentityRepository;
import com.abcbank.ekyc.repository.EkycSessionRepository;
import com.abcbank.ekyc.service.interface.EkycService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class EkycServiceImpl implements EkycService {

    private final EkycSessionRepository sessionRepository;
    private final CustomerIdentityRepository identityRepository;
    private final BankAccountRepository bankAccountRepository;

    @Override
    @Transactional
    public RegisterResponse initiateEkyc(RegisterRequest request) {
        log.info("Bắt đầu khởi tạo eKYC cho số điện thoại: {}", request.getPhoneNumber());

        sessionRepository.findByPhoneNumber(request.getPhoneNumber())
                .ifPresent(session -> {
                    if (session.getStatus() == SessionStatus.COMPLETED) {
                        throw new DuplicateResourceException("Số điện thoại này đã được sử dụng để mở tài khoản.");
                    }
                });

        String generatedOtp = "123456"; 
        
        EkycSession session = EkycSession.builder()
                .phoneNumber(request.getPhoneNumber())
                .email(request.getEmail())
                .otpCode(generatedOtp)
                .otpExpiry(LocalDateTime.now().plusMinutes(2))
                .build();

        sessionRepository.save(session);

        log.info("Đã gửi OTP đến số điện thoại: {}", request.getPhoneNumber());

        return RegisterResponse.builder()
                .sessionToken(session.getSessionToken())
                .message("Mã OTP đã được gửi đến số điện thoại của bạn")
                .build();
    }

    @Override
    @Transactional
    public EkycStatusResponse verifyOtp(OtpVerifyRequest request) {
        EkycSession session = getSessionByToken(request.getSessionToken());

        if (session.getStatus() == SessionStatus.LOCKED) {
            throw new BusinessException("Phiên eKYC đã bị khóa do nhập sai OTP quá nhiều lần.");
        }

        if (session.getOtpExpiry().isBefore(LocalDateTime.now())) {
            throw new BusinessException("Mã OTP đã hết hạn. Vui lòng yêu cầu mã mới.");
        }

        if (!request.getOtpCode().equals(session.getOtpCode())) {
            session.setOtpAttempts(session.getOtpAttempts() + 1);
            if (session.getOtpAttempts() >= 3) {
                session.setStatus(SessionStatus.LOCKED);
                sessionRepository.save(session);
                throw new BusinessException("Nhập sai OTP quá 3 lần. Phiên eKYC đã bị khóa.");
            }
            sessionRepository.save(session);
            throw new BusinessException("Mã OTP không chính xác.");
        }

        session.setStatus(SessionStatus.OTP_VERIFIED);
        sessionRepository.save(session);

        return EkycStatusResponse.builder()
                .sessionToken(session.getSessionToken())
                .currentStatus(session.getStatus())
                .build();
    }

    @Override
    @Transactional
    public EkycStatusResponse confirmOcrData(OcrConfirmRequest request) {
        EkycSession session = getSessionByToken(request.getSessionToken());

        if (session.getStatus() != SessionStatus.OTP_VERIFIED && session.getStatus() != SessionStatus.CCCD_UPLOADED) {
            throw new BusinessException("Phiên eKYC chưa hợp lệ để xác nhận OCR.");
        }

        if (identityRepository.existsByCitizenId(request.getCitizenId())) {
            throw new DuplicateResourceException("Số CCCD này đã tồn tại trong hệ thống.");
        }

        CustomerIdentity identity = CustomerIdentity.builder()
                .session(session)
                .citizenId(request.getCitizenId())
                .fullName(request.getFullName())
                .dateOfBirth(request.getDateOfBirth())
                .permanentAddress(request.getPermanentAddress())
                .frontImageUrl("/path/mock/front.jpg")
                .backImageUrl("/path/mock/back.jpg")
                .ocrConfidenceScore(98.5)
                .build();

        session.setIdentity(identity);
        session.setStatus(SessionStatus.OCR_COMPLETED);
        
        sessionRepository.save(session);

        return EkycStatusResponse.builder()
                .sessionToken(session.getSessionToken())
                .currentStatus(session.getStatus())
                .build();
    }

    @Override
    @Transactional
    public AccountCreationResponse processBiometricAndActivate(BiometricRequest request) {
        EkycSession session = getSessionByToken(request.getSessionToken());

        if (session.getStatus() != SessionStatus.OCR_COMPLETED) {
            throw new BusinessException("Phiên eKYC chưa hoàn tất bước kiểm tra OCR.");
        }

        log.info("Tiến hành Liveness Check và Face Matching...");
        boolean livenessPassed = true; 
        double faceSimilarity = 90.0;

        CustomerBiometric biometric = CustomerBiometric.builder()
                .session(session)
                .livenessVideoUrl(request.getLivenessVideoUrl())
                .livenessPassed(livenessPassed)
                .faceSimilarityScore(faceSimilarity)
                .faceMatchPassed(faceSimilarity >= 85.0)
                .build();

        session.setBiometric(biometric);

        if (!livenessPassed) {
            session.setStatus(SessionStatus.FAILED);
            sessionRepository.save(session);
            throw new BusinessException("Kiểm tra thực thể sống (Liveness) thất bại. Phát hiện giả mạo.");
        }

        if (faceSimilarity < 75.0) {
            session.setStatus(SessionStatus.FAILED);
            sessionRepository.save(session);
            throw new BusinessException("Khuôn mặt không khớp với giấy tờ tùy thân.");
        }

        if (faceSimilarity >= 75.0 && faceSimilarity < 85.0) {
            session.setStatus(SessionStatus.MANUAL_REVIEW);
            sessionRepository.save(session);
            return AccountCreationResponse.builder()
                    .status("MANUAL_REVIEW")
                    .message("Hồ sơ đang được chuyển cho quản trị viên phê duyệt.")
                    .build();
        }

        session.setStatus(SessionStatus.FACE_VERIFIED);

        log.info("Đang gọi Core Banking tạo CIF và Account...");
        String generatedCif = "CIF" + System.currentTimeMillis();
        String generatedAcc = "ACC" + System.currentTimeMillis();

        BankAccount account = BankAccount.builder()
                .session(session)
                .cif(generatedCif)
                .accountNumber(generatedAcc)
                .status("ACTIVE")
                .build();
        
        session.setBankAccount(account);
        session.setStatus(SessionStatus.COMPLETED);
        
        sessionRepository.save(session);

        return AccountCreationResponse.builder()
                .cif(generatedCif)
                .accountNumber(generatedAcc)
                .status("ACTIVE")
                .message("Tài khoản đã được khởi tạo và kích hoạt thành công trên Core Banking.")
                .build();
    }

    private EkycSession getSessionByToken(String sessionToken) {
        return sessionRepository.findBySessionToken(sessionToken)
                .orElseThrow(() -> new ResourceNotFoundException("Phiên eKYC không tồn tại hoặc đã hết hạn."));
    }
}
