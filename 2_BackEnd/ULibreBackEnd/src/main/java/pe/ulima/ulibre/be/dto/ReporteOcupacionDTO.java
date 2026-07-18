package pe.ulima.ulibre.be.dto;

import java.util.List;

/** Reporte de ocupacion por zona/periodo + ranking de demanda (HU-13). */
public class ReporteOcupacionDTO {

    public static class OcupacionZona {
        private String nombreZona;
        private int ingresos;
        private int salidas;
        private int totalMovimientos;
        public OcupacionZona(String nombreZona, int ingresos, int salidas, int totalMovimientos) {
            this.nombreZona = nombreZona; this.ingresos = ingresos; this.salidas = salidas; this.totalMovimientos = totalMovimientos;
        }
        public String getNombreZona() { return nombreZona; }
        public int getIngresos() { return ingresos; }
        public int getSalidas() { return salidas; }
        public int getTotalMovimientos() { return totalMovimientos; }
    }

    public static class RankingZona {
        private String nombreZona;
        private int totalMovimientos;
        public RankingZona(String nombreZona, int totalMovimientos) {
            this.nombreZona = nombreZona; this.totalMovimientos = totalMovimientos;
        }
        public String getNombreZona() { return nombreZona; }
        public int getTotalMovimientos() { return totalMovimientos; }
    }

    private String fechaInicio;
    private String fechaFin;
    private List<OcupacionZona> porZona;
    private List<RankingZona> ranking;

    public String getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(String fechaInicio) { this.fechaInicio = fechaInicio; }
    public String getFechaFin() { return fechaFin; }
    public void setFechaFin(String fechaFin) { this.fechaFin = fechaFin; }
    public List<OcupacionZona> getPorZona() { return porZona; }
    public void setPorZona(List<OcupacionZona> porZona) { this.porZona = porZona; }
    public List<RankingZona> getRanking() { return ranking; }
    public void setRanking(List<RankingZona> ranking) { this.ranking = ranking; }
}
