package com.abcbank.ekyc.entity;

import com.abcbank.ekyc.constant.SessionStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "ekyc_sessions", indexes = {
    @Index(name = "idx_session_token", columnList = "session_token", unique = true),
    @Index(name = "idx_phone_number", columnList = "phone_number")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EkycSession extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "phone_number", nullable = false, length = 15)
    private String phoneNumber;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "session_token", nullable = false, unique = true, length = 64)
    private String sessionToken;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private SessionStatus status;

    @Column(name = "otp_code", length = 64)
    private String otpCode;

    @Column(name = "otp_expiry")
    private LocalDateTime otpExpiry;

    @Column(name = "otp_attempts")
    private Integer otpAttempts = 0;

    @OneToOne(mappedBy = "session", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private CustomerIdentity identity;

    @OneToOne(mappedBy = "session", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private CustomerBiometric biometric;
    
    @OneToOne(mappedBy = "session", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private BankAccount bankAccount;

    @PrePersist
    public void prePersist() {
        if (this.sessionToken == null) {
            this.sessionToken = UUID.randomUUID().toString();
        }
        if (this.status == null) {
            this.status = SessionStatus.INITIATED;
        }
    }
}
