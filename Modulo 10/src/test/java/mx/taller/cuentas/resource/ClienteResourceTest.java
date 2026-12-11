package mx.taller.cuentas.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import jakarta.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.List;
import mx.taller.cuentas.dto.ClienteRequestDto;
import mx.taller.cuentas.model.Cliente;
import mx.taller.cuentas.service.ClienteService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ClienteResourceTest {

    @Mock
    private ClienteService clienteService;

    @Mock
    private UriInfo uriInfo;

    @InjectMocks
    private ClienteResource clienteResource;

    @Test
    @DisplayName("GET /clientes devuelve 200 con la lista")
    void listarDevuelve200() {
        when(clienteService.listar()).thenReturn(List.of(new Cliente("Ana", "ana@correo.com")));

        Response response = clienteResource.listar();

        assertEquals(200, response.getStatus());
        assertNotNull(response.getEntity());
    }

    @Test
    @DisplayName("GET /clientes/{id} devuelve 200")
    void buscarPorIdDevuelve200() {
        Cliente cliente = new Cliente("Ana", "ana@correo.com");
        when(clienteService.buscarPorId(1L)).thenReturn(cliente);

        Response response = clienteResource.buscarPorId(1L);

        assertEquals(200, response.getStatus());
        assertEquals(cliente, response.getEntity());
    }

    @Test
    @DisplayName("POST /clientes devuelve 201 y Location")
    void crearDevuelve201() {
        ClienteRequestDto request = new ClienteRequestDto("Ana", "ana@correo.com");
        Cliente creado = new Cliente("Ana", "ana@correo.com");
        when(clienteService.crear(request)).thenReturn(creado);
        when(uriInfo.getAbsolutePathBuilder()).thenReturn(UriBuilder.fromUri("http://localhost:8080/clientes"));

        Response response = clienteResource.crear(request, uriInfo);

        assertEquals(201, response.getStatus());
        assertEquals(URI.create("http://localhost:8080/clientes/" + creado.getId()), response.getLocation());
    }
}