package br.edu.catolica.customer_ms;

import br.edu.catolica.customer_ms.domain.Address;
import br.edu.catolica.customer_ms.domain.Customer;
import br.edu.catolica.customer_ms.dto.AddressDTO;
import br.edu.catolica.customer_ms.dto.CustomerDTO;
import br.edu.catolica.customer_ms.dto.OrderCreatedEventDTO;
import br.edu.catolica.customer_ms.dto.request.CustomerRegistrationDTO;
import br.edu.catolica.customer_ms.enums.RegistrationStatus;
import br.edu.catolica.customer_ms.keycloak.KeycloakProperties;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ToStringRedactionTest {

    private static final String STREET = "Rua Confidencial";
    private static final String NUMBER = "123";
    private static final String DISTRICT = "Bairro Secreto";
    private static final String CITY = "Cidade Sigilosa";
    private static final String NAME = "Maria Confidencial";
    private static final String CPF = "52998224725";
    private static final String MASKED_CPF = "***.***.***-25";
    private static final String EMAIL = "maria.confidencial@example.com";
    private static final String MASKED_EMAIL = "m***@example.com";
    private static final String PHONE = "83999990000";
    private static final String MASKED_PHONE = "*******0000";

    @Test
    void addressToStringShouldNotExposeAddressDataAndGettersShouldKeepRealValues() {
        Address address = Address.builder()
                .id(10L)
                .street(STREET)
                .number(NUMBER)
                .district(DISTRICT)
                .city(CITY)
                .build();

        String text = address.toString();

        assertFalse(text.contains(STREET));
        assertFalse(text.contains(NUMBER));
        assertFalse(text.contains(DISTRICT));
        assertFalse(text.contains(CITY));
        assertTrue(text.contains("id=10"));
        assertEquals(STREET, address.getStreet());
        assertEquals(NUMBER, address.getNumber());
        assertEquals(DISTRICT, address.getDistrict());
        assertEquals(CITY, address.getCity());
    }

    @Test
    void customerToStringShouldNotExposePersonalDataAndGettersShouldKeepRealValues() {
        Address address = Address.builder()
                .id(10L)
                .street(STREET)
                .number(NUMBER)
                .district(DISTRICT)
                .city(CITY)
                .build();

        Customer customer = Customer.builder()
                .id(7L)
                .name(NAME)
                .cpf(CPF)
                .email(EMAIL)
                .phoneNumber(PHONE)
                .address(address)
                .registrationId("reg-123")
                .keycloakId("kc-456")
                .build();

        String text = customer.toString();

        assertFalse(text.contains(NAME));
        assertFalse(text.contains(CPF));
        assertFalse(text.contains(EMAIL));
        assertFalse(text.contains(PHONE));
        assertFalse(text.contains(STREET));
        assertFalse(text.contains("reg-123"));
        assertFalse(text.contains("kc-456"));
        assertTrue(text.contains("id=7"));
        assertTrue(text.contains("registrationStatus=" + RegistrationStatus.ACTIVE));
        assertEquals(NAME, customer.getName());
        assertEquals(CPF, customer.getCpf());
        assertEquals(EMAIL, customer.getEmail());
        assertEquals(PHONE, customer.getPhoneNumber());
        assertEquals(address, customer.getAddress());
    }

    @Test
    void customerDtoToStringShouldMaskPersonalDataAndAccessorsShouldKeepRealValues() {
        CustomerDTO customerDTO = new CustomerDTO(NAME, EMAIL, CPF, PHONE,
                new AddressDTO(STREET, NUMBER, DISTRICT, CITY));

        String text = customerDTO.toString();

        assertFalse(text.contains(NAME));
        assertFalse(text.contains(CPF));
        assertFalse(text.contains(EMAIL));
        assertFalse(text.contains(PHONE));
        assertFalse(text.contains(STREET));
        assertFalse(text.contains(NUMBER));
        assertFalse(text.contains(DISTRICT));
        assertFalse(text.contains(CITY));
        assertTrue(text.contains(MASKED_CPF));
        assertTrue(text.contains(MASKED_EMAIL));
        assertTrue(text.contains(MASKED_PHONE));
        assertEquals(NAME, customerDTO.name());
        assertEquals(EMAIL, customerDTO.email());
        assertEquals(CPF, customerDTO.cpf());
        assertEquals(PHONE, customerDTO.phoneNumber());
    }

    @Test
    void addressDtoToStringShouldNotExposeAddressDataAndAccessorsShouldKeepRealValues() {
        AddressDTO addressDTO = new AddressDTO(STREET, NUMBER, DISTRICT, CITY);

        String text = addressDTO.toString();

        assertFalse(text.contains(STREET));
        assertFalse(text.contains(NUMBER));
        assertFalse(text.contains(DISTRICT));
        assertFalse(text.contains(CITY));
        assertEquals(STREET, addressDTO.street());
        assertEquals(NUMBER, addressDTO.number());
        assertEquals(DISTRICT, addressDTO.district());
        assertEquals(CITY, addressDTO.city());
    }

    @Test
    void orderCreatedEventToStringShouldMaskCustomerDataWithoutChangingEventValues() {
        OrderCreatedEventDTO eventDTO = OrderCreatedEventDTO.builder()
                .sellerId(1L)
                .customerId(2L)
                .orderCode("order-code-123")
                .customerName(NAME)
                .customerEmail(EMAIL)
                .items(List.of())
                .build();

        String text = eventDTO.toString();

        assertFalse(text.contains(NAME));
        assertFalse(text.contains(EMAIL));
        assertTrue(text.contains("order-code-123"));
        assertTrue(text.contains("sellerId=1"));
        assertTrue(text.contains("customerId=2"));
        assertTrue(text.contains(MASKED_EMAIL));
        assertEquals(NAME, eventDTO.customerName());
        assertEquals(EMAIL, eventDTO.customerEmail());
    }

    @Test
    void keycloakPropertiesToStringShouldHideClientSecret() {
        KeycloakProperties properties = new KeycloakProperties(
                "http://localhost:8180", "delivery-app", "delivery-registration", "segredo-super-secreto");

        String text = properties.toString();

        assertFalse(text.contains("segredo-super-secreto"));
        assertTrue(text.contains("clientSecret=***"));
        assertEquals("segredo-super-secreto", properties.clientSecret());
    }

    @Test
    void customerRegistrationDtoToStringShouldKeepMaskingCpfAndPassword() {
        CustomerDTO customerDTO = new CustomerDTO(NAME, EMAIL, CPF, PHONE,
                new AddressDTO(STREET, NUMBER, DISTRICT, CITY));
        CustomerRegistrationDTO registrationDTO = new CustomerRegistrationDTO(customerDTO, "senha-secreta");

        String text = registrationDTO.toString();

        assertFalse(text.contains(CPF));
        assertFalse(text.contains("senha-secreta"));
        assertTrue(text.contains("password=***"));
    }
}
