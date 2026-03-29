package com.codesphere.user_service.application.service.password;

import com.codesphere.user_service.application.dto.request.password.PasswordChangeRequest;
import com.codesphere.user_service.application.dto.request.password.PasswordResetRequest;
import com.codesphere.user_service.application.dto.request.password.ForgotPasswordRequest;
import java.util.UUID;

public interface PasswordManagementService {
    void changePassword(UUID userId, String userType, PasswordChangeRequest request);
    void requestPasswordReset(ForgotPasswordRequest request);
    void resetPassword(PasswordResetRequest request);
    boolean validateResetToken(String token);
}

