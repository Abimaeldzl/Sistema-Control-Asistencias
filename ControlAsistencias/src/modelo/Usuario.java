package modelo;

/**
 * idRol: 1=Administrador, 2=Directivo, 3=Administrativo, 4=Docente, 5=Alumno
 * nivel: 1=Admin (más alto), 5=Alumno (más bajo)
 */
public class Usuario {
    private int     idUsuario;
    private String  nombre;
    private String  apellido;
    private String  correo;
    private String  contrasena;
    private String  rfc;         // Personal (roles 1-4)
    private String  curp;        // Alumnos (rol 5)
    private String  matricula;   // Alumnos y docentes
    private int     idRol;
    private boolean activo;

    public Usuario() { }

    public Usuario(int idUsuario, String nombre, String apellido, String correo,
                   String contrasena, String rfc, String curp, String matricula,
                   int idRol, boolean activo) {
        this.idUsuario  = idUsuario;
        this.nombre     = nombre;
        this.apellido   = apellido;
        this.correo     = correo;
        this.contrasena = contrasena;
        this.rfc        = rfc;
        this.curp       = curp;
        this.matricula  = matricula;
        this.idRol      = idRol;
        this.activo     = activo;
    }

    public int     getIdUsuario()        { return idUsuario;  }
    public void    setIdUsuario(int v)   { idUsuario = v;     }
    public String  getNombre()           { return nombre;     }
    public void    setNombre(String v)   { nombre = v;        }
    public String  getApellido()         { return apellido;   }
    public void    setApellido(String v) { apellido = v;      }
    public String  getCorreo()           { return correo;     }
    public void    setCorreo(String v)   { correo = v;        }
    public String  getContrasena()       { return contrasena; }
    public void    setContrasena(String v){ contrasena = v;   }
    public String  getRfc()              { return rfc;        }
    public void    setRfc(String v)      { rfc = v;           }
    public String  getCurp()             { return curp;       }
    public void    setCurp(String v)     { curp = v;          }
    public String  getMatricula()        { return matricula;  }
    public void    setMatricula(String v){ matricula = v;     }
    public int     getIdRol()            { return idRol;      }
    public void    setIdRol(int v)       { idRol = v;         }
    public boolean isActivo()            { return activo;     }
    public void    setActivo(boolean v)  { activo = v;        }

    public String getNombreCompleto() { return nombre + " " + apellido; }

    public boolean isAlumno()      { return idRol == 5; }
    public boolean isDocente()     { return idRol == 4; }
    public boolean isPersonal()    { return idRol <= 4; }
    public boolean isAdmin()       { return idRol == 1; }
    public boolean isDirectivo()   { return idRol == 2; }
    public boolean puedeAprobar()  { return idRol <= 3; } // Admin, Directivo, Administrativo
    public boolean puedeVerTodos() { return idRol <= 3; }

    public String getRolNombre() {
        return switch (idRol) {
            case 1 -> "Administrador";
            case 2 -> "Directivo";
            case 3 -> "Administrativo";
            case 4 -> "Docente";
            case 5 -> "Alumno";
            default -> "Desconocido";
        };
    }

    @Override public String toString() { return getNombreCompleto() + " [" + getRolNombre() + "]"; }
}
