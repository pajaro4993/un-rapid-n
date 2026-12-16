module comida {

    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    exports cl.duoc.comida to javafx.graphics;
    opens cl.duoc.comida.controller to javafx.fxml;
    opens cl.duoc.comida.model to javafx.base;
}