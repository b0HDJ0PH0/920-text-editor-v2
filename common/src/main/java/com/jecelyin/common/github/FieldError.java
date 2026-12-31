package com.jecelyin.common.github;

import java.io.Serializable;

public class FieldError implements Serializable {

    private static final long serialVersionUID = 1447694681624322597L;

    public static final String CODE_INVALID = "invalid"; 

    public static final String CODE_MISSING = "missing"; 

    public static final String CODE_MISSING_FIELD = "missing_field"; 

    public static final String CODE_ALREADY_EXISTS = "already_exists"; 

    public static final String CODE_CUSTOM = "custom"; 

    private String code;

    private String field;

    private String message;

    private String resource;

    private String value;

    public String getCode() {
        return code;
    }

    public FieldError setCode(String code) {
        this.code = code;
        return this;
    }

    public String getField() {
        return field;
    }

    public FieldError setField(String field) {
        this.field = field;
        return this;
    }

    public String getMessage() {
        return message;
    }

    public FieldError setMessage(String message) {
        this.message = message;
        return this;
    }

    public String getResource() {
        return resource;
    }

    public FieldError setResource(String resource) {
        this.resource = resource;
        return this;
    }

    public String getValue() {
        return value;
    }

    public FieldError setValue(String value) {
        this.value = value;
        return this;
    }
}
