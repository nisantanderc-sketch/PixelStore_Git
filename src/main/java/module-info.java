module cl.duoc.pixelstore {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.pixelstore to javafx.fxml;
    opens cl.duoc.pixelstore.controller to javafx.fxml;
    opens cl.duoc.pixelstore.model to javafx.base;

    exports cl.duoc.pixelstore;
}
