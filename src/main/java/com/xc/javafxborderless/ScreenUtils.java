package com.xc.javafxborderless;

import javafx.stage.Screen;
import javafx.stage.Window;

import java.util.List;

public class ScreenUtils {

    /**
     * 获取窗口所在的当前屏幕
     */
    public static Screen getCurrentScreen(Window window) {
        if (window == null) return Screen.getPrimary();

        List<Screen> screens = Screen.getScreensForRectangle(
                window.getX(),
                window.getY(),
                window.getWidth(),
                window.getHeight()
        );

        return screens.get(0);
    }

}