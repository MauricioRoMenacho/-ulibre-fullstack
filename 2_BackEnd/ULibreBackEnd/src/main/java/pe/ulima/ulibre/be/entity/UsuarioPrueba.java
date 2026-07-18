package pe.ulima.ulibre.be.entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Entidad usuario_prueba. Vigente si fecha_vigencia >= hoy y estado activo. */
public class UsuarioPrueba {

    private Integer idUsuario;
    private String carne;
    private String nombreCompleto;
    private LocalDate fechaVigencia;
    private String estado; // 'activo' | 'inactivo'
    private List<VehiculoAutorizado> vehiculos = new ArrayList<>();

    public UsuarioPrueba() {
    }

    public UsuarioPrueba(Integer idUsuario, String carne, String nombreCompleto, LocalDate fechaVigencia, String estado) {
        this.idUsuario = idUsuario;
        this.carne = carne;
        this.nombreCompleto = nombreCompleto;
        this.fechaVigencia = fechaVigencia;
        this.estado = estado;
    }

    public boolean estaVigente() {
        return "activo".equalsIgnoreCase(estado)
                && fechaVigencia != null
                && !fechaVigencia.isBefore(LocalDate.now());
    }

    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }
    public String getCarne() { return carne; }
    public void setCarne(String carne) { this.carne = carne; }
    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }
    public LocalDate getFechaVigencia() { return fechaVigencia; }
    public void setFechaVigencia(LocalDate fechaVigencia) { this.fechaVigencia = fechaVigencia; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public List<VehiculoAutorizado> getVehiculos() { return vehiculos; }
    public void setVehiculos(List<VehiculoAutorizado> vehiculos) { this.vehiculos = vehiculos; }
}
