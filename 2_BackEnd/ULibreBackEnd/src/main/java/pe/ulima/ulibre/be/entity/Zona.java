package pe.ulima.ulibre.be.entity;

/** Entidad zona_estacionamiento. espacios_disponibles y estado de disponibilidad son derivados. */
public class Zona {

    private Integer idZona;
    private String nombre;
    private int capacidadTotal;
    private int ocupacionActual;
    private String estado; // 'activo' | 'inactivo'

    public Zona() {
    }

    public Zona(Integer idZona, String nombre, int capacidadTotal, int ocupacionActual, String estado) {
        this.idZona = idZona;
        this.nombre = nombre;
        this.capacidadTotal = capacidadTotal;
        this.ocupacionActual = ocupacionActual;
        this.estado = estado;
    }

    public int getEspaciosDisponibles() {
        return capacidadTotal - ocupacionActual;
    }

    public String getEstadoDisponibilidad() {
        return getEspaciosDisponibles() > 0 ? "Disponible" : "No disponible";
    }

    public Integer getIdZona() { return idZona; }
    public void setIdZona(Integer idZona) { this.idZona = idZona; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public int getCapacidadTotal() { return capacidadTotal; }
    public void setCapacidadTotal(int capacidadTotal) { this.capacidadTotal = capacidadTotal; }
    public int getOcupacionActual() { return ocupacionActual; }
    public void setOcupacionActual(int ocupacionActual) { this.ocupacionActual = ocupacionActual; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
