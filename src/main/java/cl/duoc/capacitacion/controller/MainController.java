package cl.duoc.capacitacion.controller;
import cl.duoc.capacitacion.model.*;
import cl.duoc.capacitacion.repository.*;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class MainController {
    public final static String TIPO_CURSO_CERTIFICADO = "Curso certificado";
    public final static String TIPO_CURSO_LIBRE = "Curso libre";
    public final static String ALERTA_LECTURA = "Error al leer archivo";
    public final static String ALERTA_ESCRITURA = "Error al escribir archivo";
    public final static String ALERTA_DEFAULT = "Sin alerta";
    public final static String ALERTA_EXITO = "Exito ingresar registro";
    public final static String ALERTA_NO_VALIDO = "Dato no valido";
    public final static String ALERTA_ELIMINADO = "Exito al eliminar registro";
    public final static String ALERTA_NO_SELECCIONADO = "No seleccionado";

    @FXML private ChoiceBox<String> tipoChoice;
    @FXML private TextField codigoText;
    @FXML private TextField duracionText;
    @FXML private TextField cupoText;

    @FXML private VBox cursoCertificadoBox;
    @FXML private TextField entidadText;
    @FXML private CheckBox evaluacionCheck;
    @FXML private CheckBox diplomaCheck;

    @FXML private VBox cursoLibreBox;
    @FXML private TextField inscritosText;

    @FXML private TableView<Curso> cursoTableView;
    @FXML private TableColumn<Curso, String> tipoColumn;
    @FXML private TableColumn<Curso, String> codigoColumn;
    @FXML private TableColumn<Curso, Integer> duracionColumn;
    @FXML private TableColumn<Curso, Integer> cupoColumn;
    @FXML private TableColumn<Curso, String> costoColumn;

    @FXML private Label alertaLabel;

    private final CursoRepository repository = new CursoRepository();
    private final ObservableList<Curso> cursos = FXCollections.observableArrayList();


    @FXML public void initialize(){
        this.tipoChoice.getItems().add(TIPO_CURSO_CERTIFICADO);
        this.tipoChoice.getItems().add(TIPO_CURSO_LIBRE);
        this.habilitarCamposPorTipo(null);
        this.configurarTableView();
        try{
            this.repository.cargar();
            this.actualizarTableView();
        }catch (PersistenciaException e){
            this.setAlertaLabelMensaje(ALERTA_LECTURA, "Error en la carga inicial de registros");
        }
    }


    public void habilitarCamposPorTipo(String tipo){
        this.cursoCertificadoBox.setDisable(!TIPO_CURSO_CERTIFICADO.equals(tipo));
        this.cursoLibreBox.setDisable(!TIPO_CURSO_LIBRE.equals(tipo));
    }


    @FXML
    public void onSeleccinarTipo() {
    this.habilitarCamposPorTipo(this.tipoChoice.getValue());
    }


    public void configurarTableView(){
        this.tipoColumn.setCellValueFactory(celda -> new ReadOnlyStringWrapper(celda.getValue().getTipo()));
        this.codigoColumn.setCellValueFactory(celda -> new ReadOnlyStringWrapper(celda.getValue().getCodigo()));
        this.duracionColumn.setCellValueFactory(celda -> new ReadOnlyObjectWrapper<>(celda.getValue().getDuracionHoras()));
        this.cupoColumn.setCellValueFactory(celda -> new ReadOnlyObjectWrapper<>(celda.getValue().getCupoMaximo()));
        this.costoColumn.setCellValueFactory(celda -> new ReadOnlyObjectWrapper<>(celda.getValue().calcularCosto()).asString());
        this.cursoTableView.setItems(this.cursos);
    }

    public void actualizarTableView(){
        this.cursos.setAll(this.repository.listar());
    }

    public void setAlertaLabelMensaje(String tipo, String mensaje){
        if (mensaje.trim().isBlank()){
            mensaje = tipo;
        }else{
            mensaje = tipo + ": " + mensaje;
        }
        switch (tipo){
            case ALERTA_EXITO:
            case ALERTA_ELIMINADO:
                this.alertaLabel.setTextFill(Color.GREEN);
                this.alertaLabel.setVisible(true);
                break;
            case ALERTA_NO_SELECCIONADO:
            case ALERTA_NO_VALIDO:
            case ALERTA_LECTURA:
            case ALERTA_ESCRITURA:
                this.alertaLabel.setTextFill(Color.RED);
                this.alertaLabel.setVisible(true);
                break;
            default:
                this.alertaLabel.setTextFill(Color.BLACK);
                this.alertaLabel.setVisible(false);
        }
        this.alertaLabel.setText(mensaje);
    }

    public void limpiarCampos(){
        this.tipoChoice.setValue(null);
        this.codigoText.setText("");
        this.duracionText.setText("");
        this.cupoText.setText("");
        this.entidadText.setText("");
        this.evaluacionCheck.setSelected(false);
        this.diplomaCheck.setSelected(false);
        this.inscritosText.setText("");
    }

    public Integer leerEnteros(TextField campo, String nombreCampo){
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e){
            setAlertaLabelMensaje(ALERTA_NO_VALIDO, "Campo: " + nombreCampo + " debe ser un numero entero");
            return null;
        }
    }


    @FXML
    public void onRegistrar() {
        String tipo = this.tipoChoice.getValue();
        if (tipo == null || tipo.isEmpty()){
            this.setAlertaLabelMensaje(ALERTA_NO_SELECCIONADO, "Debe seleccionar al menos un tipo de curso");
            return;
        }
        Integer duracion = this.leerEnteros(duracionText, "duracion");
        if(duracion == null){
            return;
        }
        Integer cupo = this.leerEnteros(cupoText, "cupo");
        if(cupo == null){
            return;
        }

        Curso curso;
        try {
            String codigo = this.codigoText.getText();
            switch (tipo){
                case TIPO_CURSO_CERTIFICADO:
                    String entidad = this.entidadText.getText();
                    if(entidad == null || entidad.isBlank()){
                        this.setAlertaLabelMensaje(ALERTA_NO_VALIDO, "Campo: entidad certificadora no puede estar vacia");
                        return;
                    }
                    boolean evaluacion = this.evaluacionCheck.isSelected();
                    boolean diploma = this.diplomaCheck.isSelected();
                    curso = new CursoCertificado(codigo, duracion, cupo, entidad.trim(), evaluacion);
                    if(diploma){
                        ((CursoCertificado) curso).emitirDiploma();
                    }
                    break;
                case TIPO_CURSO_LIBRE:
                    Integer inscritos = this.leerEnteros(inscritosText, "inscritos");
                    if(inscritos == null){
                        return;
                    }
                    if(inscritos < 0){
                        this.setAlertaLabelMensaje(ALERTA_NO_VALIDO, "Campo: inscritos no puede ser negativo");
                        return;
                    }
                    curso = new CursoLibre(codigo, duracion, cupo, inscritos);
                    break;
                default:
                    this.setAlertaLabelMensaje(ALERTA_NO_SELECCIONADO, "Probablemente tipo no seleccionado");
                    return;
            }
            this.repository.registrar(curso);
            this.actualizarTableView();
        } catch (IllegalArgumentException e){
            this.setAlertaLabelMensaje(ALERTA_NO_VALIDO, e.getMessage());
            return;
        } catch (PersistenciaException e){
            this.setAlertaLabelMensaje(ALERTA_ESCRITURA, "No se pudo guardar el registro");
            return;
        }
        this.setAlertaLabelMensaje(ALERTA_EXITO, "Curso: " + curso.getCodigo() + " registrado");
        this.limpiarCampos();
    }

    @FXML
    public void onEliminar() {
        Curso seleccinado = this.cursoTableView.getSelectionModel().getSelectedItem();
        if(seleccinado == null){
            this.setAlertaLabelMensaje(ALERTA_NO_SELECCIONADO, "ningun registro seleccionado");
            return;
        }
        try{
            if(!this.repository.eliminar(seleccinado)){
                this.setAlertaLabelMensaje(ALERTA_NO_VALIDO, "registro no valido que eliminar");
                this.actualizarTableView();
                return;
            }

        }catch (PersistenciaException e){
            this.setAlertaLabelMensaje(ALERTA_ESCRITURA, "no se pudo eliminar registro");
            return;
        }
        this.actualizarTableView();
        this.setAlertaLabelMensaje(ALERTA_ELIMINADO, "Curso - " + seleccinado.getCodigo() + " eliminado exitosamente");

    }

}
