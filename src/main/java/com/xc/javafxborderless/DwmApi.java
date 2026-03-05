package com.xc.javafxborderless;

import com.sun.jna.Native;
import com.sun.jna.platform.win32.WinDef;
import com.sun.jna.win32.StdCallLibrary;
import com.sun.jna.win32.W32APIOptions;

public interface DwmApi extends StdCallLibrary {

    DwmApi INSTANCE = Native.load("dwmapi", DwmApi.class, W32APIOptions.DEFAULT_OPTIONS);

    /**
     * 获取DWM合成状态
     *
     * @param pfEnabled 接收合成状态的指针
     * @return HRESULT，S_OK表示成功
     */
    int DwmIsCompositionEnabled(WinDef.BOOLByReference pfEnabled);

    int DwmExtendFrameIntoClientArea(WinDef.HWND hwnd, MARGINS margins);

}
