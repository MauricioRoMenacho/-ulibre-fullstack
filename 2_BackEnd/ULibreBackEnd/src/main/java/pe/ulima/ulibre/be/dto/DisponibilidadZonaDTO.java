package pe.ulima.ulibre.be.dto;

/** DTO de la consulta publica: incluye derivados espaciosDisponibles y estadoDisponibilidad. */
public class DisponibilidadZonaDTO {
    private Integer idZona;
    private String nombre;
    private Integer capacidadTotal;
    private Integer ocupacionActual;
    private Integer espaciosDisponibles;
    private String estadoDisponibilidad;

    public DisponibilidadZonaDTO() {}
    public DisponibilidadZonaDTO(Integer idZona, String nombre, Integer capacidadTotal, Integer ocupacionActual,
                                 Integer espaciosDisponibles, String estadoDisponibilidad) {
        this.idZona = idZona; this.nombre = nombre; this.capacidadTotal = capacidadTotal;
        this.ocupacionActual = ocupacionActual; this.espaciosDisponibles = espaciosDisponibles;
        this.estadoDisponibilidad = estadoDisponibilidad;
    }
    public Integer getIdZona() { return idZona; }
    public void setIdZona(Integer idZona) { this.idZona = idZona; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Integer getCapacidadTotal() { return capacidadTotal; }
    public void setCapacidadTotal(Integer capacidadTotal) { this.capacidadTotal = capacidadTotal; }
    public Integer getOcupacionActual() { return ocupacionActual; }
    public void setOcupacionActual(Integer ocupacionActual) { this.ocupacionActual = ocupacionActual; }
    public Integer getEspaciosDisponibles() { return espaciosDisponibles; }
    public void setEspaciosDisponibles(Integer espaciosDisponibles) { this.espaciosDisponibles = espaciosDisponibles; }
    public String getEstadoDisponibilidad() { return estadoDisponibilidad; }
    public void setEstadoDisponibilidad(String estadoDisponibilidad) { this.estadoDisponibilidad = estadoDisponibilidad; }
}
