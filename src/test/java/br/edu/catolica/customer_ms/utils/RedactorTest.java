package br.edu.catolica.customer_ms.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RedactorTest {

    @Test
    void shouldMaskCpfWithoutFormatting() {
        assertEquals("***.***.***-25", Redactor.cpf("52998224725"));
    }

    @Test
    void shouldMaskFormattedCpf() {
        assertEquals("***.***.***-25", Redactor.cpf("529.982.247-25"));
    }

    @Test
    void shouldReturnMaskForInvalidCpf() {
        assertEquals("***", Redactor.cpf(null));
        assertEquals("***", Redactor.cpf(""));
        assertEquals("***", Redactor.cpf("   "));
        assertEquals("***", Redactor.cpf("123"));
        assertEquals("***", Redactor.cpf("5299822472"));
        assertEquals("***", Redactor.cpf("529982247250"));
        assertEquals("***", Redactor.cpf("texto-sem-numeros"));
    }

    @Test
    void shouldMaskEmail() {
        assertEquals("m***@example.com", Redactor.email("maria@example.com"));
    }

    @Test
    void shouldReturnMaskForInvalidEmail() {
        assertEquals("***", Redactor.email(null));
        assertEquals("***", Redactor.email(""));
        assertEquals("***", Redactor.email("   "));
        assertEquals("***", Redactor.email("texto-sem-arroba"));
        assertEquals("***", Redactor.email("@example.com"));
        assertEquals("***", Redactor.email("maria@"));
        assertEquals("***", Redactor.email("maria@@example.com"));
        assertEquals("***", Redactor.email("maria silva@example.com"));
    }

    @Test
    void shouldMaskPhone() {
        assertEquals("*******0000", Redactor.phone("83999990000"));
        assertEquals("*******4444", Redactor.phone("8333334444"));
        assertEquals("*******0000", Redactor.phone("(83) 99999-0000"));
    }

    @Test
    void shouldReturnMaskForInvalidPhone() {
        assertEquals("***", Redactor.phone(null));
        assertEquals("***", Redactor.phone(""));
        assertEquals("***", Redactor.phone("   "));
        assertEquals("***", Redactor.phone("123"));
        assertEquals("***", Redactor.phone("839999"));
        assertEquals("***", Redactor.phone("texto-sem-numeros"));
    }
}
