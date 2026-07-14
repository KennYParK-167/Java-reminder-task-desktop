module com.todofx {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.todofx to javafx.fxml;
    exports com.todofx;
}