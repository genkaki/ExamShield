package com.genkaki.examshield.client;

/**
 * 客户端启动器 (用于打包后启动 JavaFX)
 * JavaFX 的模块化限制需要通过非 JavaFX 类启动
 */
public class ClientLauncher {
    public static void main(String[] args) {
        ClientApplication.main(args);
    }
}
