package AccesoADatos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton de conexión a MySQL (XAMPP).
 * Ajusta URL, USUARIO y PASSWORD según tu instalación.
 */
public class Conexion {

    private static final String URL     = "jdbc:mysql://127.0.0.1:3307/control_asistencias"
                                        + "?useSSL=false&serverTimezone=America/Mexico_City"
                                        + "&allowPublicKeyRetrieval=true&useUnicode=true"
                                        + "&characterEncoding=utf8";
    private static final String USUARIO  = "root";
    private static final String PASSWORD = "";   // XAMPP sin contraseña por defecto

    private static Connection instancia = null;

    private Conexion() { }

    public static Connection getConexion() {
        try {
            if (instancia == null || instancia.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                instancia = DriverManager.getConnection(URL, USUARIO, PASSWORD);
            }
        } catch (ClassNotFoundException e) {
            System.err.println("❌ Driver no encontrado: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("❌ Error al conectar a la BD: " + e.getMessage());
        }
        return instancia;
    }

    public static void cerrar() {
        try {
            if (instancia != null && !instancia.isClosed()) {
                instancia.close();
                instancia = null;
            }
        } catch (SQLException e) {
            System.err.println("Error al cerrar conexión: " + e.getMessage());
        }
    }
}
