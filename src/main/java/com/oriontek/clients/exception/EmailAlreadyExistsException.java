package com.oriontek.clients.exception;

public class EmailAlreadyExistsException extends RuntimeException {
    public EmailAlreadyExistsException(String email) {
        super("Ya existe un cliente con el email " + email);
    }
}
