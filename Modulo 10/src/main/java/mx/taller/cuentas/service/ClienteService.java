package mx.taller.cuentas.service;

import java.util.List;
import mx.taller.cuentas.dto.ClienteRequestDto;
import mx.taller.cuentas.model.Cliente;

public interface ClienteService {

    Cliente crear(ClienteRequestDto request);

    List<Cliente> listar();

    Cliente buscarPorId(Long id);

    Cliente actualizar(Long id, ClienteRequestDto request, boolean activo);

    void eliminar(Long id);
}