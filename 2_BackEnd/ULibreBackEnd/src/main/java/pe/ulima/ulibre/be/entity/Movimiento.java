package pe.ulima.ulibre.be.entity;

import java.time.LocalDateTime;

/** Entidad movimiento_vehicular (INGRESO / SALIDA). */
public class Movimiento {

    private Integer idMovimiento;
    private Integer idZona;
    private Integer idUsuario;
    private Integer idVehiculo;
    private String tipoMovimiento; // 'INGRESO' | 'SALIDA'
    private LocalDateTime fechaHora;

    // Campos de apoyo para el historial (denormalizados en la lectura)
    private String nombreZona;
    private String carne;
    private String nombreUsuario;
    private String placa;

    public Movimiento() {
    }

    public Movimiento(Integer idMovimiento, Integer idZona, Integer idUsuario, Integer idVehiculo,
                      String tipoMovimiento, LocalDateTime fechaHora) {
        this.idMovimiento = idMovimiento;
        this.idZona = idZona;
        this.idUsuario = idUsuario;
        this.idVehiculo = idVehiculo;
        this.tipoMovimiento = tipoMovimiento;
        this.fechaHora = fechaHora;
    }

    public Integer getIdMovimiento() { return idMovimiento; }
    public void setIdMovimiento(Integer idMovimiento) { this.idMovimiento = idMovimiento; }
    public Integer getIdZona() { return idZona; }
    public void setIdZona(Integer idZona) { this.idZona = idZona; }
    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }
    public Integer getIdVehiculo() { return idVehiculo; }
    public void setIdVehiculo(Integer idVehiculo) { this.idVehiculo = idVehiculo; }
    public String getTipoMovimiento() { return tipoMovimiento; }
    public void setTipoMovimiento(String tipoMovimiento) { this.tipoMovimiento = tipoMovimiento; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }
    public String getNombreZona() { return nombreZona; }
    public void setNombreZona(String nombreZona) { this.nombreZona = nombreZona; }
    public String getCarne() { return carne; }
    public void setCarne(String carne) { this.carne = carne; }
    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }
    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa; }
}
