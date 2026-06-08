package modelo;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * tipoRegistro: "ALUMNO" | "PERSONAL"
 * estado: "Presente" | "Retardo" | "Falta" | "Justificada" | "Suspensión"
 */
public class Asistencia {
    private int       idAsistencia;
    private int       idUsuario;
    private String    tipoRegistro;  // ALUMNO | PERSONAL
    private Integer   idAsignatura;  // null para personal
    private LocalDate fecha;
    private LocalTime horaEntrada;
    private LocalTime horaSalida;
    private LocalTime horaEntradaJornada;
    private LocalTime horaSalidaJornada;
    private String    estado;        // Presente, Retardo, Falta, Justificada, Suspensión
    private Integer   idPermiso;

    // Campos auxiliares de JOIN
    private String nombreUsuario;
    private String nombreAsignatura;
    private String rolUsuario;

    public Asistencia() { }

    public Asistencia(int idAsistencia, int idUsuario, String tipoRegistro, Integer idAsignatura,
                      LocalDate fecha, LocalTime horaEntrada, LocalTime horaSalida,
                      LocalTime horaEntradaJornada, LocalTime horaSalidaJornada,
                      String estado, Integer idPermiso) {
        this.idAsistencia       = idAsistencia;
        this.idUsuario          = idUsuario;
        this.tipoRegistro       = tipoRegistro;
        this.idAsignatura       = idAsignatura;
        this.fecha              = fecha;
        this.horaEntrada        = horaEntrada;
        this.horaSalida         = horaSalida;
        this.horaEntradaJornada = horaEntradaJornada;
        this.horaSalidaJornada  = horaSalidaJornada;
        this.estado             = estado;
        this.idPermiso          = idPermiso;
    }

    public int       getIdAsistencia()                { return idAsistencia;      }
    public void      setIdAsistencia(int v)           { idAsistencia = v;         }
    public int       getIdUsuario()                   { return idUsuario;         }
    public void      setIdUsuario(int v)              { idUsuario = v;            }
    public String    getTipoRegistro()                { return tipoRegistro;      }
    public void      setTipoRegistro(String v)        { tipoRegistro = v;         }
    public Integer   getIdAsignatura()                { return idAsignatura;      }
    public void      setIdAsignatura(Integer v)       { idAsignatura = v;         }
    public LocalDate getFecha()                       { return fecha;             }
    public void      setFecha(LocalDate v)            { fecha = v;                }
    public LocalTime getHoraEntrada()                 { return horaEntrada;       }
    public void      setHoraEntrada(LocalTime v)      { horaEntrada = v;          }
    public LocalTime getHoraSalida()                  { return horaSalida;        }
    public void      setHoraSalida(LocalTime v)       { horaSalida = v;           }
    public LocalTime getHoraEntradaJornada()          { return horaEntradaJornada;}
    public void      setHoraEntradaJornada(LocalTime v){ horaEntradaJornada = v;  }
    public LocalTime getHoraSalidaJornada()           { return horaSalidaJornada; }
    public void      setHoraSalidaJornada(LocalTime v){ horaSalidaJornada = v;    }
    public String    getEstado()                      { return estado;            }
    public void      setEstado(String v)              { estado = v;               }
    public Integer   getIdPermiso()                   { return idPermiso;         }
    public void      setIdPermiso(Integer v)          { idPermiso = v;            }
    public String    getNombreUsuario()               { return nombreUsuario;     }
    public void      setNombreUsuario(String v)       { nombreUsuario = v;        }
    public String    getNombreAsignatura()            { return nombreAsignatura;  }
    public void      setNombreAsignatura(String v)    { nombreAsignatura = v;     }
    public String    getRolUsuario()                  { return rolUsuario;        }
    public void      setRolUsuario(String v)          { rolUsuario = v;           }

    /** true si es registro de alumno */
    public boolean esAlumno() { return "ALUMNO".equals(tipoRegistro); }
}
