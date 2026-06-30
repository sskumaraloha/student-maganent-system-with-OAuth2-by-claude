package com.studentmgmt.security.oauth2;

import java.util.Map;

public class GoogleOAuth2UserInfo implements OAuth2UserInfo {

    private final Map<String, Object> attributes;

    private GoogleOAuth2UserInfo(Map<String, Object> attributes) {
        this.attributes = attributes;
    }

    public static GoogleOAuth2UserInfo from(Map<String, Object> attributes) {
        return new GoogleOAuth2UserInfo(attributes);
    }

    @Override
    public String getId() {
        return (String) attributes.get("sub");
    }

    @Override
    public String getEmail() {
        return (String) attributes.get("email");
    }

    @Override
    public String getFirstName() {
        String givenName = (String) attributes.get("given_name");
        return givenName != null ? givenName : "";
    }

    @Override
    public String getLastName() {
        String familyName = (String) attributes.get("family_name");
        return familyName != null ? familyName : "";
    }

    @Override
    public String getImageUrl() {
        return (String) attributes.get("picture");
    }
}
