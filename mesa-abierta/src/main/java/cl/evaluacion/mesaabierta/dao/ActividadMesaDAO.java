package cl.evaluacion.mesaabierta.dao;

import cl.evaluacion.mesaabierta.model.ActividadMesa;

import java.util.List;


// Contrato de acceso a datos para las actividades de Mesa Abierta.
public interface ActividadMesaDAO {

    /*
      Obtiene todas las actividades almacenadas, reconstruyendo cada una como
      Torneo o Taller con su grupo solicitante y estado actual.

      @return lista de actividades registradas
      @throws PersistenciaException si ocurre un error al consultar la base de datos
     */

    List<ActividadMesa> obtenerTodos ();

    /*
     Registra una nueva actividad en la base de datos.

     @param actividad actividad a insertar
     @throws PersistenciaException si ocurre un error al insertar
     */

    void insertar (ActividadMesa actividad);

    /*
     Actualiza los datos de una actividad existente (identificada por su código).

     @param actividad con los datos modificados
     @throws PersistenciaException si ocurre un error al actualizar
     */

    void actualizar (ActividadMesa actividad);

    /*
     Elimina la actividad que coincide con el código indicado.

     @param codigo código único de la actividad (ejemplo: JUE-0001)
     @throws PersistenciaException si ocurre un error al eliminar
     */
    void eliminar (String codigo);
}