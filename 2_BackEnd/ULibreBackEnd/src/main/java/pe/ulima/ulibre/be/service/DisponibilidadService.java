package pe.ulima.ulibre.be.service;

import pe.ulima.ulibre.be.entity.Zona;
import pe.ulima.ulibre.be.repository.ZonaRepository;

import java.util.List;

/** Consulta publica de disponibilidad (HU-03). Solo zonas activas; estado derivado. */
public class DisponibilidadService {

    private final ZonaRepository zonaRepository;

    public DisponibilidadService(ZonaRepository zonaRepository) {
        this.zonaRepository = zonaRepository;
    }

    public List<Zona> consultarDisponibilidad() {
        return zonaRepository.listarActivas();
    }
}
