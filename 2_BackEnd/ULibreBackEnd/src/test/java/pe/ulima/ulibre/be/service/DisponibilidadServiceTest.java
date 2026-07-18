package pe.ulima.ulibre.be.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.ulima.ulibre.be.entity.Zona;
import pe.ulima.ulibre.be.repository.ZonaRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Estado derivado Disponible / No disponible (T-11). */
@ExtendWith(MockitoExtension.class)
class DisponibilidadServiceTest {

    @Mock
    private ZonaRepository zonaRepository;

    @Test
    void t11_estadoDisponibleYNoDisponible() {
        when(zonaRepository.listarActivas()).thenReturn(List.of(
                new Zona(1, "S1", 120, 94, "activo"),   // 26 libres
                new Zona(2, "S2", 90, 90, "activo")));   // 0 libres
        DisponibilidadService service = new DisponibilidadService(zonaRepository);
        List<Zona> zonas = service.consultarDisponibilidad();

        assertEquals(26, zonas.get(0).getEspaciosDisponibles());
        assertEquals("Disponible", zonas.get(0).getEstadoDisponibilidad());
        assertEquals(0, zonas.get(1).getEspaciosDisponibles());
        assertEquals("No disponible", zonas.get(1).getEstadoDisponibilidad());
    }
}
