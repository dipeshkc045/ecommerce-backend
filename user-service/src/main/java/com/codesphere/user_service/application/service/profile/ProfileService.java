package com.codesphere.user_service.application.service.profile;

import com.codesphere.user_service.application.dto.request.profile.ProfileUpdateRequest;
import com.codesphere.user_service.application.dto.response.profile.ProfileResponse;
import java.util.UUID;

public interface ProfileService {
    ProfileResponse getProfile(UUID userId, String userType);
    ProfileResponse updateProfile(UUID userId, String userType, ProfileUpdateRequest request);
    void updateProfilePicture(UUID userId, String userType, String pictureUrl);
    void deactivateAccount(UUID userId, String userType, String reason);
    void deleteAccount(UUID userId, String userType);
}

