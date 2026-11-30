package cl.duoc.vivero.controller;

import cl.duoc.vivero.dao.PlantaDAO;
import cl.duoc.vivero.dao.PlantaDAOMySQL;
import cl.duoc.vivero.dao.PersistenciaException;
import cl.duoc.vivero.model.Despachable;
import cl.duoc.vivero.model.Planta;
import cl.duoc.vivero.model.PlantaExterior;
import cl.duoc.vivero.model.PlantaInterior;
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
 * Accede a los datos únicamente a través de la interfaz PlantaDAO.
 */
public class MainController {

    // =====================================================================
    // EA3: asigna aquí tu implementación de PlantaDAO
    //      (por ejemplo: = new MiImplementacionDAO();).
    //      No es necesario modificar ninguna otra parte de esta clase.
    // =====================================================================
    // [Fase 1] Se asigna la implementación MySQL. El resto del controlador
    // no cambia: solo conoce la interfaz PlantaDAO.
    private final PlantaDAO dao = new PlantaDAOMySQL();

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtAlturaCm;
    @FXML private TextField txtCantidad;
    @FXML private TextField txtVolumenMacetaLitros;
    @FXML private TextField txtEspecie;
    @FXML private CheckBox chkResistenteHeladas;
    @FXML private CheckBox chkListaParaDespacho;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<Planta> tabla;
    @FXML private TableColumn<Planta, Integer> colId;
    @FXML private TableColumn<Planta, String> colTipo;
    @FXML private TableColumn<Planta, String> colNombre;
    @FXML private TableColumn<Planta, Integer> colAlturaCm;
    @FXML private TableColumn<Planta, Integer> colCantidad;
    @FXML private TableColumn<Planta, String> colDespacho;
    @FXML private TableColumn<Planta, String> colPrecio;

    @FXML private Label lblMensaje;

    /** Planta que se está editando; null cuando el formulario registra una planta nueva. */
    private Planta enEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(PlantaInterior.TIPO, PlantaExterior.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colAlturaCm.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getAlturaCm()));
        colCantidad.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getCantidad()));
        colDespacho.setCellValueFactory(c -> new SimpleStringProperty(textoDespacho(c.getValue())));
        colPrecio.setCellValueFactory(c ->
                new SimpleStringProperty(formatearMonto(c.getValue().calcularPrecio())));
        tabla.setPlaceholder(new Label("No hay plantas para mostrar."));

        limpiarFormulario();
        cargarTabla();
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onRegistrar() {
        if (!hayDao()) {
            return;
        }
        Planta planta;
        try {
            planta = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                dao.insertar(planta);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(planta) + " registrada correctamente.");
            } else {
                planta.setId(enEdicion.getId());
                dao.actualizar(planta);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(planta) + " actualizada correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Planta seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona una planta de la tabla para editar.");
            return;
        }
        enEdicion = seleccionado;
        cbTipo.setValue(seleccionado.getTipo());
        cbTipo.setDisable(true);
        txtNombre.setText(seleccionado.getNombre());
        txtAlturaCm.setText(String.valueOf(seleccionado.getAlturaCm()));
        txtCantidad.setText(String.valueOf(seleccionado.getCantidad()));
        if (seleccionado instanceof PlantaInterior interior) {
            txtVolumenMacetaLitros.setText(String.valueOf(interior.getVolumenMacetaLitros()));
        } else if (seleccionado instanceof PlantaExterior exterior) {
            txtEspecie.setText(exterior.getEspecie());
            chkResistenteHeladas.setSelected(exterior.isResistenteHeladas());
            chkListaParaDespacho.setSelected(exterior.estaListaParaDespacho());
        }
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtNombre.requestFocus();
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
        Planta seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona una planta de la tabla para eliminar.");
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

    /** Vuelve a leer todas las plantas desde el almacenamiento y los muestra en la tabla. */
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
            mostrarError("Aún no hay una implementación de PlantaDAO asignada en MainController.");
            return false;
        }
        return true;
    }

    private Planta crearDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo.");
        }
        String nombre = txtNombre.getText();
        int alturaCm = leerEntero(txtAlturaCm.getText(), "Altura: debe ser un número entero.");
        int cantidad = leerEntero(txtCantidad.getText(), "Cantidad: debe ser un número entero.");

        if (PlantaExterior.TIPO.equals(tipo)) {
            PlantaExterior exterior = new PlantaExterior(nombre, alturaCm, cantidad,
                    txtEspecie.getText(), chkResistenteHeladas.isSelected());
            if (chkListaParaDespacho.isSelected()) {
                exterior.marcarListaParaDespacho();
            }
            return exterior;
        }
        return new PlantaInterior(nombre, alturaCm, cantidad,
                leerDecimal(txtVolumenMacetaLitros.getText(), "Volumen maceta: debe ser un número."));
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double leerDecimal(String texto, String mensajeError) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esInterior = PlantaInterior.TIPO.equals(cbTipo.getValue());
        boolean esExterior = PlantaExterior.TIPO.equals(cbTipo.getValue());
        txtVolumenMacetaLitros.setDisable(!esInterior);
        txtEspecie.setDisable(!esExterior);
        chkResistenteHeladas.setDisable(!esExterior);
        chkListaParaDespacho.setDisable(!esExterior);
    }

    private void limpiarFormulario() {
        enEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtNombre.clear();
        txtAlturaCm.clear();
        txtCantidad.clear();
        txtVolumenMacetaLitros.clear();
        txtEspecie.clear();
        chkResistenteHeladas.setSelected(false);
        chkListaParaDespacho.setSelected(false);
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(Planta planta) {
        return planta.getNombre() + " (" + planta.getTipo() + ")";
    }

    private String textoDespacho(Planta planta) {
        if (planta instanceof Despachable despachable) {
            return despachable.estaListaParaDespacho() ? "Sí" : "No";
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
