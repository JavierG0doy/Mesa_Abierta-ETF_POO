package cl.evaluacion.mesaabierta.dao;

import cl.evaluacion.mesaabierta.model.GrupoSolicitante;

import java.util.List;


 //Contrato de acceso a datos para la entidad relacionada GrupoSolicitante.

public interface GrupoSolicitanteDAO {

    /*
     Obtiene todos los grupos u organizaciones solicitantes registrados.

     @return lista de grupos solicitantes
     @throws PersistenciaException si ocurre un error al consultar la base de datos
    */
    List<GrupoSolicitante> obtenerTodos ();

    /*
     Inserta un nuevo grupo solicitante y retorna el objeto con su ID generado.

     @param grupo grupo a registrar
     @return grupo registrado con su identificador asignado
     @throws PersistenciaException si ocurre un error al insertar en la base de datos
     */
    GrupoSolicitante insertar (GrupoSolicitante grupo);
}