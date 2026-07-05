package com.abcbank.ekyc.constant;

public enum SessionStatus {
    INITIATED,
    OTP_VERIFIED,
    CCCD_UPLOADED,
    OCR_COMPLETED,
    LIVENESS_PASSED,
    FACE_VERIFIED,
    MANUAL_REVIEW,
    COMPLETED,
    FAILED,
    LOCKED
}
