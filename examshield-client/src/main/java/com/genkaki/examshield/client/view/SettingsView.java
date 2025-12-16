package com.genkaki.examshield.client.view;

import com.genkaki.examshield.client.ClientApplication;
import com.genkaki.examshield.client.crypto.KeyStoreManager;
import com.genkaki.examshield.client.model.UserDTO;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.util.Properties;

/**
 * 系统设置视图
 */
public class SettingsView {
    
    private static final Logger log = LoggerFactory.getLogger(SettingsView.class);
    private static final String CONFIG_FILE = System.getProperty("user.home") + "/.examshield/config.properties";
    
    private final UserDTO currentUser;
    private final KeyStoreManager keyStoreManager;
    
    private VBox root;
    private TextField serverUrlField;
    private TextField timeoutField;
    private CheckBox autoLoginCheck;
    private CheckBox antiScreenshotCheck;
    private ComboBox<String> themeCombo;
    private Label statusLabel;
    
    private Properties config;
    
    public SettingsView(UserDTO user, KeyStoreManager keyStoreManager) {
        this.currentUser = user;
        this.keyStoreManager = keyStoreManager;
        this.config = loadConfig();
        createView();
    }
    
    private void createView() {
        root = new VBox(25);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #f0f2f5;");
        
        // 标题
        Label titleLabel = new Label("⚙️ 系统设置");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 24));
        titleLabel.setStyle("-fx-text-fill: #2c3e50;");
        
        // 用户信息卡片
        VBox userCard = createUserInfoCard();
        
        // 服务器设置卡片
        VBox serverCard = createServerSettingsCard();
        
        // 安全设置卡片
        VBox securityCard = createSecuritySettingsCard();
        
        // 外观设置卡片
        VBox appearanceCard = createAppearanceCard();
        
        // 关于信息卡片
        VBox aboutCard = createAboutCard();
        
        // 操作按钮
        HBox actionBar = new HBox(15);
        actionBar.setAlignment(Pos.CENTER_RIGHT);
        actionBar.setPadding(new Insets(15, 0, 0, 0));
        
        Button saveBtn = new Button("💾 保存设置");
        saveBtn.setStyle(
            "-fx-background-color: linear-gradient(to right, #667eea, #764ba2);" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 12 30;" +
            "-fx-cursor: hand;"
        );
        saveBtn.setOnAction(e -> saveSettings());
        
        Button resetBtn = new Button("🔄 恢复默认");
        resetBtn.setStyle(
            "-fx-background-color: #95a5a6;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 12 20;" +
            "-fx-cursor: hand;"
        );
        resetBtn.setOnAction(e -> resetSettings());
        
        statusLabel = new Label();
        statusLabel.setStyle("-fx-font-size: 13px;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        actionBar.getChildren().addAll(statusLabel, spacer, resetBtn, saveBtn);
        
        // 使用滚动面板
        VBox content = new VBox(20);
        content.getChildren().addAll(userCard, serverCard, securityCard, appearanceCard, aboutCard);
        
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        
        root.getChildren().addAll(titleLabel, scrollPane, actionBar);
    }
    
    private VBox createUserInfoCard() {
        VBox card = createCard("👤 用户信息");
        
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(12);
        
        addInfoRow(grid, 0, "用户名", currentUser.getUsername());
        addInfoRow(grid, 1, "真实姓名", currentUser.getRealName());
        addInfoRow(grid, 2, "角色", getRoleDisplayName(currentUser.getRole()));
        addInfoRow(grid, 3, "部门", currentUser.getDeptName() != null ? currentUser.getDeptName() : "未设置");
        addInfoRow(grid, 4, "邮箱", currentUser.getEmail() != null ? currentUser.getEmail() : "未设置");
        
        // 密钥信息
        HBox keyBox = new HBox(15);
        keyBox.setAlignment(Pos.CENTER_LEFT);
        keyBox.setPadding(new Insets(10, 0, 0, 0));
        
        Label keyLabel = new Label("🔑 密钥状态: ");
        keyLabel.setStyle("-fx-text-fill: #4a5568;");
        
        Label keyStatus = new Label(keyStoreManager.hasKeyPair() ? "✅ 已配置" : "❌ 未配置");
        keyStatus.setStyle(keyStoreManager.hasKeyPair() ? 
            "-fx-text-fill: #27ae60; -fx-font-weight: bold;" : 
            "-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
        
        Button regenerateBtn = new Button("重新生成密钥");
        regenerateBtn.setStyle(
            "-fx-background-color: #e74c3c;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 5;" +
            "-fx-padding: 5 15;" +
            "-fx-cursor: hand;"
        );
        regenerateBtn.setOnAction(e -> regenerateKeys());
        
        keyBox.getChildren().addAll(keyLabel, keyStatus, regenerateBtn);
        
        card.getChildren().addAll(grid, keyBox);
        return card;
    }
    
    private VBox createServerSettingsCard() {
        VBox card = createCard("🌐 服务器设置");
        
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        
        // 服务器地址
        Label urlLabel = new Label("服务器地址:");
        urlLabel.setStyle("-fx-text-fill: #4a5568; -fx-font-weight: bold;");
        serverUrlField = new TextField(config.getProperty("server.url", "http://localhost:8080"));
        serverUrlField.setPrefWidth(300);
        serverUrlField.setStyle(getFieldStyle());
        
        grid.add(urlLabel, 0, 0);
        grid.add(serverUrlField, 1, 0);
        
        // 超时设置
        Label timeoutLabel = new Label("请求超时(秒):");
        timeoutLabel.setStyle("-fx-text-fill: #4a5568; -fx-font-weight: bold;");
        timeoutField = new TextField(config.getProperty("server.timeout", "30"));
        timeoutField.setPrefWidth(100);
        timeoutField.setStyle(getFieldStyle());
        
        grid.add(timeoutLabel, 0, 1);
        grid.add(timeoutField, 1, 1);
        
        // 连接测试按钮
        Button testBtn = new Button("🔗 测试连接");
        testBtn.setStyle(
            "-fx-background-color: #3498db;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 5;" +
            "-fx-padding: 8 15;" +
            "-fx-cursor: hand;"
        );
        testBtn.setOnAction(e -> testConnection());
        grid.add(testBtn, 2, 0);
        
        card.getChildren().add(grid);
        return card;
    }
    
    private VBox createSecuritySettingsCard() {
        VBox card = createCard("🔒 安全设置");
        
        VBox settingsBox = new VBox(15);
        
        // 自动登录
        autoLoginCheck = new CheckBox("记住登录状态");
        autoLoginCheck.setSelected(Boolean.parseBoolean(config.getProperty("security.autoLogin", "false")));
        autoLoginCheck.setStyle("-fx-font-size: 14px;");
        
        Label autoLoginHint = new Label("下次启动时自动使用上次的凭据登录");
        autoLoginHint.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 12px;");
        autoLoginHint.setPadding(new Insets(0, 0, 0, 25));
        
        // 防截屏
        antiScreenshotCheck = new CheckBox("启用防截屏保护");
        antiScreenshotCheck.setSelected(Boolean.parseBoolean(config.getProperty("security.antiScreenshot", "true")));
        antiScreenshotCheck.setStyle("-fx-font-size: 14px;");
        
        Label antiScreenshotHint = new Label("阻止屏幕截图和录屏软件捕获窗口内容");
        antiScreenshotHint.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 12px;");
        antiScreenshotHint.setPadding(new Insets(0, 0, 0, 25));
        
        settingsBox.getChildren().addAll(
            autoLoginCheck, autoLoginHint,
            antiScreenshotCheck, antiScreenshotHint
        );
        
        card.getChildren().add(settingsBox);
        return card;
    }
    
    private VBox createAppearanceCard() {
        VBox card = createCard("🎨 外观设置");
        
        HBox themeBox = new HBox(15);
        themeBox.setAlignment(Pos.CENTER_LEFT);
        
        Label themeLabel = new Label("主题模式:");
        themeLabel.setStyle("-fx-text-fill: #4a5568; -fx-font-weight: bold;");
        
        themeCombo = new ComboBox<>();
        themeCombo.getItems().addAll("☀️ 浅色主题", "🌙 深色主题", "🖥️ 跟随系统");
        themeCombo.setValue(config.getProperty("appearance.theme", "☀️ 浅色主题"));
        themeCombo.setStyle("-fx-background-radius: 8;");
        
        themeBox.getChildren().addAll(themeLabel, themeCombo);
        
        Label themeHint = new Label("深色主题功能即将上线");
        themeHint.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 12px; -fx-font-style: italic;");
        
        card.getChildren().addAll(themeBox, themeHint);
        return card;
    }
    
    private VBox createAboutCard() {
        VBox card = createCard("ℹ️ 关于");
        
        VBox infoBox = new VBox(8);
        
        Label appName = new Label("ExamShield - 试卷安全加密流转系统");
        appName.setFont(Font.font("System", FontWeight.BOLD, 16));
        appName.setStyle("-fx-text-fill: #2c3e50;");
        
        Label version = new Label("版本: 1.0.0-SNAPSHOT");
        version.setStyle("-fx-text-fill: #718096;");
        
        Label copyright = new Label("© 2024 Genkaki. All rights reserved.");
        copyright.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 12px;");
        
        Hyperlink githubLink = new Hyperlink("📦 项目主页");
        githubLink.setStyle("-fx-text-fill: #667eea;");
        
        infoBox.getChildren().addAll(appName, version, copyright, githubLink);
        
        card.getChildren().add(infoBox);
        return card;
    }
    
    private VBox createCard(String title) {
        VBox card = new VBox(15);
        card.setPadding(new Insets(20));
        card.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 10, 0, 0, 2);"
        );
        
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        titleLabel.setStyle("-fx-text-fill: #2c3e50;");
        
        Separator separator = new Separator();
        separator.setStyle("-fx-background-color: #e1e5eb;");
        
        card.getChildren().addAll(titleLabel, separator);
        return card;
    }
    
    private void addInfoRow(GridPane grid, int row, String label, String value) {
        Label lblLabel = new Label(label + ":");
        lblLabel.setStyle("-fx-text-fill: #718096;");
        Label valLabel = new Label(value);
        valLabel.setStyle("-fx-text-fill: #2c3e50; -fx-font-weight: bold;");
        grid.add(lblLabel, 0, row);
        grid.add(valLabel, 1, row);
    }
    
    private String getFieldStyle() {
        return "-fx-background-color: #f8f9fc;" +
               "-fx-border-color: #e1e5eb;" +
               "-fx-border-radius: 8;" +
               "-fx-background-radius: 8;" +
               "-fx-padding: 10 12;";
    }
    
    private Properties loadConfig() {
        Properties props = new Properties();
        File configFile = new File(CONFIG_FILE);
        if (configFile.exists()) {
            try (FileInputStream fis = new FileInputStream(configFile)) {
                props.load(fis);
            } catch (IOException e) {
                log.warn("加载配置失败", e);
            }
        }
        return props;
    }
    
    private void saveSettings() {
        try {
            config.setProperty("server.url", serverUrlField.getText().trim());
            config.setProperty("server.timeout", timeoutField.getText().trim());
            config.setProperty("security.autoLogin", String.valueOf(autoLoginCheck.isSelected()));
            config.setProperty("security.antiScreenshot", String.valueOf(antiScreenshotCheck.isSelected()));
            config.setProperty("appearance.theme", themeCombo.getValue());
            
            File configFile = new File(CONFIG_FILE);
            configFile.getParentFile().mkdirs();
            
            try (FileOutputStream fos = new FileOutputStream(configFile)) {
                config.store(fos, "ExamShield Client Configuration");
            }
            
            showStatus("✅ 设置已保存", "success");
            log.info("设置已保存");
        } catch (IOException e) {
            log.error("保存设置失败", e);
            showStatus("❌ 保存失败: " + e.getMessage(), "error");
        }
    }
    
    private void resetSettings() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("确认重置");
        alert.setHeaderText("确定要恢复默认设置吗?");
        alert.setContentText("所有自定义设置将被重置为默认值");
        
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                serverUrlField.setText("http://localhost:8080");
                timeoutField.setText("30");
                autoLoginCheck.setSelected(false);
                antiScreenshotCheck.setSelected(true);
                themeCombo.setValue("☀️ 浅色主题");
                showStatus("✅ 已恢复默认设置", "info");
            }
        });
    }
    
    private void testConnection() {
        showStatus("🔗 正在测试连接...", "info");
        
        new Thread(() -> {
            try {
                String url = serverUrlField.getText().trim();
                java.net.HttpURLConnection conn = (java.net.HttpURLConnection) 
                    new java.net.URL(url + "/actuator/health").openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(5000);
                int code = conn.getResponseCode();
                
                javafx.application.Platform.runLater(() -> {
                    if (code == 200) {
                        showStatus("✅ 服务器连接正常", "success");
                    } else {
                        showStatus("⚠️ 服务器响应异常: " + code, "error");
                    }
                });
            } catch (Exception e) {
                javafx.application.Platform.runLater(() -> 
                    showStatus("❌ 连接失败: " + e.getMessage(), "error")
                );
            }
        }).start();
    }
    
    private void regenerateKeys() {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("警告");
        alert.setHeaderText("确定要重新生成密钥对吗?");
        alert.setContentText("重新生成后，您将无法解密之前收到的加密试卷！此操作不可撤销。");
        
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    keyStoreManager.generateAndStoreKeyPair();
                    showStatus("✅ 密钥对已重新生成", "success");
                } catch (Exception e) {
                    showStatus("❌ 生成失败: " + e.getMessage(), "error");
                }
            }
        });
    }
    
    private void showStatus(String message, String type) {
        statusLabel.setText(message);
        switch (type) {
            case "error" -> statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 13px;");
            case "success" -> statusLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-size: 13px;");
            default -> statusLabel.setStyle("-fx-text-fill: #3498db; -fx-font-size: 13px;");
        }
    }
    
    private String getRoleDisplayName(String role) {
        return switch (role) {
            case "TEACHER" -> "👨‍🏫 教师";
            case "HEAD" -> "👔 系主任";
            case "DEAN" -> "🎓 院长";
            case "ADMIN" -> "🔧 管理员";
            default -> role;
        };
    }
    
    public Pane getView() {
        return root;
    }
}
