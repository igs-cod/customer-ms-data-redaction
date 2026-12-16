package br.edu.catolica.customer_ms.dto.request;

import br.edu.catolica.customer_ms.dto.CustomerDTO;

public record CustomerRegistrationDTO(
        CustomerDTO customerDTO,
        String password
) {

    @Override
    public String toString() {
        return "CustomerRegistationDTO [customerDTO.cpf=***, password=***]";
    }
}
