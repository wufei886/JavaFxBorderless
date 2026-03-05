package com.xc.javafxborderless;

import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.BaseTSD;
import com.sun.jna.platform.win32.WinError;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.collections.ObservableList;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.util.*;

import static com.sun.jna.platform.win32.WinUser.*;
import static com.xc.javafxborderless.WinUserEx.*;

public class BorderlessWindowProc implements WindowProc {

    private static final User32Ex user32 = User32Ex.INSTANCE;
    private static final DwmApi dwmApi = DwmApi.INSTANCE;

    private HWND hwnd;
    private final Stage stage;

    private BaseTSD.LONG_PTR defaultWndProc;

    private final List<Node> captionNodes;
    private final List<Node> clientNodes;

    private static final int RESIZE_BORDER_SIZE = 0; // 调整区域大小（像素）


    private double scale;
    private double newScale;

    // 缓存节点边界
    private final Map<Node, Bounds> captionNodeBounds = new HashMap<>();
    private final Map<Node, Bounds> clientNodeBounds = new HashMap<>();

    // 监听器
    private ChangeListener<Number> scenePositionListener;
    private Map<Node, ChangeListener<Number>> nodePositionListeners;
    private ObservableList<Screen> screens;

    public BorderlessWindowProc(Stage stage) {
        this.stage = stage;

        this.captionNodes = new ArrayList<>();
        this.clientNodes = new ArrayList<>();

        this.hwnd = user32.FindWindow(null, stage.getTitle());
        this.defaultWndProc = user32.SetWindowLongPtr(this.hwnd, GWL_WNDPROC, this);

        this.stage.xProperty().addListener(updateLayout(stage));
        this.stage.yProperty().addListener(updateLayout(stage));
        this.stage.widthProperty().addListener(updateLayout(stage));
        this.stage.heightProperty().addListener(updateLayout(stage));

        this.scale = getWindowScale();
        this.newScale = getWindowScale();
        screens = Screen.getScreens();

    }

    private ChangeListener<Number> updateLayout(Stage stage) {
        return (observable, oldValue, newValue) -> {
            if (!Objects.equals(oldValue, newValue)) {
                Parent root = stage.getScene().getRoot();
                root.requestLayout();
            }
        };
    }

    public void init() {

        //设置无边框
        setBorderless();
    }

    /**
     * 设置窗口为无边框模式
     */
    private void setBorderless() {

        // 恢复适当的阴影状态
        setShadow();

        // 重绘帧
        user32.SetWindowPos(hwnd, null, 0, 0, 0, 0, SWP_FRAMECHANGED | SWP_NOMOVE | SWP_NOSIZE);
        // 显示窗口
        user32.ShowWindow(hwnd, SW_SHOW);

    }

    /**
     * 调整客户端方向，使其在最大化时不会溢出监视器边缘。
     * rect(in/out): in: proposed window rect, out: calculated client rect
     * 如果窗口未最大化，则不执行任何操作。
     *
     * @param hwnd
     * @param rect
     */
    private void adjustMaximizedClientRect(HWND hwnd, RECT rect) {
        if (!maximized(hwnd)) {
            return;
        }

        // 获取窗口当前所在的监视器（考虑多显示器）
        HMONITOR monitor = user32.MonitorFromWindow(hwnd, MONITOR_DEFAULTTONEAREST);
        if (monitor == null) {
            return;
        }

        // 每次最大化都重新获取监视器信息
        MONITORINFO monitorInfo = new MONITORINFO();
        monitorInfo.cbSize = monitorInfo.size();

        if (!user32.GetMonitorInfo(monitor, monitorInfo).booleanValue()) {
            return;
        }

        monitorInfo.read();

        // 使用工作区
        rect.left = monitorInfo.rcWork.left;

        //这里减去1是因为最大化窗口后在最顶部拖拽失效
        rect.top = monitorInfo.rcWork.top - 1;
        rect.right = monitorInfo.rcWork.right;
        rect.bottom = monitorInfo.rcWork.bottom;

        // 写入修改，否则最小化再最大化会出现bug
        rect.write();
    }

    /**
     * 控制窗口的阴影效果
     */
    private void setShadow() {
        if (compositionEnabled()) {
            dwmApi.DwmExtendFrameIntoClientArea(hwnd, new MARGINS(1, 1, 1, 1));
        }
    }


    /**
     * 判断窗口是否处于最大化状态
     *
     * @return
     */
    private boolean maximized(HWND hwnd) {
        return user32.IsZoomed(hwnd);
    }

    /**
     * 检查DWM合成是否启用
     *
     * @return true如果DWM合成已启用，否则返回false
     */
    private boolean compositionEnabled() {
        BOOLByReference compositionEnabled = new BOOLByReference();

        // DwmIsCompositionEnabled返回HRESULT，S_OK表示成功
        int result = dwmApi.DwmIsCompositionEnabled(compositionEnabled);

        // 检查返回值是否为S_OK (0) 并且compositionEnabled为非0（TRUE）
        return result == WinError.S_OK.intValue() && compositionEnabled.getValue().booleanValue();
    }

    @Override
    public LRESULT callback(HWND hwnd, int uMsg, WPARAM wParam, LPARAM lParam) {
        switch (uMsg) {
            case WM_NCCALCSIZE: {
                if (wParam.intValue() == TRUE) {

                    NCCALCSIZE_PARAMS params = new NCCALCSIZE_PARAMS(new Pointer(lParam.longValue()));
                    params.read(); // 读取所有数据
                    // 修改矩形
                    adjustMaximizedClientRect(hwnd, params.rgrc[0]);
                    // 重要：将修改后的参数写回内存
                    params.write();

                    return new LRESULT(0);
                }
                break;
            }

            case WM_NCHITTEST: {

                return OnNcHitTest(hwnd, uMsg, wParam, lParam);
            }

            case WM_NCACTIVATE: {
                if (!compositionEnabled()) {
                    //防止窗口激活时重新出现窗口框架
                    //在“基本”主题中，没有空气阴影。
                    return new LRESULT(1);
                }
                break;
            }

            case WM_SIZE: {
                break;
            }

            case WM_DPICHANGED: {
                OnDpiChanged(hwnd, uMsg, wParam, lParam);
                break;
            }
            case WM_DESTROY: {
                restoreWndProc();
                break;
            }

        }

        return user32.CallWindowProc(defaultWndProc, hwnd, uMsg, wParam, lParam);
    }

    /**
     * 泽瑞还不知道怎么处理多显示器问题
     *
     * @param hwnd
     * @param uMsg
     * @param wParam
     * @param lParam
     */
    private void OnDpiChanged(HWND hwnd, int uMsg, WPARAM wParam, LPARAM lParam) {
        // 重新计算缩放因子
        this.newScale = getWindowScale();
    }

    /**
     * 获取可调整边框大小
     */
    private RECT getSizeBox() {
        RECT sizeBox = new RECT();

        if (RESIZE_BORDER_SIZE > 0) {
            // 使用自定义边框大小
            sizeBox.left = RESIZE_BORDER_SIZE;
            sizeBox.top = RESIZE_BORDER_SIZE;
            sizeBox.right = RESIZE_BORDER_SIZE;
            sizeBox.bottom = RESIZE_BORDER_SIZE;
        } else {
            // 使用系统度量
            int cxFrame = user32.GetSystemMetrics(SM_CXFRAME);
            int cyFrame = user32.GetSystemMetrics(SM_CYFRAME);
            int cxPaddedBorder = user32.GetSystemMetrics(SM_CXPADDEDBORDER);

            sizeBox.left = cxFrame + cxPaddedBorder;
            sizeBox.top = cyFrame + cxPaddedBorder;
            sizeBox.right = cxFrame + cxPaddedBorder;
            sizeBox.bottom = cyFrame + cxPaddedBorder;
        }

        return sizeBox;
    }

    private int screenToContentX(int screenX) {
//        double scaleX = this.screen.getOutputScaleX();

        double scaleX = ScreenUtils.getCurrentScreen(stage).getOutputScaleX();
        return (int) (screenX / scaleX);
    }

    private int screenToContentY(int screenY) {
//        double scaleY = this.screen.getOutputScaleY();

        double scaleY = ScreenUtils.getCurrentScreen(stage).getOutputScaleY();
        return (int) (screenY / scaleY);
    }

    private LRESULT OnNcHitTest(HWND hwnd, int uMsg, WPARAM wParam, LPARAM lParam) {
        int screenX = WinUtil.GET_X_LPARAM(lParam);
        int screenY = WinUtil.GET_Y_LPARAM(lParam);
        POINT pt = new POINT(screenX, screenY);

        user32.ScreenToClient(hwnd, pt);

        RECT rcClient = new RECT();
        user32.GetClientRect(hwnd, rcClient);

        // 获取当前窗口的缩放因子
        int convertedX;
        int convertedY;

        if (screens.size() == 1) {
            convertedX = (int) (pt.x / this.scale);
            convertedY = (int) (pt.y / this.scale);
        } else {
            convertedX = (int) (pt.x / this.newScale);
            convertedY = (int) (pt.y / this.newScale);
        }

        if (!user32.IsZoomed(hwnd)) {

            /*获取可调整边框大小*/
            RECT rcSizeBox = getSizeBox();

            /*上边框区域*/
            if (pt.y < rcClient.top + rcSizeBox.top) {
                if (pt.y >= rcClient.top) {
                    if (pt.x < (rcClient.left + rcSizeBox.left) && pt.x >= rcClient.left) {
                        return new LRESULT(HTTOPLEFT);
                    } else if (pt.x > (rcClient.right - rcSizeBox.right) && pt.x <= rcClient.right) {
                        return new LRESULT(HTTOPRIGHT);
                    } else {
                        return new LRESULT(HTTOP);
                    }
                } else {
                    return new LRESULT(HTCLIENT);
                }
            }
            /*下边框区域*/
            else if (pt.y > rcClient.bottom - rcSizeBox.bottom) {
                if (pt.y <= rcClient.bottom) {
                    if (pt.x < (rcClient.left + rcSizeBox.left) && pt.x >= rcClient.left) {
                        return new LRESULT(HTBOTTOMLEFT);
                    } else if (pt.x > (rcClient.right - rcSizeBox.right) && pt.x <= rcClient.right) {
                        return new LRESULT(HTBOTTOMRIGHT);
                    } else {
                        return new LRESULT(HTBOTTOM);
                    }
                } else {
                    return new LRESULT(HTCLIENT);
                }
            }

            /*左边框区域*/
            if (pt.x < rcClient.left + rcSizeBox.left) {
                if (pt.x >= rcClient.left) {
                    return new LRESULT(HTLEFT);
                } else {
                    return new LRESULT(HTCLIENT);
                }
            }
            /*右边框区域*/
            if (pt.x > rcClient.right - rcSizeBox.right) {
                if (pt.x <= rcClient.right) {
                    return new LRESULT(HTRIGHT);
                } else {
                    return new LRESULT(HTCLIENT);
                }
            }

        }

        /*判断鼠标是否在Caption区域，如果存在，再判断是否在Client区域*/
        boolean mouseInCaption = isMouseInCaption(pt, convertedX, convertedY);
        boolean mouseInClient = isMouseInClient(convertedX, convertedY);
        if (mouseInCaption) {
            if (mouseInClient) {
                return new LRESULT(HTCLIENT);
            } else {
                return new LRESULT(HTCAPTION);
            }

        }

        return new LRESULT(HTCLIENT); // 客户区返回标题栏，允许拖动窗口

    }

    /**
     * 优化的鼠标命中检测
     */
    public boolean isMouseInCaption(POINT pt, int convertedX, int convertedY) {
        // 先检查缓存是否为空，如果为空则直接计算（兜底）
        if (captionNodeBounds.isEmpty() && captionNodes != null) {
            updateCaptionBounds();
        }

        for (Bounds bounds : captionNodeBounds.values()) {

            if (bounds.contains(convertedX, convertedY)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 优化的鼠标客户区检测
     */
    public boolean isMouseInClient(int convertedX, int convertedY) {
        if (clientNodeBounds.isEmpty() && clientNodes != null) {
            updateClientBounds();
        }

        for (Bounds bounds : clientNodeBounds.values()) {
            if (bounds.contains(convertedX, convertedY)) {
                return true;
            }
        }
        return false;
    }

    private void restoreWndProc() {
        cleanupNodeListeners();
        user32.SetWindowLongPtr(this.hwnd, GWL_WNDPROC, defaultWndProc);
        // 可选：清除引用，避免后续误用
        this.hwnd = null;
        this.defaultWndProc = null;
    }

    /**
     * 清理资源（在窗口关闭时调用）
     */
    private void cleanupNodeListeners() {
        if (scenePositionListener != null && stage != null && stage.getScene() != null) {
            Window window = stage.getScene().getWindow();
            window.xProperty().removeListener(scenePositionListener);
            window.yProperty().removeListener(scenePositionListener);
        }

        if (nodePositionListeners != null) {
            nodePositionListeners.clear();
        }

        captionNodeBounds.clear();
        clientNodeBounds.clear();
    }

    /**
     * 初始化节点位置监听器
     */
    private void initNodeListeners(Scene scene) {

        // 监听窗口移动
        scenePositionListener = (obs, oldVal, newVal) -> {

            updateCaptionBounds();
            updateClientBounds();
        };
        scene.getWindow().xProperty().addListener(scenePositionListener);
        scene.getWindow().yProperty().addListener(scenePositionListener);

        // 为每个节点添加位置监听器
        nodePositionListeners = new HashMap<>();

        if (captionNodes != null) {
            for (Node node : captionNodes) {
                addNodePositionListener(node);
            }
        }

        if (clientNodes != null) {
            for (Node node : clientNodes) {
                addNodePositionListener(node);
            }
        }
    }

    /**
     * 为单个节点添加位置监听器
     */
    private void addNodePositionListener(Node node) {
        ChangeListener<Number> listener = (obs, oldVal, newVal) -> {


            if (captionNodes != null && containsNode(captionNodes, node)) {
                updateCaptionBounds();
            } else if (clientNodes != null && containsNode(clientNodes, node)) {
                updateClientBounds();
            }
        };

        node.layoutXProperty().addListener(listener);
        node.layoutYProperty().addListener(listener);
        node.boundsInParentProperty().addListener((obs, oldVal, newVal) -> {
            if (captionNodes != null && containsNode(captionNodes, node)) {
                updateCaptionBounds();
            } else if (clientNodes != null && containsNode(clientNodes, node)) {
                updateClientBounds();
            }
        });

        nodePositionListeners.put(node, listener);
    }

    /**
     * 检查节点是否在数组中
     */
    private boolean containsNode(List<Node> nodes, Node target) {
        for (Node node : nodes) {
            if (node == target) return true;
        }
        return false;
    }

    /**
     * 更新所有标题栏节点边界
     */
    private void updateCaptionBounds() {
        putNodeBounds(captionNodeBounds, captionNodes);

    }

    /**
     * 更新所有客户区节点边界
     */
    private void updateClientBounds() {

        putNodeBounds(clientNodeBounds, clientNodes);

    }

    private void putNodeBounds(Map<Node, Bounds> nodeBounds, List<Node> nodes) {
        Platform.runLater(() -> {
            nodeBounds.clear();
            if (nodes != null) {
                for (Node node : nodes) {
                    if (node.getScene() != null && node.getScene().getWindow() != null) {
                        Bounds bounds = node.localToScene(node.getLayoutBounds());
                        if (bounds != null) {
                            nodeBounds.put(node, bounds);
                        }
                    }
                }
            }
        });
    }

    /**
     * 添加拖拽区域
     *
     * @param captionNode 拖拽区域节点
     * @param clientNodes 拖拽区域对应的客户节点
     * @return
     */
    public BorderlessWindowProc addCaptionNode(Node captionNode, Node... clientNodes) {

        Scene scene = captionNode.getScene();

        this.captionNodes.add(captionNode);
        captionNodeBounds.clear();

        this.clientNodes.addAll(Arrays.asList(clientNodes));
        clientNodeBounds.clear();

        initNodeListeners(scene);
        updateCaptionBounds();
        updateClientBounds();

        return this;
    }

    private double getWindowScale() {
        try {
            int dpi = user32.GetDpiForWindow(hwnd);
            if (dpi > 0) {
                return dpi / 96.0; // 默认逻辑 DPI 为 96
            }
        } catch (Throwable t) {
            // 可能系统不支持，忽略
        }
        // 回退：获取主屏幕的 DPI
        return Screen.getPrimary().getOutputScaleX();
    }
}
