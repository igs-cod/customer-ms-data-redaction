package br.edu.catolica.customer_ms.repositories;

import br.edu.catolica.customer_ms.domain.Customer;
import br.edu.catolica.customer_ms.enums.RegistrationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByCpfAndRegistrationStatus(String cpf, RegistrationStatus registrationStatus);


}
