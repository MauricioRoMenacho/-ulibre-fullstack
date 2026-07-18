package pe.ulima.ulibre.be.controller;

import com.sun.net.httpserver.HttpExchange;
import pe.ulima.ulibre.be.dto.UsuarioDTO;
import pe.ulima.ulibre.be.dto.VehiculoDTO;
import pe.ulima.ulibre.be.entity.UsuarioPrueba;
import pe.ulima.ulibre.be.entity.VehiculoAutorizado;
import pe.ulima.ulibre.be.repository.UsuarioPruebaRepository;
import pe.ulima.ulibre.be.repository.VehiculoRepository;
import pe.ulima.ulibre.be.service.UsuarioService;
import pe.ulima.ulibre.be.util.RutaHttpUtil;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** Endpoints de usuarios de prueba (EP03). */
public class UsuarioController extends BaseController {

    private final UsuarioService usuarioService =
            new UsuarioService(new UsuarioPruebaRepository(), new VehiculoRepository());

    @Override
    protected void procesar(HttpExchange exchange) throws IOException {
        String path = RutaHttpUtil.obtenerRutaRelativa(exchange);
        switch (exchange.getRequestMethod()) {
            case "GET" -> {
                if (path.matches("/\\d+")) {
                    UsuarioPrueba u = usuarioService.buscarPorId(RutaHttpUtil.obtenerUltimoSegmentoComoEntero(path));
                    responder(exchange, 200, toDTO(u));
                } else {
                    String filtro = parseQuery(exchange).get("filtro");
                    List<UsuarioDTO> dtos = usuarioService.listar(filtro).stream().map(this::toDTO).toList();
                    responder(exchange, 200, dtos);
                }
            }
            case "POST" -> {
                UsuarioDTO dto = leerCuerpo(exchange, UsuarioDTO.class);
                UsuarioPrueba creado = usuarioService.registrar(toEntity(dto), toVehiculos(dto));
                responder(exchange, 201, Map.of("message", "Usuario registrado correctamente", "usuario", toDTO(creado)));
            }
            case "PUT" -> {
                if (!path.matches("/\\d+")) { responder(exchange, 400, Map.of("error", "Se requiere el id del usuario en la URL")); return; }
                Integer id = RutaHttpUtil.obtenerUltimoSegmentoComoEntero(path);
                UsuarioDTO dto = leerCuerpo(exchange, UsuarioDTO.class);
                UsuarioPrueba act = usuarioService.actualizar(id, toEntity(dto));
                responder(exchange, 200, Map.of("message", "Datos actualizados correctamente", "usuario", toDTO(act)));
            }
            case "DELETE" -> {
                if (!path.matches("/\\d+")) { responder(exchange, 400, Map.of("error", "Se requiere el id del usuario en la URL")); return; }
                usuarioService.desactivar(RutaHttpUtil.obtenerUltimoSegmentoComoEntero(path));
                responder(exchange, 200, Map.of("message", "Usuario desactivado"));
            }
            default -> metodoNoPermitido(exchange);
        }
    }

    private UsuarioDTO toDTO(UsuarioPrueba u) {
        UsuarioDTO d = new UsuarioDTO();
        d.setIdUsuario(u.getIdUsuario());
        d.setCarne(u.getCarne());
        d.setNombreCompleto(u.getNombreCompleto());
        d.setFechaVigencia(u.getFechaVigencia() != null ? u.getFechaVigencia().toString() : null);
        d.setEstado(u.getEstado());
        d.setVehiculos(u.getVehiculos().stream()
                .map(v -> new VehiculoDTO(v.getIdVehiculo(), v.getIdUsuario(), v.getPlaca(), v.getMarcaModelo(), v.getEstado()))
                .toList());
        return d;
    }

    private UsuarioPrueba toEntity(UsuarioDTO d) {
        UsuarioPrueba u = new UsuarioPrueba();
        u.setCarne(d.getCarne());
        u.setNombreCompleto(d.getNombreCompleto());
        u.setFechaVigencia(d.getFechaVigencia() != null && !d.getFechaVigencia().isBlank()
                ? LocalDate.parse(d.getFechaVigencia()) : null);
        u.setEstado(d.getEstado());
        return u;
    }

    private List<VehiculoAutorizado> toVehiculos(UsuarioDTO d) {
        if (d.getVehiculos() == null) return List.of();
        return d.getVehiculos().stream()
                .map(v -> new VehiculoAutorizado(null, null, v.getPlaca(), v.getMarcaModelo(), v.getEstado()))
                .toList();
    }
}
