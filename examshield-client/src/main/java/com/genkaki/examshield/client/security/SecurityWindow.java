package com.genkaki.examshield.client.security;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef;
import com.sun.jna.platform.win32.WinUser;
import com.sun.jna.win32.StdCallLibrary;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 安全窗口管理器
 * 使用 JNA 调用 Windows API 实现防截屏功能
 */
public class SecurityWindow {
    
    private static final Logger log = LoggerFactory.getLogger(SecurityWindow.class);
    
    // Windows Display Affinity 常量
    public static final int WDA_NONE = 0x00;
    public static final int WDA_MONITOR = 0x01;        // 防止截屏
    public static final int WDA_EXCLUDEFROMCAPTURE = 0x11; // Windows 10 2004+ 完全排除捕获
    
    /**
     * 扩展的 User32 接口，添加 SetWindowDisplayAffinity 函数
     */
    public interface ExtendedUser32 extends StdCallLibrary {
        ExtendedUser32 INSTANCE = Native.load("user32", ExtendedUser32.class);
        
        /**
         * 设置窗口显示亲和性
         * @param hwnd 窗口句柄
         * @param dwAffinity 亲和性标志 (WDA_NONE, WDA_MONITOR, WDA_EXCLUDEFROMCAPTURE)
         * @return 成功返回 true
         */
        boolean SetWindowDisplayAffinity(WinDef.HWND hwnd, int dwAffinity);
        
        /**
         * 获取窗口显示亲和性
         */
        boolean GetWindowDisplayAffinity(WinDef.HWND hwnd, WinDef.DWORDByReference pdwAffinity);
    }
    
    /**
     * 启用防截屏功能
     * 截屏工具将只能看到黑屏
     * 
     * @param stage JavaFX 舞台
     */
    public static void enableAntiCapture(Stage stage) {
        if (!isWindows()) {
            log.warn("防截屏功能仅支持 Windows 系统");
            return;
        }
        
        try {
            // 获取 JavaFX 窗口的 Windows 句柄
            WinDef.HWND hwnd = getWindowHandle(stage);
            if (hwnd == null) {
                log.error("无法获取窗口句柄");
                return;
            }
            
            // 尝试使用 WDA_EXCLUDEFROMCAPTURE (Windows 10 2004+)
            boolean success = ExtendedUser32.INSTANCE.SetWindowDisplayAffinity(hwnd, WDA_EXCLUDEFROMCAPTURE);
            if (!success) {
                // 回退到 WDA_MONITOR
                success = ExtendedUser32.INSTANCE.SetWindowDisplayAffinity(hwnd, WDA_MONITOR);
            }
            
            if (success) {
                log.info("防截屏功能已成功启用");
            } else {
                log.warn("SetWindowDisplayAffinity 调用失败");
            }
        } catch (Exception e) {
            log.error("启用防截屏功能失败", e);
        }
    }
    
    /**
     * 禁用防截屏功能
     */
    public static void disableAntiCapture(Stage stage) {
        if (!isWindows()) {
            return;
        }
        
        try {
            WinDef.HWND hwnd = getWindowHandle(stage);
            if (hwnd != null) {
                ExtendedUser32.INSTANCE.SetWindowDisplayAffinity(hwnd, WDA_NONE);
                log.info("防截屏功能已禁用");
            }
        } catch (Exception e) {
            log.error("禁用防截屏功能失败", e);
        }
    }
    
    /**
     * 获取 JavaFX Stage 对应的 Windows 窗口句柄
     */
    private static WinDef.HWND getWindowHandle(Stage stage) {
        // 方法1: 通过窗口标题查找
        String title = stage.getTitle();
        if (title != null && !title.isEmpty()) {
            WinDef.HWND hwnd = User32.INSTANCE.FindWindow(null, title);
            if (hwnd != null) {
                return hwnd;
            }
        }
        
        // 方法2: 枚举所有窗口查找 (备用方案)
        // 这里简化处理，实际可能需要更复杂的逻辑
        log.warn("无法通过标题找到窗口，请确保窗口标题唯一");
        return null;
    }
    
    /**
     * 检查是否为 Windows 系统
     */
    public static boolean isWindows() {
        String os = System.getProperty("os.name").toLowerCase();
        return os.contains("win");
    }
    
    /**
     * 检查防截屏功能是否已启用
     */
    public static boolean isAntiCaptureEnabled(Stage stage) {
        if (!isWindows()) {
            return false;
        }
        
        try {
            WinDef.HWND hwnd = getWindowHandle(stage);
            if (hwnd != null) {
                WinDef.DWORDByReference affinity = new WinDef.DWORDByReference();
                boolean success = ExtendedUser32.INSTANCE.GetWindowDisplayAffinity(hwnd, affinity);
                if (success) {
                    return affinity.getValue().intValue() != WDA_NONE;
                }
            }
        } catch (Exception e) {
            log.error("检查防截屏状态失败", e);
        }
        return false;
    }
}
