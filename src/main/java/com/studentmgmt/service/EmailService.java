package com.studentmgmt.service;

import com.studentmgmt.entity.User;

public interface EmailService {

    void sendVerificationEmail(User user, String token);

    void sendPasswordResetEmail(User user, String token);

    void sendWelcomeEmail(User user);
}
