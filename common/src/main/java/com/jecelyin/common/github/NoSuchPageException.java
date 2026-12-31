package com.jecelyin.common.github;

import java.io.IOException;
import java.util.NoSuchElementException;

public class NoSuchPageException extends NoSuchElementException {

    private static final long serialVersionUID = 6795637952359586293L;

    protected final IOException cause;

    public NoSuchPageException(IOException cause) {
        this.cause = cause;
    }

    @Override
    public String getMessage() {
        return cause != null ? cause.getMessage() : super.getMessage();
    }

    @Override
    public IOException getCause() {
        return cause;
    }
}
