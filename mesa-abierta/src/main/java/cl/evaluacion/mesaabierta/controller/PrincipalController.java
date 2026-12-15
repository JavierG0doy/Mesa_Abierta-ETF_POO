package cl.evaluacion.mesaabierta.controller;

import cl.evaluacion.mesaabierta.dao.ActividadMesaJdbcDAO;
import cl.evaluacion.mesaabierta.dao.GrupoSolicitanteJdbcDAO;
import cl.evaluacion.mesaabierta.dao.PersistenciaException;
import cl.evaluacion.mesaabierta.model.ActividadMesa;
import cl.evaluacion.mesaabierta.repository.ActividadRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class PrincipalController {

    @FXML
    private TextField                          txtBuscar;
    @FXML
    private ComboBox<String>                   cmbFiltroTipo;
    @FXML
    private Label                              lblMensaje;
    @FXML
    private TableView<ActividadMesa>           tablaActividades;
    @FXML
    private TableColumn<ActividadMesa, String> colCodigo;
    @FXML
    private TableColumn<ActividadMesa, String> colTipo;
    @FXML
    private TableColumn<ActividadMesa, String> colGrupo;
    @FXML
    private TableColumn<ActividadMesa, String> colDescripcion;
    @FXML
    private TableColumn<ActividadMesa, String> colEstado;
    @FXML
    private TableColumn<ActividadMesa, String> colValor;

    private final ActividadRepository repository = new ActividadRepository (new ActividadMesaJdbcDAO (), new GrupoSolicitanteJdbcDAO ());

    private final ObservableList<ActividadMesa> listaMostrada = FXCollections.observableArrayList ();
    private final NumberFormat                  formatoMoneda = NumberFormat.getCurrencyInstance (Locale.forLanguageTag ("es-CL"));

    @FXML
    public void initialize () {
        configurarColumnas ();
        configurarFiltrosTiempoReal ();
        cargarDatosDesdeBD ();
    }

    private void configurarColumnas () {
        colCodigo.setCellValueFactory (d -> new SimpleStringProperty (d.getValue ().getCodigo ()));
        colTipo.setCellValueFactory (d -> new SimpleStringProperty (d.getValue ().getTipo ()));
        colGrupo.setCellValueFactory (d -> new SimpleStringProperty (d.getValue ().getGrupo ().getNombre ()));
        colDescripcion.setCellValueFactory (d -> new SimpleStringProperty (d.getValue ().getDescripcion ()));
        colEstado.setCellValueFactory (d -> new SimpleStringProperty (d.getValue ().getEstado ().getEtiqueta ()));
        colValor.setCellValueFactory (d -> new SimpleStringProperty (formatoMoneda.format (d.getValue ().calcularValor ())));
    }

    private void configurarFiltrosTiempoReal () {
        cmbFiltroTipo.setItems (FXCollections.observableArrayList ("Todos", "Torneo", "Taller"));
        cmbFiltroTipo.setValue ("Todos");

        tablaActividades.setItems (listaMostrada);

        txtBuscar.textProperty ().addListener ((obs, ant, nue) -> aplicarFiltros ());
        cmbFiltroTipo.valueProperty ().addListener ((obs, ant, nue) -> aplicarFiltros ());
    }

    private void aplicarFiltros () {
        String texto            = txtBuscar.getText ();
        String tipoSeleccionado = cmbFiltroTipo.getValue ();

        listaMostrada.clear ();
        List<ActividadMesa> todas = repository.listar ();
        for (ActividadMesa act : todas) {
            if (act.coincideConFiltro (texto, tipoSeleccionado)) {
                listaMostrada.add (act);
            }
        }
    }

    private void cargarDatosDesdeBD () {
        try {
            repository.cargar ();
            aplicarFiltros ();
            mostrarMensaje ("Datos cargados correctamente desde MySQL.", false);

        } catch (PersistenciaException e) {
            mostrarMensaje (e.getMessage (), true);
        }
    }

    @FXML
    private void onNuevaActividad () {
        abrirFormulario (null);
    }

    @FXML
    private void onEditarActividad () {
        ActividadMesa seleccionada = tablaActividades.getSelectionModel ().getSelectedItem ();

        if (seleccionada == null) {
            mostrarMensaje ("Selecciona una actividad de la tabla para editar.", true);
            return;
        }

        abrirFormulario (seleccionada);
    }

    @FXML
    private void onEliminarActividad () {
        ActividadMesa seleccionada = tablaActividades.getSelectionModel ().getSelectedItem ();

        if (seleccionada == null) {
            mostrarMensaje ("Selecciona una actividad de la tabla para eliminar.", true);
            return;
        }

        // RF5: Confirmación previa del usuario
        Alert confirmacion = new Alert (Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle ("Confirmar eliminación");
        confirmacion.setHeaderText ("Eliminar actividad " + seleccionada.getCodigo ());
        confirmacion.setContentText ("¿Seguro que deseas eliminar '" + seleccionada.getDescripcion () + "'?");

        Optional<ButtonType> resultado = confirmacion.showAndWait ();
        if (resultado.isPresent () && resultado.get () == ButtonType.OK) {
            try {
                repository.eliminar (seleccionada);
                aplicarFiltros ();
                mostrarMensaje ("Actividad " + seleccionada.getCodigo () + " eliminada.", false);
            } catch (IllegalArgumentException e) {
                mostrarMensaje (e.getMessage (), true);
            } catch (PersistenciaException e) {
                mostrarMensaje (e.getMessage (), true);
            }
        }
    }

    private void abrirFormulario (ActividadMesa actividadEditar) {
        try {
            FXMLLoader loader = new FXMLLoader (getClass ().getResource ("/cl/evaluacion/mesaabierta/view/formulario-actividad-view.fxml"));
            Stage      stage  = new Stage ();
            stage.setTitle (actividadEditar == null ? "Nueva Actividad" : "Editar Actividad " + actividadEditar.getCodigo ());
            stage.initModality (Modality.APPLICATION_MODAL);
            stage.setScene (new Scene (loader.load ()));

            FormularioActividadController controller = loader.getController ();
            controller.inicializar (repository, actividadEditar);

            stage.showAndWait ();

            if (controller.isGuardado ()) {
                aplicarFiltros ();
                if (actividadEditar == null) {
                    mostrarMensaje ("Actividad registrada correctamente.", false);
                } else {
                    mostrarMensaje ("Actividad " + actividadEditar.getCodigo () + " actualizada.", false);
                }
            }
        } catch (IOException e) {
            mostrarMensaje ("No se pudo abrir el formulario: " + e.getMessage (), true);
        }
    }

    private void mostrarMensaje (String texto, boolean esError) {
        lblMensaje.setText (texto);
        lblMensaje.getStyleClass ().removeAll ("mensaje-error", "mensaje-ok");
        if (esError) {
            lblMensaje.getStyleClass ().add ("mensaje-error");
        } else {
            lblMensaje.getStyleClass ().add ("mensaje-ok");
        }
    }
}
