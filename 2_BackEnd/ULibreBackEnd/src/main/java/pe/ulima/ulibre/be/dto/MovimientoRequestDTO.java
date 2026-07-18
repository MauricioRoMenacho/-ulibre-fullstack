package pe.ulima.ulibre.be.dto;

/** Peticion de registro de movimiento (HU-05 / HU-06). */
public class MovimientoRequestDTO {
    private String tipo;   // 'INGRESO' | 'SALIDA'
    private Integer idZona;
    private String carne;
    private String placa;
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public Integer getIdZona() { return idZona; }
    public void setIdZona(Integer idZona) { this.idZona = idZona; }
    public String getCarne() { return carne; }
    public void setCarne(String carne) { this.carne = carne; }
    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa; }
}
