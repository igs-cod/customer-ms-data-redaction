package br.edu.catolica.customer_ms.service;

import br.edu.catolica.customer_ms.client.SellerServiceClient;
import br.edu.catolica.customer_ms.domain.Customer;
import br.edu.catolica.customer_ms.dto.CustomerDTO;
import br.edu.catolica.customer_ms.dto.SellerProductsDTO;
import br.edu.catolica.customer_ms.exception.CustomerConflictException;
import br.edu.catolica.customer_ms.exception.CustomerException;
import br.edu.catolica.customer_ms.mapper.CustomerMapper;
import br.edu.catolica.customer_ms.repositories.CustomerRepository;
import br.edu.catolica.customer_ms.utils.Redactor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.sql.SQLException;

import static br.edu.catolica.customer_ms.constants.CustomerConstants.CUSTOMER_MESSAGE_500;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerService {

    private static final String UNIQUE_VIOLATION_SQL_STATE = "23505";

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;
    private final SellerServiceClient sellerServiceClient;

    public void save(CustomerDTO customerDTO) {
        String maskedCpf = Redactor.cpf(customerDTO.cpf());

        try {
            Customer customer = customerMapper.dtoToEntity(customerDTO);
            customerRepository.saveAndFlush(customer);
        } catch (DataIntegrityViolationException e) {
            String constraint = extractConstraintName(e);

            if (isUniqueViolation(e)) {
                log.warn("m=save, duplicate customer data, cpf={}, constraint={}",
                        maskedCpf, constraint);
                throw new CustomerConflictException();
            }

            log.error("m=save, integrity violation saving customer, cpf={}, errorType={}, constraint={}",
                    maskedCpf, e.getClass().getSimpleName(), constraint);
            throw new CustomerException(CUSTOMER_MESSAGE_500);
        } catch (Exception e) {
            log.error("m=save, unexpected error saving customer, cpf={}, errorType={}",
                    maskedCpf, e.getClass().getSimpleName());
            throw new CustomerException(CUSTOMER_MESSAGE_500);
        }
    }

    private boolean isUniqueViolation(DataIntegrityViolationException e) {
        Throwable cause = e;
        while (cause != null) {
            if (cause instanceof SQLException sql
                    && UNIQUE_VIOLATION_SQL_STATE.equals(sql.getSQLState())) {
                return true;
            }
            if (cause instanceof ConstraintViolationException cve) {
                if (UNIQUE_VIOLATION_SQL_STATE.equals(cve.getSQLState())) {
                    return true;
                }
                String constraintName = cve.getConstraintName();
                if (constraintName != null && constraintName.startsWith("uk_")) {
                    return true;
                }
            }
            cause = cause.getCause();
        }
        return false;
    }

    private String extractConstraintName(DataIntegrityViolationException e) {
        Throwable cause = e;
        while (cause != null) {
            if (cause instanceof ConstraintViolationException cve && cve.getConstraintName() != null) {
                return cve.getConstraintName();
            }
            cause = cause.getCause();
        }
        return "unknown";
    }

    public SellerProductsDTO findProductsBySellerId(Long sellerId) {
        return sellerServiceClient.getProductBySellerId(sellerId);
    }
}
