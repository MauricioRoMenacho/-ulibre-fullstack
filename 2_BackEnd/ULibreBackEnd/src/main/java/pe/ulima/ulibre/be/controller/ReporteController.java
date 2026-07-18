package pe.ulima.ulibre.be.controller;

import com.sun.net.httpserver.HttpExchange;
import pe.ulima.ulibre.be.dto.ReporteOcupacionDTO;
import pe.ulima.ulibre.be.repository.MovimientoRepository;
import pe.ulima.ulibre.be.service.ReporteService;
import pe.ulima.ulibre.be.util.RutaHttpUtil;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Map;

/** Endpoint de reportes de ocupacion (HU-13). GET /reportes/ocupacion */
public class ReporteController extends BaseController {

    private final ReporteService reporteService = new ReporteService(new MovimientoRepository());

    @Override
    protected void procesar(HttpExchange exchange) throws IOException {
        if (!"GET".equals(exchange.getRequestMethod())) {
            metodoNoPermitido(exchange);
            return;
        }
        String path = RutaHttpUtil.obtenerRutaRelativa(exchange);
        if (!path.startsWith("/ocupacion")) {
            responder(exchange, 404, Map.of("error", "Reporte no encontrado"));
            return;
        }
        Map<String, String> q = parseQuery(exchange);
        LocalDate ini = q.containsKey("fechaInicio") ? LocalDate.parse(q.get("fechaInicio")) : null;
        LocalDate fin = q.containsKey("fechaFin") ? LocalDate.parse(q.get("fechaFin")) : null;
        ReporteOcupacionDTO dto = reporteService.generarOcupacion(ini, fin);
        responder(exchange, 200, dto);
    }
}
