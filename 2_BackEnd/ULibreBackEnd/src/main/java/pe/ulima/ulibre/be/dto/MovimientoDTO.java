package pe.ulima.ulibre.be.dto;

import java.time.LocalDateTime;

/** DTO de movimiento para respuesta de registro e historial. */
public class MovimientoDTO {
    private Integer idMovimiento;
    private Integer idZona;
    private String nombreZona;
    private String carne;
    private String nombreUsuario;
    private String placa;
    private String tipoMovimiento;
    private LocalDateTime fechaHora;
    // Aforo actualizado tras registrar (opcional)
    private Integer ocupacionActual;
    private Integer espaciosDisponibles;
    private String estadoDisponibilidad;

    public Integer getIdMovimiento() { return idMovimiento; }
    public void setIdMovimiento(Integer idMovimiento) { this.idMovimiento = idMovimiento; }
    public Integer getIdZona() { return idZona; }
    public void setIdZona(Integer idZona) { this.idZona = idZona; }
    public String getNombreZona() { return nombreZona; }
    public void setNombreZona(String nombreZona) { this.nombreZona = nombreZona; }
    public String getCarne() { return carne; }
    public void setCarne(String carne) { this.carne = carne; }
    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }
    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa; }
    public String getTipoMovimiento() { return tipoMovimiento; }
    public void setTipoMovimiento(String tipoMovimiento) { this.tipoMovimiento = tipoMovimiento; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }
    public Integer getOcupacionActual() { return ocupacionActual; }
    public void setOcupacionActual(Integer ocupacionActual) { this.ocupacionActual = ocupacionActual; }
    public Integer getEspaciosDisponibles() { return espaciosDisponibles; }
    public void setEspaciosDisponibles(Integer espaciosDisponibles) { this.espaciosDisponibles = espaciosDisponibles; }
    public String getEstadoDisponibilidad() { return estadoDisponibilidad; }
    public void setEstadoDisponibilidad(String estadoDisponibilidad) { this.estadoDisponibilidad = estadoDisponibilidad; }
}
