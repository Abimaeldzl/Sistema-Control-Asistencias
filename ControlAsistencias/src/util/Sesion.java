package util;

import modelo.Usuario;

public class Sesion {
    private static Sesion instancia;
    private Usuario usuarioActual;

    private Sesion() { }

    public static Sesion getInstance() {
        if (instancia == null) instancia = new Sesion();
        return instancia;
    }

    public Usuario getUsuarioActual()       { return usuarioActual; }
    public void    setUsuarioActual(Usuario u){ usuarioActual = u;  }
    public void    cerrarSesion()           { usuarioActual = null; }

    // Roles de conveniencia
    public boolean isAdmin()       { return usuarioActual != null && usuarioActual.getIdRol() == 1; }
    public boolean isDirectivo()   { return usuarioActual != null && usuarioActual.getIdRol() == 2; }
    public boolean isAlumno()      { return usuarioActual != null && usuarioActual.getIdRol() == 5; }
    public boolean isDocente()     { return usuarioActual != null && usuarioActual.getIdRol() == 4; }
    public boolean isPersonal()    { return usuarioActual != null && usuarioActual.getIdRol() < 5;  }
    /** Puede aprobar/rechazar permisos (Admin, Directivo, Administrativo) */
    public boolean puedeAprobar()  { return usuarioActual != null && usuarioActual.getIdRol() <= 3; }
    /** Puede ver registros de todos */
    public boolean puedeVerTodos() { return usuarioActual != null && usuarioActual.getIdRol() <= 3; }
}
