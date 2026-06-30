package com.studentmgmt.security.oauth2;

public interface OAuth2UserInfo {
    String getId();
    String getEmail();
    String getFirstName();
    String getLastName();
    String getImageUrl();
}
