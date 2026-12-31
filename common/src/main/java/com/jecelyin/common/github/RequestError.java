package com.jecelyin.common.github;

import java.io.Serializable;
import java.util.List;

public class RequestError implements Serializable {

    private static final long serialVersionUID = -7842670602124573940L;

    private String error;

    private String message;

    private List<FieldError> errors;

    public String getMessage() {
        return message != null ? message : error;
    }

    public List<FieldError> getErrors() {
        return errors;
    }
}
