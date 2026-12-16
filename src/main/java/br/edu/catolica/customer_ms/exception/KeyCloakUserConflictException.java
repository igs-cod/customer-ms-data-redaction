package br.edu.catolica.customer_ms.exception;

public class KeyCloakUserConflictException extends RuntimeException {
    public KeyCloakUserConflictException() {
        super("Email já existente!");
    }
}
