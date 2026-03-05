package com.xc.javafxborderless;

import com.sun.jna.Structure;

import java.util.Arrays;
import java.util.List;

/**
 * MARGINS 结构体的简化版本
 */
public class MARGINS extends Structure {
    public int cxLeftWidth;    // 左边框宽度
    public int cxRightWidth;   // 右边框宽度
    public int cyTopHeight;    // 上边框高度
    public int cyBottomHeight; // 下边框高度

    public MARGINS() {
        this(0, 0, 0, 0);
    }

    public MARGINS(int left, int right, int top, int bottom) {
        this.cxLeftWidth = left;
        this.cxRightWidth = right;
        this.cyTopHeight = top;
        this.cyBottomHeight = bottom;
    }

    @Override
    protected List<String> getFieldOrder() {
        return Arrays.asList("cxLeftWidth", "cxRightWidth", "cyTopHeight", "cyBottomHeight");
    }
}