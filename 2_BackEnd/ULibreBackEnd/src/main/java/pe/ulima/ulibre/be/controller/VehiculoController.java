package pe.ulima.ulibre.be.controller;

import com.sun.net.httpserver.HttpExchange;
import pe.ulima.ulibre.be.dto.VehiculoDTO;
import pe.ulima.ulibre.be.entity.VehiculoAutorizado;
import pe.ulima.ulibre.be.repository.VehiculoRepository;
import pe.ulima.ulibre.be.service.VehiculoService;
import pe.ulima.ulibre.be.util.RutaHttpUtil;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/** Endpoints de vehiculos autorizados (EP03). */
public class VehiculoController extends BaseController {

    private final VehiculoService vehiculoService = new VehiculoService(new VehiculoRepository());

    @Override
    protected void procesar(HttpExchange exchange) throws IOException {
        String path = RutaHttpUtil.obtenerRutaRelativa(exchange);
        switch (exchange.getRequestMethod()) {
            case "GET" -> {
                String filtro = parseQuery(exchange).get("filtro");
                List<VehiculoDTO> dtos = vehiculoService.listar(filtro).stream().map(this::toDTO).toList();
                responder(exchange, 200, dtos);
            }
            case "POST" -> {
                VehiculoDTO dto = leerCuerpo(exchange, VehiculoDTO.class);
                VehiculoAutorizado creado = vehiculoService.registrar(toEntity(dto));
                responder(exchange, 201, toDTO(creado));
            }
            case "PUT" -> {
                if (!path.matches("/\\d+")) { responder(exchange, 400, Map.of("error", "Se requiere el id del vehiculo en la URL")); return; }
                Integer id = RutaHttpUtil.obtenerUltimoSegmentoComoEntero(path);
                VehiculoDTO dto = leerCuerpo(exchange, VehiculoDTO.class);
                VehiculoAutorizado act = vehiculoService.actualizar(id, toEntity(dto));
                responder(exchange, 200, Map.of("message", "Datos actualizados correctamente", "vehiculo", toDTO(act)));
            }
            case "DELETE" -> {
                if (!path.matches("/\\d+")) { responder(exchange, 400, Map.of("error", "Se requiere el id del vehiculo en la URL")); return; }
                vehiculoService.desactivar(RutaHttpUtil.obtenerUltimoSegmentoComoEntero(path));
                responder(exchange, 200, Map.of("message", "Vehiculo desactivado"));
            }
            default -> metodoNoPermitido(exchange);
        }
    }

    private VehiculoDTO toDTO(VehiculoAutorizado v) {
        return new VehiculoDTO(v.getIdVehiculo(), v.getIdUsuario(), v.getPlaca(), v.getMarcaModelo(), v.getEstado());
    }

    private VehiculoAutorizado toEntity(VehiculoDTO d) {
        return new VehiculoAutorizado(d.getIdVehiculo(), d.getIdUsuario(), d.getPlaca(), d.getMarcaModelo(), d.getEstado());
    }
}
