package pe.ulima.ulibre.be.service;

import pe.ulima.ulibre.be.entity.Movimiento;
import pe.ulima.ulibre.be.entity.UsuarioPrueba;
import pe.ulima.ulibre.be.entity.VehiculoAutorizado;
import pe.ulima.ulibre.be.entity.Zona;
import pe.ulima.ulibre.be.exception.ReglaNegocioException;
import pe.ulima.ulibre.be.exception.ResourceNotFoundException;
import pe.ulima.ulibre.be.repository.MovimientoRepository;
import pe.ulima.ulibre.be.repository.UsuarioPruebaRepository;
import pe.ulima.ulibre.be.repository.ZonaRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Reglas de negocio de movimientos: ingreso/salida con aforo transaccional (HU-05, HU-06). */
public class MovimientoService {

    public static class ResultadoMovimiento {
        public Movimiento movimiento;
        public int ocupacionActual;
        public int capacidadTotal;
        public int espaciosDisponibles;
        public String estadoDisponibilidad;
        public String nombreZona;
    }

    private final MovimientoRepository movimientoRepository;
    private final ZonaRepository zonaRepository;
    private final ValidacionService validacionService;
    private final UsuarioPruebaRepository usuarioRepository;

    public MovimientoService(MovimientoRepository movimientoRepository, ZonaRepository zonaRepository,
                             ValidacionService validacionService, UsuarioPruebaRepository usuarioRepository) {
        this.movimientoRepository = movimientoRepository;
        this.zonaRepository = zonaRepository;
        this.validacionService = validacionService;
        this.usuarioRepository = usuarioRepository;
    }

    public ResultadoMovimiento registrar(String tipo, Integer idZona, String carne, String placa) {
        if (tipo == null || tipo.isBlank()) throw new ReglaNegocioException("El tipo de movimiento es obligatorio");
        String t = tipo.trim().toUpperCase();
        if (!t.equals("INGRESO") && !t.equals("SALIDA")) throw new ReglaNegocioException("Tipo de movimiento invalido");
        if (idZona == null) throw new ReglaNegocioException("La zona es obligatoria");

        Zona zona = zonaRepository.buscarPorId(idZona);
        if (zona == null) throw new ResourceNotFoundException("Zona no encontrada");
        if (!"activo".equalsIgnoreCase(zona.getEstado())) throw new ReglaNegocioException("La zona no esta activa");

        UsuarioPrueba usuario;
        VehiculoAutorizado vehiculo;

        if (t.equals("INGRESO")) {
            ValidacionService.ResultadoValidacion v = validacionService.validar(carne, placa);
            if (!v.aprobado) throw new ReglaNegocioException("Movimiento bloqueado: validacion fallida");
            usuario = v.usuario;
            vehiculo = v.vehiculo;
            if (zona.getEspaciosDisponibles() <= 0) throw new ReglaNegocioException("Zona No disponible");
        } else {
            usuario = (carne == null) ? null : usuarioRepository.buscarPorCarne(carne.trim());
            if (usuario == null) throw new ReglaNegocioException("Carne no registrado");
            vehiculo = usuario.getVehiculos().stream()
                    .filter(x -> placa != null && x.getPlaca() != null && x.getPlaca().equalsIgnoreCase(placa.trim()))
                    .findFirst().orElse(null);
            if (vehiculo == null) throw new ReglaNegocioException("Vehiculo no autorizado");
            if (zona.getOcupacionActual() <= 0) throw new ReglaNegocioException("No hay ocupacion para registrar una salida");
        }

        Movimiento m = new Movimiento(null, idZona, usuario.getIdUsuario(), vehiculo.getIdVehiculo(), t, LocalDateTime.now());
        int delta = t.equals("INGRESO") ? 1 : -1;
        int nuevaOcupacion = movimientoRepository.registrarMovimientoConAforo(m, delta);

        m.setNombreZona(zona.getNombre());
        m.setCarne(usuario.getCarne());
        m.setNombreUsuario(usuario.getNombreCompleto());
        m.setPlaca(vehiculo.getPlaca());

        ResultadoMovimiento res = new ResultadoMovimiento();
        res.movimiento = m;
        res.ocupacionActual = nuevaOcupacion;
        res.capacidadTotal = zona.getCapacidadTotal();
        res.espaciosDisponibles = zona.getCapacidadTotal() - nuevaOcupacion;
        res.estadoDisponibilidad = res.espaciosDisponibles > 0 ? "Disponible" : "No disponible";
        res.nombreZona = zona.getNombre();
        return res;
    }

    public List<Movimiento> historial(Integer idZona, LocalDate fechaInicio, LocalDate fechaFin, String tipo) {
        if (fechaInicio != null && fechaFin != null && fechaInicio.isAfter(fechaFin)) {
            throw new ReglaNegocioException("Rango de fechas invalido");
        }
        return movimientoRepository.buscarConFiltros(idZona, fechaInicio, fechaFin, tipo);
    }
}
