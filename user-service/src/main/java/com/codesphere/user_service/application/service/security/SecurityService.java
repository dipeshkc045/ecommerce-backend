package com.codesphere.user_service.application.service.security;

import com.codesphere.user_service.application.dto.response.security.LoginHistoryResponse;
import com.codesphere.user_service.application.dto.response.auth.PreLoginResponse;
import com.codesphere.user_service.application.dto.response.security.SecuritySessionResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.UUID;

public interface SecurityService {

    Page<LoginHistoryResponse> getLoginHistory(UUID userId, String userType, Pageable pageable);
    List<SecuritySessionResponse> getActiveSessions(UUID userId, String userType);
    void revokeSession(UUID userId, String userType, UUID sessionId);
    void revokeAllSessions(UUID userId, String userType);

    PreLoginResponse initiatePreLogin(String username, String password);
    String completeLoginWithPreToken(String preLoginToken, String username, String password, String ipAddress);

}