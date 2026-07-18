package pe.ulima.ulibre.be.controller;

import com.sun.net.httpserver.HttpExchange;
import pe.ulima.ulibre.be.dto.ZonaDTO;
import pe.ulima.ulibre.be.entity.Zona;
import pe.ulima.ulibre.be.repository.ZonaRepository;
import pe.ulima.ulibre.be.service.ZonaService;
import pe.ulima.ulibre.be.util.RutaHttpUtil;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/** Endpoints REST de zonas (HU-01, HU-02). */
public class ZonaController extends BaseController {

    private final ZonaService zonaService = new ZonaService(new ZonaRepository());

    @Override
    protected void procesar(HttpExchange exchange) throws IOException {
        String path = RutaHttpUtil.obtenerRutaRelativa(exchange);
        String metodo = exchange.getRequestMethod();

        switch (metodo) {
            case "GET" -> {
                if (path.matches("/\\d+")) {
                    Zona z = zonaService.buscarPorId(RutaHttpUtil.obtenerUltimoSegmentoComoEntero(path));
                    responder(exchange, 200, toDTO(z));
                } else {
                    List<ZonaDTO> dtos = zonaService.listar().stream().map(this::toDTO).toList();
                    responder(exchange, 200, dtos);
                }
            }
            case "POST" -> {
                ZonaDTO dto = leerCuerpo(exchange, ZonaDTO.class);
                Zona creada = zonaService.registrar(toEntity(dto));
                responder(exchange, 201, toDTO(creada));
            }
            case "PUT" -> {
                if (!path.matches("/\\d+")) {
                    responder(exchange, 400, Map.of("error", "Se requiere el id de la zona en la URL"));
                    return;
                }
                Integer id = RutaHttpUtil.obtenerUltimoSegmentoComoEntero(path);
                ZonaDTO dto = leerCuerpo(exchange, ZonaDTO.class);
                Zona actualizada = zonaService.actualizar(id, toEntity(dto));
                responder(exchange, 200, Map.of("message", "Zona actualizada correctamente", "zona", toDTO(actualizada)));
            }
            case "DELETE" -> {
                if (!path.matches("/\\d+")) {
                    responder(exchange, 400, Map.of("error", "Se requiere el id de la zona en la URL"));
                    return;
                }
                zonaService.desactivar(RutaHttpUtil.obtenerUltimoSegmentoComoEntero(path));
                responder(exchange, 200, Map.of("message", "Zona desactivada"));
            }
            default -> metodoNoPermitido(exchange);
        }
    }

    private ZonaDTO toDTO(Zona z) {
        return new ZonaDTO(z.getIdZona(), z.getNombre(), z.getCapacidadTotal(), z.getOcupacionActual(), z.getEstado());
    }

    private Zona toEntity(ZonaDTO d) {
        Zona z = new Zona();
        z.setNombre(d.getNombre());
        z.setCapacidadTotal(d.getCapacidadTotal() == null ? 0 : d.getCapacidadTotal());
        return z;
    }
}
