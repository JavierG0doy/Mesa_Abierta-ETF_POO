package cl.evaluacion.mesaabierta.controller;

import cl.evaluacion.mesaabierta.dao.PersistenciaException;
import cl.evaluacion.mesaabierta.model.ActividadMesa;
import cl.evaluacion.mesaabierta.model.EstadoActividad;
import cl.evaluacion.mesaabierta.model.GrupoSolicitante;
import cl.evaluacion.mesaabierta.model.Taller;
import cl.evaluacion.mesaabierta.model.Torneo;
import cl.evaluacion.mesaabierta.repository.ActividadRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDate;

public class FormularioActividadController {

    @FXML
    private Label                      lblTituloFormulario;
    @FXML
    private TextField                  txtCodigo;
    @FXML
    private ComboBox<String>           cmbTipo;
    @FXML
    private ComboBox<GrupoSolicitante> cmbGrupo;
    @FXML
    private HBox                       boxNuevoGrupo;
    @FXML
    private TextField                  txtNuevoGrupoCodigo;
    @FXML
    private TextField                  txtNuevoGrupoNombre;
    @FXML
    private TextField                  txtDescripcion;
    @FXML
    private DatePicker                 dpFecha;
    @FXML
    private TextField                  txtParticipantes;
    @FXML
    private TextField                  txtDuracion;
    @FXML
    private ComboBox<EstadoActividad>  cmbEstado;
    @FXML
    private VBox                       boxTorneo;
    @FXML
    private TextField                  txtRondas;
    @FXML
    private ComboBox<String>           cmbFormato;
    @FXML
    private VBox                       boxTaller;
    @FXML
    private ComboBox<String>           cmbNivel;
    @FXML
    private ComboBox<String>           cmbMateriales;
    @FXML
    private Label                      lblErrorFormulario;

    private ActividadRepository repository;
    private ActividadMesa       actividadActual;
    private boolean             guardado = false;

    @FXML
    public void initialize () {
        cmbTipo.setItems (FXCollections.observableArrayList ("Torneo", "Taller"));
        cmbFormato.setItems (FXCollections.observableArrayList (Torneo.FORMATOS_VALIDOS));
        cmbNivel.setItems (FXCollections.observableArrayList (Taller.NIVELES_VALIDOS));
        cmbMateriales.setItems (FXCollections.observableArrayList (Taller.MATERIALES_VALIDOS));
        cmbEstado.setItems (FXCollections.observableArrayList (EstadoActividad.values ()));

        // RF6: Al elegir el tipo, solo quedan habilitados los datos propios de ese tipo
        cmbTipo.valueProperty ().addListener ((obs, ant, tipo) -> actualizarCamposPorTipo (tipo));
        actualizarCamposPorTipo (null);
    }

    public void inicializar (ActividadRepository repository, ActividadMesa actividadEditar) {
        this.repository = repository;
        this.actividadActual = actividadEditar;
        this.guardado = false;

        cargarGrupos ();

        if (actividadEditar == null) {
            lblTituloFormulario.setText ("Registrar Nueva Actividad");
            cmbTipo.setValue ("Torneo");
            dpFecha.setValue (LocalDate.now ());

            // C6:Todo nuevo registro comienza en Registrado
            cmbEstado.setValue (EstadoActividad.REGISTRADO);
            cmbEstado.setDisable (true);

        } else {
            lblTituloFormulario.setText ("Editar Actividad " + actividadEditar.getCodigo ());

            // RF4: El identificador no es editable
            txtCodigo.setText (actividadEditar.getCodigo ());
            txtCodigo.setDisable (true);
            cmbTipo.setValue (actividadEditar.getTipo ());
            cmbTipo.setDisable (true);

            seleccionarGrupo (actividadEditar.getGrupo ().getId ());

            txtDescripcion.setText (actividadEditar.getDescripcion ());
            dpFecha.setValue (actividadEditar.getFechaRegistro ());
            txtParticipantes.setText (String.valueOf (actividadEditar.getParticipantes ()));
            txtDuracion.setText (String.valueOf (actividadEditar.getDuracionHoras ()));
            cmbEstado.setValue (actividadEditar.getEstado ());
            cmbEstado.setDisable (false);

            if (actividadEditar instanceof Torneo torneo) {
                txtRondas.setText (String.valueOf (torneo.getRondas ()));
                cmbFormato.setValue (torneo.getFormato ());

            } else if (actividadEditar instanceof Taller taller) {
                cmbNivel.setValue (taller.getNivel ());
                cmbMateriales.setValue (taller.getMateriales ());
            }
        }
    }

    public boolean isGuardado () {
        return guardado;
    }

    private void seleccionarGrupo (int idGrupo) {
        for (GrupoSolicitante g : cmbGrupo.getItems ()) {
            if (g.getId () == idGrupo) {
                cmbGrupo.setValue (g);
                return;
            }
        }
    }

    private void cargarGrupos () {
        try {
            cmbGrupo.setItems (FXCollections.observableArrayList (repository.listarGrupos ()));
        } catch (PersistenciaException e) {
            lblErrorFormulario.setText (e.getMessage ());
        }
    }

    private void actualizarCamposPorTipo (String tipo) {
        boolean esTorneo = "Torneo".equals (tipo);
        boolean esTaller = "Taller".equals (tipo);
        boxTorneo.setDisable (!esTorneo);
        boxTaller.setDisable (!esTaller);

        if (actividadActual == null) {
            if (!esTorneo) {
                txtRondas.clear ();
                cmbFormato.setValue (null);
            }
            if (!esTaller) {
                cmbNivel.setValue (null);
                cmbMateriales.setValue (null);
            }
        }
    }

    @FXML
    private void onToggleNuevoGrupo () {
        boolean mostrar = !boxNuevoGrupo.isVisible ();
        boxNuevoGrupo.setVisible (mostrar);
        boxNuevoGrupo.setManaged (mostrar);
    }

    @FXML
    private void onCrearGrupoRapido () {
        try {
            GrupoSolicitante nuevo = new GrupoSolicitante (
                    txtNuevoGrupoCodigo.getText (),
                    txtNuevoGrupoNombre.getText ()
            );
            GrupoSolicitante guardadoGrupo = repository.registrarGrupo (nuevo);
            cmbGrupo.getItems ().add (guardadoGrupo);
            cmbGrupo.setValue (guardadoGrupo);

            txtNuevoGrupoCodigo.clear ();
            txtNuevoGrupoNombre.clear ();
            boxNuevoGrupo.setVisible (false);
            boxNuevoGrupo.setManaged (false);
            lblErrorFormulario.setText ("");

        } catch (IllegalArgumentException e) {
            lblErrorFormulario.setText (e.getMessage ());

        } catch (PersistenciaException e) {
            lblErrorFormulario.setText (e.getMessage ());
        }
    }

    @FXML
    private void onGuardar () {
        try {
            String codigo = txtCodigo.getText () == null ? "" : txtCodigo.getText ().trim ();
            if (!codigo.matches ("^JUE-\\d{4}$")) {
                throw new IllegalArgumentException ("Código: debe tener el formato JUE-0001 (prefijo JUE en mayúsculas y 4 dígitos).");
            }

            String tipo = cmbTipo.getValue ();
            if (tipo == null) {
                throw new IllegalArgumentException ("Tipo: debe seleccionar Torneo o Taller.");
            }

            GrupoSolicitante grupo = cmbGrupo.getValue ();
            if (grupo == null) {
                throw new IllegalArgumentException ("Grupo solicitante: debe seleccionar o crear un grupo.");
            }

            String descripcion = txtDescripcion.getText () == null ? "" : txtDescripcion.getText ().trim ();
            if (descripcion.isEmpty ()) {
                throw new IllegalArgumentException ("Descripción: no puede estar vacía.");
            }

            LocalDate fecha = dpFecha.getValue ();
            if (fecha == null) {
                throw new IllegalArgumentException ("Fecha de registro: debe seleccionar una fecha.");
            }

            int             participantes = leerEnteroEnRango (txtParticipantes.getText (), "Participantes", 4, 32);
            int             duracion      = leerEnteroEnRango (txtDuracion.getText (), "Duración en horas", 1, 6);
            EstadoActividad estado        = cmbEstado.getValue ();

            ActividadMesa actividadConstruida;
            if ("Torneo".equals (tipo)) {
                int    rondas  = leerEnteroEnRango (txtRondas.getText (), "Rondas", 3, 7);
                String formato = cmbFormato.getValue ();
                if (formato == null) {
                    throw new IllegalArgumentException ("Formato: debe seleccionar Suizo o Eliminación directa.");
                }
                actividadConstruida = new Torneo (codigo, descripcion, fecha, participantes, duracion, estado, grupo, rondas, formato);

            } else {
                String nivel = cmbNivel.getValue ();

                if (nivel == null) {
                    throw new IllegalArgumentException ("Nivel: debe seleccionar Principiante o Intermedio.");
                }
                String materiales = cmbMateriales.getValue ();
                if (materiales == null) {
                    throw new IllegalArgumentException ("Materiales: debe seleccionar una opción.");
                }

                actividadConstruida = new Taller (codigo, descripcion, fecha, participantes, duracion, estado, grupo, nivel, materiales);
            }

            if (actividadActual == null) {
                repository.registrar (actividadConstruida);
            } else {
                repository.actualizar (actividadActual, actividadConstruida);
            }

            this.guardado = true;
            cerrarVentana ();

        } catch (IllegalArgumentException e) {
            lblErrorFormulario.setText (e.getMessage ());

        } catch (PersistenciaException e) {
            lblErrorFormulario.setText (e.getMessage ());
        }
    }

    private int leerEnteroEnRango (String texto, String nombreCampo, int minimo, int maximo) {
        int valor;

        try {
            valor = Integer.parseInt (texto == null ? "" : texto.trim ());

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException (nombreCampo + ": debe ingresar un número entero entre " + minimo + " y " + maximo + ".");

        }
        if (valor < minimo || valor > maximo) {
            throw new IllegalArgumentException (nombreCampo + ": debe estar entre " + minimo + " y " + maximo + ".");
        }
        return valor;
    }

    @FXML
    private void onCancelar () {
        cerrarVentana ();
    }

    private void cerrarVentana () {
        Stage stage = (Stage) txtCodigo.getScene ().getWindow ();
        stage.close ();
    }
}
