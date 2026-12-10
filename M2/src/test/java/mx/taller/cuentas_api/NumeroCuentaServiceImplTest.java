package mx.taller.cuentas_api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import mx.taller.cuentas_api.service.impl.NumeroCuentaServiceImpl;

class NumeroCuentaServiceImplTest {

    private NumeroCuentaServiceImpl service;

    @BeforeEach
    void preparar() {
        service = new NumeroCuentaServiceImpl();
    }

    @Test
    void numeroTieneDiezDigitos() {
        String numero = service.siguiente();
        assertTrue(numero.matches("\\d{10}"));
    }

    @Test
    void dosLlamadasDanNumerosConsecutivos() {
        long primero = Long.parseLong(service.siguiente());
        long segundo = Long.parseLong(service.siguiente());
        assertNotEquals(primero, segundo);
        assertEquals(primero + 1L, segundo);
    }
}