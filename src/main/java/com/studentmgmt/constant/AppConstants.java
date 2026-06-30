package com.studentmgmt.constant;

public final class AppConstants {

    private AppConstants() {}

    public static final String API_VERSION = "v1";
    public static final String API_BASE_PATH = "/api/" + API_VERSION;

    public static final String AUTH_PATH = API_BASE_PATH + "/auth";
    public static final String STUDENT_PATH = API_BASE_PATH + "/students";
    public static final String TEACHER_PATH = API_BASE_PATH + "/teachers";
    public static final String PRINCIPAL_PATH = API_BASE_PATH + "/principals";
    public static final String SUBJECT_PATH = API_BASE_PATH + "/subjects";
    public static final String CLASSROOM_PATH = API_BASE_PATH + "/classrooms";
    public static final String ATTENDANCE_PATH = API_BASE_PATH + "/attendance";
    public static final String MARKS_PATH = API_BASE_PATH + "/marks";
    public static final String FILE_PATH = API_BASE_PATH + "/files";
    public static final String ADMIN_PATH = API_BASE_PATH + "/admin";

    public static final String BEARER_PREFIX = "Bearer ";
    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String ROLE_PREFIX = "ROLE_";

    public static final int DEFAULT_PAGE_NUMBER = 0;
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final String DEFAULT_SORT_BY = "createdAt";
    public static final String DEFAULT_SORT_DIR = "DESC";

    public static final String CACHE_ROLES = "roles";
    public static final String CACHE_PERMISSIONS = "permissions";
    public static final String CACHE_SUBJECTS = "subjects";
    public static final String CACHE_STUDENTS = "students";
    public static final String CACHE_TEACHERS = "teachers";

    public static final long MB_5 = 5242880L;
    public static final String[] ALLOWED_FILE_EXTENSIONS = {"jpg", "jpeg", "png", "pdf"};
    public static final String[] ALLOWED_CONTENT_TYPES = {
            "image/jpeg", "image/png", "application/pdf"
    };
}
