package pe.ulima.ulibre.be.dto;

/** DTO de vehiculo autorizado. */
public class VehiculoDTO {
    private Integer idVehiculo;
    private Integer idUsuario;
    private String placa;
    private String marcaModelo;
    private String estado;

    public VehiculoDTO() {}
    public VehiculoDTO(Integer idVehiculo, Integer idUsuario, String placa, String marcaModelo, String estado) {
        this.idVehiculo = idVehiculo; this.idUsuario = idUsuario; this.placa = placa;
        this.marcaModelo = marcaModelo; this.estado = estado;
    }
    public Integer getIdVehiculo() { return idVehiculo; }
    public void setIdVehiculo(Integer idVehiculo) { this.idVehiculo = idVehiculo; }
    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }
    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa; }
    public String getMarcaModelo() { return marcaModelo; }
    public void setMarcaModelo(String marcaModelo) { this.marcaModelo = marcaModelo; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
