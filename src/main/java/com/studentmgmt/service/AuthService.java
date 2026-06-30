package com.studentmgmt.service;

import com.studentmgmt.dto.request.*;
import com.studentmgmt.dto.response.AuthResponse;
import jakarta.servlet.http.HttpServletRequest;

public interface AuthService {

    AuthResponse register(RegisterRequest request, HttpServletRequest servletRequest);

    AuthResponse login(LoginRequest request, HttpServletRequest servletRequest);

    void logout(String token, HttpServletRequest request);

    void logoutFromAllDevices(HttpServletRequest request);

    void forgotPassword(ForgotPasswordRequest request);

    void resetPassword(ResetPasswordRequest request);

    void changePassword(ChangePasswordRequest request, HttpServletRequest servletRequest);

    void verifyEmail(String token);

    void resendVerificationEmail(String email);

    AuthResponse refreshToken(RefreshTokenRequest request, HttpServletRequest servletRequest);
}
