package pe.ulima.ulibre.be.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.ulima.ulibre.be.dto.ReporteOcupacionDTO;
import pe.ulima.ulibre.be.entity.Movimiento;
import pe.ulima.ulibre.be.exception.ReglaNegocioException;
import pe.ulima.ulibre.be.repository.MovimientoRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Reportes: rango invalido (T-09) y datos insuficientes (T-12). */
@ExtendWith(MockitoExtension.class)
class ReporteServiceTest {

    @Mock
    private MovimientoRepository movimientoRepository;

    private ReporteService service() {
        return new ReporteService(movimientoRepository);
    }

    @Test
    void t09_rangoInvalido() {
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> service().generarOcupacion(LocalDate.of(2026, 7, 20), LocalDate.of(2026, 7, 1)));
        assertEquals("Rango de fechas invalido", ex.getMessage());
        verify(movimientoRepository, never()).buscarConFiltros(any(), any(), any(), any());
    }

    @Test
    void t12_datosInsuficientesParaReporte() {
        when(movimientoRepository.buscarConFiltros(any(), any(), any(), any())).thenReturn(List.of());
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> service().generarOcupacion(null, null));
        assertEquals("No hay datos suficientes para generar el reporte", ex.getMessage());
    }

    @Test
    void reporteConDatosGeneraRanking() {
        Movimiento m1 = new Movimiento(1, 1, 1, 1, "INGRESO", LocalDateTime.now());
        m1.setNombreZona("S1");
        Movimiento m2 = new Movimiento(2, 1, 1, 1, "SALIDA", LocalDateTime.now());
        m2.setNombreZona("S1");
        Movimiento m3 = new Movimiento(3, 3, 2, 3, "INGRESO", LocalDateTime.now());
        m3.setNombreZona("S3");
        when(movimientoRepository.buscarConFiltros(any(), any(), any(), any())).thenReturn(List.of(m1, m2, m3));

        ReporteOcupacionDTO dto = service().generarOcupacion(null, null);
        assertEquals(2, dto.getPorZona().size());
        assertEquals("S1", dto.getRanking().get(0).getNombreZona()); // S1 tiene mas movimientos
        assertEquals(3, dto.getRanking().get(0).getTotalMovimientos());
    }
}
