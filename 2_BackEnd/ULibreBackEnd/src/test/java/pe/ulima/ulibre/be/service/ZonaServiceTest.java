package pe.ulima.ulibre.be.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.ulima.ulibre.be.entity.Zona;
import pe.ulima.ulibre.be.exception.DataIntegrityViolationException;
import pe.ulima.ulibre.be.exception.ReglaNegocioException;
import pe.ulima.ulibre.be.repository.ZonaRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Reglas de zonas: capacidad > 0 (T-01), nombre unico (T-02), capacidad >= ocupacion (T-03). */
@ExtendWith(MockitoExtension.class)
class ZonaServiceTest {

    @Mock
    private ZonaRepository zonaRepository;

    private ZonaService service() {
        return new ZonaService(zonaRepository);
    }

    @Test
    void t01_capacidadDebeSerMayorQueCero() {
        Zona z = new Zona(null, "S9", 0, 0, "activo");
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () -> service().registrar(z));
        assertEquals("La capacidad total debe ser mayor que cero", ex.getMessage());
        verify(zonaRepository, never()).insertar(any());
    }

    @Test
    void t02_nombreDeZonaDebeSerUnico() {
        when(zonaRepository.buscarPorNombre("S1")).thenReturn(new Zona(1, "S1", 120, 94, "activo"));
        Zona z = new Zona(null, "S1", 100, 0, "activo");
        DataIntegrityViolationException ex = assertThrows(DataIntegrityViolationException.class, () -> service().registrar(z));
        assertEquals("Ya existe una zona con ese nombre", ex.getMessage());
        verify(zonaRepository, never()).insertar(any());
    }

    @Test
    void t03_capacidadNoPuedeSerMenorQueOcupacion() {
        when(zonaRepository.buscarPorId(1)).thenReturn(new Zona(1, "S1", 120, 94, "activo"));
        Zona cambios = new Zona(null, "S1", 40, 0, "activo");
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () -> service().actualizar(1, cambios));
        assertEquals("La capacidad no puede ser menor que la ocupacion actual", ex.getMessage());
        verify(zonaRepository, never()).actualizar(any());
    }

    @Test
    void registrarZonaValida() {
        when(zonaRepository.buscarPorNombre("S4")).thenReturn(null);
        when(zonaRepository.insertar(any())).thenAnswer(inv -> {
            Zona z = inv.getArgument(0);
            z.setIdZona(4);
            return z;
        });
        Zona creada = service().registrar(new Zona(null, "S4", 50, 0, "activo"));
        assertEquals(4, creada.getIdZona());
        verify(zonaRepository, times(1)).insertar(any());
    }
}
