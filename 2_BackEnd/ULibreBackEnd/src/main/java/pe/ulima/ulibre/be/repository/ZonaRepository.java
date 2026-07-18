package pe.ulima.ulibre.be.repository;

import pe.ulima.ulibre.be.config.ConexionDB;
import pe.ulima.ulibre.be.entity.Zona;
import pe.ulima.ulibre.be.exception.DataIntegrityViolationException;
import pe.ulima.ulibre.be.exception.ULibreException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Acceso a datos de zona_estacionamiento. Conexion por peticion. */
public class ZonaRepository implements CrudRepository<Zona> {

    private Zona mapear(ResultSet rs) throws SQLException {
        return new Zona(
                rs.getInt("id_zona"),
                rs.getString("nombre"),
                rs.getInt("capacidad_total"),
                rs.getInt("ocupacion_actual"),
                rs.getString("estado"));
    }

    @Override
    public List<Zona> listar() {
        String sql = "SELECT id_zona, nombre, capacidad_total, ocupacion_actual, estado FROM zona_estacionamiento ORDER BY id_zona";
        List<Zona> lista = new ArrayList<>();
        try (Connection cn = ConexionDB.getConexion();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new ULibreException("Error al listar zonas: " + e.getMessage(), e);
        }
        return lista;
    }

    public List<Zona> listarActivas() {
        String sql = "SELECT id_zona, nombre, capacidad_total, ocupacion_actual, estado FROM zona_estacionamiento WHERE estado = 'activo' ORDER BY id_zona";
        List<Zona> lista = new ArrayList<>();
        try (Connection cn = ConexionDB.getConexion();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new ULibreException("Error al listar zonas activas: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public Zona buscarPorId(Integer id) {
        String sql = "SELECT id_zona, nombre, capacidad_total, ocupacion_actual, estado FROM zona_estacionamiento WHERE id_zona = ?";
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        } catch (SQLException e) {
            throw new ULibreException("Error al buscar zona: " + e.getMessage(), e);
        }
        return null;
    }

    public Zona buscarPorNombre(String nombre) {
        String sql = "SELECT id_zona, nombre, capacidad_total, ocupacion_actual, estado FROM zona_estacionamiento WHERE nombre = ?";
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        } catch (SQLException e) {
            throw new ULibreException("Error al buscar zona por nombre: " + e.getMessage(), e);
        }
        return null;
    }

    public Zona insertar(Zona zona) {
        String sql = "INSERT INTO zona_estacionamiento (nombre, capacidad_total, ocupacion_actual, estado) VALUES (?, ?, 0, 'activo')";
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, zona.getNombre());
            ps.setInt(2, zona.getCapacidadTotal());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) zona.setIdZona(keys.getInt(1));
            }
            zona.setOcupacionActual(0);
            zona.setEstado("activo");
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new DataIntegrityViolationException("Ya existe una zona con ese nombre");
            }
            throw new ULibreException("Error al registrar zona: " + e.getMessage(), e);
        }
        return zona;
    }

    public void actualizar(Zona zona) {
        String sql = "UPDATE zona_estacionamiento SET nombre = ?, capacidad_total = ? WHERE id_zona = ?";
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, zona.getNombre());
            ps.setInt(2, zona.getCapacidadTotal());
            ps.setInt(3, zona.getIdZona());
            ps.executeUpdate();
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new DataIntegrityViolationException("Ya existe una zona con ese nombre");
            }
            throw new ULibreException("Error al actualizar zona: " + e.getMessage(), e);
        }
    }

    public void desactivar(Integer id) {
        String sql = "UPDATE zona_estacionamiento SET estado = 'inactivo' WHERE id_zona = ?";
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ULibreException("Error al desactivar zona: " + e.getMessage(), e);
        }
    }
}
