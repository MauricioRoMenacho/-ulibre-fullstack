package pe.ulima.ulibre.be.repository;

import pe.ulima.ulibre.be.config.ConexionDB;
import pe.ulima.ulibre.be.entity.UsuarioPrueba;
import pe.ulima.ulibre.be.entity.VehiculoAutorizado;
import pe.ulima.ulibre.be.exception.DataIntegrityViolationException;
import pe.ulima.ulibre.be.exception.ULibreException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Acceso a datos de usuario_prueba (con sus vehiculos). */
public class UsuarioPruebaRepository implements CrudRepository<UsuarioPrueba> {

    private final VehiculoRepository vehiculoRepository = new VehiculoRepository();

    private UsuarioPrueba mapear(ResultSet rs) throws SQLException {
        Date fv = rs.getDate("fecha_vigencia");
        return new UsuarioPrueba(
                rs.getInt("id_usuario"),
                rs.getString("carne"),
                rs.getString("nombre_completo"),
                fv != null ? fv.toLocalDate() : null,
                rs.getString("estado"));
    }

    @Override
    public List<UsuarioPrueba> listar() {
        return listar(null);
    }

    public List<UsuarioPrueba> listar(String filtro) {
        StringBuilder sql = new StringBuilder(
                "SELECT id_usuario, carne, nombre_completo, fecha_vigencia, estado FROM usuario_prueba");
        boolean tieneFiltro = filtro != null && !filtro.isBlank();
        if (tieneFiltro) sql.append(" WHERE carne ILIKE ? OR nombre_completo ILIKE ?");
        sql.append(" ORDER BY id_usuario");
        List<UsuarioPrueba> lista = new ArrayList<>();
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            if (tieneFiltro) {
                String like = "%" + filtro.trim() + "%";
                ps.setString(1, like);
                ps.setString(2, like);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new ULibreException("Error al listar usuarios: " + e.getMessage(), e);
        }
        for (UsuarioPrueba u : lista) {
            u.setVehiculos(vehiculoRepository.listarPorUsuario(u.getIdUsuario()));
        }
        return lista;
    }

    @Override
    public UsuarioPrueba buscarPorId(Integer id) {
        String sql = "SELECT id_usuario, carne, nombre_completo, fecha_vigencia, estado FROM usuario_prueba WHERE id_usuario = ?";
        UsuarioPrueba u = ejecutarUno(sql, ps -> ps.setInt(1, id));
        if (u != null) u.setVehiculos(vehiculoRepository.listarPorUsuario(u.getIdUsuario()));
        return u;
    }

    public UsuarioPrueba buscarPorCarne(String carne) {
        String sql = "SELECT id_usuario, carne, nombre_completo, fecha_vigencia, estado FROM usuario_prueba WHERE carne = ?";
        UsuarioPrueba u = ejecutarUno(sql, ps -> ps.setString(1, carne));
        if (u != null) u.setVehiculos(vehiculoRepository.listarPorUsuario(u.getIdUsuario()));
        return u;
    }

    private interface Binder { void bind(PreparedStatement ps) throws SQLException; }

    private UsuarioPrueba ejecutarUno(String sql, Binder binder) {
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            binder.bind(ps);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        } catch (SQLException e) {
            throw new ULibreException("Error al buscar usuario: " + e.getMessage(), e);
        }
        return null;
    }

    public UsuarioPrueba insertar(UsuarioPrueba u) {
        String sql = "INSERT INTO usuario_prueba (carne, nombre_completo, fecha_vigencia, estado) VALUES (?, ?, ?, COALESCE(?, 'activo'))";
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getCarne());
            ps.setString(2, u.getNombreCompleto());
            ps.setDate(3, u.getFechaVigencia() != null ? Date.valueOf(u.getFechaVigencia()) : null);
            ps.setString(4, u.getEstado());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) u.setIdUsuario(keys.getInt(1));
            }
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new DataIntegrityViolationException("El carne ya esta registrado");
            }
            throw new ULibreException("Error al registrar usuario: " + e.getMessage(), e);
        }
        return u;
    }

    public void actualizar(UsuarioPrueba u) {
        String sql = "UPDATE usuario_prueba SET carne = ?, nombre_completo = ?, fecha_vigencia = ?, estado = ? WHERE id_usuario = ?";
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, u.getCarne());
            ps.setString(2, u.getNombreCompleto());
            ps.setDate(3, u.getFechaVigencia() != null ? Date.valueOf(u.getFechaVigencia()) : null);
            ps.setString(4, u.getEstado() == null ? "activo" : u.getEstado());
            ps.setInt(5, u.getIdUsuario());
            ps.executeUpdate();
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new DataIntegrityViolationException("El carne ya esta registrado");
            }
            throw new ULibreException("Error al actualizar usuario: " + e.getMessage(), e);
        }
    }

    public void desactivar(Integer id) {
        String sql = "UPDATE usuario_prueba SET estado = 'inactivo' WHERE id_usuario = ?";
        try (Connection cn = ConexionDB.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ULibreException("Error al desactivar usuario: " + e.getMessage(), e);
        }
    }
}
