package pe.ulima.ulibre.be.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.ulima.ulibre.be.entity.UsuarioPrueba;
import pe.ulima.ulibre.be.entity.VehiculoAutorizado;
import pe.ulima.ulibre.be.entity.Zona;
import pe.ulima.ulibre.be.exception.ReglaNegocioException;
import pe.ulima.ulibre.be.repository.MovimientoRepository;
import pe.ulima.ulibre.be.repository.UsuarioPruebaRepository;
import pe.ulima.ulibre.be.repository.ZonaRepository;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Movimientos: ingreso bloqueado zona llena (T-07), salida bloqueada ocupacion 0 (T-08),
 *  actualizacion transaccional del aforo (T-10), rango invalido en historial (T-09). */
@ExtendWith(MockitoExtension.class)
class MovimientoServiceTest {

    @Mock private MovimientoRepository movimientoRepository;
    @Mock private ZonaRepository zonaRepository;
    @Mock private ValidacionService validacionService;
    @Mock private UsuarioPruebaRepository usuarioRepository;

    private MovimientoService service() {
        return new MovimientoService(movimientoRepository, zonaRepository, validacionService, usuarioRepository);
    }

    private UsuarioPrueba usuarioConVehiculo() {
        UsuarioPrueba u = new UsuarioPrueba(1, "20235131", "Mauricio", LocalDate.now().plusYears(1), "activo");
        u.setVehiculos(List.of(new VehiculoAutorizado(1, 1, "ABC-123", "Toyota", "activo")));
        return u;
    }

    @Test
    void t07_ingresoBloqueadoConZonaLlena() {
        when(zonaRepository.buscarPorId(2)).thenReturn(new Zona(2, "S2", 90, 90, "activo"));
        ValidacionService.ResultadoValidacion v = new ValidacionService.ResultadoValidacion();
        v.aprobado = true;
        v.usuario = usuarioConVehiculo();
        v.vehiculo = v.usuario.getVehiculos().get(0);
        when(validacionService.validar("20235131", "ABC-123")).thenReturn(v);

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> service().registrar("INGRESO", 2, "20235131", "ABC-123"));
        assertEquals("Zona No disponible", ex.getMessage());
        verify(movimientoRepository, never()).registrarMovimientoConAforo(any(), anyInt());
    }

    @Test
    void t08_salidaBloqueadaConOcupacionCero() {
        when(zonaRepository.buscarPorId(3)).thenReturn(new Zona(3, "S3", 70, 0, "activo"));
        when(usuarioRepository.buscarPorCarne("20235131")).thenReturn(usuarioConVehiculo());

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> service().registrar("SALIDA", 3, "20235131", "ABC-123"));
        assertEquals("No hay ocupacion para registrar una salida", ex.getMessage());
        verify(movimientoRepository, never()).registrarMovimientoConAforo(any(), anyInt());
    }

    @Test
    void t10_ingresoValidoActualizaAforoTransaccional() {
        when(zonaRepository.buscarPorId(1)).thenReturn(new Zona(1, "S1", 120, 94, "activo"));
        ValidacionService.ResultadoValidacion v = new ValidacionService.ResultadoValidacion();
        v.aprobado = true;
        v.usuario = usuarioConVehiculo();
        v.vehiculo = v.usuario.getVehiculos().get(0);
        when(validacionService.validar("20235131", "ABC-123")).thenReturn(v);
        when(movimientoRepository.registrarMovimientoConAforo(any(), eq(1))).thenReturn(95);

        MovimientoService.ResultadoMovimiento r = service().registrar("INGRESO", 1, "20235131", "ABC-123");
        assertEquals(95, r.ocupacionActual);
        assertEquals(25, r.espaciosDisponibles);
        assertEquals("Disponible", r.estadoDisponibilidad);
        verify(movimientoRepository, times(1)).registrarMovimientoConAforo(any(), eq(1));
    }

    @Test
    void t09_historialRangoInvalido() {
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> service().historial(null, LocalDate.of(2026, 7, 20), LocalDate.of(2026, 7, 1), null));
        assertEquals("Rango de fechas invalido", ex.getMessage());
        verify(movimientoRepository, never()).buscarConFiltros(any(), any(), any(), any());
    }
}
