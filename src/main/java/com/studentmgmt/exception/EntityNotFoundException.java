package com.studentmgmt.exception;

import org.springframework.http.HttpStatus;

public class EntityNotFoundException extends BusinessException {

    public EntityNotFoundException(String entityName, Object id) {
        super(entityName + " not found with id: " + id, HttpStatus.NOT_FOUND, "ENTITY_NOT_FOUND");
    }

    public EntityNotFoundException(String message) {
        super(message, HttpStatus.NOT_FOUND, "ENTITY_NOT_FOUND");
    }
}
