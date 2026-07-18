package pe.ulima.ulibre.be.repository;

import pe.ulima.ulibre.be.config.ConexionDB;
import pe.ulima.ulibre.be.entity.Movimiento;
import pe.ulima.ulibre.be.exception.ReglaNegocioException;
import pe.ulima.ulibre.be.exception.ULibreException;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Acceso a datos de movimiento_vehicular, incluida la transaccion de aforo. */
public class MovimientoRepository {

    /**
     * Registra un movimiento y actualiza la ocupacion de la zona EN UNA SOLA TRANSACCION.
     * Bloquea la fila de la zona (SELECT ... FOR UPDATE) y re-verifica el invariante
     * 0 <= ocupacion_actual <= capacidad_total. delta = +1 (INGRESO) o -1 (SALIDA).
     * Devuelve la nueva ocupacion; asigna el id generado al movimiento.
     */
    public int registrarMovimientoConAforo(Movimiento m, int delta) {
        String sqlLock = "SELECT capacidad_total, ocupacion_actual FROM zona_estacionamiento WHERE id_zona = ? FOR UPDATE";
        String sqlInsert = "INSERT INTO movimiento_vehicular (id_zona, id_usuario, id_vehiculo, tipo_movimiento, fecha_hora) VALUES (?, ?, ?, ?, ?)";
        String sqlUpdate = "UPDATE zona_estacionamiento SET ocupacion_actual = ? WHERE id_zona = ?";

        Connection cn = null;
        try {
            cn = ConexionDB.getConexion();
            cn.setAutoCommit(false);

            int capacidad;
            int ocupacion;
            try (PreparedStatement ps = cn.prepareStatement(sqlLock)) {
                ps.setInt(1, m.getIdZona());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new ReglaNegocioException("La zona indicada no existe");
                    }
                    capacidad = rs.getInt("capacidad_total");
                    ocupacion = rs.getInt("ocupacion_actual");
                }
            }

            int nueva = ocupacion + delta;
            if (nueva < 0) {
                throw new ReglaNegocioException("No hay ocupacion para registrar una salida");
            }
            if (nueva > capacidad) {
                throw new ReglaNegocioException("Zona No disponible");
            }

            try (PreparedStatement ps = cn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, m.getIdZona());
                ps.setInt(2, m.getIdUsuario());
                ps.setInt(3, m.getIdVehiculo());
                ps.setString(4, m.getTipoMovimiento());
                ps.setTimestamp(5, Timestamp.valueOf(m.getFechaHora()));
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) m.setIdMovimiento(keys.getInt(1));
                }
            }

            try (PreparedStatement ps = cn.prepareStatement(sqlUpdate)) {
                ps.setInt(1, nueva);
                ps.setInt(2, m.getIdZona());
                ps.executeUpdate();
            }

            cn.commit();
            return nueva;
        } catch (ReglaNegocioException e) {
            rollback(cn);
            throw e;
        } catch (SQLException e) {
            rollback(cn);
            throw new ULibreException("Error transaccional al registrar el movimiento: " + e.getMessage(), e);
        } finally {
            cerrar(cn);
        }
    }

    private void rollback(Connection cn) {
        if (cn != null) {
            try { cn.rollback(); } catch (SQLException ignored) { }
        }
    }

    private void cerrar(Connection cn) {
        if (cn != null) {
            try { if (!cn.isClosed()) cn.close(); } catch (SQLException ignored) { }
        }
    }

    /** Historial con filtros opcionales: zona, rango de fechas (inclusive) y tipo. */
    public List<Movimiento> buscarConFiltros(Integer idZona, LocalDate fechaInicio, LocalDate fechaFin, String tipo) {
        StringBuilder sql = new StringBuilder(
                "SELECT m.id_movimiento, m.id_zona, m.id_usuario, m.id_vehiculo, m.tipo_movimiento, m.fecha_hora, " +
                "z.nombre AS nombre_zona, u.carne, u.nombre_completo, v.placa " +
                "FROM movimiento_vehicular m " +
                "JOIN zona_estacionamiento z ON m.id_zona = z.id_zona " +
                "JOIN usuario_prueba u ON m.id_usuario = u.id_usuario " +
                "JOIN vehiculo_autorizado v ON m.id_vehiculo = v.id_vehiculo WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (idZona != null) { sql.append(" AND m.id_zona = ?"); params.add(idZona); }
        if (fechaInicio != null) { sql.append(" AND m.fecha_hora >= ?"); params.add(Timestamp.valueOf(fechaInicio.atStartOfDay())); }
        if (fechaFin != null) { sql.append(" AND m.fecha_hora < ?"); params.add(Timestamp.valueOf(fechaFin.plusDays(1).atStartOfDay())); }
        if (tipo != null && !tipo.isBlank()) { sql.append(" AND m.tipo_movimiento = ?"); params.add(tipo.toUpperCase()); }
        sql.append(" ORDER BY m.fecha_hora DESC");

        List<Movimiento> lista = new ArrayList<>();
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Movimiento m = new Movimiento(
                            rs.getInt("id_movimiento"),
                            rs.getInt("id_zona"),
                            rs.getInt("id_usuario"),
                            rs.getInt("id_vehiculo"),
                            rs.getString("tipo_movimiento"),
                            rs.getTimestamp("fecha_hora").toLocalDateTime());
                    m.setNombreZona(rs.getString("nombre_zona"));
                    m.setCarne(rs.getString("carne"));
                    m.setNombreUsuario(rs.getString("nombre_completo"));
                    m.setPlaca(rs.getString("placa"));
                    lista.add(m);
                }
            }
        } catch (SQLException e) {
            throw new ULibreException("Error al consultar movimientos: " + e.getMessage(), e);
        }
        return lista;
    }
}
