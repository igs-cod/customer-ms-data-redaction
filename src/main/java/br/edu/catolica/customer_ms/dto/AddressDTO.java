package br.edu.catolica.customer_ms.dto;

public record AddressDTO(String street,
                         String number,
                         String district,
                         String city) {

    @Override
    public String toString() {
        return "AddressDTO[***]";
    }
}
