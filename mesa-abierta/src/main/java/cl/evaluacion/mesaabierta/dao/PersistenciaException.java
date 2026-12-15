package cl.evaluacion.mesaabierta.dao;

 // Excepción lanzada cuando una operación de persistencia sobre la base de datos no puede completarse.

public class PersistenciaException extends RuntimeException {

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}