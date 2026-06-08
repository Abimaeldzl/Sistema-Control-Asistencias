package modelo;

import java.time.LocalTime;

/**
 * Horario de una asignatura para un día específico.
 * Corresponde a la tabla horarios_asignatura.
 */
public class HorarioAsignatura {

    private int       idHorario;
    private int       idAsignatura;
    private String    diaSemana;   // "LUN" | "MAR" | "MIE" | "JUE" | "VIE" | "SAB"
    private LocalTime horaInicio;
    private LocalTime horaFin;

    public HorarioAsignatura() {}

    public HorarioAsignatura(int idHorario, int idAsignatura,
                              String diaSemana, LocalTime horaInicio, LocalTime horaFin) {
        this.idHorario    = idHorario;
        this.idAsignatura = idAsignatura;
        this.diaSemana    = diaSemana;
        this.horaInicio   = horaInicio;
        this.horaFin      = horaFin;
    }

    public int       getIdHorario()            { return idHorario;    }
    public void      setIdHorario(int v)       { idHorario = v;       }
    public int       getIdAsignatura()         { return idAsignatura; }
    public void      setIdAsignatura(int v)    { idAsignatura = v;    }
    public String    getDiaSemana()            { return diaSemana;    }
    public void      setDiaSemana(String v)    { diaSemana = v;       }
    public LocalTime getHoraInicio()           { return horaInicio;   }
    public void      setHoraInicio(LocalTime v){ horaInicio = v;      }
    public LocalTime getHoraFin()              { return horaFin;      }
    public void      setHoraFin(LocalTime v)   { horaFin = v;         }

    @Override
    public String toString() {
        return diaSemana + "  " + horaInicio + " – " + horaFin;
    }
}
