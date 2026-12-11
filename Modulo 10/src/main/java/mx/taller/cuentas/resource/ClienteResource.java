package mx.taller.cuentas.resource;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.List;
import mx.taller.cuentas.dto.ClienteRequestDto;
import mx.taller.cuentas.model.Cliente;
import mx.taller.cuentas.service.ClienteService;
import org.springframework.stereotype.Component;

@Component
@Path("/clientes")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ClienteResource {

    private final ClienteService clienteService;

    public ClienteResource(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GET
    public Response listar() {
        List<Cliente> clientes = clienteService.listar();
        return Response.ok(clientes).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        Cliente cliente = clienteService.buscarPorId(id);
        return Response.ok(cliente).build();
    }

    @POST
    public Response crear(ClienteRequestDto request, @Context UriInfo uriInfo) {
        Cliente creado = clienteService.crear(request);
        URI location = uriInfo.getAbsolutePathBuilder()
                .path(String.valueOf(creado.getId()))
                .build();
        return Response.created(location).entity(creado).build();
    }

    @PUT
    @Path("/{id}")
    public Response actualizar(@PathParam("id") Long id, ClienteRequestDto request) {
        Cliente actualizado = clienteService.actualizar(id, request, true);
        return Response.ok(actualizado).build();
    }

    @DELETE
    @Path("/{id}")
    public Response eliminar(@PathParam("id") Long id) {
        clienteService.eliminar(id);
        return Response.noContent().build();
    }
}