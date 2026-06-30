package com.studentmgmt.enums;

public enum Permission {
    // User management
    USER_READ,
    USER_CREATE,
    USER_UPDATE,
    USER_DELETE,

    // Teacher management
    TEACHER_READ,
    TEACHER_CREATE,
    TEACHER_UPDATE,
    TEACHER_DELETE,

    // Student management
    STUDENT_READ,
    STUDENT_CREATE,
    STUDENT_UPDATE,
    STUDENT_DELETE,

    // Attendance
    ATTENDANCE_READ,
    ATTENDANCE_CREATE,
    ATTENDANCE_UPDATE,

    // Marks
    MARKS_READ,
    MARKS_CREATE,
    MARKS_UPDATE,

    // Reports
    REPORT_VIEW,

    // System
    SYSTEM_ADMIN
}
