package pe.ulima.ulibre.be.service;

import pe.ulima.ulibre.be.entity.VehiculoAutorizado;
import pe.ulima.ulibre.be.exception.ReglaNegocioException;
import pe.ulima.ulibre.be.exception.ResourceNotFoundException;
import pe.ulima.ulibre.be.repository.VehiculoRepository;

import java.util.List;

/** CRUD de vehiculos autorizados (EP03). */
public class VehiculoService {

    private final VehiculoRepository vehiculoRepository;

    public VehiculoService(VehiculoRepository vehiculoRepository) {
        this.vehiculoRepository = vehiculoRepository;
    }

    public List<VehiculoAutorizado> listar(String filtro) {
        return vehiculoRepository.listar(filtro);
    }

    public VehiculoAutorizado registrar(VehiculoAutorizado v) {
        if (v.getIdUsuario() == null) throw new ReglaNegocioException("El usuario del vehiculo es obligatorio");
        if (v.getPlaca() == null || v.getPlaca().isBlank()) throw new ReglaNegocioException("La placa es obligatoria");
        if (v.getEstado() == null) v.setEstado("activo");
        return vehiculoRepository.insertar(v);
    }

    public VehiculoAutorizado actualizar(Integer id, VehiculoAutorizado v) {
        VehiculoAutorizado actual = vehiculoRepository.buscarPorId(id);
        if (actual == null) throw new ResourceNotFoundException("Vehiculo no encontrado");
        if (v.getPlaca() == null || v.getPlaca().isBlank()) throw new ReglaNegocioException("La placa es obligatoria");
        v.setIdVehiculo(id);
        if (v.getIdUsuario() == null) v.setIdUsuario(actual.getIdUsuario());
        vehiculoRepository.actualizar(v);
        return vehiculoRepository.buscarPorId(id);
    }

    public void desactivar(Integer id) {
        VehiculoAutorizado actual = vehiculoRepository.buscarPorId(id);
        if (actual == null) throw new ResourceNotFoundException("Vehiculo no encontrado");
        vehiculoRepository.desactivar(id);
    }
}
