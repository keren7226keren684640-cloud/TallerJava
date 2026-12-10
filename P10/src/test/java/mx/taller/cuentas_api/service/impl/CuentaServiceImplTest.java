package mx.taller.cuentas_api.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import mx.taller.cuentas_api.exception.CuentaConSaldoException;
import mx.taller.cuentas_api.exception.CuentaNoEncontradaException;
import mx.taller.cuentas_api.model.Cuenta;
import mx.taller.cuentas_api.repository.CuentaRepository;
import mx.taller.cuentas_api.service.NumeroCuentaService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CuentaServiceImplTest {

    @Mock
    private CuentaRepository cuentaRepository;

    @Mock
    private NumeroCuentaService numeroCuentaService;

    @InjectMocks
    private CuentaServiceImpl cuentaService;

    @Test
    @DisplayName("P1: abrir pide número, crea la cuenta y la guarda")
    void abrirCreaYGuardaCuenta() {
        when(numeroCuentaService.siguiente()).thenReturn("1000000000");
        when(cuentaRepository.save(any(Cuenta.class))).thenAnswer(invocacion -> {
            Cuenta cuenta = invocacion.getArgument(0);
            cuenta.setId(1L);
            return cuenta;
        });

        Cuenta creada = cuentaService.abrir("Ana López", new BigDecimal("100.00"));

        assertAll(
            () -> assertEquals(1L, creada.getId()),
            () -> assertEquals("1000000000", creada.getNumero()),
            () -> assertEquals("Ana López", creada.getTitular()),
            () -> assertEquals(0, new BigDecimal("100.00").compareTo(creada.getSaldo()))
        );
        verify(numeroCuentaService).siguiente();
        verify(cuentaRepository).save(any(Cuenta.class));
    }

    @Test
    @DisplayName("P2: consultar devuelve la cuenta que da findById")
    void consultarDevuelveCuentaExistente() {
        Cuenta cuenta = new Cuenta("1000000000", "Ana López", new BigDecimal("100.00"));
        cuenta.setId(1L);
        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(cuenta));

        Cuenta encontrada = cuentaService.consultar(1L);

        assertSame(cuenta, encontrada);
        verify(cuentaRepository).findById(1L);
    }

    @Test
    @DisplayName("P3: consultar cuenta inexistente lanza CuentaNoEncontradaException")
    void consultarCuentaInexistenteLanzaExcepcion() {
        when(cuentaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(CuentaNoEncontradaException.class, () -> cuentaService.consultar(99L));
        verify(cuentaRepository).findById(99L);
    }

    @Test
    @DisplayName("P4: listar devuelve las cuentas que da findAll")
    void listarDevuelveCuentas() {
        Cuenta c1 = new Cuenta("1000000000", "Ana López", new BigDecimal("100.00"));
        c1.setId(1L);
        Cuenta c2 = new Cuenta("1000000001", "Luis Pérez", new BigDecimal("200.00"));
        c2.setId(2L);
        when(cuentaRepository.findAll()).thenReturn(List.of(c1, c2));

        List<Cuenta> cuentas = cuentaService.listar();

        assertEquals(2, cuentas.size());
        verify(cuentaRepository).findAll();
    }

    @Test
    @DisplayName("P5 (R5): actualizarTitular de cuenta inexistente lanza CuentaNoEncontradaException y no guarda")
    void actualizarTitularCuentaInexistenteLanzaExcepcion() {
        when(cuentaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
            CuentaNoEncontradaException.class,
            () -> cuentaService.actualizarTitular(99L, "Ana María López")
        );
        verify(cuentaRepository).findById(99L);
        verify(cuentaRepository, never()).save(any(Cuenta.class));
    }

    @Test
    @DisplayName("P6: actualizarTitular cambia el titular de la cuenta y la guarda")
    void actualizarTitularCambiaTitularYGuarda() {
        Cuenta cuenta = new Cuenta("1000000000", "Ana López", new BigDecimal("100.00"));
        cuenta.setId(1L);
        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(cuenta));
        when(cuentaRepository.save(cuenta)).thenReturn(cuenta);

        Cuenta actualizada = cuentaService.actualizarTitular(1L, "Ana María López");

        assertEquals("Ana María López", actualizada.getTitular());
        verify(cuentaRepository).findById(1L);
        verify(cuentaRepository).save(cuenta);
    }

    @Test
    @DisplayName("P7 (R5): cerrar cuenta inexistente lanza CuentaNoEncontradaException y no invoca deleteById")
    void cerrarCuentaInexistenteLanzaExcepcion() {
        when(cuentaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(CuentaNoEncontradaException.class, () -> cuentaService.cerrar(99L));
        verify(cuentaRepository).findById(99L);
        verify(cuentaRepository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("P8: cerrar cuenta con saldo 0.00 la borra")
    void cerrarCuentaConSaldoCeroLaBorra() {
        Cuenta cuenta = new Cuenta("1000000000", "Ana López", new BigDecimal("0.00"));
        cuenta.setId(1L);
        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(cuenta));

        cuentaService.cerrar(1L);

        verify(cuentaRepository).findById(1L);
        verify(cuentaRepository).deleteById(1L);
    }

    @Test
    @DisplayName("P9 (R6): cerrar cuenta con saldo 100.00 lanza CuentaConSaldoException y no invoca deleteById")
    void cerrarCuentaConSaldoLanzaExcepcion() {
        Cuenta cuenta = new Cuenta("1000000000", "Ana López", new BigDecimal("100.00"));
        cuenta.setId(1L);
        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(cuenta));

        assertThrows(CuentaConSaldoException.class, () -> cuentaService.cerrar(1L));
        verify(cuentaRepository).findById(1L);
        verify(cuentaRepository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("P10: si el repositorio falla al borrar, la excepción llega a quien llamó")
    void cerrarPropagaExcepcionDelRepositorio() {
        Cuenta cuenta = new Cuenta("1000000000", "Ana López", new BigDecimal("0.00"));
        cuenta.setId(1L);
        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(cuenta));
        doThrow(new IllegalStateException("Fallo en repositorio")).when(cuentaRepository).deleteById(1L);

        assertThrows(IllegalStateException.class, () -> cuentaService.cerrar(1L));
        verify(cuentaRepository).findById(1L);
        verify(cuentaRepository).deleteById(1L);
    }
}