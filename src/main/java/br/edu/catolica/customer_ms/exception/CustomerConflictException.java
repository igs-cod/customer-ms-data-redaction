package br.edu.catolica.customer_ms.exception;

public class CustomerConflictException extends RuntimeException {

    public static final String MESSAGE =
            "J\u00e1 existe um cliente cadastrado com os dados informados";

    public CustomerConflictException() {
        super(MESSAGE);
    }
}
