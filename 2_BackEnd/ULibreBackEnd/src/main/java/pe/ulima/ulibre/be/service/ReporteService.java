package pe.ulima.ulibre.be.service;

import pe.ulima.ulibre.be.dto.ReporteOcupacionDTO;
import pe.ulima.ulibre.be.entity.Movimiento;
import pe.ulima.ulibre.be.exception.ReglaNegocioException;
import pe.ulima.ulibre.be.repository.MovimientoRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Reportes basicos de ocupacion + ranking de demanda (HU-13). */
public class ReporteService {

    private final MovimientoRepository movimientoRepository;

    public ReporteService(MovimientoRepository movimientoRepository) {
        this.movimientoRepository = movimientoRepository;
    }

    public ReporteOcupacionDTO generarOcupacion(LocalDate fechaInicio, LocalDate fechaFin) {
        if (fechaInicio != null && fechaFin != null && fechaInicio.isAfter(fechaFin)) {
            throw new ReglaNegocioException("Rango de fechas invalido");
        }
        List<Movimiento> movs = movimientoRepository.buscarConFiltros(null, fechaInicio, fechaFin, null);
        if (movs.isEmpty()) {
            throw new ReglaNegocioException("No hay datos suficientes para generar el reporte");
        }

        Map<String, int[]> agg = new LinkedHashMap<>(); // nombreZona -> [ingresos, salidas]
        for (Movimiento m : movs) {
            int[] a = agg.computeIfAbsent(m.getNombreZona(), k -> new int[2]);
            if ("INGRESO".equalsIgnoreCase(m.getTipoMovimiento())) a[0]++;
            else a[1]++;
        }

        List<ReporteOcupacionDTO.OcupacionZona> porZona = new ArrayList<>();
        List<ReporteOcupacionDTO.RankingZona> ranking = new ArrayList<>();
        for (Map.Entry<String, int[]> e : agg.entrySet()) {
            int ingresos = e.getValue()[0];
            int salidas = e.getValue()[1];
            int total = ingresos + salidas;
            porZona.add(new ReporteOcupacionDTO.OcupacionZona(e.getKey(), ingresos, salidas, total));
            ranking.add(new ReporteOcupacionDTO.RankingZona(e.getKey(), total));
        }
        ranking.sort((a, b) -> Integer.compare(b.getTotalMovimientos(), a.getTotalMovimientos()));

        ReporteOcupacionDTO dto = new ReporteOcupacionDTO();
        dto.setFechaInicio(fechaInicio != null ? fechaInicio.toString() : null);
        dto.setFechaFin(fechaFin != null ? fechaFin.toString() : null);
        dto.setPorZona(porZona);
        dto.setRanking(ranking);
        return dto;
    }
}
