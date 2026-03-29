//package com.codesphere.user_service.controller;
//
//import com.codesphere.user_service.application.dto.common.ApiResponse;
//import com.codesphere.user_service.application.dto.request.preferences.UserPreferencesRequest;
//import com.codesphere.user_service.application.dto.response.preferences.UserPreferencesResponse;
//import com.codesphere.user_service.application.service.preferences.UserPreferencesService;
//import jakarta.validation.Valid;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.core.annotation.AuthenticationPrincipal;
//import org.springframework.security.oauth2.jwt.Jwt;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.UUID;
//
//@Slf4j
//@RestController
//@RequestMapping("/api/preferences")
//@RequiredArgsConstructor
//public class UserPreferencesController {
//    private final UserPreferencesService userPreferencesService;
//
//    @GetMapping
//    public ResponseEntity<ApiResponse<UserPreferencesResponse>> getPreferences(
//            @AuthenticationPrincipal Jwt jwt) {
//        UUID userId = UUID.fromString(jwt.getSubject());
//        UserPreferencesResponse response = userPreferencesService.getPreferences(userId);
//        return ResponseEntity.ok(ApiResponse.success(response));
//    }
//
//    @PutMapping
//    public ResponseEntity<ApiResponse<UserPreferencesResponse>> updatePreferences(
//            @AuthenticationPrincipal Jwt jwt,
//            @Valid @RequestBody UserPreferencesRequest request) {
//        UUID userId = UUID.fromString(jwt.getSubject());
//        UserPreferencesResponse response = userPreferencesService.updatePreferences(userId, request);
//        return ResponseEntity.ok(ApiResponse.success("Preferences updated successfully", response));
//    }
//
//    @PutMapping("/notifications")
//    public ResponseEntity<ApiResponse<Void>> updateNotificationPreferences(
//            @AuthenticationPrincipal Jwt jwt,
//            @Valid @RequestBody UserPreferencesRequest.NotificationPreferences preferences) {
//        UUID userId = UUID.fromString(jwt.getSubject());
//        userPreferencesService.updateNotificationPreferences(userId, preferences);
//        return ResponseEntity.ok(ApiResponse.success("Notification preferences updated", null));
//    }
//
//    @PutMapping("/privacy")
//    public ResponseEntity<ApiResponse<Void>> updatePrivacySettings(
//            @AuthenticationPrincipal Jwt jwt,
//            @Valid @RequestBody UserPreferencesRequest.PrivacySettings settings) {
//        UUID userId = UUID.fromString(jwt.getSubject());
//        userPreferencesService.updatePrivacySettings(userId, settings);
//        return ResponseEntity.ok(ApiResponse.success("Privacy settings updated", null));
//    }
//}
//
