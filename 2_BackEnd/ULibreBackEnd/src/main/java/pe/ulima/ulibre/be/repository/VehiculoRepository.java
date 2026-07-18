package pe.ulima.ulibre.be.repository;

import pe.ulima.ulibre.be.config.ConexionDB;
import pe.ulima.ulibre.be.entity.VehiculoAutorizado;
import pe.ulima.ulibre.be.exception.DataIntegrityViolationException;
import pe.ulima.ulibre.be.exception.ULibreException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Acceso a datos de vehiculo_autorizado. */
public class VehiculoRepository implements CrudRepository<VehiculoAutorizado> {

    private VehiculoAutorizado mapear(ResultSet rs) throws SQLException {
        return new VehiculoAutorizado(
                rs.getInt("id_vehiculo"),
                rs.getInt("id_usuario"),
                rs.getString("placa"),
                rs.getString("marca_modelo"),
                rs.getString("estado"));
    }

    @Override
    public List<VehiculoAutorizado> listar() {
        return listar(null);
    }

    public List<VehiculoAutorizado> listar(String filtro) {
        StringBuilder sql = new StringBuilder(
                "SELECT id_vehiculo, id_usuario, placa, marca_modelo, estado FROM vehiculo_autorizado");
        boolean tieneFiltro = filtro != null && !filtro.isBlank();
        if (tieneFiltro) sql.append(" WHERE placa ILIKE ?");
        sql.append(" ORDER BY id_vehiculo");
        List<VehiculoAutorizado> lista = new ArrayList<>();
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            if (tieneFiltro) ps.setString(1, "%" + filtro.trim() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new ULibreException("Error al listar vehiculos: " + e.getMessage(), e);
        }
        return lista;
    }

    public List<VehiculoAutorizado> listarPorUsuario(Integer idUsuario) {
        String sql = "SELECT id_vehiculo, id_usuario, placa, marca_modelo, estado FROM vehiculo_autorizado WHERE id_usuario = ? ORDER BY id_vehiculo";
        List<VehiculoAutorizado> lista = new ArrayList<>();
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new ULibreException("Error al listar vehiculos del usuario: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public VehiculoAutorizado buscarPorId(Integer id) {
        String sql = "SELECT id_vehiculo, id_usuario, placa, marca_modelo, estado FROM vehiculo_autorizado WHERE id_vehiculo = ?";
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        } catch (SQLException e) {
            throw new ULibreException("Error al buscar vehiculo: " + e.getMessage(), e);
        }
        return null;
    }

    public VehiculoAutorizado insertar(VehiculoAutorizado v) {
        String sql = "INSERT INTO vehiculo_autorizado (id_usuario, placa, marca_modelo, estado) VALUES (?, ?, ?, COALESCE(?, 'activo'))";
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, v.getIdUsuario());
            ps.setString(2, v.getPlaca());
            ps.setString(3, v.getMarcaModelo());
            ps.setString(4, v.getEstado());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) v.setIdVehiculo(keys.getInt(1));
            }
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new DataIntegrityViolationException("El vehiculo (placa) ya esta registrado para el usuario");
            }
            if ("23503".equals(e.getSQLState())) {
                throw new DataIntegrityViolationException("El usuario indicado no existe");
            }
            throw new ULibreException("Error al registrar vehiculo: " + e.getMessage(), e);
        }
        return v;
    }

    public void actualizar(VehiculoAutorizado v) {
        String sql = "UPDATE vehiculo_autorizado SET placa = ?, marca_modelo = ?, estado = ? WHERE id_vehiculo = ?";
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, v.getPlaca());
            ps.setString(2, v.getMarcaModelo());
            ps.setString(3, v.getEstado() == null ? "activo" : v.getEstado());
            ps.setInt(4, v.getIdVehiculo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ULibreException("Error al actualizar vehiculo: " + e.getMessage(), e);
        }
    }

    public void desactivar(Integer id) {
        String sql = "UPDATE vehiculo_autorizado SET estado = 'inactivo' WHERE id_vehiculo = ?";
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ULibreException("Error al desactivar vehiculo: " + e.getMessage(), e);
        }
    }
}
