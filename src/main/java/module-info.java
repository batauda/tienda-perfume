module com.perfumeria {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    opens com.perfumeria.controller to javafx.fxml;
    exports com.perfumeria;
}
