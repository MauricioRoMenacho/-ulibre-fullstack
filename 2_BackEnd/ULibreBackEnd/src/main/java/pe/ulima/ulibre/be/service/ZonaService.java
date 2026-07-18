package pe.ulima.ulibre.be.service;

import pe.ulima.ulibre.be.entity.Zona;
import pe.ulima.ulibre.be.exception.DataIntegrityViolationException;
import pe.ulima.ulibre.be.exception.ReglaNegocioException;
import pe.ulima.ulibre.be.exception.ResourceNotFoundException;
import pe.ulima.ulibre.be.repository.ZonaRepository;

import java.util.List;

/** Reglas de negocio de zonas (HU-01, HU-02). */
public class ZonaService {

    private final ZonaRepository zonaRepository;

    public ZonaService(ZonaRepository zonaRepository) {
        this.zonaRepository = zonaRepository;
    }

    public List<Zona> listar() {
        return zonaRepository.listar();
    }

    public Zona buscarPorId(Integer id) {
        Zona z = zonaRepository.buscarPorId(id);
        if (z == null) throw new ResourceNotFoundException("Zona no encontrada");
        return z;
    }

    public Zona registrar(Zona zona) {
        validarNombre(zona.getNombre());
        if (zona.getCapacidadTotal() <= 0) {
            throw new ReglaNegocioException("La capacidad total debe ser mayor que cero");
        }
        Zona existente = zonaRepository.buscarPorNombre(zona.getNombre());
        if (existente != null) {
            throw new DataIntegrityViolationException("Ya existe una zona con ese nombre");
        }
        return zonaRepository.insertar(zona);
    }

    public Zona actualizar(Integer id, Zona cambios) {
        Zona actual = buscarPorId(id);
        validarNombre(cambios.getNombre());
        if (cambios.getCapacidadTotal() <= 0) {
            throw new ReglaNegocioException("La capacidad total debe ser mayor que cero");
        }
        if (cambios.getCapacidadTotal() < actual.getOcupacionActual()) {
            throw new ReglaNegocioException("La capacidad no puede ser menor que la ocupacion actual");
        }
        Zona conMismoNombre = zonaRepository.buscarPorNombre(cambios.getNombre());
        if (conMismoNombre != null && !conMismoNombre.getIdZona().equals(id)) {
            throw new DataIntegrityViolationException("Ya existe una zona con ese nombre");
        }
        cambios.setIdZona(id);
        zonaRepository.actualizar(cambios);
        return buscarPorId(id);
    }

    public void desactivar(Integer id) {
        buscarPorId(id);
        zonaRepository.desactivar(id);
    }

    private void validarNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new ReglaNegocioException("El nombre de la zona es obligatorio");
        }
    }
}
