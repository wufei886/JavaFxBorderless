package com.xc.javafxborderless;

import com.sun.jna.Pointer;
import com.sun.jna.Structure;
import com.sun.jna.platform.win32.WinDef.RECT;

import java.util.Arrays;
import java.util.List;

@Structure.FieldOrder({"rgrc", "lppos"})
public class NCCALCSIZE_PARAMS extends Structure {

    /**
     * 指定一个包含三个矩形的数组，用于定义窗口客户区的不同区域：
     * - rgrc[0]：窗口的当前客户区矩形
     * - rgrc[1]：窗口的当前窗口矩形
     * - rgrc[2]：窗口的客户区矩形在计算后的新值
     */
    public RECT[] rgrc = new RECT[3];

    /**
     * 指向WINDOWPOS结构体的指针，该结构体包含了影响窗口大小和位置的标志
     */
    public Pointer lppos;

    public NCCALCSIZE_PARAMS() {
        super();
        // 初始化数组中的RECT对象
        for (int i = 0; i < rgrc.length; i++) {
            rgrc[i] = new RECT();
        }
    }

    public NCCALCSIZE_PARAMS(Pointer p) {
        super(p);
        read();
    }

    @Override
    protected List<String> getFieldOrder() {
        return Arrays.asList("rgrc", "lppos");
    }

    @Override
    public void read() {
        // 先读取基础结构（这会填充Pointer值）
        super.read();

        // 手动读取RECT数组
        Pointer basePtr = getPointer();
        if (basePtr != null) {
            // 获取rgrc字段的偏移量
            long offset = fieldOffset("rgrc");

            // 对于数组中的每个RECT，从内存中读取数据
            for (int i = 0; i < rgrc.length; i++) {
                // 计算当前RECT在内存中的位置
                long rectOffset = offset + ((long) i * rgrc[i].size());
                Pointer rectPtr = basePtr.share(rectOffset);

                // 直接从指针读取RECT的字段值
                RECT rect = rgrc[i];
                rect.left = rectPtr.getInt(0);
                rect.top = rectPtr.getInt(4);
                rect.right = rectPtr.getInt(8);
                rect.bottom = rectPtr.getInt(12);
            }
        }
    }

    @Override
    public void write() {
        // 确保数组中的RECT对象都存在
        for (int i = 0; i < rgrc.length; i++) {
            if (rgrc[i] == null) {
                rgrc[i] = new RECT();
            }
        }

        // 写入基础结构
        super.write();

        // 手动写入RECT数组
        Pointer basePtr = getPointer();
        if (basePtr != null) {
            long offset = fieldOffset("rgrc");

            for (int i = 0; i < rgrc.length; i++) {
                long rectOffset = offset + ((long) i * rgrc[i].size());
                Pointer rectPtr = basePtr.share(rectOffset);

                RECT rect = rgrc[i];
                rectPtr.setInt(0, rect.left);
                rectPtr.setInt(4, rect.top);
                rectPtr.setInt(8, rect.right);
                rectPtr.setInt(12, rect.bottom);
            }
        }
    }

}