package com.abcbank.ekyc.dto.response;

import com.abcbank.ekyc.constant.SessionStatus;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EkycStatusResponse {
    private String sessionToken;
    private SessionStatus currentStatus;
}
