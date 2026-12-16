package br.edu.catolica.customer_ms.exception;

import br.edu.catolica.customer_ms.constants.CustomerConstants;
import br.edu.catolica.customer_ms.dto.ErrorResponseDTO;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.context.request.WebRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalHandleExceptionTest {

    private final GlobalHandleException handler = new GlobalHandleException();

    private WebRequest request() {
        WebRequest request = mock(WebRequest.class);
        when(request.getDescription(false)).thenReturn("uri=/customer-app/api/v1/customer/create");
        return request;
    }

    @Test
    void shouldReturnGenericMessageOnCustomerException() {
        CustomerException exception = new CustomerException(
                "could not execute statement [ERROR: duplicate key ... Key (cpf)=(52998224725)]");

        ResponseEntity<ErrorResponseDTO> response = handler.handleCustomerErrorException(exception, request());

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        ErrorResponseDTO body = response.getBody();
        assertNotNull(body);
        assertEquals(CustomerConstants.CUSTOMER_MESSAGE_500, body.message());
        assertEquals(500, body.httpStatus());
        assertFalse(body.message().contains("52998224725"));
        assertFalse(body.message().contains("uk_customer_cpf"));
        assertFalse(body.message().contains("SQL"));
    }

    @Test
    void shouldReturnConflictWithGenericMessageOnCustomerConflictException() {
        ResponseEntity<ErrorResponseDTO> response = handler.handleCustomerConflictException(
                new CustomerConflictException(), request());

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        ErrorResponseDTO body = response.getBody();
        assertNotNull(body);
        assertEquals(CustomerConflictException.MESSAGE, body.message());
        assertEquals(409, body.httpStatus());
        assertFalse(body.message().contains("52998224725"));
        assertFalse(body.message().contains("uk_customer_cpf"));
        assertFalse(body.message().contains("SQL"));
    }
}
