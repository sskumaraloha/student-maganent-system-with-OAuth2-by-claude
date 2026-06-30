package com.studentmgmt.util;

import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;

public final class IdGeneratorUtil {

    private IdGeneratorUtil() {}

    private static final AtomicInteger studentCounter = new AtomicInteger(1000);
    private static final AtomicInteger employeeCounter = new AtomicInteger(1000);

    public static String generateStudentId() {
        int year = LocalDate.now().getYear() % 100;
        return String.format("STU%02d%05d", year, studentCounter.incrementAndGet());
    }

    public static String generateEmployeeId() {
        int year = LocalDate.now().getYear() % 100;
        return String.format("EMP%02d%05d", year, employeeCounter.incrementAndGet());
    }
}
