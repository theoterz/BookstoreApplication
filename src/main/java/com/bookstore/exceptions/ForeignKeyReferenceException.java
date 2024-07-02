package com.bookstore.exceptions;

public class ForeignKeyReferenceException extends Exception {

    public ForeignKeyReferenceException(String message) {
        super(message);
    }
}
