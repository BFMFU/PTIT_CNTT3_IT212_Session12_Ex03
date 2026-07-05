package com.abcbank.ekyc.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AccountCreationResponse {
    private String cif;
    private String accountNumber;
    private String status;
    private String message;
}
