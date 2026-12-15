package cl.evaluacion.mesaabierta.model;

public enum EstadoActividad {
    REGISTRADO ("Registrado", 1),
    EN_PROCESO ("En proceso", 2),
    LISTO ("Listo", 3),
    CERRADO ("Cerrado", 4);

    private final String etiqueta;
    private final int    orden;

    EstadoActividad (String etiqueta, int orden) {
        this.etiqueta = etiqueta;
        this.orden = orden;
    }

    public String getEtiqueta () {
        return etiqueta;
    }

    public int getOrden () {
        return orden;
    }

    public static EstadoActividad desdeEtiqueta (String texto) {
        for (EstadoActividad e : values ()) {
            if (e.etiqueta.equalsIgnoreCase (texto)) {
                return e;
            }
        }
        throw new IllegalArgumentException ("Estado inválido: " + texto);
    }

    @Override
    public String toString () {
        return etiqueta;
    }
}