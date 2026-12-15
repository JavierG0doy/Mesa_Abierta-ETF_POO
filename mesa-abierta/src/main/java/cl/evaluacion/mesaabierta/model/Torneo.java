package cl.evaluacion.mesaabierta.model;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

public class Torneo extends ActividadMesa {

    public static final List<String> FORMATOS_VALIDOS = Arrays.asList ("Suizo", "Eliminación directa");

    private int    rondas;
    private String formato;

    public Torneo (
            String codigo,
            String descripcion,
            LocalDate fechaRegistro,
            int participantes,
            int duracionHoras,
            EstadoActividad estado,
            GrupoSolicitante grupo,
            int rondas,
            String formato)
    {
        super (codigo, descripcion, fechaRegistro, participantes, duracionHoras, estado, grupo);
        setRondas (rondas);
        setFormato (formato);
    }

    public int getRondas () {
        return rondas;
    }

    public void setRondas (int rondas) {
        if (rondas < 3 || rondas > 7) {
            throw new IllegalArgumentException ("Las rondas del torneo deben estar entre 3 y 7.");
        }
        this.rondas = rondas;
    }

    public String getFormato () {
        return formato;
    }

    public void setFormato (String formato) {
        if (formato == null || !FORMATOS_VALIDOS.contains (formato))
        {
            throw new IllegalArgumentException ("Formato inválido. Opciones: Suizo o Eliminación directa.");
        }
        this.formato = formato;
    }

    @Override
    public double calcularValor ()
    {
        double total = (getParticipantes () * 2000.0) + (rondas * 5000.0);
        if ("Eliminación directa".equalsIgnoreCase (formato))
        {
            total += 3000.0;
        }
        return total;
    }

    @Override
    public String getTipo () {
        return "Torneo";
    }
}
