package com.xc.javafxborderless;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

public class HelloController implements Initializable {
    @FXML
    private StackPane menuBox;

    @FXML
    private StackPane titleBar;

    @FXML
    private Button pinBtn;

    @FXML
    private Button maxBtn;

    @FXML
    private Button minBtn;

    @FXML
    private Button closeBtn;


    @FXML
    protected void onMenuBtn1Click(ActionEvent event) {
        Alert infoAlert = new Alert(Alert.AlertType.INFORMATION);
        infoAlert.setTitle("提示");
        infoAlert.setHeaderText("窗口置顶");

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        double currentScreenScaleX = ScreenUtils.getCurrentScreen(stage).getOutputScaleX();
        infoAlert.setContentText("X 轴缩放比例:" + currentScreenScaleX);
        infoAlert.showAndWait();

    }

    @FXML
    protected void onPinBtnClick(ActionEvent event) {


        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        boolean isAlwaysOnTop = stage.isAlwaysOnTop();
        if (isAlwaysOnTop) {
            pinBtn.setText("置顶");
        } else {
            pinBtn.setText("已置顶");
        }
        stage.setAlwaysOnTop(!isAlwaysOnTop);
    }

    @FXML
    protected void onMinBtnClick(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setIconified(true);
    }

    @FXML
    protected void onMaxBtnClick(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        boolean isMaximized = stage.isMaximized();
        stage.setMaximized(!isMaximized);
    }

    @FXML
    protected void onCloseBtnClick(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

    }
}