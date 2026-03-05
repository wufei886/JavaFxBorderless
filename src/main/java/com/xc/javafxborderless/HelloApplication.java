package com.xc.javafxborderless;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        //先隐藏掉
        stage.setOpacity(0);
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 600, 400);

        //这里一定要设置标题，迎来获取窗口句柄的
        stage.setTitle("BorderlessWindow");
        stage.setScene(scene);
        stage.show();

        BorderlessWindowProc borderlessWindowProc = new BorderlessWindowProc(stage);
        StackPane titleBar = (StackPane) scene.lookup("#titleBar");
        StackPane menuBox = (StackPane) scene.lookup("#menuBox");
        Button pinBtn = (Button) scene.lookup("#pinBtn");
        Button minBtn = (Button) scene.lookup("#minBtn");
        Button maxBtn = (Button) scene.lookup("#maxBtn");
        Button closeBtn = (Button) scene.lookup("#closeBtn");
        Button menuBtn1 = (Button) scene.lookup("#menuBtn1");

        borderlessWindowProc
                .addCaptionNode(titleBar, pinBtn, minBtn, maxBtn, closeBtn)
                .addCaptionNode(menuBox, menuBtn1)
                .init();

        //设置完无边框再显示
        stage.setOpacity(1);
    }



}