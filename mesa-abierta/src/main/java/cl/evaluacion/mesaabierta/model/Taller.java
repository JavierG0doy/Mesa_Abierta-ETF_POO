package cl.evaluacion.mesaabierta.model;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

public class Taller extends ActividadMesa {

    public static final List<String> NIVELES_VALIDOS    = Arrays.asList ("Principiante", "Intermedio");
    public static final List<String> MATERIALES_VALIDOS = Arrays.asList ("Incluidos", "Aportados por participantes");

    private String nivel;
    private String materiales;

    public Taller (
            String codigo,
            String descripcion,
            LocalDate fechaRegistro,
            int participantes,
            int duracionHoras,
            EstadoActividad estado,
            GrupoSolicitante grupo,
            String nivel,
            String materiales)
    {
        super (codigo, descripcion, fechaRegistro, participantes, duracionHoras, estado, grupo);
        setNivel (nivel);
        setMateriales (materiales);
    }

    public String getNivel () {
        return nivel;
    }

    public void setNivel (String nivel)
    {
        if (nivel == null || !NIVELES_VALIDOS.contains (nivel))
        {
            throw new IllegalArgumentException ("Nivel inválido. Opciones: Principiante o Intermedio.");
        }
        this.nivel = nivel;
    }

    public String getMateriales () {
        return materiales;
    }

    public void setMateriales (String materiales)
    {
        if (materiales == null || !MATERIALES_VALIDOS.contains (materiales))
        {
            throw new IllegalArgumentException ("Materiales inválidos. Opciones: Incluidos o Aportados por participantes.");
        }
        this.materiales = materiales;
    }

    @Override
    public double calcularValor ()
    {
        double total = getParticipantes () * getDuracionHoras () * 4000.0;
        if ("Incluidos".equalsIgnoreCase (materiales))
        {
            total += getParticipantes () * 2000.0;
        }
        return total;
    }

    @Override
    public String getTipo () {
        return "Taller";
    }
}
