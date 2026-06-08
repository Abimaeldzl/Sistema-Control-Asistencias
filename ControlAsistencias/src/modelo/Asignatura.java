package modelo;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Asignatura con grupo.
 * El horario detallado por día está en HorarioAsignatura.
 */
public class Asignatura {

    private int    idAsignatura;
    private String nombre;
    private String grupo;

    /** Lista de horarios (uno por día). Se carga desde DAAsignatura. */
    private List<HorarioAsignatura> horarios = new ArrayList<>();

    public Asignatura() {}

    public Asignatura(int idAsignatura, String nombre, String grupo) {
        this.idAsignatura = idAsignatura;
        this.nombre       = nombre;
        this.grupo        = grupo;
    }

    // ── Getters / Setters ──────────────────────────────────────────────────────

    public int    getIdAsignatura()          { return idAsignatura; }
    public void   setIdAsignatura(int v)     { idAsignatura = v;    }
    public String getNombre()                { return nombre;       }
    public void   setNombre(String v)        { nombre = v;          }
    public String getGrupo()                 { return grupo;        }
    public void   setGrupo(String v)         { grupo = v;           }

    public List<HorarioAsignatura> getHorarios()                          { return horarios; }
    public void                    setHorarios(List<HorarioAsignatura> h) { horarios = h;    }

    /**
     * Devuelve el horario correspondiente al día de la semana indicado.
     * @param dia  "LUN" | "MAR" | "MIE" | "JUE" | "VIE" | "SAB"
     * @return HorarioAsignatura, o null si no hay clase ese día.
     */
    public HorarioAsignatura getHorarioDia(String dia) {
        if (dia == null) return null;
        return horarios.stream()
            .filter(h -> dia.equalsIgnoreCase(h.getDiaSemana()))
            .findFirst().orElse(null);
    }

    /**
     * Convierte el día de semana de LocalDate en la clave de 3 letras.
     */
    public static String diaActual() {
        return switch (java.time.LocalDate.now().getDayOfWeek()) {
            case MONDAY    -> "LUN";
            case TUESDAY   -> "MAR";
            case WEDNESDAY -> "MIE";
            case THURSDAY  -> "JUE";
            case FRIDAY    -> "VIE";
            case SATURDAY  -> "SAB";
            default        -> "";
        };
    }

    /** Resumen de días con clase, p.ej. "LUN, MIE, VIE". */
    public String getDiasResumen() {
        if (horarios.isEmpty()) return "—";
        StringBuilder sb = new StringBuilder();
        horarios.forEach(h -> { if (sb.length() > 0) sb.append(", "); sb.append(h.getDiaSemana()); });
        return sb.toString();
    }

    @Override
    public String toString() { return nombre + " (" + grupo + ")"; }
}
