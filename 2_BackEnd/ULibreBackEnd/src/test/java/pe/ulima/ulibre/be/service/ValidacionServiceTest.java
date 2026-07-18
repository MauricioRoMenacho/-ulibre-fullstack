package pe.ulima.ulibre.be.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.ulima.ulibre.be.entity.UsuarioPrueba;
import pe.ulima.ulibre.be.entity.VehiculoAutorizado;
import pe.ulima.ulibre.be.repository.UsuarioPruebaRepository;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Validacion de acceso: no registrado (T-04), no vigente (T-05), vehiculo no autorizado (T-06). */
@ExtendWith(MockitoExtension.class)
class ValidacionServiceTest {

    @Mock
    private UsuarioPruebaRepository usuarioRepository;

    private ValidacionService service() {
        return new ValidacionService(usuarioRepository);
    }

    private UsuarioPrueba usuario(LocalDate vigencia, String estado, VehiculoAutorizado... vehiculos) {
        UsuarioPrueba u = new UsuarioPrueba(1, "20235131", "Mauricio", vigencia, estado);
        u.setVehiculos(List.of(vehiculos));
        return u;
    }

    @Test
    void t04_carneNoRegistrado() {
        when(usuarioRepository.buscarPorCarne("00000000")).thenReturn(null);
        var r = service().validar("00000000", "ABC-123");
        assertFalse(r.aprobado);
        assertEquals("Carne no registrado", r.motivo);
    }

    @Test
    void t05_carneNoVigente() {
        when(usuarioRepository.buscarPorCarne("20201848"))
                .thenReturn(new UsuarioPrueba(3, "20201848", "Samanta", LocalDate.now().minusDays(1), "activo"));
        var r = service().validar("20201848", "ABC-123");
        assertFalse(r.aprobado);
        assertEquals("Carne no vigente", r.motivo);
    }

    @Test
    void t06_vehiculoNoAutorizado() {
        UsuarioPrueba u = usuario(LocalDate.now().plusYears(1), "activo",
                new VehiculoAutorizado(1, 1, "ABC-123", "Toyota", "inactivo")); // inactivo -> no autorizado
        when(usuarioRepository.buscarPorCarne("20235131")).thenReturn(u);
        var r = service().validar("20235131", "ABC-123");
        assertFalse(r.aprobado);
        assertEquals("Vehiculo no autorizado", r.motivo);
    }

    @Test
    void validacionAprobada() {
        UsuarioPrueba u = usuario(LocalDate.now().plusYears(1), "activo",
                new VehiculoAutorizado(1, 1, "ABC-123", "Toyota", "activo"));
        when(usuarioRepository.buscarPorCarne("20235131")).thenReturn(u);
        var r = service().validar("20235131", "ABC-123");
        assertTrue(r.aprobado);
        assertTrue(r.usuarioValido);
        assertTrue(r.vehiculoAutorizado);
        assertEquals("Validacion aprobada", r.motivo);
    }
}
