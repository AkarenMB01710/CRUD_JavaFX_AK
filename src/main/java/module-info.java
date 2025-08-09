module com.mycompany.crudequipo {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.base;
    requires java.sql;

    opens com.mycompany.crudequipo to javafx.fxml;
    exports com.mycompany.crudequipo;
}
