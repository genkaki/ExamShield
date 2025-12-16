package com.genkaki.examshield.client.view;

import com.genkaki.examshield.client.ClientApplication;
import com.genkaki.examshield.client.api.ApiClient;
import com.genkaki.examshield.client.crypto.KeyStoreManager;
import com.genkaki.examshield.client.model.ApiResponse;
import com.genkaki.examshield.client.model.UserDTO;
import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 登录视图 - 现代响应式设计
 */
public class LoginView {
    
    private static final Logger log = LoggerFactory.getLogger(LoginView.class);
    
    private StackPane root;
    private TextField usernameField;
    private PasswordField passwordField;
    private TextField serverUrlField;
    private Button loginButton;
    private Label statusLabel;
    private ProgressIndicator loadingIndicator;
    
    private static final String DEFAULT_SERVER_URL = "http://localhost:8080";
    private static final String KEYSTORE_DIR = System.getProperty("user.home") + "/.examshield";
    
    public LoginView() {
        createView();
    }
    
    private void createView() {
        root = new StackPane();
        
        // 动态渐变背景
        Pane backgroundPane = createAnimatedBackground();
        
        // 主内容区 - 响应式布局
        HBox mainContent = new HBox();
        mainContent.setAlignment(Pos.CENTER);
        
        // 左侧品牌区
        VBox brandingPane = createBrandingPane();
        HBox.setHgrow(brandingPane, Priority.ALWAYS);
        
        // 右侧登录表单
        VBox formPane = createFormPane();
        HBox.setHgrow(formPane, Priority.ALWAYS);
        
        mainContent.getChildren().addAll(brandingPane, formPane);
        
        // 响应式：窄屏时隐藏品牌区
        root.widthProperty().addListener((obs, oldVal, newVal) -> {
            double width = newVal.doubleValue();
            if (width < 900) {
                brandingPane.setVisible(false);
                brandingPane.setManaged(false);
            } else {
                brandingPane.setVisible(true);
                brandingPane.setManaged(true);
            }
        });
        
        root.getChildren().addAll(backgroundPane, mainContent);
    }
    
    private Pane createAnimatedBackground() {
        Pane bgPane = new Pane();
        bgPane.setStyle("-fx-background-color: linear-gradient(to bottom right, #1a1a2e, #16213e, #0f3460);");
        
        // 添加动态浮动圆圈
        for (int i = 0; i < 8; i++) {
            Circle circle = new Circle(30 + Math.random() * 80);
            circle.setFill(Color.rgb(102, 126, 234, 0.1 + Math.random() * 0.15));
            circle.setEffect(new GaussianBlur(20));
            
            // 随机位置
            circle.setCenterX(Math.random() * 1200);
            circle.setCenterY(Math.random() * 800);
            
            // 浮动动画
            TranslateTransition tt = new TranslateTransition(Duration.seconds(8 + Math.random() * 6), circle);
            tt.setByY(-100 - Math.random() * 150);
            tt.setByX(-50 + Math.random() * 100);
            tt.setCycleCount(Animation.INDEFINITE);
            tt.setAutoReverse(true);
            tt.setInterpolator(Interpolator.EASE_BOTH);
            tt.play();
            
            // 缩放动画
            ScaleTransition st = new ScaleTransition(Duration.seconds(4 + Math.random() * 3), circle);
            st.setToX(1.2);
            st.setToY(1.2);
            st.setCycleCount(Animation.INDEFINITE);
            st.setAutoReverse(true);
            st.play();
            
            bgPane.getChildren().add(circle);
        }
        
        // 绑定大小
        bgPane.prefWidthProperty().bind(root.widthProperty());
        bgPane.prefHeightProperty().bind(root.heightProperty());
        
        return bgPane;
    }
    
    private VBox createBrandingPane() {
        VBox branding = new VBox(25);
        branding.setAlignment(Pos.CENTER);
        branding.setPadding(new Insets(60));
        branding.setMinWidth(400);
        branding.setMaxWidth(500);
        
        // Logo 动画
        StackPane logoContainer = new StackPane();
        
        Circle outerRing = new Circle(70);
        outerRing.setFill(Color.TRANSPARENT);
        outerRing.setStroke(Color.rgb(102, 126, 234, 0.6));
        outerRing.setStrokeWidth(3);
        
        Circle innerCircle = new Circle(55);
        innerCircle.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#667eea")),
                new Stop(1, Color.web("#764ba2"))));
        innerCircle.setEffect(new DropShadow(30, Color.rgb(102, 126, 234, 0.5)));
        
        Text logoIcon = new Text("📋");
        logoIcon.setFont(Font.font(45));
        
        logoContainer.getChildren().addAll(outerRing, innerCircle, logoIcon);
        
        // Logo旋转动画
        RotateTransition rt = new RotateTransition(Duration.seconds(20), outerRing);
        rt.setByAngle(360);
        rt.setCycleCount(Animation.INDEFINITE);
        rt.setInterpolator(Interpolator.LINEAR);
        rt.play();
        
        // 标题
        Text title = new Text("ExamShield");
        title.setFont(Font.font("System", FontWeight.BOLD, 42));
        title.setFill(Color.WHITE);
        
        Text subtitle = new Text("试卷安全加密流转系统");
        subtitle.setFont(Font.font("System", FontWeight.NORMAL, 18));
        subtitle.setFill(Color.rgb(255, 255, 255, 0.8));
        
        // 特性列表
        VBox features = new VBox(15);
        features.setAlignment(Pos.CENTER_LEFT);
        features.setPadding(new Insets(30, 0, 0, 0));
        
        features.getChildren().addAll(
            createFeatureItem("🔐", "端到端加密", "试卷全程加密传输与存储"),
            createFeatureItem("🛡️", "零知识架构", "服务器无法解密试卷内容"),
            createFeatureItem("📵", "防截屏保护", "客户端防止屏幕截取录制")
        );
        
        branding.getChildren().addAll(logoContainer, title, subtitle, features);
        
        return branding;
    }
    
    private HBox createFeatureItem(String icon, String title, String desc) {
        HBox item = new HBox(15);
        item.setAlignment(Pos.CENTER_LEFT);
        
        Text iconText = new Text(icon);
        iconText.setFont(Font.font(24));
        
        VBox textBox = new VBox(3);
        Text titleText = new Text(title);
        titleText.setFont(Font.font("System", FontWeight.BOLD, 14));
        titleText.setFill(Color.WHITE);
        
        Text descText = new Text(desc);
        descText.setFont(Font.font(12));
        descText.setFill(Color.rgb(255, 255, 255, 0.6));
        
        textBox.getChildren().addAll(titleText, descText);
        item.getChildren().addAll(iconText, textBox);
        
        return item;
    }
    
    private VBox createFormPane() {
        VBox formContainer = new VBox();
        formContainer.setAlignment(Pos.CENTER);
        formContainer.setMinWidth(400);
        formContainer.setMaxWidth(480);
        formContainer.setPadding(new Insets(40));
        
        // 表单卡片
        VBox formCard = new VBox(20);
        formCard.setAlignment(Pos.CENTER);
        formCard.setPadding(new Insets(45, 50, 45, 50));
        formCard.setStyle(
            "-fx-background-color: rgba(255,255,255,0.95);" +
            "-fx-background-radius: 20;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 30, 0, 0, 10);"
        );
        formCard.setMaxWidth(420);
        
        // 欢迎文字
        Label welcomeLabel = new Label("欢迎回来");
        welcomeLabel.setFont(Font.font("System", FontWeight.BOLD, 28));
        welcomeLabel.setStyle("-fx-text-fill: #1a1a2e;");
        
        Label hintLabel = new Label("登录您的账户继续使用系统");
        hintLabel.setStyle("-fx-text-fill: #718096; -fx-font-size: 13px;");
        
        // 表单字段
        VBox fieldsBox = new VBox(18);
        fieldsBox.setPadding(new Insets(25, 0, 10, 0));
        
        // 用户名
        VBox usernameBox = createStyledField("👤 用户名", "请输入用户名", false);
        usernameField = (TextField) usernameBox.getChildren().get(1);
        
        // 密码
        VBox passwordBox = createStyledField("🔑 密码", "请输入密码", true);
        passwordField = (PasswordField) passwordBox.getChildren().get(1);
        
        // 服务器 (可折叠)
        TitledPane serverPane = new TitledPane();
        serverPane.setText("⚙️ 高级设置");
        serverPane.setExpanded(false);
        serverPane.setAnimated(true);
        serverPane.setStyle("-fx-background-color: transparent;");
        
        VBox serverContent = new VBox(8);
        serverContent.setPadding(new Insets(10, 0, 5, 0));
        Label serverLabel = new Label("服务器地址");
        serverLabel.setStyle("-fx-text-fill: #4a5568; -fx-font-size: 12px;");
        serverUrlField = new TextField(DEFAULT_SERVER_URL);
        serverUrlField.setStyle(getTextFieldStyle());
        serverContent.getChildren().addAll(serverLabel, serverUrlField);
        serverPane.setContent(serverContent);
        
        fieldsBox.getChildren().addAll(usernameBox, passwordBox, serverPane);
        
        // 登录按钮
        loginButton = new Button("登  录");
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setPrefHeight(48);
        loginButton.setFont(Font.font("System", FontWeight.BOLD, 16));
        loginButton.setStyle(
            "-fx-background-color: linear-gradient(to right, #667eea, #764ba2);" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 10;" +
            "-fx-cursor: hand;"
        );
        loginButton.setOnAction(e -> handleLogin());
        
        // 悬停效果
        loginButton.setOnMouseEntered(e -> 
            loginButton.setStyle(
                "-fx-background-color: linear-gradient(to right, #5a6fd6, #6a4190);" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 10;" +
                "-fx-cursor: hand;" +
                "-fx-effect: dropshadow(gaussian, rgba(102,126,234,0.5), 15, 0, 0, 5);"
            )
        );
        loginButton.setOnMouseExited(e -> 
            loginButton.setStyle(
                "-fx-background-color: linear-gradient(to right, #667eea, #764ba2);" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 10;" +
                "-fx-cursor: hand;"
            )
        );
        
        // 状态区
        HBox statusBox = new HBox(10);
        statusBox.setAlignment(Pos.CENTER);
        loadingIndicator = new ProgressIndicator();
        loadingIndicator.setMaxSize(20, 20);
        loadingIndicator.setVisible(false);
        statusLabel = new Label();
        statusLabel.setWrapText(true);
        statusLabel.setStyle("-fx-font-size: 13px;");
        statusBox.getChildren().addAll(loadingIndicator, statusLabel);
        
        // 分隔线
        HBox dividerBox = new HBox(15);
        dividerBox.setAlignment(Pos.CENTER);
        Region leftLine = new Region();
        leftLine.setPrefHeight(1);
        leftLine.setStyle("-fx-background-color: #e1e5eb;");
        HBox.setHgrow(leftLine, Priority.ALWAYS);
        Label orLabel = new Label("或");
        orLabel.setStyle("-fx-text-fill: #95a5a6;");
        Region rightLine = new Region();
        rightLine.setPrefHeight(1);
        rightLine.setStyle("-fx-background-color: #e1e5eb;");
        HBox.setHgrow(rightLine, Priority.ALWAYS);
        dividerBox.getChildren().addAll(leftLine, orLabel, rightLine);
        
        // 注册链接
        HBox registerBox = new HBox(5);
        registerBox.setAlignment(Pos.CENTER);
        Label noAccountLabel = new Label("还没有账号？");
        noAccountLabel.setStyle("-fx-text-fill: #718096;");
        Hyperlink registerLink = new Hyperlink("立即注册");
        registerLink.setStyle("-fx-text-fill: #667eea; -fx-font-weight: bold;");
        registerLink.setOnAction(e -> navigateToRegister());
        registerBox.getChildren().addAll(noAccountLabel, registerLink);
        
        formCard.getChildren().addAll(
            welcomeLabel, hintLabel,
            fieldsBox,
            loginButton,
            statusBox,
            dividerBox,
            registerBox
        );
        
        formContainer.getChildren().add(formCard);
        
        // 回车键登录
        passwordField.setOnAction(e -> handleLogin());
        usernameField.setOnAction(e -> passwordField.requestFocus());
        
        // 入场动画
        formCard.setTranslateY(30);
        formCard.setOpacity(0);
        
        FadeTransition ft = new FadeTransition(Duration.millis(600), formCard);
        ft.setToValue(1);
        
        TranslateTransition tt = new TranslateTransition(Duration.millis(600), formCard);
        tt.setToY(0);
        tt.setInterpolator(Interpolator.EASE_OUT);
        
        ParallelTransition pt = new ParallelTransition(ft, tt);
        pt.setDelay(Duration.millis(200));
        pt.play();
        
        return formContainer;
    }
    
    private VBox createStyledField(String label, String placeholder, boolean isPassword) {
        VBox box = new VBox(8);
        
        Label fieldLabel = new Label(label);
        fieldLabel.setFont(Font.font("System", FontWeight.BOLD, 13));
        fieldLabel.setStyle("-fx-text-fill: #2c3e50;");
        
        Control field;
        if (isPassword) {
            PasswordField pf = new PasswordField();
            pf.setPromptText(placeholder);
            field = pf;
        } else {
            TextField tf = new TextField();
            tf.setPromptText(placeholder);
            field = tf;
        }
        
        field.setStyle(getTextFieldStyle());
        field.setPrefHeight(45);
        
        // 聚焦效果
        field.focusedProperty().addListener((obs, wasFocused, isFocused) -> {
            if (isFocused) {
                field.setStyle(getTextFieldStyle() + 
                    "-fx-border-color: #667eea;" +
                    "-fx-effect: dropshadow(gaussian, rgba(102,126,234,0.3), 10, 0, 0, 0);");
            } else {
                field.setStyle(getTextFieldStyle());
            }
        });
        
        box.getChildren().addAll(fieldLabel, field);
        return box;
    }
    
    private String getTextFieldStyle() {
        return "-fx-background-color: #f8f9fc;" +
               "-fx-border-color: #e1e5eb;" +
               "-fx-border-radius: 10;" +
               "-fx-background-radius: 10;" +
               "-fx-padding: 12 15;" +
               "-fx-font-size: 14px;";
    }
    
    private void navigateToRegister() {
        RegisterView registerView = new RegisterView();
        Scene scene = new Scene(registerView.getView(),
                ClientApplication.DEFAULT_WIDTH, ClientApplication.DEFAULT_HEIGHT);
        ClientApplication.setScene(scene);
    }
    
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        String serverUrl = serverUrlField.getText().trim();
        
        if (username.isEmpty()) {
            showStatus("⚠️ 请输入用户名", "error");
            shakeField(usernameField);
            return;
        }
        if (password.isEmpty()) {
            showStatus("⚠️ 请输入密码", "error");
            shakeField(passwordField);
            return;
        }
        
        loginButton.setDisable(true);
        loadingIndicator.setVisible(true);
        showStatus("正在连接服务器...", "info");
        
        new Thread(() -> {
            try {
                updateStatus("🔐 正在验证身份...");
                
                String keystorePath = KEYSTORE_DIR + "/" + username + ".p12";
                KeyStoreManager keyStoreManager = new KeyStoreManager(keystorePath, password);
                
                if (!keyStoreManager.hasKeyPair()) {
                    updateStatus("🔑 正在生成安全密钥对...");
                    log.info("为用户 {} 生成新密钥对", username);
                    keyStoreManager.generateAndStoreKeyPair();
                }
                
                updateStatus("🔍 正在查询用户信息...");
                
                ApiClient apiClient = new ApiClient(serverUrl);
                ApiResponse<UserDTO> response = apiClient.getUserByUsername(username);
                
                UserDTO user;
                if (response.isSuccess() && response.getData() != null) {
                    user = response.getData();
                    log.info("用户验证成功: {} ({})", user.getRealName(), user.getRole());
                    
                    updateStatus("🔄 正在同步密钥...");
                    
                    apiClient.setCurrentUserId(user.getUserId());
                    
                    String publicKey = com.genkaki.examshield.client.crypto.CryptoEngine.getInstance()
                            .publicKeyToBase64(keyStoreManager.getPublicKey());
                    
                    log.info("正在上传公钥，长度: {} 字符", publicKey.length());
                    var updateResult = apiClient.updatePublicKey(user.getUserId(), publicKey);
                    if (updateResult.isSuccess()) {
                        log.info("公钥上传成功");
                    } else {
                        log.warn("公钥上传失败: {}", updateResult.getMessage());
                    }
                    
                    updateStatus("✅ 登录成功！");
                    Thread.sleep(500);
                    
                    javafx.application.Platform.runLater(() -> {
                        navigateToDashboard(user, keyStoreManager, apiClient);
                    });
                    
                } else {
                    javafx.application.Platform.runLater(() -> {
                        showStatus("❌ 用户不存在，请先注册", "error");
                        loginButton.setDisable(false);
                        loadingIndicator.setVisible(false);
                    });
                }
                
            } catch (Exception e) {
                log.error("登录失败", e);
                javafx.application.Platform.runLater(() -> {
                    String msg = e.getMessage();
                    if (msg != null && msg.contains("Connection refused")) {
                        showStatus("❌ 无法连接服务器", "error");
                    } else {
                        showStatus("❌ 登录失败: " + msg, "error");
                    }
                    loginButton.setDisable(false);
                    loadingIndicator.setVisible(false);
                });
            }
        }).start();
    }
    
    private void shakeField(Control field) {
        TranslateTransition tt = new TranslateTransition(Duration.millis(50), field);
        tt.setByX(10);
        tt.setCycleCount(6);
        tt.setAutoReverse(true);
        tt.play();
    }
    
    private void updateStatus(String message) {
        javafx.application.Platform.runLater(() -> {
            statusLabel.setText(message);
            statusLabel.setStyle("-fx-text-fill: #3498db; -fx-font-size: 13px;");
        });
    }
    
    private void navigateToDashboard(UserDTO user, KeyStoreManager keyStoreManager, ApiClient apiClient) {
        DashboardView dashboardView = new DashboardView(user, keyStoreManager, apiClient);
        Scene scene = new Scene(dashboardView.getView(), 
                ClientApplication.DEFAULT_WIDTH, ClientApplication.DEFAULT_HEIGHT);
        ClientApplication.setScene(scene);
    }
    
    private void showStatus(String message, String type) {
        statusLabel.setText(message);
        switch (type) {
            case "error" -> statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 13px;");
            case "success" -> statusLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-size: 13px;");
            default -> statusLabel.setStyle("-fx-text-fill: #3498db; -fx-font-size: 13px;");
        }
    }
    
    public Pane getView() {
        return root;
    }
}
