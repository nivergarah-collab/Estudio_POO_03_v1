package cl.duoc.peliculas.controller;

import cl.duoc.peliculas.dao.FuncionDAO;
import cl.duoc.peliculas.dao.FuncionDAOMySQL;
import cl.duoc.peliculas.dao.PersistenciaException;
import cl.duoc.peliculas.model.Funcion;
import cl.duoc.peliculas.model.FuncionPopular;
import cl.duoc.peliculas.model.FuncionRegular;
import cl.duoc.peliculas.model.Reembolsable;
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
 * Accede a los datos únicamente a través de la interfaz FuncionDAO.
 */
public class MainController {

    // =====================================================================
    // EA3: asigna aquí tu implementación de FuncionDAO
    //      (por ejemplo: = new MiImplementacionDAO();).
    //      No es necesario modificar ninguna otra parte de esta clase.
    // =====================================================================
    // [Fase 1] Se asigna la implementación MySQL. El resto del controlador
    // no cambia: solo conoce la interfaz FuncionDAO.
    private final FuncionDAO dao = new FuncionDAOMySQL();

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtPelicula;
    @FXML private TextField txtDuracionMin;
    @FXML private TextField txtEntradas;
    @FXML private TextField txtSala;
    @FXML private CheckBox chkEs3D;
    @FXML private TextField txtDistribuidora;
    @FXML private TextField txtDiasEnCartelera;
    @FXML private CheckBox chkReembolsada;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<Funcion> tabla;
    @FXML private TableColumn<Funcion, Integer> colId;
    @FXML private TableColumn<Funcion, String> colTipo;
    @FXML private TableColumn<Funcion, String> colPelicula;
    @FXML private TableColumn<Funcion, Integer> colDuracionMin;
    @FXML private TableColumn<Funcion, Integer> colEntradas;
    @FXML private TableColumn<Funcion, String> colReembolsada;
    @FXML private TableColumn<Funcion, String> colPrecio;

    @FXML private Label lblMensaje;

    /** Función que se está editando; null cuando el formulario registra una función nueva. */
    private Funcion enEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(FuncionRegular.TIPO, FuncionPopular.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colPelicula.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPelicula()));
        colDuracionMin.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getDuracionMin()));
        colEntradas.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getEntradas()));
        colReembolsada.setCellValueFactory(c -> new SimpleStringProperty(textoReembolsada(c.getValue())));
        colPrecio.setCellValueFactory(c ->
                new SimpleStringProperty(formatearMonto(c.getValue().calcularPrecioEntrada())));
        tabla.setPlaceholder(new Label("No hay funciones para mostrar."));

        limpiarFormulario();
        cargarTabla();
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onRegistrar() {
        if (!hayDao()) {
            return;
        }
        Funcion funcion;
        try {
            funcion = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                dao.insertar(funcion);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(funcion) + " registrada correctamente.");
            } else {
                funcion.setId(enEdicion.getId());
                dao.actualizar(funcion);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(funcion) + " actualizada correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Funcion seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona una función de la tabla para editar.");
            return;
        }
        enEdicion = seleccionado;
        cbTipo.setValue(seleccionado.getTipo());
        cbTipo.setDisable(true);
        txtPelicula.setText(seleccionado.getPelicula());
        txtDuracionMin.setText(String.valueOf(seleccionado.getDuracionMin()));
        txtEntradas.setText(String.valueOf(seleccionado.getEntradas()));
        if (seleccionado instanceof FuncionRegular regular) {
            txtSala.setText(regular.getSala());
            chkEs3D.setSelected(regular.isEs3D());
        } else if (seleccionado instanceof FuncionPopular popular) {
            txtDistribuidora.setText(popular.getDistribuidora());
            txtDiasEnCartelera.setText(String.valueOf(popular.getDiasEnCartelera()));
            chkReembolsada.setSelected(popular.estaReembolsada());
        }
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtPelicula.requestFocus();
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
        Funcion seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona una función de la tabla para eliminar.");
            return;
        }
        try {
            dao.eliminar(seleccionado.getId());
            if (enEdicion != null && enEdicion.getId() == seleccionado.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito(describir(seleccionado) + " eliminada correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // ---------------------------------------------------------------- apoyo

    /** Vuelve a leer todas las funciones desde el almacenamiento y los muestra en la tabla. */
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
            mostrarError("Aún no hay una implementación de FuncionDAO asignada en MainController.");
            return false;
        }
        return true;
    }

    private Funcion crearDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo.");
        }
        String pelicula = txtPelicula.getText();
        int duracionMin = leerEntero(txtDuracionMin.getText(), "Duración: debe ser un número entero.");
        int entradas = leerEntero(txtEntradas.getText(), "Entradas vendidas: debe ser un número entero.");

        if (FuncionPopular.TIPO.equals(tipo)) {
            FuncionPopular popular = new FuncionPopular(pelicula, duracionMin, entradas,
                    txtDistribuidora.getText(), leerEntero(txtDiasEnCartelera.getText(), "Días en cartelera: debe ser un número entero."));
            if (chkReembolsada.isSelected()) {
                popular.marcarReembolsada();
            }
            return popular;
        }
        return new FuncionRegular(pelicula, duracionMin, entradas,
                txtSala.getText(), chkEs3D.isSelected());
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esRegular = FuncionRegular.TIPO.equals(cbTipo.getValue());
        boolean esPopular = FuncionPopular.TIPO.equals(cbTipo.getValue());
        txtSala.setDisable(!esRegular);
        chkEs3D.setDisable(!esRegular);
        txtDistribuidora.setDisable(!esPopular);
        txtDiasEnCartelera.setDisable(!esPopular);
        chkReembolsada.setDisable(!esPopular);
    }

    private void limpiarFormulario() {
        enEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtPelicula.clear();
        txtDuracionMin.clear();
        txtEntradas.clear();
        txtSala.clear();
        chkEs3D.setSelected(false);
        txtDistribuidora.clear();
        txtDiasEnCartelera.clear();
        chkReembolsada.setSelected(false);
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(Funcion funcion) {
        return funcion.getPelicula() + " (" + funcion.getTipo() + ")";
    }

    private String textoReembolsada(Funcion funcion) {
        if (funcion instanceof Reembolsable reembolsable) {
            return reembolsable.estaReembolsada() ? "Sí" : "No";
        }
        return "—";
    }

    private String formatearMonto(int monto) {
        return String.format(LOCALE_CL, "$%,d", monto);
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
