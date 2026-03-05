package com.xc.javafxborderless;

import com.sun.jna.platform.win32.WinDef;

public class WinUtil {

    /**
     * 实现 GET_X_LPARAM 宏
     *
     * @param lp
     * @return
     */
    public static int GET_X_LPARAM(WinDef.LPARAM lp) {
        int lParam = lp.intValue();
        return (short) (lParam & 0xFFFF);
    }

    /**
     * 实现 GET_Y_LPARAM 宏
     *
     * @param lp
     * @return
     */
    public static int GET_Y_LPARAM(WinDef.LPARAM lp) {
        int lParam = lp.intValue();
        return (short) ((lParam >> 16) & 0xFFFF);
    }

}
