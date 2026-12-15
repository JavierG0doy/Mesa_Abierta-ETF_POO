package cl.evaluacion.mesaabierta.model;

public class GrupoSolicitante {
    private int id;
    private String codigo;
    private String nombre;

    public GrupoSolicitante(int id, String codigo, String nombre) {
        this.id = id;
        setCodigo(codigo);
        setNombre(nombre);
    }

    public GrupoSolicitante(String codigo, String nombre) {
        this(0, codigo, nombre);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código del grupo no puede estar vacío.");
        }
        this.codigo = codigo.trim().toUpperCase();
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del grupo solicitante no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}