package cl.duoc.capacitacion.controller;

import cl.duoc.capacitacion.dao.CursoDAO;
import cl.duoc.capacitacion.dao.CursoDAOMySQL;
import cl.duoc.capacitacion.dao.PersistenciaException;
import cl.duoc.capacitacion.model.ConDiploma;
import cl.duoc.capacitacion.model.Curso;
import cl.duoc.capacitacion.model.CursoCertificado;
import cl.duoc.capacitacion.model.CursoLibre;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.Locale;

/**
 * Controlador de la ventana principal: formulario, tabla y área de mensajes.
 * Accede a los datos únicamente a través de la interfaz CursoDAO.
 */
public class MainController {

    // =====================================================================
    // EA3: asigna aquí tu implementación de CursoDAO
    //      (por ejemplo: = new MiImplementacionDAO();).
    //      No es necesario modificar ninguna otra parte de esta clase.
    // =====================================================================
    // [Fase 1] Se asigna la implementación MySQL. El resto del controlador
    // no cambia: solo conoce la interfaz CursoDAO.
    private final CursoDAO dao = new CursoDAOMySQL();

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtDuracionHoras;
    @FXML private TextField txtCupoMaximo;
    @FXML private TextField txtEntidadCertificadora;
    @FXML private CheckBox chkEvaluacionAlDia;
    @FXML private CheckBox chkDiplomaEmitido;
    @FXML private TextField txtInscritos;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<Curso> tabla;
    @FXML private TableColumn<Curso, Integer> colId;
    @FXML private TableColumn<Curso, String> colTipo;
    @FXML private TableColumn<Curso, String> colCodigo;
    @FXML private TableColumn<Curso, Integer> colDuracion;
    @FXML private TableColumn<Curso, Integer> colCupo;
    @FXML private TableColumn<Curso, String> colDiploma;
    @FXML private TableColumn<Curso, String> colCosto;

    @FXML private Label lblMensaje;

    /** Curso que se está editando; null cuando el formulario registra uno nuevo. */
    private Curso enEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(CursoCertificado.TIPO, CursoLibre.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colDuracion.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getDuracionHoras()));
        colCupo.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getCupoMaximo()));
        colDiploma.setCellValueFactory(c -> new SimpleStringProperty(textoDiploma(c.getValue())));
        colCosto.setCellValueFactory(c ->
                new SimpleStringProperty(formatearMonto(c.getValue().calcularCosto())));
        tabla.setPlaceholder(new Label("No hay cursos para mostrar."));

        limpiarFormulario();
        cargarTabla();
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onRegistrar() {
        if (!hayDao()) {
            return;
        }
        Curso curso;
        try {
            curso = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                dao.insertar(curso);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(curso) + " registrado correctamente.");
            } else {
                curso.setId(enEdicion.getId());
                dao.actualizar(curso);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(curso) + " actualizado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Curso seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un curso de la tabla para editar.");
            return;
        }
        enEdicion = seleccionado;
        cbTipo.setValue(seleccionado.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(seleccionado.getCodigo());
        txtDuracionHoras.setText(String.valueOf(seleccionado.getDuracionHoras()));
        txtCupoMaximo.setText(String.valueOf(seleccionado.getCupoMaximo()));
        if (seleccionado instanceof CursoCertificado certificado) {
            txtEntidadCertificadora.setText(certificado.getEntidadCertificadora());
            chkEvaluacionAlDia.setSelected(certificado.isEvaluacionAlDia());
            chkDiplomaEmitido.setSelected(certificado.tieneDiplomaEmitido());
        } else if (seleccionado instanceof CursoLibre libre) {
            txtInscritos.setText(String.valueOf(libre.getInscritos()));
        }
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtCodigo.requestFocus();
        mostrarInfo("Editando " + describir(seleccionado)
                + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        if (!hayDao()) {
            return;
        }
        Curso seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un curso de la tabla para eliminar.");
            return;
        }
        try {
            dao.eliminar(seleccionado.getId());
            if (enEdicion != null && enEdicion.getId() == seleccionado.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito(describir(seleccionado) + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // ---------------------------------------------------------------- apoyo

    /** Vuelve a leer todos los cursos desde el almacenamiento y los muestra en la tabla. */
    private void cargarTabla() {
        if (!hayDao()) {
            tabla.getItems().clear();
            return;
        }
        try {
            tabla.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private boolean hayDao() {
        if (dao == null) {
            mostrarError("Aún no hay una implementación de CursoDAO asignada en MainController.");
            return false;
        }
        return true;
    }

    private Curso crearDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo.");
        }
        String codigo = txtCodigo.getText();
        int duracionHoras = leerEntero(txtDuracionHoras.getText(), "Duración: debe ser un número entero.");
        int cupoMaximo = leerEntero(txtCupoMaximo.getText(), "Cupo máximo: debe ser un número entero.");

        if (CursoCertificado.TIPO.equals(tipo)) {
            CursoCertificado certificado = new CursoCertificado(codigo, duracionHoras, cupoMaximo,
                    txtEntidadCertificadora.getText(), chkEvaluacionAlDia.isSelected());
            if (chkDiplomaEmitido.isSelected()) {
                certificado.emitirDiploma();
            }
            return certificado;
        }
        return new CursoLibre(codigo, duracionHoras, cupoMaximo,
                leerEntero(txtInscritos.getText(), "Inscritos: debe ser un número entero."));
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esCertificado = CursoCertificado.TIPO.equals(cbTipo.getValue());
        boolean esLibre = CursoLibre.TIPO.equals(cbTipo.getValue());
        txtEntidadCertificadora.setDisable(!esCertificado);
        chkEvaluacionAlDia.setDisable(!esCertificado);
        chkDiplomaEmitido.setDisable(!esCertificado);
        txtInscritos.setDisable(!esLibre);
    }

    private void limpiarFormulario() {
        enEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtCodigo.clear();
        txtDuracionHoras.clear();
        txtCupoMaximo.clear();
        txtEntidadCertificadora.clear();
        chkEvaluacionAlDia.setSelected(false);
        chkDiplomaEmitido.setSelected(false);
        txtInscritos.clear();
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(Curso curso) {
        return "Curso " + curso.getCodigo() + " (" + curso.getTipo() + ")";
    }

    private String textoDiploma(Curso curso) {
        if (curso instanceof ConDiploma conDiploma) {
            return conDiploma.tieneDiplomaEmitido() ? "Sí" : "No";
        }
        return "—";
    }

    private String formatearMonto(double monto) {
        return String.format(LOCALE_CL, "$%,.0f", monto);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
