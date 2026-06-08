package AccesoADatos;

import modelo.Asignatura;
import modelo.HorarioAsignatura;
import modelo.Usuario;

import java.sql.*;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class DAAsignatura {

    // ═══════════════════════════════════════════════════════════
    //  ASIGNATURAS
    // ═══════════════════════════════════════════════════════════

    public boolean insertar(Asignatura a) {
        String sql = "INSERT INTO asignaturas (nombre, grupo) VALUES (?,?)";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, a.getNombre());
            ps.setString(2, a.getGrupo());
            if (ps.executeUpdate() == 0) return false;
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) a.setIdAsignatura(keys.getInt(1));
            // Insertar horarios
            insertarHorarios(a);
            return true;
        } catch (SQLException e) {
            System.err.println("DAAsignatura.insertar: " + e.getMessage());
            return false;
        }
    }

    public List<Asignatura> listarTodas() {
        List<Asignatura> lista = new ArrayList<>();
        String sql = "SELECT * FROM asignaturas ORDER BY nombre, grupo";
        try (Statement st = Conexion.getConexion().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Asignatura a = mapear(rs);
                a.setHorarios(listarHorarios(a.getIdAsignatura()));
                lista.add(a);
            }
        } catch (SQLException e) {
            System.err.println("DAAsignatura.listarTodas: " + e.getMessage());
        }
        return lista;
    }

    /** Asignaturas en las que un alumno está inscrito. */
    public List<Asignatura> listarPorAlumno(int idUsuario) {
        List<Asignatura> lista = new ArrayList<>();
        String sql = """
            SELECT a.* FROM asignaturas a
            JOIN inscripciones i ON a.idAsignatura = i.idAsignatura
            WHERE i.idUsuario = ?
            ORDER BY a.nombre
            """;
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Asignatura a = mapear(rs);
                a.setHorarios(listarHorarios(a.getIdAsignatura()));
                lista.add(a);
            }
        } catch (SQLException e) {
            System.err.println("DAAsignatura.listarPorAlumno: " + e.getMessage());
        }
        return lista;
    }

    public boolean actualizar(Asignatura a) {
        String sql = "UPDATE asignaturas SET nombre=?, grupo=? WHERE idAsignatura=?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, a.getNombre());
            ps.setString(2, a.getGrupo());
            ps.setInt   (3, a.getIdAsignatura());
            boolean ok = ps.executeUpdate() > 0;
            if (ok) {
                // Reemplazar horarios
                eliminarHorarios(a.getIdAsignatura());
                insertarHorarios(a);
            }
            return ok;
        } catch (SQLException e) {
            System.err.println("DAAsignatura.actualizar: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminar(int idAsignatura) {
        // Los horarios se eliminan en cascada (ON DELETE CASCADE)
        String sql = "DELETE FROM asignaturas WHERE idAsignatura=?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setInt(1, idAsignatura);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("DAAsignatura.eliminar: " + e.getMessage());
            return false;
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  HORARIOS POR DÍA
    // ═══════════════════════════════════════════════════════════

    public List<HorarioAsignatura> listarHorarios(int idAsignatura) {
        List<HorarioAsignatura> lista = new ArrayList<>();
        String sql = "SELECT * FROM horarios_asignatura WHERE idAsignatura=? " +
                     "ORDER BY FIELD(diaSemana,'LUN','MAR','MIE','JUE','VIE','SAB')";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setInt(1, idAsignatura);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(mapearHorario(rs));
        } catch (SQLException e) {
            System.err.println("DAAsignatura.listarHorarios: " + e.getMessage());
        }
        return lista;
    }

    private void insertarHorarios(Asignatura a) throws SQLException {
        String sql = "INSERT INTO horarios_asignatura (idAsignatura, diaSemana, horaInicio, horaFin) " +
                     "VALUES (?,?,?,?) ON DUPLICATE KEY UPDATE horaInicio=VALUES(horaInicio), horaFin=VALUES(horaFin)";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            for (HorarioAsignatura h : a.getHorarios()) {
                ps.setInt   (1, a.getIdAsignatura());
                ps.setString(2, h.getDiaSemana());
                ps.setString(3, h.getHoraInicio().toString());
                ps.setString(4, h.getHoraFin().toString());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void eliminarHorarios(int idAsignatura) throws SQLException {
        String sql = "DELETE FROM horarios_asignatura WHERE idAsignatura=?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setInt(1, idAsignatura);
            ps.executeUpdate();
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  INSCRIPCIONES
    // ═══════════════════════════════════════════════════════════

    /** Alumnos inscritos en una asignatura. */
    public List<Usuario> listarAlumnosInscritos(int idAsignatura) {
        List<Usuario> lista = new ArrayList<>();
        String sql = """
            SELECT u.* FROM usuarios u
            JOIN inscripciones i ON u.idUsuario = i.idUsuario
            WHERE i.idAsignatura = ? AND u.activo = 1
            ORDER BY u.apellido, u.nombre
            """;
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setInt(1, idAsignatura);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(mapearUsuario(rs));
        } catch (SQLException e) {
            System.err.println("DAAsignatura.listarAlumnosInscritos: " + e.getMessage());
        }
        return lista;
    }

    /** Lista todos los alumnos (rol=5) activos — para seleccionar a quién inscribir. */
    public List<Usuario> listarAlumnosDisponibles() {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuarios WHERE idRol=5 AND activo=1 ORDER BY apellido, nombre";
        try (Statement st = Conexion.getConexion().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapearUsuario(rs));
        } catch (SQLException e) {
            System.err.println("DAAsignatura.listarAlumnosDisponibles: " + e.getMessage());
        }
        return lista;
    }

    public boolean inscribir(int idUsuario, int idAsignatura, String cicloEscolar) {
        String sql = "INSERT IGNORE INTO inscripciones (idUsuario, idAsignatura, cicloEscolar) VALUES (?,?,?)";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setInt   (1, idUsuario);
            ps.setInt   (2, idAsignatura);
            ps.setString(3, cicloEscolar);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("DAAsignatura.inscribir: " + e.getMessage());
            return false;
        }
    }

    public boolean desinscribir(int idUsuario, int idAsignatura) {
        String sql = "DELETE FROM inscripciones WHERE idUsuario=? AND idAsignatura=?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idAsignatura);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("DAAsignatura.desinscribir: " + e.getMessage());
            return false;
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  MAPEO
    // ═══════════════════════════════════════════════════════════

    private Asignatura mapear(ResultSet rs) throws SQLException {
        return new Asignatura(
            rs.getInt   ("idAsignatura"),
            rs.getString("nombre"),
            rs.getString("grupo")
        );
    }

    private HorarioAsignatura mapearHorario(ResultSet rs) throws SQLException {
        return new HorarioAsignatura(
            rs.getInt   ("idHorario"),
            rs.getInt   ("idAsignatura"),
            rs.getString("diaSemana"),
            rs.getTime  ("horaInicio").toLocalTime(),
            rs.getTime  ("horaFin").toLocalTime()
        );
    }

    private Usuario mapearUsuario(ResultSet rs) throws SQLException {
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
