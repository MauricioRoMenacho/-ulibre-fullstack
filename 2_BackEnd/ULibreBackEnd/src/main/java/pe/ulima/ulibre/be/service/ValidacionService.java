package pe.ulima.ulibre.be.service;

import pe.ulima.ulibre.be.entity.UsuarioPrueba;
import pe.ulima.ulibre.be.entity.VehiculoAutorizado;
import pe.ulima.ulibre.be.repository.UsuarioPruebaRepository;

/** Validacion logica de acceso (HU-04): carne registrado -> vigente -> vehiculo autorizado. */
public class ValidacionService {

    /** Resultado interno reutilizable por el registro de movimiento. */
    public static class ResultadoValidacion {
        public boolean usuarioValido;
        public boolean vehiculoAutorizado;
        public boolean aprobado;
        public String motivo;
        public UsuarioPrueba usuario;
        public VehiculoAutorizado vehiculo;
    }

    private final UsuarioPruebaRepository usuarioRepository;

    public ValidacionService(UsuarioPruebaRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public ResultadoValidacion validar(String carne, String placa) {
        ResultadoValidacion r = new ResultadoValidacion();

        UsuarioPrueba usuario = (carne == null) ? null : usuarioRepository.buscarPorCarne(carne.trim());
        if (usuario == null) {
            r.aprobado = false;
            r.motivo = "Carne no registrado";
            return r;
        }
        r.usuario = usuario;

        if (!usuario.estaVigente()) {
            r.usuarioValido = false;
            r.aprobado = false;
            r.motivo = "Carne no vigente";
            return r;
        }
        r.usuarioValido = true;

        VehiculoAutorizado coincide = null;
        for (VehiculoAutorizado v : usuario.getVehiculos()) {
            if (placa != null
                    && v.getPlaca() != null
                    && v.getPlaca().equalsIgnoreCase(placa.trim())
                    && "activo".equalsIgnoreCase(v.getEstado())) {
                coincide = v;
                break;
            }
        }
        if (coincide == null) {
            r.vehiculoAutorizado = false;
            r.aprobado = false;
            r.motivo = "Vehiculo no autorizado";
            return r;
        }

        r.vehiculo = coincide;
        r.vehiculoAutorizado = true;
        r.aprobado = true;
        r.motivo = "Validacion aprobada";
        return r;
    }
}
