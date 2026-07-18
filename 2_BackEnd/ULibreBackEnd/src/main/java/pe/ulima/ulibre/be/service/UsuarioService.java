package pe.ulima.ulibre.be.service;

import pe.ulima.ulibre.be.entity.UsuarioPrueba;
import pe.ulima.ulibre.be.entity.VehiculoAutorizado;
import pe.ulima.ulibre.be.exception.ReglaNegocioException;
import pe.ulima.ulibre.be.exception.ResourceNotFoundException;
import pe.ulima.ulibre.be.repository.UsuarioPruebaRepository;
import pe.ulima.ulibre.be.repository.VehiculoRepository;

import java.util.List;

/** CRUD de usuarios de prueba y sus vehiculos (EP03). */
public class UsuarioService {

    private final UsuarioPruebaRepository usuarioRepository;
    private final VehiculoRepository vehiculoRepository;

    public UsuarioService(UsuarioPruebaRepository usuarioRepository, VehiculoRepository vehiculoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.vehiculoRepository = vehiculoRepository;
    }

    public List<UsuarioPrueba> listar(String filtro) {
        return usuarioRepository.listar(filtro);
    }

    public UsuarioPrueba buscarPorId(Integer id) {
        UsuarioPrueba u = usuarioRepository.buscarPorId(id);
        if (u == null) throw new ResourceNotFoundException("Usuario no encontrado");
        return u;
    }

    public UsuarioPrueba registrar(UsuarioPrueba usuario, List<VehiculoAutorizado> vehiculos) {
        validarObligatorios(usuario);
        if (usuario.getEstado() == null) usuario.setEstado("activo");
        UsuarioPrueba creado = usuarioRepository.insertar(usuario);
        if (vehiculos != null) {
            for (VehiculoAutorizado v : vehiculos) {
                if (v.getPlaca() == null || v.getPlaca().isBlank()) {
                    throw new ReglaNegocioException("La placa del vehiculo es obligatoria");
                }
                v.setIdUsuario(creado.getIdUsuario());
                if (v.getEstado() == null) v.setEstado("activo");
                vehiculoRepository.insertar(v);
            }
        }
        return buscarPorId(creado.getIdUsuario());
    }

    public UsuarioPrueba actualizar(Integer id, UsuarioPrueba cambios) {
        buscarPorId(id);
        validarObligatorios(cambios);
        cambios.setIdUsuario(id);
        if (cambios.getEstado() == null) cambios.setEstado("activo");
        usuarioRepository.actualizar(cambios);
        return buscarPorId(id);
    }

    public void desactivar(Integer id) {
        buscarPorId(id);
        usuarioRepository.desactivar(id);
    }

    private void validarObligatorios(UsuarioPrueba u) {
        if (u.getCarne() == null || u.getCarne().isBlank()) throw new ReglaNegocioException("El carne es obligatorio");
        if (u.getNombreCompleto() == null || u.getNombreCompleto().isBlank()) throw new ReglaNegocioException("El nombre completo es obligatorio");
        if (u.getFechaVigencia() == null) throw new ReglaNegocioException("La fecha de vigencia es obligatoria");
    }
}
