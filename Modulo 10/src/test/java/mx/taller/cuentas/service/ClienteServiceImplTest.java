package mx.taller.cuentas.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import mx.taller.cuentas.dto.ClienteRequestDto;
import mx.taller.cuentas.exception.ClienteNoEncontradoException;
import mx.taller.cuentas.exception.CorreoDuplicadoException;
import mx.taller.cuentas.exception.DatoInvalidoException;
import mx.taller.cuentas.model.Cliente;
import mx.taller.cuentas.repository.ClienteRepository;
import mx.taller.cuentas.service.impl.ClienteServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ClienteServiceImplTest {

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private ClienteServiceImpl clienteService;

    @Test
    @DisplayName("Crear cliente correcto nace activo")
    void crearClienteCorrecto() {
        ClienteRequestDto request = new ClienteRequestDto("Ana", "ana@correo.com");
        when(clienteRepository.existsByCorreo("ana@correo.com")).thenReturn(false);
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(inv -> inv.getArgument(0));

        Cliente creado = clienteService.crear(request);

        assertNotNull(creado);
        assertEquals("Ana", creado.getNombre());
        assertEquals("ana@correo.com", creado.getCorreo());
        assertTrue(creado.isActivo());
        verify(clienteRepository).save(any(Cliente.class));
    }

    @Test
    @DisplayName("Crear cliente con correo sin @ lanza DatoInvalidoException (400)")
    void crearClienteCorreoSinArroba() {
        ClienteRequestDto request = new ClienteRequestDto("Ana", "anacorreo.com");

        assertThrows(DatoInvalidoException.class, () -> clienteService.crear(request));
        verify(clienteRepository, never()).save(any());
    }

    @Test
    @DisplayName("Crear cliente con correo repetido lanza CorreoDuplicadoException (409)")
    void crearClienteCorreoRepetido() {
        ClienteRequestDto request = new ClienteRequestDto("Ana", "ana@correo.com");
        when(clienteRepository.existsByCorreo("ana@correo.com")).thenReturn(true);

        assertThrows(CorreoDuplicadoException.class, () -> clienteService.crear(request));
        verify(clienteRepository, never()).save(any());
    }

    @Test
    @DisplayName("Buscar por id correcto devuelve el cliente")
    void buscarPorIdCorrecto() {
        Cliente cliente = new Cliente("Ana", "ana@correo.com");
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));

        Cliente encontrado = clienteService.buscarPorId(1L);

        assertEquals("ana@correo.com", encontrado.getCorreo());
    }

    @Test
    @DisplayName("Buscar por id no encontrado lanza ClienteNoEncontradoException (404)")
    void buscarPorIdNoEncontrado() {
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ClienteNoEncontradoException.class, () -> clienteService.buscarPorId(99L));
    }
}