package com.studentmgmt.exception;

import org.springframework.http.HttpStatus;

public class DuplicateResourceException extends BusinessException {

    public DuplicateResourceException(String resourceName, String fieldName, Object fieldValue) {
        super(resourceName + " already exists with " + fieldName + ": " + fieldValue,
                HttpStatus.CONFLICT, "DUPLICATE_RESOURCE");
    }
}
