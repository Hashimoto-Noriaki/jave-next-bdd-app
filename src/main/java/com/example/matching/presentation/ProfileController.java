package com.example.matching.presentation;

import com.example.matching.application.ProfileService;
import com.example.matching.infrastructure.security.CurrentUser;
import com.example.matching.presentation.api.ProfileApi;
import com.example.matching.presentation.dto.CreateProfileRequest;
import com.example.matching.presentation.dto.ProfileResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProfileController implements ProfileApi {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @Override
    public ResponseEntity<ProfileResponse> createProfile(@RequestBody @Valid CreateProfileRequest createProfileRequest) {
        String email = CurrentUser.email();
        return ResponseEntity.status(HttpStatus.CREATED).body(profileService.create(email, createProfileRequest));
    }

    @Override
    public ResponseEntity<ProfileResponse> updateProfile(@RequestBody @Valid CreateProfileRequest createProfileRequest) {
        String email = CurrentUser.email();
        return ResponseEntity.ok(profileService.update(email, createProfileRequest));
    }

    @Override
    public ResponseEntity<ProfileResponse> getMyProfile() {
        String email = CurrentUser.email();
        return ResponseEntity.ok(profileService.getMyProfile(email));
    }

    @Override
    public ResponseEntity<ProfileResponse> getProfile(Long userId) {
        return ResponseEntity.ok(profileService.getProfile(userId));
    }
}
