package com.studentmgmt.security.oauth2;

import com.studentmgmt.entity.User;
import com.studentmgmt.enums.AuthProvider;
import com.studentmgmt.enums.Role;
import com.studentmgmt.enums.UserStatus;
import com.studentmgmt.repository.UserRepository;
import com.studentmgmt.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);

        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        if (!"google".equals(registrationId)) {
            throw new OAuth2AuthenticationException(
                    new OAuth2Error("unsupported_provider"), "Unsupported OAuth2 provider: " + registrationId);
        }

        OAuth2UserInfo userInfo = GoogleOAuth2UserInfo.from(oAuth2User.getAttributes());
        User user = processOAuth2User(userInfo);
        return UserPrincipal.create(user);
    }

    private User processOAuth2User(OAuth2UserInfo userInfo) {
        if (userInfo.getEmail() == null || userInfo.getEmail().isBlank()) {
            throw new OAuth2AuthenticationException(
                    new OAuth2Error("email_not_found"), "Email not found from OAuth2 provider");
        }

        Optional<User> userOptional = userRepository.findByEmail(userInfo.getEmail());

        if (userOptional.isPresent()) {
            User existingUser = userOptional.get();
            return updateExistingUser(existingUser, userInfo);
        } else {
            return registerNewUser(userInfo);
        }
    }

    private User registerNewUser(OAuth2UserInfo userInfo) {
        log.info("Registering new OAuth2 user with email: {}", userInfo.getEmail());
        User user = User.builder()
                .firstName(userInfo.getFirstName())
                .lastName(userInfo.getLastName())
                .email(userInfo.getEmail())
                .profileImage(userInfo.getImageUrl())
                .authProvider(AuthProvider.GOOGLE)
                .providerId(userInfo.getId())
                .role(Role.STUDENT)
                .status(UserStatus.ACTIVE)
                .enabled(true)
                .emailVerified(true)
                .build();
        return userRepository.save(user);
    }

    private User updateExistingUser(User existingUser, OAuth2UserInfo userInfo) {
        log.info("Updating existing OAuth2 user with email: {}", existingUser.getEmail());
        existingUser.setProviderId(userInfo.getId());
        if (existingUser.getAuthProvider() == AuthProvider.LOCAL) {
            existingUser.setAuthProvider(AuthProvider.GOOGLE);
        }
        if (existingUser.getProfileImage() == null) {
            existingUser.setProfileImage(userInfo.getImageUrl());
        }
        return userRepository.save(existingUser);
    }
}
