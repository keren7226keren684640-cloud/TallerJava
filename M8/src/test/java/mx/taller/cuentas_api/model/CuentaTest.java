package mx.taller.cuentas_api.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import mx.taller.cuentas_api.enums.EstatusCuenta;
import mx.taller.cuentas_api.exception.CuentaBloqueadaException;
import mx.taller.cuentas_api.exception.DatoInvalidoException;
import mx.taller.cuentas_api.exception.MontoInvalidoException;
import mx.taller.cuentas_api.exception.SaldoInsuficienteException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CuentaTest {

    private Cuenta cuenta;

    @BeforeEach
    void setUp() {
        cuenta = new Cuenta("1000000000", "Ana López", new BigDecimal("100.00"));
    }

    private void assertSaldo(String esperado) {
        assertEquals(0, new BigDecimal(esperado).compareTo(cuenta.getSaldo()));
    }

    @Test
    @DisplayName("Ciclo 1: cuenta nueva guarda número, titular y saldo inicial")
    void crearCuentaGuardaDatosIniciales() {
        assertAll(
            () -> assertEquals("1000000000", cuenta.getNumero()),
            () -> assertEquals("Ana López", cuenta.getTitular()),
            () -> assertSaldo("100.00")
        );
    }

    @Test
    @DisplayName("Ciclo 2 (R1): titular vacío o nulo lanza DatoInvalidoException")
    void titularVacioONuloLanzaDatoInvalidoException() {
        assertAll(
            () -> assertThrows(DatoInvalidoException.class, () -> new Cuenta("1000000000", " ", new BigDecimal("100.00"))),
            () -> assertThrows(DatoInvalidoException.class, () -> new Cuenta("1000000000", null, new BigDecimal("100.00")))
        );
    }

    @Test
    @DisplayName("Ciclo 3 (R1): saldo inicial negativo lanza MontoInvalidoException")
    void saldoInicialNegativoLanzaMontoInvalidoException() {
        assertThrows(
            MontoInvalidoException.class,
            () -> new Cuenta("1000000000", "Ana López", new BigDecimal("-0.01"))
        );
    }

    @Test
    @DisplayName("Ciclo 4 (R2): abonar un monto positivo incrementa el saldo")
    void abonarIncrementaSaldo() {
        cuenta.abonar(new BigDecimal("50.00"));
        assertSaldo("150.00");
    }

    @Test
    @DisplayName("Ciclo 5 (R2): abonar cero o negativo lanza MontoInvalidoException y no cambia el saldo")
    void abonarCeroONegativoNoCambiaSaldo() {
        assertAll(
            () -> assertThrows(MontoInvalidoException.class, () -> cuenta.abonar(BigDecimal.ZERO)),
            () -> assertThrows(MontoInvalidoException.class, () -> cuenta.abonar(new BigDecimal("-20.00")))
        );
        assertSaldo("100.00");
    }

    @Test
    @DisplayName("Ciclo 6 (R2): cargar un monto válido reduce el saldo")
    void cargarReduceSaldo() {
        cuenta.cargar(new BigDecimal("30.00"));
        assertSaldo("70.00");
    }

    @Test
    @DisplayName("Ciclo 7 (R2): cargar cero o negativo lanza MontoInvalidoException y no cambia el saldo")
    void cargarCeroONegativoNoCambiaSaldo() {
        assertAll(
            () -> assertThrows(MontoInvalidoException.class, () -> cuenta.cargar(BigDecimal.ZERO)),
            () -> assertThrows(MontoInvalidoException.class, () -> cuenta.cargar(new BigDecimal("-15.00")))
        );
        assertSaldo("100.00");
    }

    @Test
    @DisplayName("Ciclo 8 (R3): cargar mayor al saldo lanza SaldoInsuficienteException y no cambia el saldo")
    void cargarMayorAlSaldoLanzaSaldoInsuficienteException() {
        assertThrows(SaldoInsuficienteException.class, () -> cuenta.cargar(new BigDecimal("100.01")));
        assertSaldo("100.00");
    }

    @Test
    @DisplayName("Ciclo 9: cuenta nueva nace ACTIVA")
    void cuentaNuevaNaceActiva() {
        assertEquals(EstatusCuenta.ACTIVA, cuenta.getEstatus());
    }

    @Test
    @DisplayName("Ciclo 10: bloquear() deja la cuenta BLOQUEADA")
    void bloquearDejaCuentaBloqueada() {
        cuenta.bloquear();
        assertEquals(EstatusCuenta.BLOQUEADA, cuenta.getEstatus());
    }

    @Test
    @DisplayName("Ciclo 11: desbloquear() devuelve la cuenta a ACTIVA")
    void desbloquearDevuelveCuentaActiva() {
        cuenta.bloquear();
        cuenta.desbloquear();
        assertEquals(EstatusCuenta.ACTIVA, cuenta.getEstatus());
    }

    @Test
    @DisplayName("Ciclo 12 (R4): una cuenta bloqueada no acepta abonos y no cambia el saldo")
    void abonarEnCuentaBloqueadaLanzaCuentaBloqueadaException() {
        cuenta.bloquear();
        assertThrows(CuentaBloqueadaException.class, () -> cuenta.abonar(new BigDecimal("25.00")));
        assertSaldo("100.00");
    }

    @Test
    @DisplayName("Ciclo 13 (R4): una cuenta bloqueada no acepta cargos y no cambia el saldo")
    void cargarEnCuentaBloqueadaLanzaCuentaBloqueadaException() {
        cuenta.bloquear();
        assertThrows(CuentaBloqueadaException.class, () -> cuenta.cargar(new BigDecimal("25.00")));
        assertSaldo("100.00");
    }

    @Test
    @DisplayName("Ciclo 14: actualizarTitular cambia el titular")
    void actualizarTitularCambiaElTitular() {
        cuenta.actualizarTitular("Ana María López");
        assertEquals("Ana María López", cuenta.getTitular());
    }

    @Test
    @DisplayName("Ciclo 15 (R1): actualizarTitular con titular vacío o nulo lanza DatoInvalidoException y no cambia el titular")
    void actualizarTitularVacioONuloLanzaDatoInvalidoException() {
        assertAll(
            () -> assertThrows(DatoInvalidoException.class, () -> cuenta.actualizarTitular(" ")),
            () -> assertThrows(DatoInvalidoException.class, () -> cuenta.actualizarTitular(null))
        );
        assertEquals("Ana López", cuenta.getTitular());
    }
}