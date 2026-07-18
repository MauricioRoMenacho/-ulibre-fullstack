package pe.ulima.ulibre.be.dto;

import java.util.ArrayList;
import java.util.List;

/** DTO de usuario de prueba con sus vehiculos. fechaVigencia en formato ISO 'YYYY-MM-DD'. */
public class UsuarioDTO {
    private Integer idUsuario;
    private String carne;
    private String nombreCompleto;
    private String fechaVigencia;
    private String estado;
    private List<VehiculoDTO> vehiculos = new ArrayList<>();

    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }
    public String getCarne() { return carne; }
    public void setCarne(String carne) { this.carne = carne; }
    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }
    public String getFechaVigencia() { return fechaVigencia; }
    public void setFechaVigencia(String fechaVigencia) { this.fechaVigencia = fechaVigencia; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public List<VehiculoDTO> getVehiculos() { return vehiculos; }
    public void setVehiculos(List<VehiculoDTO> vehiculos) { this.vehiculos = vehiculos; }
}
