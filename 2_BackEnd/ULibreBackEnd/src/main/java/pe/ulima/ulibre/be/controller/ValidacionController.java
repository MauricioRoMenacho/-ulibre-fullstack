package pe.ulima.ulibre.be.controller;

import com.sun.net.httpserver.HttpExchange;
import pe.ulima.ulibre.be.dto.UsuarioDTO;
import pe.ulima.ulibre.be.dto.ValidacionRequestDTO;
import pe.ulima.ulibre.be.dto.ValidacionResponseDTO;
import pe.ulima.ulibre.be.dto.VehiculoDTO;
import pe.ulima.ulibre.be.entity.UsuarioPrueba;
import pe.ulima.ulibre.be.entity.VehiculoAutorizado;
import pe.ulima.ulibre.be.repository.UsuarioPruebaRepository;
import pe.ulima.ulibre.be.service.ValidacionService;

import java.io.IOException;

/** Endpoint de validacion de acceso (HU-04). Responde 200 con aprobado/motivo. */
public class ValidacionController extends BaseController {

    private final ValidacionService validacionService = new ValidacionService(new UsuarioPruebaRepository());

    @Override
    protected void procesar(HttpExchange exchange) throws IOException {
        if (!"POST".equals(exchange.getRequestMethod())) {
            metodoNoPermitido(exchange);
            return;
        }
        ValidacionRequestDTO req = leerCuerpo(exchange, ValidacionRequestDTO.class);
        ValidacionService.ResultadoValidacion r = validacionService.validar(req.getCarne(), req.getPlaca());

        ValidacionResponseDTO res = new ValidacionResponseDTO();
        res.setUsuarioValido(r.usuarioValido);
        res.setVehiculoAutorizado(r.vehiculoAutorizado);
        res.setAprobado(r.aprobado);
        res.setMotivo(r.motivo);
        if (r.usuario != null) {
            res.setUsuario(toUsuarioDTO(r.usuario));
            res.setVehiculos(r.usuario.getVehiculos().stream().map(this::toVehiculoDTO).toList());
        }
        responder(exchange, 200, res);
    }

    private UsuarioDTO toUsuarioDTO(UsuarioPrueba u) {
        UsuarioDTO d = new UsuarioDTO();
        d.setIdUsuario(u.getIdUsuario());
        d.setCarne(u.getCarne());
        d.setNombreCompleto(u.getNombreCompleto());
        d.setFechaVigencia(u.getFechaVigencia() != null ? u.getFechaVigencia().toString() : null);
        d.setEstado(u.getEstado());
        return d;
    }

    private VehiculoDTO toVehiculoDTO(VehiculoAutorizado v) {
        return new VehiculoDTO(v.getIdVehiculo(), v.getIdUsuario(), v.getPlaca(), v.getMarcaModelo(), v.getEstado());
    }
}
