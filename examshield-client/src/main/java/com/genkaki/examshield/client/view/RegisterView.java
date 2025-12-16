package com.genkaki.examshield.client.view;

import com.genkaki.examshield.client.ClientApplication;
import com.genkaki.examshield.client.api.ApiClient;
import com.genkaki.examshield.client.crypto.CryptoEngine;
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
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.util.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 注册视图 - 现代响应式设计
 */
public class RegisterView {
    
    private static final Logger log = LoggerFactory.getLogger(RegisterView.class);
    
    private StackPane root;
    private TextField usernameField;
    private PasswordField passwordField;
    private PasswordField confirmPasswordField;
    private TextField realNameField;
    private TextField emailField;
    private TextField deptNameField;
    private ComboBox<String> roleComboBox;
    private TextField serverUrlField;
    private Button registerButton;
    private Label statusLabel;
    private ProgressIndicator loadingIndicator;
    
    private static final String DEFAULT_SERVER_URL = "http://localhost:8080";
    private static final String KEYSTORE_DIR = System.getProperty("user.home") + "/.examshield";
    
    public RegisterView() {
        createView();
    }
    
    private void createView() {
        root = new StackPane();
        
        // 动态背景
        Pane bgPane = createAnimatedBackground();
        
        // 主内容
        HBox mainContent = new HBox();
        mainContent.setAlignment(Pos.CENTER);
        
        // 左侧品牌区
        VBox brandingPane = createBrandingPane();
        HBox.setHgrow(brandingPane, Priority.ALWAYS);
        
        // 右侧注册表单
        ScrollPane formPane = createFormPane();
        HBox.setHgrow(formPane, Priority.ALWAYS);
        
        mainContent.getChildren().addAll(brandingPane, formPane);
        
        // 响应式
        root.widthProperty().addListener((obs, oldVal, newVal) -> {
            double width = newVal.doubleValue();
            brandingPane.setVisible(width >= 900);
            brandingPane.setManaged(width >= 900);
        });
        
        root.getChildren().addAll(bgPane, mainContent);
    }
    
    private Pane createAnimatedBackground() {
        Pane bgPane = new Pane();
        bgPane.setStyle("-fx-background-color: linear-gradient(to bottom right, #0f3460, #16213e, #1a1a2e);");
        
        for (int i = 0; i < 6; i++) {
            Circle circle = new Circle(40 + Math.random() * 60);
            circle.setFill(Color.rgb(118, 75, 162, 0.1 + Math.random() * 0.1));
            circle.setEffect(new GaussianBlur(25));
            circle.setCenterX(Math.random() * 1200);
            circle.setCenterY(Math.random() * 800);
            
            TranslateTransition tt = new TranslateTransition(Duration.seconds(10 + Math.random() * 5), circle);
            tt.setByY(-80 - Math.random() * 120);
            tt.setByX(-40 + Math.random() * 80);
            tt.setCycleCount(Animation.INDEFINITE);
            tt.setAutoReverse(true);
            tt.play();
            
            bgPane.getChildren().add(circle);
        }
        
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
        
        // Logo
        StackPane logoContainer = new StackPane();
        Circle innerCircle = new Circle(50);
        innerCircle.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#764ba2")),
                new Stop(1, Color.web("#667eea"))));
        innerCircle.setEffect(new DropShadow(25, Color.rgb(118, 75, 162, 0.5)));
        
        Text logoIcon = new Text("📝");
        logoIcon.setFont(Font.font(38));
        logoContainer.getChildren().addAll(innerCircle, logoIcon);
        
        Text title = new Text("加入 ExamShield");
        title.setFont(Font.font("System", FontWeight.BOLD, 36));
        title.setFill(Color.WHITE);
        
        Text subtitle = new Text("创建您的安全账户");
        subtitle.setFont(Font.font(16));
        subtitle.setFill(Color.rgb(255, 255, 255, 0.7));
        
        VBox steps = new VBox(12);
        steps.setAlignment(Pos.CENTER_LEFT);
        steps.setPadding(new Insets(30, 0, 0, 0));
        
        steps.getChildren().addAll(
            createStepItem("1", "填写基本信息"),
            createStepItem("2", "系统自动生成密钥对"),
            createStepItem("3", "开始安全使用")
        );
        
        branding.getChildren().addAll(logoContainer, title, subtitle, steps);
        return branding;
    }
    
    private HBox createStepItem(String number, String text) {
        HBox item = new HBox(15);
        item.setAlignment(Pos.CENTER_LEFT);
        
        StackPane numPane = new StackPane();
        Circle numCircle = new Circle(15);
        numCircle.setFill(Color.rgb(255, 255, 255, 0.2));
        Text numText = new Text(number);
        numText.setFill(Color.WHITE);
        numText.setFont(Font.font("System", FontWeight.BOLD, 12));
        numPane.getChildren().addAll(numCircle, numText);
        
        Text stepText = new Text(text);
        stepText.setFill(Color.rgb(255, 255, 255, 0.8));
        stepText.setFont(Font.font(14));
        
        item.getChildren().addAll(numPane, stepText);
        return item;
    }
    
    private ScrollPane createFormPane() {
        VBox formContainer = new VBox();
        formContainer.setAlignment(Pos.CENTER);
        formContainer.setMinWidth(450);
        formContainer.setMaxWidth(520);
        formContainer.setPadding(new Insets(30));
        
        // 表单卡片
        VBox formCard = new VBox(16);
        formCard.setAlignment(Pos.CENTER_LEFT);
        formCard.setPadding(new Insets(35, 40, 35, 40));
        formCard.setStyle(
            "-fx-background-color: rgba(255,255,255,0.95);" +
            "-fx-background-radius: 20;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.25), 25, 0, 0, 8);"
        );
        formCard.setMaxWidth(480);
        
        // 标题
        Label titleLabel = new Label("创建新账户");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 24));
        titleLabel.setStyle("-fx-text-fill: #1a1a2e;");
        
        // 表单区
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(14);
        grid.setPadding(new Insets(15, 0, 10, 0));
        
        // Row 0: 用户名 + 真实姓名
        VBox usernameBox = createCompactField("用户名 *", "登录用户名");
        usernameField = (TextField) usernameBox.getChildren().get(1);
        VBox realNameBox = createCompactField("真实姓名 *", "您的姓名");
        realNameField = (TextField) realNameBox.getChildren().get(1);
        
        grid.add(usernameBox, 0, 0);
        grid.add(realNameBox, 1, 0);
        GridPane.setHgrow(usernameBox, Priority.ALWAYS);
        GridPane.setHgrow(realNameBox, Priority.ALWAYS);
        
        // Row 1: 密码 + 确认密码
        VBox pwdBox = createCompactField("密码 *", "至少4位", true);
        passwordField = (PasswordField) pwdBox.getChildren().get(1);
        VBox confirmBox = createCompactField("确认密码 *", "再次输入", true);
        confirmPasswordField = (PasswordField) confirmBox.getChildren().get(1);
        
        grid.add(pwdBox, 0, 1);
        grid.add(confirmBox, 1, 1);
        GridPane.setHgrow(pwdBox, Priority.ALWAYS);
        GridPane.setHgrow(confirmBox, Priority.ALWAYS);
        
        // Row 2: 角色 + 系部
        VBox roleBox = new VBox(6);
        Label roleLabel = new Label("角色 *");
        roleLabel.setStyle("-fx-text-fill: #4a5568; -fx-font-size: 12px; -fx-font-weight: bold;");
        roleComboBox = new ComboBox<>();
        roleComboBox.getItems().addAll("👨‍🏫 教师", "👔 系主任", "🎓 院长");
        roleComboBox.setValue("👨‍🏫 教师");
        roleComboBox.setMaxWidth(Double.MAX_VALUE);
        roleComboBox.setStyle(getFieldStyle());
        roleBox.getChildren().addAll(roleLabel, roleComboBox);
        
        VBox deptBox = createCompactField("系部名称", "选填");
        deptNameField = (TextField) deptBox.getChildren().get(1);
        
        grid.add(roleBox, 0, 2);
        grid.add(deptBox, 1, 2);
        GridPane.setHgrow(roleBox, Priority.ALWAYS);
        GridPane.setHgrow(deptBox, Priority.ALWAYS);
        
        // Row 3: 邮箱(全宽)
        VBox emailBox = createCompactField("邮箱", "your@email.com（选填）");
        emailField = (TextField) emailBox.getChildren().get(1);
        grid.add(emailBox, 0, 3, 2, 1);
        
        // 高级设置
        TitledPane serverPane = new TitledPane();
        serverPane.setText("⚙️ 服务器设置");
        serverPane.setExpanded(false);
        serverPane.setStyle("-fx-background-color: transparent;");
        VBox serverContent = new VBox(5);
        serverContent.setPadding(new Insets(8, 0, 0, 0));
        serverUrlField = new TextField(DEFAULT_SERVER_URL);
        serverUrlField.setStyle(getFieldStyle());
        serverContent.getChildren().add(serverUrlField);
        serverPane.setContent(serverContent);
        
        // 注册按钮
        registerButton = new Button("🚀 立即注册");
        registerButton.setMaxWidth(Double.MAX_VALUE);
        registerButton.setPrefHeight(45);
        registerButton.setFont(Font.font("System", FontWeight.BOLD, 15));
        registerButton.setStyle(
            "-fx-background-color: linear-gradient(to right, #764ba2, #667eea);" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 10;" +
            "-fx-cursor: hand;"
        );
        registerButton.setOnAction(e -> handleRegister());
        
        registerButton.setOnMouseEntered(e -> registerButton.setStyle(
            "-fx-background-color: linear-gradient(to right, #6a4190, #5a6fd6);" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 10;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian, rgba(118,75,162,0.5), 15, 0, 0, 5);"
        ));
        registerButton.setOnMouseExited(e -> registerButton.setStyle(
            "-fx-background-color: linear-gradient(to right, #764ba2, #667eea);" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 10;" +
            "-fx-cursor: hand;"
        ));
        
        // 状态
        HBox statusBox = new HBox(10);
        statusBox.setAlignment(Pos.CENTER);
        loadingIndicator = new ProgressIndicator();
        loadingIndicator.setMaxSize(18, 18);
        loadingIndicator.setVisible(false);
        statusLabel = new Label();
        statusLabel.setWrapText(true);
        statusBox.getChildren().addAll(loadingIndicator, statusLabel);
        
        // 返回登录
        HBox backBox = new HBox(5);
        backBox.setAlignment(Pos.CENTER);
        Label hasLabel = new Label("已有账号？");
        hasLabel.setStyle("-fx-text-fill: #718096;");
        Hyperlink backLink = new Hyperlink("返回登录");
        backLink.setStyle("-fx-text-fill: #667eea; -fx-font-weight: bold;");
        backLink.setOnAction(e -> navigateToLogin());
        backBox.getChildren().addAll(hasLabel, backLink);
        
        formCard.getChildren().addAll(
            titleLabel,
            grid,
            serverPane,
            new Region() {{ setMinHeight(5); }},
            registerButton,
            statusBox,
            backBox
        );
        
        formContainer.getChildren().add(formCard);
        
        // 入场动画
        formCard.setTranslateY(25);
        formCard.setOpacity(0);
        FadeTransition ft = new FadeTransition(Duration.millis(500), formCard);
        ft.setToValue(1);
        TranslateTransition tt = new TranslateTransition(Duration.millis(500), formCard);
        tt.setToY(0);
        tt.setInterpolator(Interpolator.EASE_OUT);
        new ParallelTransition(ft, tt).play();
        
        ScrollPane scrollPane = new ScrollPane(formContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        return scrollPane;
    }
    
    private VBox createCompactField(String label, String placeholder) {
        return createCompactField(label, placeholder, false);
    }
    
    private VBox createCompactField(String label, String placeholder, boolean isPassword) {
        VBox box = new VBox(6);
        Label lbl = new Label(label);
        lbl.setStyle("-fx-text-fill: #4a5568; -fx-font-size: 12px; -fx-font-weight: bold;");
        
        Control field = isPassword ? new PasswordField() : new TextField();
        if (field instanceof TextField tf) tf.setPromptText(placeholder);
        if (field instanceof PasswordField pf) pf.setPromptText(placeholder);
        field.setStyle(getFieldStyle());
        field.setPrefHeight(40);
        
        box.getChildren().addAll(lbl, field);
        return box;
    }
    
    private String getFieldStyle() {
        return "-fx-background-color: #f8f9fc;" +
               "-fx-border-color: #e1e5eb;" +
               "-fx-border-radius: 8;" +
               "-fx-background-radius: 8;" +
               "-fx-padding: 10 12;" +
               "-fx-font-size: 13px;";
    }
    
    private void handleRegister() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        String realName = realNameField.getText().trim();
        String roleDisplay = roleComboBox.getValue();
        String deptName = deptNameField.getText().trim();
        String email = emailField.getText().trim();
        String serverUrl = serverUrlField.getText().trim();
        
        if (username.isEmpty() || username.length() < 3) {
            showStatus("⚠️ 用户名至少3个字符", "error");
            return;
        }
        if (password.isEmpty() || password.length() < 4) {
            showStatus("⚠️ 密码至少4位", "error");
            return;
        }
        if (!password.equals(confirmPassword)) {
            showStatus("⚠️ 两次密码不一致", "error");
            return;
        }
        if (realName.isEmpty()) {
            showStatus("⚠️ 请输入真实姓名", "error");
            return;
        }
        
        String role = switch (roleDisplay) {
            case "👔 系主任" -> "HEAD";
            case "🎓 院长" -> "DEAN";
            default -> "TEACHER";
        };
        
        registerButton.setDisable(true);
        loadingIndicator.setVisible(true);
        showStatus("🔑 正在生成密钥对...", "info");
        
        new Thread(() -> {
            try {
                String keystorePath = KEYSTORE_DIR + "/" + username + ".p12";
                KeyStoreManager keyStoreManager = new KeyStoreManager(keystorePath, password);
                
                if (!keyStoreManager.hasKeyPair()) {
                    keyStoreManager.generateAndStoreKeyPair();
                }
                
                updateStatus("📡 正在连接服务器...");
                
                String publicKey = CryptoEngine.getInstance()
                        .publicKeyToBase64(keyStoreManager.getPublicKey());
                
                ApiClient apiClient = new ApiClient(serverUrl);
                
                UserDTO newUser = UserDTO.builder()
                        .username(username)
                        .password(password)
                        .role(role)
                        .realName(realName)
                        .deptName(deptName)
                        .email(email)
                        .publicKey(publicKey)
                        .build();
                
                updateStatus("📝 正在创建账户...");
                ApiResponse<UserDTO> response = apiClient.createUser(newUser);
                
                if (response.isSuccess()) {
                    javafx.application.Platform.runLater(() -> {
                        loadingIndicator.setVisible(false);
                        showStatus("✅ 注册成功！即将跳转...", "success");
                        
                        new Thread(() -> {
                            try { Thread.sleep(1200); } catch (InterruptedException ignored) {}
                            javafx.application.Platform.runLater(this::navigateToLogin);
                        }).start();
                    });
                } else {
                    javafx.application.Platform.runLater(() -> {
                        showStatus("❌ " + response.getMessage(), "error");
                        registerButton.setDisable(false);
                        loadingIndicator.setVisible(false);
                    });
                }
                
            } catch (Exception e) {
                log.error("注册失败", e);
                javafx.application.Platform.runLater(() -> {
                    String msg = e.getMessage();
                    if (msg != null && msg.contains("Connection refused")) {
                        showStatus("❌ 无法连接服务器", "error");
                    } else {
                        showStatus("❌ 注册失败: " + msg, "error");
                    }
                    registerButton.setDisable(false);
                    loadingIndicator.setVisible(false);
                });
            }
        }).start();
    }
    
    private void updateStatus(String message) {
        javafx.application.Platform.runLater(() -> {
            statusLabel.setText(message);
            statusLabel.setStyle("-fx-text-fill: #3498db; -fx-font-size: 12px;");
        });
    }
    
    private void navigateToLogin() {
        LoginView loginView = new LoginView();
        Scene scene = new Scene(loginView.getView(),
                ClientApplication.DEFAULT_WIDTH, ClientApplication.DEFAULT_HEIGHT);
        ClientApplication.setScene(scene);
    }
    
    private void showStatus(String message, String type) {
        statusLabel.setText(message);
        switch (type) {
            case "error" -> statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 12px;");
            case "success" -> statusLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-size: 12px;");
            default -> statusLabel.setStyle("-fx-text-fill: #3498db; -fx-font-size: 12px;");
        }
    }
    
    public Pane getView() {
        return root;
    }
}
