package com.xc.javafxborderless;


import com.sun.jna.Native;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef;
import com.sun.jna.win32.W32APIOptions;

public interface User32Ex extends User32 {

    User32Ex INSTANCE = Native.load("user32", User32Ex.class, W32APIOptions.DEFAULT_OPTIONS);

    LRESULT CallWindowProc(LONG_PTR proc, HWND hWnd, int uMsg, WPARAM uParam, LPARAM lParam);

    LONG_PTR SetWindowLongPtr(HWND hWnd, int nIndex, WindowProc wndProc);

    boolean IsZoomed(HWND hWnd);

    LONG_PTR SetWindowLongPtr(HWND hWnd, int nIndex, LONG_PTR dwNewLong);


    boolean ScreenToClient(HWND hWnd, POINT lpPoint);


    int GetDpiForWindow(HWND hwnd);
}