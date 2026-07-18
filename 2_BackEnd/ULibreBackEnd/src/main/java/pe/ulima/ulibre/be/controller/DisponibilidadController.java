package pe.ulima.ulibre.be.controller;

import com.sun.net.httpserver.HttpExchange;
import pe.ulima.ulibre.be.dto.DisponibilidadZonaDTO;
import pe.ulima.ulibre.be.entity.Zona;
import pe.ulima.ulibre.be.repository.ZonaRepository;
import pe.ulima.ulibre.be.service.DisponibilidadService;

import java.io.IOException;
import java.util.List;

/** Endpoint publico de disponibilidad, sin sesion (HU-03). */
public class DisponibilidadController extends BaseController {

    private final DisponibilidadService disponibilidadService = new DisponibilidadService(new ZonaRepository());

    @Override
    protected void procesar(HttpExchange exchange) throws IOException {
        if (!"GET".equals(exchange.getRequestMethod())) {
            metodoNoPermitido(exchange);
            return;
        }
        List<DisponibilidadZonaDTO> dtos = disponibilidadService.consultarDisponibilidad().stream()
                .map(this::toDTO).toList();
        responder(exchange, 200, dtos);
    }

    private DisponibilidadZonaDTO toDTO(Zona z) {
        return new DisponibilidadZonaDTO(
                z.getIdZona(), z.getNombre(), z.getCapacidadTotal(), z.getOcupacionActual(),
                z.getEspaciosDisponibles(), z.getEstadoDisponibilidad());
    }
}
