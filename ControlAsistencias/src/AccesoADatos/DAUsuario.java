package AccesoADatos;

import modelo.Usuario;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DAUsuario {

    // ── CREATE ─────────────────────────────────────────────────────────────────

    public boolean insertar(Usuario u) {
        String sql = "INSERT INTO usuarios (nombre, apellido, correo, contrasena, rfc, curp, matricula, idRol, activo) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString (1, u.getNombre());
            ps.setString (2, u.getApellido());
            ps.setString (3, u.getCorreo());
            ps.setString (4, u.getContrasena());
            ps.setString (5, u.getRfc());
            ps.setString (6, u.getCurp());
            ps.setString (7, u.getMatricula());
            ps.setInt    (8, u.getIdRol());
            ps.setBoolean(9, u.isActivo());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("DAUsuario.insertar: " + e.getMessage());
            return false;
        }
    }

    // ── READ ───────────────────────────────────────────────────────────────────

    public List<Usuario> listarTodos() {
        return listar("SELECT * FROM usuarios ORDER BY apellido, nombre");
    }

    public List<Usuario> listarActivos() {
        return listar("SELECT * FROM usuarios WHERE activo = 1 ORDER BY apellido, nombre");
    }

    public List<Usuario> listarPorRol(int idRol) {
        String sql = "SELECT * FROM usuarios WHERE idRol = ? AND activo = 1 ORDER BY apellido, nombre";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setInt(1, idRol);
            return mapearLista(ps.executeQuery());
        } catch (SQLException e) {
            System.err.println("DAUsuario.listarPorRol: " + e.getMessage());
        }
        return new ArrayList<>();
    }

    public List<Usuario> listarPersonal() {
        return listar("SELECT * FROM usuarios WHERE idRol < 5 AND activo = 1 ORDER BY idRol, apellido");
    }

    public List<Usuario> listarAlumnos() {
        return listarPorRol(5);
    }

    public Usuario buscarPorId(int id) {
        String sql = "SELECT * FROM usuarios WHERE idUsuario = ?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        } catch (SQLException e) {
            System.err.println("DAUsuario.buscarPorId: " + e.getMessage());
        }
        return null;
    }

    public Usuario login(String correo, String contrasena) {
        String sql = "SELECT * FROM usuarios WHERE correo = ? AND contrasena = ? AND activo = 1";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, correo);
            ps.setString(2, contrasena);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        } catch (SQLException e) {
            System.err.println("DAUsuario.login: " + e.getMessage());
        }
        return null;
    }

    public List<Usuario> buscarPorNombre(String texto) {
        String sql = "SELECT * FROM usuarios WHERE (nombre LIKE ? OR apellido LIKE ? OR matricula LIKE ?) "
                   + "AND activo = 1 ORDER BY apellido";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            String like = "%" + texto + "%";
            ps.setString(1, like); ps.setString(2, like); ps.setString(3, like);
            return mapearLista(ps.executeQuery());
        } catch (SQLException e) {
            System.err.println("DAUsuario.buscarPorNombre: " + e.getMessage());
        }
        return new ArrayList<>();
    }

    // ── UPDATE ─────────────────────────────────────────────────────────────────

    public boolean actualizar(Usuario u) {
        String sql = "UPDATE usuarios SET nombre=?, apellido=?, correo=?, "
                   + "rfc=?, curp=?, matricula=?, idRol=?, activo=? WHERE idUsuario=?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString (1, u.getNombre());
            ps.setString (2, u.getApellido());
            ps.setString (3, u.getCorreo());
            ps.setString (4, u.getRfc());
            ps.setString (5, u.getCurp());
            ps.setString (6, u.getMatricula());
            ps.setInt    (7, u.getIdRol());
            ps.setBoolean(8, u.isActivo());
            ps.setInt    (9, u.getIdUsuario());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("DAUsuario.actualizar: " + e.getMessage());
            return false;
        }
    }

    public boolean cambiarContrasena(int idUsuario, String nuevaContrasena) {
        String sql = "UPDATE usuarios SET contrasena=? WHERE idUsuario=?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, nuevaContrasena);
            ps.setInt   (2, idUsuario);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("DAUsuario.cambiarContrasena: " + e.getMessage());
            return false;
        }
    }

    // ── DELETE lógico ──────────────────────────────────────────────────────────

    public boolean desactivar(int idUsuario) { return cambiarActivo(idUsuario, false); }
    public boolean reactivar(int idUsuario)  { return cambiarActivo(idUsuario, true);  }

    private boolean cambiarActivo(int idUsuario, boolean activo) {
        String sql = "UPDATE usuarios SET activo=? WHERE idUsuario=?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setBoolean(1, activo);
            ps.setInt    (2, idUsuario);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("DAUsuario.cambiarActivo: " + e.getMessage());
            return false;
        }
    }

    // ── Helpers ────────────────────────────────────────────────────────────────

    private List<Usuario> listar(String sql) {
        try (Statement st = Conexion.getConexion().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return mapearLista(rs);
        } catch (SQLException e) {
            System.err.println("DAUsuario.listar: " + e.getMessage());
        }
        return new ArrayList<>();
    }

    private List<Usuario> mapearLista(ResultSet rs) throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        while (rs.next()) lista.add(mapear(rs));
        return lista;
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        return new Usuario(
            rs.getInt    ("idUsuario"),
            rs.getString ("nombre"),
            rs.getString ("apellido"),
            rs.getString ("correo"),
            rs.getString ("contrasena"),
            rs.getString ("rfc"),
            rs.getString ("curp"),
            rs.getString ("matricula"),
            rs.getInt    ("idRol"),
            rs.getBoolean("activo")
        );
    }
}
