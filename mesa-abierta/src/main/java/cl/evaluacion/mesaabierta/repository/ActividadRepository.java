package cl.evaluacion.mesaabierta.repository;

import cl.evaluacion.mesaabierta.dao.ActividadMesaDAO;
import cl.evaluacion.mesaabierta.dao.GrupoSolicitanteDAO;
import cl.evaluacion.mesaabierta.model.ActividadMesa;
import cl.evaluacion.mesaabierta.model.EstadoActividad;
import cl.evaluacion.mesaabierta.model.GrupoSolicitante;

import java.util.ArrayList;
import java.util.List;

public class ActividadRepository {

    private static final int MAX_ACTIVIDADES_POR_GRUPO = 5;

    private final ActividadMesaDAO    actividadDAO;
    private final GrupoSolicitanteDAO grupoDAO;
    private final List<ActividadMesa> actividades = new ArrayList<> ();

    public ActividadRepository (ActividadMesaDAO actividadDAO, GrupoSolicitanteDAO grupoDAO) {
        this.actividadDAO = actividadDAO;
        this.grupoDAO = grupoDAO;
    }

    public void cargar () {
        actividades.clear ();
        actividades.addAll (actividadDAO.obtenerTodos ());
    }

    public List<ActividadMesa> listar () {
        return new ArrayList<> (actividades);
    }

    public List<GrupoSolicitante> listarGrupos () {
        return grupoDAO.obtenerTodos ();
    }

    public GrupoSolicitante registrarGrupo (GrupoSolicitante grupo) {
        return grupoDAO.insertar (grupo);
    }

    public void registrar (ActividadMesa nueva) {
        // C5: Código único
        if (existeCodigo (nueva.getCodigo ())) {
            throw new IllegalArgumentException ("Ya existe una actividad con el código " + nueva.getCodigo ());
        }

        // C6: Todo nuevo registro comienza en Registrado
        nueva.setEstado (EstadoActividad.REGISTRADO);

        // R2: Máximo 5 actividades por grupo u organización
        int delGrupo = contarPorGrupo (nueva.getGrupo ().getId ());
        if (delGrupo >= MAX_ACTIVIDADES_POR_GRUPO)
        {
            throw new IllegalArgumentException ("Regla R2: El grupo '" + nueva.getGrupo ().getNombre () + "' ya alcanzó el máximo de " + MAX_ACTIVIDADES_POR_GRUPO + " actividades.");
        }

        actividadDAO.insertar (nueva);
        cargar ();
    }

    public void actualizar (ActividadMesa actual, ActividadMesa editada)
    {
        // R2: Validar límite si cambió de grupo
        if (actual.getGrupo ().getId () != editada.getGrupo ().getId ())
        {
            int delNuevoGrupo = contarPorGrupo (editada.getGrupo ().getId ());
            if (delNuevoGrupo >= MAX_ACTIVIDADES_POR_GRUPO)
            {
                throw new IllegalArgumentException ("Regla R2: El grupo destino ya tiene " + MAX_ACTIVIDADES_POR_GRUPO + " actividades.");
            }
        }

        actividadDAO.actualizar (editada);
        cargar ();
    }

    public void eliminar (ActividadMesa actividad) {
        actividadDAO.eliminar (actividad.getCodigo ());
        cargar ();
    }

    private boolean existeCodigo (String codigo) {
        for (ActividadMesa a : actividades) {
            if (a.getCodigo ().equalsIgnoreCase (codigo)) {
                return true;
            }
        }
        return false;
    }

    private int contarPorGrupo (int idGrupo) {
        int contador = 0;
        for (ActividadMesa a : actividades) {
            if (a.getGrupo ().getId () == idGrupo)
            {
                contador++;
            }
        }
        return contador;
    }
}
