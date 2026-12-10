package mx.taller.cuentas_api.service.impl;

import java.util.concurrent.atomic.AtomicLong;
import mx.taller.cuentas_api.service.NumeroCuentaService;
import org.springframework.stereotype.Service;

@Service
public class NumeroCuentaServiceImpl implements NumeroCuentaService {

    private final AtomicLong consecutivo = new AtomicLong(1_000_000_000L);

    @Override
    public String siguiente() {
        return String.valueOf(consecutivo.getAndIncrement());
    }
}