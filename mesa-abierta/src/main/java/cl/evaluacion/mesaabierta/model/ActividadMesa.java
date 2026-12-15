package cl.evaluacion.mesaabierta.model;

import java.time.LocalDate;

public abstract class ActividadMesa implements IValorizable {

    private String           codigo;
    private String           descripcion;
    private LocalDate        fechaRegistro;
    private int              participantes;
    private int              duracionHoras;
    private EstadoActividad  estado;
    private GrupoSolicitante grupo;

    protected ActividadMesa (
            String codigo,
            String descripcion,
            LocalDate fechaRegistro,
            int participantes,
            int duracionHoras,
            EstadoActividad estado,
            GrupoSolicitante grupo)
    {
        setCodigo (codigo);
        setDescripcion (descripcion);
        setFechaRegistro (fechaRegistro);
        setParticipantes (participantes);
        setDuracionHoras (duracionHoras);
        setEstado (estado);
        setGrupo (grupo);
    }

    public String getCodigo () {
        return codigo;
    }

    public void setCodigo (String codigo) {
        if (codigo == null || !codigo.trim ().matches ("^JUE-\\d{4}$"))
        {
            throw new IllegalArgumentException ("El código debe tener el formato JUE-0001 (prefijo JUE- y 4 dígitos).");
        }
        this.codigo = codigo.trim ();
    }

    public String getDescripcion () {
        return descripcion;
    }

    public void setDescripcion (String descripcion) {
        if (descripcion == null || descripcion.trim ().isEmpty ()) {
            throw new IllegalArgumentException ("La descripción no puede estar vacía.");
        }
        this.descripcion = descripcion.trim ();
    }

    public LocalDate getFechaRegistro () {
        return fechaRegistro;
    }

    public void setFechaRegistro (LocalDate fechaRegistro) {
        if (fechaRegistro == null) {
            throw new IllegalArgumentException ("La fecha de registro es obligatoria.");
        }
        this.fechaRegistro = fechaRegistro;
    }

    public int getParticipantes () {
        return participantes;
    }

    public void setParticipantes (int participantes) {
        if (participantes < 4 || participantes > 32) {
            throw new IllegalArgumentException ("Los participantes deben estar entre 4 y 32.");
        }
        this.participantes = participantes;
    }

    public int getDuracionHoras () {
        return duracionHoras;
    }

    public void setDuracionHoras (int duracionHoras) {
        if (duracionHoras < 1 || duracionHoras > 6) {
            throw new IllegalArgumentException ("La duración debe estar entre 1 y 6 horas.");
        }
        this.duracionHoras = duracionHoras;
    }

    public EstadoActividad getEstado () {
        return estado;
    }

    public void setEstado (EstadoActividad estado) {
        if (estado == null) {
            throw new IllegalArgumentException ("El estado es obligatorio.");
        }
        this.estado = estado;
    }

    public GrupoSolicitante getGrupo () {
        return grupo;
    }

    public void setGrupo (GrupoSolicitante grupo) {
        if (grupo == null) {
            throw new IllegalArgumentException ("Debe asociar un grupo u organización solicitante.");
        }
        this.grupo = grupo;
    }

    // Sobrecarga de metodo (IE 1.2.1): búsqueda por texto o por texto + tipo
    public boolean coincideConFiltro (String texto) {
        if (texto == null || texto.trim ().isEmpty ()) {
            return true;
        }
        String criterio = texto.trim ().toLowerCase ();
        return codigo.toLowerCase ().contains (criterio) || grupo.getNombre ().toLowerCase ().contains (criterio);
    }

    public boolean coincideConFiltro (String texto, String tipo) {
        boolean coincideTexto = coincideConFiltro (texto);
        if (tipo == null || "Todos".equals (tipo)) {
            return coincideTexto;
        }
        return coincideTexto && getTipo ().equalsIgnoreCase (tipo);
    }

    public abstract String getTipo ();
}
