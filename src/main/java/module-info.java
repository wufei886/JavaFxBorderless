module com.xc.javafxborderless {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.sun.jna;
    requires com.sun.jna.platform;


    opens com.xc.javafxborderless to javafx.fxml;
    exports com.xc.javafxborderless;
}