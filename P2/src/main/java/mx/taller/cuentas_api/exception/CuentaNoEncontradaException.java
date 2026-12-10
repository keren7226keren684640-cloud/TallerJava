package mx.taller.cuentas_api.exception;

public class CuentaNoEncontradaException extends RecursoNoEncontradoException {

    public CuentaNoEncontradaException(Long id) {
        super("No se encontró la cuenta con id: " + id);
    }

    public CuentaNoEncontradaException(String mensaje) {
        super(mensaje);
    }
}