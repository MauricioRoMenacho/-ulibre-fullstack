package pe.ulima.ulibre.be.dto;

/** DTO de zona para el panel del administrador. */
public class ZonaDTO {
    private Integer idZona;
    private String nombre;
    private Integer capacidadTotal;
    private Integer ocupacionActual;
    private String estado;

    public ZonaDTO() {}
    public ZonaDTO(Integer idZona, String nombre, Integer capacidadTotal, Integer ocupacionActual, String estado) {
        this.idZona = idZona; this.nombre = nombre; this.capacidadTotal = capacidadTotal;
        this.ocupacionActual = ocupacionActual; this.estado = estado;
    }
    public Integer getIdZona() { return idZona; }
    public void setIdZona(Integer idZona) { this.idZona = idZona; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Integer getCapacidadTotal() { return capacidadTotal; }
    public void setCapacidadTotal(Integer capacidadTotal) { this.capacidadTotal = capacidadTotal; }
    public Integer getOcupacionActual() { return ocupacionActual; }
    public void setOcupacionActual(Integer ocupacionActual) { this.ocupacionActual = ocupacionActual; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
