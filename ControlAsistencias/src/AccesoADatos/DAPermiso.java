package AccesoADatos;
 
import modelo.Permiso;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
 
public class DAPermiso {
 
    // ── Conversión estado int ↔ varchar ────────────────────────────────────────
    private static String estadoToStr(int estado) {
        return switch (estado) {
            case 0  -> "Rechazado";
            case 1  -> "Autorizado";
            default -> "Pendiente";   // 2 o cualquier otro
        };
    }
 
    private static int strToEstado(String s) {
        if (s == null) return 2;
        return switch (s) {
            case "Autorizado" -> 1;
            case "Rechazado"  -> 0;
            default           -> 2;   // "Pendiente" u otro
        };
    }
 
    // ── CREATE ─────────────────────────────────────────────────────────────────
 
    public boolean insertar(Permiso p) {
        String sql = "INSERT INTO permisos (idUsuario, fecha, fechaFin, motivo, tipo, estado) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setInt   (1, p.getIdUsuario());
            ps.setDate  (2, Date.valueOf(p.getFecha()));
            if (p.getFechaFin() != null) ps.setDate(3, Date.valueOf(p.getFechaFin()));
            else ps.setNull(3, Types.DATE);
            ps.setString(4, p.getTipo());  // motivo = tipo
            ps.setString(5, p.getTipo());
            ps.setString(6, estadoToStr(p.getEstado()));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("DAPermiso.insertar: " + e.getMessage());
            return false;
        }
    }
 
    // ── READ ───────────────────────────────────────────────────────────────────
 
    public List<Permiso> listarTodos() {
        return ejecutarLista(buildSelectBase() + " ORDER BY p.fecha DESC");
    }
 
    public List<Permiso> listarPorUsuario(int idUsuario) {
        String sql = buildSelectBase() + " WHERE p.idUsuario = ? ORDER BY p.fecha DESC";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            return mapearLista(ps.executeQuery());
        } catch (SQLException e) {
            System.err.println("DAPermiso.listarPorUsuario: " + e.getMessage());
        }
        return new ArrayList<>();
    }
 
    /** Pendientes = estado 2 */
    public List<Permiso> listarPendientes() {
        return ejecutarLista(buildSelectBase() + " WHERE p.estado = 'Pendiente' ORDER BY p.fecha ASC");
    }
 
    public List<Permiso> listarPorRango(LocalDate desde, LocalDate hasta) {
        String sql = buildSelectBase() + " WHERE p.fecha BETWEEN ? AND ? ORDER BY p.fecha DESC";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(desde));
            ps.setDate(2, Date.valueOf(hasta));
            return mapearLista(ps.executeQuery());
        } catch (SQLException e) {
            System.err.println("DAPermiso.listarPorRango: " + e.getMessage());
        }
        return new ArrayList<>();
    }
 
    public Permiso buscarPorId(int idPermiso) {
        String sql = buildSelectBase() + " WHERE p.idPermiso = ?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setInt(1, idPermiso);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        } catch (SQLException e) {
            System.err.println("DAPermiso.buscarPorId: " + e.getMessage());
        }
        return null;
    }
 
    // ── UPDATE ─────────────────────────────────────────────────────────────────
 
    public boolean actualizar(Permiso p) {
        String sql = "UPDATE permisos SET fecha=?, fechaFin=?, motivo=?, tipo=? WHERE idPermiso=? AND estado='Pendiente'";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setDate  (1, Date.valueOf(p.getFecha()));
            if (p.getFechaFin() != null) ps.setDate(2, Date.valueOf(p.getFechaFin()));
            else ps.setNull(2, Types.DATE);
            ps.setString(3, p.getTipo());  // motivo = tipo
            ps.setString(4, p.getTipo());
            ps.setInt   (5, p.getIdPermiso());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("DAPermiso.actualizar: " + e.getMessage());
            return false;
        }
    }
 
    /**
     * Cambia estado: 1=Autorizado, 0=Rechazado.
     * Registra revisor y fecha de revisión.
     */
    public boolean cambiarEstado(int idPermiso, int nuevoEstado, int idRevisor) {
        String sql = "UPDATE permisos SET estado=?, idRevisor=?, fechaRevision=NOW() WHERE idPermiso=?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, estadoToStr(nuevoEstado));
            ps.setInt   (2, idRevisor);
            ps.setInt   (3, idPermiso);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("DAPermiso.cambiarEstado: " + e.getMessage());
            return false;
        }
    }
 
    // ── DELETE ─────────────────────────────────────────────────────────────────
 
    public boolean eliminar(int idPermiso) {
        String sql = "DELETE FROM permisos WHERE idPermiso=? AND estado='Pendiente'";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setInt(1, idPermiso);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("DAPermiso.eliminar: " + e.getMessage());
            return false;
        }
    }
 
    // ── Helpers ────────────────────────────────────────────────────────────────
 
    private String buildSelectBase() {
        return """
            SELECT p.*,
                   CONCAT(u.nombre,' ',u.apellido) AS nombreUsuario,
                   r.nombre AS rolUsuario,
                   CONCAT(rev.nombre,' ',rev.apellido) AS nombreRevisor
            FROM permisos p
            JOIN usuarios u ON p.idUsuario = u.idUsuario
            JOIN roles r ON u.idRol = r.idRol
            LEFT JOIN usuarios rev ON p.idRevisor = rev.idUsuario
            """;
    }
 
    private List<Permiso> ejecutarLista(String sql) {
        try (Statement st = Conexion.getConexion().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return mapearLista(rs);
        } catch (SQLException e) {
            System.err.println("DAPermiso.ejecutarLista: " + e.getMessage());
        }
        return new ArrayList<>();
    }
 
    private List<Permiso> mapearLista(ResultSet rs) throws SQLException {
        List<Permiso> lista = new ArrayList<>();
        while (rs.next()) lista.add(mapear(rs));
        return lista;
    }
 
    private Permiso mapear(ResultSet rs) throws SQLException {
        Permiso p = new Permiso(
            rs.getInt   ("idPermiso"),
            rs.getInt   ("idUsuario"),
            rs.getDate  ("fecha").toLocalDate(),
            rs.getDate  ("fechaFin") != null ? rs.getDate("fechaFin").toLocalDate() : null,
            rs.getString("tipo"),
            strToEstado(rs.getString("estado")),
            rs.getObject("idRevisor") != null ? rs.getInt("idRevisor") : null,
            rs.getTimestamp("fechaRevision") != null
                ? rs.getTimestamp("fechaRevision").toLocalDateTime() : null
        );
        p.setNombreUsuario(rs.getString("nombreUsuario"));
        p.setRolUsuario   (rs.getString("rolUsuario"));
        try { p.setNombreRevisor(rs.getString("nombreRevisor")); }
        catch (SQLException ignored) { }
        return p;
    }
}
 