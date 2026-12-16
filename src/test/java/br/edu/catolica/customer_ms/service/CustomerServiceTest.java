package br.edu.catolica.customer_ms.service;

import br.edu.catolica.customer_ms.client.SellerServiceClient;
import br.edu.catolica.customer_ms.domain.Customer;
import br.edu.catolica.customer_ms.dto.AddressDTO;
import br.edu.catolica.customer_ms.dto.CustomerDTO;
import br.edu.catolica.customer_ms.exception.CustomerConflictException;
import br.edu.catolica.customer_ms.exception.CustomerException;
import br.edu.catolica.customer_ms.mapper.CustomerMapper;
import br.edu.catolica.customer_ms.repositories.CustomerRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.sql.SQLException;

import static br.edu.catolica.customer_ms.constants.CustomerConstants.CUSTOMER_MESSAGE_500;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private CustomerMapper customerMapper;

    @Mock
    private SellerServiceClient sellerServiceClient;

    @InjectMocks
    private CustomerService customerService;

    private CustomerDTO customerDTO() {
        return new CustomerDTO(
                "Maria Teste",
                "maria@example.com",
                "52998224725",
                "83999990000",
                new AddressDTO("Rua A", "10", "Centro", "Joao Pessoa")
        );
    }

    @Test
    void shouldThrowConflictWhenCpfAlreadyExists() {
        CustomerDTO dto = customerDTO();
        Customer customer = Customer.builder().build();
        DataIntegrityViolationException exception = new DataIntegrityViolationException(
                "could not execute statement",
                new ConstraintViolationException(
                        "duplicate key value violates unique constraint \"uk_customer_cpf\"",
                        new SQLException("duplicate key", "23505"),
                        "uk_customer_cpf"
                )
        );

        when(customerMapper.dtoToEntity(dto)).thenReturn(customer);
        when(customerRepository.saveAndFlush(customer)).thenThrow(exception);

        CustomerConflictException thrown = assertThrows(CustomerConflictException.class,
                () -> customerService.save(dto));

        assertEquals(CustomerConflictException.MESSAGE, thrown.getMessage());
        assertFalse(thrown.getMessage().contains("52998224725"));
        verify(customerRepository).saveAndFlush(customer);
    }

    @Test
    void shouldThrowGenericCustomerExceptionForNonUniqueIntegrityViolation() {
        CustomerDTO dto = customerDTO();
        Customer customer = Customer.builder().build();
        DataIntegrityViolationException exception = new DataIntegrityViolationException(
                "null value in column \"registration_status\" of relation \"customer\" violates not-null constraint",
                new SQLException("null value", "23502")
        );

        when(customerMapper.dtoToEntity(dto)).thenReturn(customer);
        when(customerRepository.saveAndFlush(customer)).thenThrow(exception);

        CustomerException thrown = assertThrows(CustomerException.class,
                () -> customerService.save(dto));

        assertEquals(CUSTOMER_MESSAGE_500, thrown.getMessage());
        assertFalse(thrown.getMessage().contains("52998224725"));
        assertFalse(thrown.getMessage().contains("registration_status"));
    }

    @Test
    void shouldNotExposeOriginalExceptionMessageOnUnexpectedError() {
        CustomerDTO dto = customerDTO();
        Customer customer = Customer.builder().build();
        RuntimeException exception = new RuntimeException(
                "could not execute statement; SQL [insert into customer (cpf) values (52998224725)]");

        when(customerMapper.dtoToEntity(dto)).thenReturn(customer);
        when(customerRepository.saveAndFlush(customer)).thenThrow(exception);

        CustomerException thrown = assertThrows(CustomerException.class,
                () -> customerService.save(dto));

        assertEquals(CUSTOMER_MESSAGE_500, thrown.getMessage());
        assertFalse(thrown.getMessage().contains("52998224725"));
        assertFalse(thrown.getMessage().contains("SQL"));
    }
}
