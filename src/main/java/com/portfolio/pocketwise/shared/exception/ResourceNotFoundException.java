package com.portfolio.pocketwise.shared.exception;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resource, Long id) {
        super("Registro não encontrado: %s com id %d".formatted(resource, id));
    }
}
