package com.codesphere.user_service.application.service.mfa;

import com.codesphere.user_service.application.dto.response.mfa.MfaSetupResponse;
import com.codesphere.user_service.application.dto.request.mfa.MfaVerifyRequest;
import java.util.List;
import java.util.UUID;

public interface MfaService {
    MfaSetupResponse setupMfa(UUID userId, String userType);
    boolean verifyMfa(UUID userId, String userType, MfaVerifyRequest request);
    void enableMfa(UUID userId, String userType);
    void disableMfa(UUID userId, String userType);
    List<String> generateBackupCodes(UUID userId, String userType);
    boolean verifyBackupCode(UUID userId, String userType, String backupCode);
}

