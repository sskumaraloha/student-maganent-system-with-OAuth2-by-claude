package com.studentmgmt.service;

import com.studentmgmt.entity.RefreshToken;
import com.studentmgmt.entity.User;
import jakarta.servlet.http.HttpServletRequest;

public interface RefreshTokenService {

    RefreshToken createRefreshToken(User user, HttpServletRequest request);

    RefreshToken validateAndRotate(String token);

    void revokeToken(String token);

    void revokeAllUserTokens(User user);
}
