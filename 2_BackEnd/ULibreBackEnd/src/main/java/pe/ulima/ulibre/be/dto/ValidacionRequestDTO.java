package pe.ulima.ulibre.be.dto;

/** Peticion de validacion de acceso (HU-04). */
public class ValidacionRequestDTO {
    private String carne;
    private String placa;
    public String getCarne() { return carne; }
    public void setCarne(String carne) { this.carne = carne; }
    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa; }
}
