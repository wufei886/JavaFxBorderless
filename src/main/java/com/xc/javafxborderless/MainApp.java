package com.xc.javafxborderless;

import javafx.application.Application;

public class MainApp {

    public static void main(String[] args) {
        System.setProperty("prism.allowhidpi", "true");
        Application.launch(HelloApplication.class, args);
    }
}
