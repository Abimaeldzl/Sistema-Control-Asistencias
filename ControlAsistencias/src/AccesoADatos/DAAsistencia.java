package AccesoADatos;

import modelo.Asistencia;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DAAsistencia {

    // ── CREATE ─────────────────────────────────────────────────────────────────

    public boolean insertar(Asistencia a) {
        String sql = "INSERT INTO asistencias (idUsuario, tipoRegistro, idAsignatura, fecha, "
                   + "horaEntrada, horaSalida, horaEntradaJornada, horaSalidaJornada, estado, idPermiso) "
                   + "VALUES (?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setInt   (1, a.getIdUsuario());
            ps.setString(2, a.getTipoRegistro() != null ? a.getTipoRegistro() : "ALUMNO");
            if (a.getIdAsignatura() != null) ps.setInt(3, a.getIdAsignatura());
            else ps.setNull(3, Types.INTEGER);
            ps.setDate  (4, Date.valueOf(a.getFecha()));
            ps.setObject(5, a.getHoraEntrada()        != null ? a.getHoraEntrada().toString()        : null);
            ps.setObject(6, a.getHoraSalida()         != null ? a.getHoraSalida().toString()         : null);
            ps.setObject(7, a.getHoraEntradaJornada() != null ? a.getHoraEntradaJornada().toString() : null);
            ps.setObject(8, a.getHoraSalidaJornada()  != null ? a.getHoraSalidaJornada().toString()  : null);
            ps.setString(9, a.getEstado() != null ? a.getEstado() : "Presente");
            if (a.getIdPermiso() != null) ps.setInt(10, a.getIdPermiso());
            else ps.setNull(10, Types.INTEGER);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("DAAsistencia.insertar: " + e.getMessage());
            return false;
        }
    }

    // ── READ ───────────────────────────────────────────────────────────────────

    public List<Asistencia> listarTodas() {
        String sql = """
            SELECT a.*, CONCAT(u.nombre,' ',u.apellido) AS nombreUsuario,
                   r.nombre AS rolUsuario,
                   COALESCE(asig.nombre, 'Jornada') AS nombreAsignatura
            FROM asistencias a
            JOIN usuarios u ON a.idUsuario = u.idUsuario
            JOIN roles r ON u.idRol = r.idRol
            LEFT JOIN asignaturas asig ON a.idAsignatura = asig.idAsignatura
            ORDER BY a.fecha DESC, u.apellido
            """;
        return ejecutarLista(sql);
    }

    public List<Asistencia> listarPorUsuario(int idUsuario) {
        String sql = """
            SELECT a.*, CONCAT(u.nombre,' ',u.apellido) AS nombreUsuario,
                   r.nombre AS rolUsuario,
                   COALESCE(asig.nombre,'Jornada') AS nombreAsignatura
            FROM asistencias a
            JOIN usuarios u ON a.idUsuario = u.idUsuario
            JOIN roles r ON u.idRol = r.idRol
            LEFT JOIN asignaturas asig ON a.idAsignatura = asig.idAsignatura
            WHERE a.idUsuario = ?
            ORDER BY a.fecha DESC
            """;
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            return mapearLista(ps.executeQuery());
        } catch (SQLException e) {
            System.err.println("DAAsistencia.listarPorUsuario: " + e.getMessage());
        }
        return new ArrayList<>();
    }

    public List<Asistencia> listarPorFecha(LocalDate fecha) {
        String sql = """
            SELECT a.*, CONCAT(u.nombre,' ',u.apellido) AS nombreUsuario,
                   r.nombre AS rolUsuario,
                   COALESCE(asig.nombre,'Jornada') AS nombreAsignatura
            FROM asistencias a
            JOIN usuarios u ON a.idUsuario = u.idUsuario
            JOIN roles r ON u.idRol = r.idRol
            LEFT JOIN asignaturas asig ON a.idAsignatura = asig.idAsignatura
            WHERE a.fecha = ?
            ORDER BY u.apellido
            """;
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(fecha));
            return mapearLista(ps.executeQuery());
        } catch (SQLException e) {
            System.err.println("DAAsistencia.listarPorFecha: " + e.getMessage());
        }
        return new ArrayList<>();
    }

    public List<Asistencia> listarPorAsignatura(int idAsignatura) {
        String sql = """
            SELECT a.*, CONCAT(u.nombre,' ',u.apellido) AS nombreUsuario,
                   r.nombre AS rolUsuario,
                   asig.nombre AS nombreAsignatura
            FROM asistencias a
            JOIN usuarios u ON a.idUsuario = u.idUsuario
            JOIN roles r ON u.idRol = r.idRol
            JOIN asignaturas asig ON a.idAsignatura = asig.idAsignatura
            WHERE a.idAsignatura = ?
            ORDER BY a.fecha DESC, u.apellido
            """;
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setInt(1, idAsignatura);
            return mapearLista(ps.executeQuery());
        } catch (SQLException e) {
            System.err.println("DAAsistencia.listarPorAsignatura: " + e.getMessage());
        }
        return new ArrayList<>();
    }

    /** Solo alumnos con tipoRegistro = 'ALUMNO' */
    public List<Asistencia> listarAlumnos() {
        String sql = """
            SELECT a.*, CONCAT(u.nombre,' ',u.apellido) AS nombreUsuario,
                   r.nombre AS rolUsuario,
                   COALESCE(asig.nombre,'Sin asignatura') AS nombreAsignatura
            FROM asistencias a
            JOIN usuarios u ON a.idUsuario = u.idUsuario
            JOIN roles r ON u.idRol = r.idRol
            LEFT JOIN asignaturas asig ON a.idAsignatura = asig.idAsignatura
            WHERE a.tipoRegistro = 'ALUMNO'
            ORDER BY a.fecha DESC, u.apellido
            """;
        return ejecutarLista(sql);
    }

    /** Solo personal con tipoRegistro = 'PERSONAL' */
    public List<Asistencia> listarPersonal() {
        String sql = """
            SELECT a.*, CONCAT(u.nombre,' ',u.apellido) AS nombreUsuario,
                   r.nombre AS rolUsuario,
                   'Jornada' AS nombreAsignatura
            FROM asistencias a
            JOIN usuarios u ON a.idUsuario = u.idUsuario
            JOIN roles r ON u.idRol = r.idRol
            WHERE a.tipoRegistro = 'PERSONAL'
            ORDER BY a.fecha DESC, u.apellido
            """;
        return ejecutarLista(sql);
    }

    // Conteos para condiciones académicas
    public int contarRetardosPorUsuario(int idUsuario) {
        return contarEstado(idUsuario, "Retardo");
    }

    public int contarFaltasPorUsuario(int idUsuario) {
        return contarEstado(idUsuario, "Falta");
    }

    public int contarTotalPorUsuario(int idUsuario) {
        String sql = "SELECT COUNT(*) FROM asistencias WHERE idUsuario=?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("DAAsistencia.contarTotal: " + e.getMessage());
        }
        return 0;
    }

    private int contarEstado(int idUsuario, String estado) {
        String sql = "SELECT COUNT(*) FROM asistencias WHERE idUsuario=? AND estado=?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setInt   (1, idUsuario);
            ps.setString(2, estado);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("DAAsistencia.contarEstado: " + e.getMessage());
        }
        return 0;
    }

    // ── UPDATE ─────────────────────────────────────────────────────────────────

    public boolean actualizar(Asistencia a) {
        String sql = "UPDATE asistencias SET horaEntrada=?, horaSalida=?, "
                   + "horaEntradaJornada=?, horaSalidaJornada=?, estado=? WHERE idAsistencia=?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setObject(1, a.getHoraEntrada()        != null ? a.getHoraEntrada().toString()        : null);
            ps.setObject(2, a.getHoraSalida()         != null ? a.getHoraSalida().toString()         : null);
            ps.setObject(3, a.getHoraEntradaJornada() != null ? a.getHoraEntradaJornada().toString() : null);
            ps.setObject(4, a.getHoraSalidaJornada()  != null ? a.getHoraSalidaJornada().toString()  : null);
            ps.setString(5, a.getEstado());
            ps.setInt   (6, a.getIdAsistencia());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("DAAsistencia.actualizar: " + e.getMessage());
            return false;
        }
    }

    // ── DELETE ─────────────────────────────────────────────────────────────────

    public boolean eliminar(int idAsistencia) {
        String sql = "DELETE FROM asistencias WHERE idAsistencia=?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setInt(1, idAsistencia);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("DAAsistencia.eliminar: " + e.getMessage());
            return false;
        }
    }

    // ── Helpers ────────────────────────────────────────────────────────────────

    private List<Asistencia> ejecutarLista(String sql) {
        try (Statement st = Conexion.getConexion().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return mapearLista(rs);
        } catch (SQLException e) {
            System.err.println("DAAsistencia.ejecutarLista: " + e.getMessage());
        }
        return new ArrayList<>();
    }

    private List<Asistencia> mapearLista(ResultSet rs) throws SQLException {
        List<Asistencia> lista = new ArrayList<>();
        while (rs.next()) lista.add(mapear(rs));
        return lista;
    }

    private Asistencia mapear(ResultSet rs) throws SQLException {
        Asistencia a = new Asistencia(
            rs.getInt   ("idAsistencia"),
            rs.getInt   ("idUsuario"),
            rs.getString("tipoRegistro"),
            rs.getObject("idAsignatura") != null ? rs.getInt("idAsignatura") : null,
            rs.getDate  ("fecha").toLocalDate(),
            rs.getTime  ("horaEntrada")        != null ? rs.getTime("horaEntrada").toLocalTime()        : null,
            rs.getTime  ("horaSalida")         != null ? rs.getTime("horaSalida").toLocalTime()         : null,
            rs.getTime  ("horaEntradaJornada") != null ? rs.getTime("horaEntradaJornada").toLocalTime() : null,
            rs.getTime  ("horaSalidaJornada")  != null ? rs.getTime("horaSalidaJornada").toLocalTime()  : null,
            rs.getString("estado"),
            rs.getObject("idPermiso") != null ? rs.getInt("idPermiso") : null
        );
        a.setNombreUsuario   (rs.getString("nombreUsuario"));
        a.setNombreAsignatura(rs.getString("nombreAsignatura"));
        a.setRolUsuario      (rs.getString("rolUsuario"));
        return a;
    }
}
