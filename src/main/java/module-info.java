module com.zygrospsgen.passwordmanager {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens com.zygrospsgen.passwordmanager to javafx.fxml;
    exports com.zygrospsgen.passwordmanager;
}