package com.abcbank.ekyc.mapper;

import com.abcbank.ekyc.dto.response.EkycStatusResponse;
import com.abcbank.ekyc.entity.EkycSession;

public class EkycMapper {

    private EkycMapper() {
    }

    public static EkycStatusResponse toStatusResponse(EkycSession session) {
        if (session == null) {
            return null;
        }
        return EkycStatusResponse.builder()
                .sessionToken(session.getSessionToken())
                .currentStatus(session.getStatus())
                .build();
    }
}
