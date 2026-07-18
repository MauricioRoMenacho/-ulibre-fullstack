package pe.ulima.ulibre.be.controller;

import com.sun.net.httpserver.HttpExchange;
import pe.ulima.ulibre.be.dto.MovimientoDTO;
import pe.ulima.ulibre.be.dto.MovimientoRequestDTO;
import pe.ulima.ulibre.be.entity.Movimiento;
import pe.ulima.ulibre.be.repository.MovimientoRepository;
import pe.ulima.ulibre.be.repository.UsuarioPruebaRepository;
import pe.ulima.ulibre.be.repository.ZonaRepository;
import pe.ulima.ulibre.be.service.MovimientoService;
import pe.ulima.ulibre.be.service.ValidacionService;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** Endpoints de movimientos: POST registrar (HU-05/06), GET historial (HU-11/12). */
public class MovimientoController extends BaseController {

    private final MovimientoService movimientoService;

    public MovimientoController() {
        ZonaRepository zonaRepo = new ZonaRepository();
        UsuarioPruebaRepository usuarioRepo = new UsuarioPruebaRepository();
        MovimientoRepository movRepo = new MovimientoRepository();
        ValidacionService validacion = new ValidacionService(usuarioRepo);
        this.movimientoService = new MovimientoService(movRepo, zonaRepo, validacion, usuarioRepo);
    }

    @Override
    protected void procesar(HttpExchange exchange) throws IOException {
        switch (exchange.getRequestMethod()) {
            case "POST" -> {
                MovimientoRequestDTO req = leerCuerpo(exchange, MovimientoRequestDTO.class);
                MovimientoService.ResultadoMovimiento r =
                        movimientoService.registrar(req.getTipo(), req.getIdZona(), req.getCarne(), req.getPlaca());
                responder(exchange, 201, toDTO(r));
            }
            case "GET" -> {
                Map<String, String> q = parseQuery(exchange);
                Integer idZona = q.containsKey("zona") ? Integer.valueOf(q.get("zona")) : null;
                LocalDate ini = q.containsKey("fechaInicio") ? LocalDate.parse(q.get("fechaInicio")) : null;
                LocalDate fin = q.containsKey("fechaFin") ? LocalDate.parse(q.get("fechaFin")) : null;
                String tipo = q.get("tipo");
                List<MovimientoDTO> dtos = movimientoService.historial(idZona, ini, fin, tipo)
                        .stream().map(this::toDTO).toList();
                responder(exchange, 200, dtos);
            }
            default -> metodoNoPermitido(exchange);
        }
    }

    private MovimientoDTO toDTO(MovimientoService.ResultadoMovimiento r) {
        MovimientoDTO d = toDTO(r.movimiento);
        d.setOcupacionActual(r.ocupacionActual);
        d.setEspaciosDisponibles(r.espaciosDisponibles);
        d.setEstadoDisponibilidad(r.estadoDisponibilidad);
        return d;
    }

    private MovimientoDTO toDTO(Movimiento m) {
        MovimientoDTO d = new MovimientoDTO();
        d.setIdMovimiento(m.getIdMovimiento());
        d.setIdZona(m.getIdZona());
        d.setNombreZona(m.getNombreZona());
        d.setCarne(m.getCarne());
        d.setNombreUsuario(m.getNombreUsuario());
        d.setPlaca(m.getPlaca());
        d.setTipoMovimiento(m.getTipoMovimiento());
        d.setFechaHora(m.getFechaHora());
        return d;
    }
}
