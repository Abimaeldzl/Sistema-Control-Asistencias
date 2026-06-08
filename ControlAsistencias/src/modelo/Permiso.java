package modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * estado INT: 0=Rechazado, 1=Autorizado, 2=Pendiente
 * tipo: String libre (p. ej. "Médico", "Personal", "Urgente", "Licencia de Tiempo", etc.)
 */
public class Permiso {
    private int           idPermiso;
    private int           idUsuario;
    private LocalDate     fecha;
    private LocalDate     fechaFin;
    private String        tipo;
    private int           estado;       // 0=Rechazado, 1=Autorizado, 2=Pendiente
    private Integer       idRevisor;
    private LocalDateTime fechaRevision;

    // Auxiliares JOIN
    private String nombreUsuario;
    private String nombreRevisor;
    private String rolUsuario;

    public Permiso() { }

    public Permiso(int idPermiso, int idUsuario, LocalDate fecha, LocalDate fechaFin,
                   String tipo, int estado, Integer idRevisor, LocalDateTime fechaRevision) {
        this.idPermiso     = idPermiso;
        this.idUsuario     = idUsuario;
        this.fecha         = fecha;
        this.fechaFin      = fechaFin;
        this.tipo          = tipo;
        this.estado        = estado;
        this.idRevisor     = idRevisor;
        this.fechaRevision = fechaRevision;
    }

    public int           getIdPermiso()               { return idPermiso;       }
    public void          setIdPermiso(int v)          { idPermiso = v;          }
    public int           getIdUsuario()               { return idUsuario;       }
    public void          setIdUsuario(int v)          { idUsuario = v;          }
    public LocalDate     getFecha()                   { return fecha;           }
    public void          setFecha(LocalDate v)        { fecha = v;              }
    public LocalDate     getFechaFin()                { return fechaFin;        }
    public void          setFechaFin(LocalDate v)     { fechaFin = v;           }
    public String        getTipo()                    { return tipo;            }
    public void          setTipo(String v)            { tipo = v;               }
    public int           getEstado()                  { return estado;          }
    public void          setEstado(int v)             { estado = v;             }
    public Integer       getIdRevisor()               { return idRevisor;       }
    public void          setIdRevisor(Integer v)      { idRevisor = v;          }
    public LocalDateTime getFechaRevision()           { return fechaRevision;   }
    public void          setFechaRevision(LocalDateTime v){ fechaRevision = v;  }
    public String        getNombreUsuario()           { return nombreUsuario;   }
    public void          setNombreUsuario(String v)   { nombreUsuario = v;      }
    public String        getNombreRevisor()           { return nombreRevisor;   }
    public void          setNombreRevisor(String v)   { nombreRevisor = v;      }
    public String        getRolUsuario()              { return rolUsuario;      }
    public void          setRolUsuario(String v)      { rolUsuario = v;         }

    public String getEstadoNombre() {
        return switch (estado) {
            case 0 -> "Rechazado";
            case 1 -> "Autorizado";
            case 2 -> "Pendiente";
            default -> "Desconocido";
        };
    }

    public boolean isPendiente()   { return estado == 2; }
    public boolean isAutorizado()  { return estado == 1; }
    public boolean isRechazado()   { return estado == 0; }
}
