module capacitacion {
    requires com.google.gson;
    requires javafx.fxml;
    requires javafx.graphics;
    requires javafx.controls;

    opens cl.duoc.capacitacion.model to com.google.gson;
    opens cl.duoc.capacitacion.controller to javafx.fxml;

    exports cl.duoc.capacitacion;
}