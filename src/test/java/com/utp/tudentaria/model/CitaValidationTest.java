package com.utp.tudentaria.model;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CitaValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void init() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void close() {
        factory.close();
    }

    private Cita citaValida() {
        Cita c = new Cita();
        c.setNombre("Juan");
        c.setApellido("Perez");
        c.setTelephone("987654321");
        c.setEmail("juan@correo.com");
        c.setMotivo("Limpieza dental");
        c.setFecha(LocalDate.now().plusDays(1));
        return c;
    }

    @Test
    void citaValidaNoTieneErrores() {
        assertTrue(validator.validate(citaValida()).isEmpty());
    }

    @Test
    void estadoPorDefectoEsPendiente() {
        assertEquals("PENDIENTE", new Cita().getEstado());
    }

    @Test
    void fechaPasadaEsRechazada() {
        Cita c = citaValida();
        c.setFecha(LocalDate.now().minusDays(1));
        Set<ConstraintViolation<Cita>> v = validator.validate(c);
        assertEquals(1, v.size());
        assertEquals("fecha", v.iterator().next().getPropertyPath().toString());
    }

    @Test
    void fechaObligatoria() {
        Cita c = citaValida();
        c.setFecha(null);
        assertEquals(1, validator.validate(c).size());
    }

    @Test
    void emailInvalidoEsRechazado() {
        Cita c = citaValida();
        c.setEmail("no-es-un-correo");
        assertEquals(1, validator.validate(c).size());
    }

    @Test
    void telefonoMuyCortoEsRechazado() {
        Cita c = citaValida();
        c.setTelephone("123");
        assertEquals(1, validator.validate(c).size());
    }

    @Test
    void camposObligatoriosVacios() {
        Set<ConstraintViolation<Cita>> v = validator.validate(new Cita());
        assertTrue(v.size() >= 6);
    }
}
