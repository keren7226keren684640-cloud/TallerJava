package mx.taller.cuentas.service.impl;

import java.util.List;
import mx.taller.cuentas.dto.ClienteRequestDto;
import mx.taller.cuentas.exception.ClienteNoEncontradoException;
import mx.taller.cuentas.exception.CorreoDuplicadoException;
import mx.taller.cuentas.exception.DatoInvalidoException;
import mx.taller.cuentas.model.Cliente;
import mx.taller.cuentas.repository.ClienteRepository;
import mx.taller.cuentas.service.ClienteService;
import org.springframework.stereotype.Service;

@Service
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteServiceImpl(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Override
    public Cliente crear(ClienteRequestDto request) {
        validarCorreo(request.correo());
        if (clienteRepository.existsByCorreo(request.correo())) {
            throw new CorreoDuplicadoException("El correo ya está registrado");
        }
        Cliente nuevo = new Cliente(request.nombre(), request.correo());
        return clienteRepository.save(nuevo);
    }

    @Override
    public List<Cliente> listar() {
        return clienteRepository.findAll();
    }

    @Override
    public Cliente buscarPorId(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ClienteNoEncontradoException("Cliente no encontrado con id: " + id));
    }

    @Override
    public Cliente actualizar(Long id, ClienteRequestDto request, boolean activo) {
        Cliente actual = buscarPorId(id);
        validarCorreo(request.correo());
        if (!actual.getCorreo().equals(request.correo())
                && clienteRepository.existsByCorreo(request.correo())) {
            throw new CorreoDuplicadoException("El correo ya está registrado");
        }
        actual.actualizar(request.nombre(), request.correo(), activo);
        return clienteRepository.save(actual);
    }

    @Override
    public void eliminar(Long id) {
        Cliente actual = buscarPorId(id);
        clienteRepository.delete(actual);
    }

    private void validarCorreo(String correo) {
        if (correo == null || !correo.contains("@")) {
            throw new DatoInvalidoException("El correo debe contener @");
        }
    }
}
