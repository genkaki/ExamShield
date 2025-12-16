package com.genkaki.examshield.client;

import com.genkaki.examshield.client.security.SecurityWindow;
import com.genkaki.examshield.client.view.LoginView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * ExamShield 客户端主应用程序
 */
public class ClientApplication extends Application {
    
    private static final Logger log = LoggerFactory.getLogger(ClientApplication.class);
    
    public static final String APP_TITLE = "ExamShield - 试卷安全系统";
    public static final int DEFAULT_WIDTH = 1200;
    public static final int DEFAULT_HEIGHT = 800;
    
    private static Stage primaryStage;
    
    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        
        log.info("启动 ExamShield 客户端...");
        
        try {
            // 初始化登录视图
            LoginView loginView = new LoginView();
            Scene scene = new Scene(loginView.getView(), DEFAULT_WIDTH, DEFAULT_HEIGHT);
            
            // 加载样式表
            scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
            
            stage.setTitle(APP_TITLE);
            stage.setScene(scene);
            stage.setMinWidth(800);
            stage.setMinHeight(600);
            
            // 窗口显示后启用防截屏
            stage.setOnShown(event -> {
                try {
                    SecurityWindow.enableAntiCapture(stage);
                    log.info("防截屏功能已启用");
                } catch (Exception e) {
                    log.warn("防截屏功能启用失败 (非 Windows 系统?): {}", e.getMessage());
                }
            });
            
            stage.show();
            log.info("客户端启动成功");
            
        } catch (Exception e) {
            log.error("客户端启动失败", e);
            showError("启动失败", e.getMessage());
        }
    }
    
    /**
     * 获取主舞台
     */
    public static Stage getPrimaryStage() {
        return primaryStage;
    }
    
    /**
     * 切换场景
     */
    public static void setScene(Scene scene) {
        if (primaryStage != null) {
            scene.getStylesheets().add(ClientApplication.class.getResource("/styles/main.css").toExternalForm());
            primaryStage.setScene(scene);
        }
    }
    
    /**
     * 显示错误对话框
     */
    public static void showError(String title, String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    /**
     * 显示信息对话框
     */
    public static void showInfo(String title, String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    @Override
    public void stop() {
        log.info("客户端正在关闭...");
        // 在这里可以添加清理代码
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
