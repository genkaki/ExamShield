package com.genkaki.examshield.client.view;

import com.genkaki.examshield.client.api.ApiClient;
import com.genkaki.examshield.client.crypto.CryptoEngine;
import com.genkaki.examshield.client.crypto.KeyStoreManager;
import com.genkaki.examshield.client.model.ApiResponse;
import com.genkaki.examshield.client.model.PaperDTO;
import com.genkaki.examshield.client.model.SecurePacket;
import com.genkaki.examshield.client.model.UserDTO;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.SecretKey;
import java.io.File;
import java.nio.file.Files;
import java.security.PublicKey;
import java.util.Base64;

/**
 * 试卷提交视图 - 教师上传加密试卷
 */
public class SubmitPaperView {
    
    private static final Logger log = LoggerFactory.getLogger(SubmitPaperView.class);
    
    private final UserDTO currentUser;
    private final KeyStoreManager keyStoreManager;
    private final ApiClient apiClient;
    private final Runnable onSuccess;
    
    private VBox root;
    private TextField titleField;
    private TextArea descriptionArea;
    private ComboBox<UserDTO> receiverCombo;
    private Label fileLabel;
    private Button selectFileButton;
    private Button submitButton;
    private ProgressIndicator progressIndicator;
    private Label statusLabel;
    
    private File selectedFile;
    
    public SubmitPaperView(UserDTO user, KeyStoreManager keyStoreManager, ApiClient apiClient, Runnable onSuccess) {
        this.currentUser = user;
        this.keyStoreManager = keyStoreManager;
        this.apiClient = apiClient;
        this.onSuccess = onSuccess;
        createView();
    }
    
    private void createView() {
        root = new VBox(20);
        root.setAlignment(Pos.TOP_CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #f0f2f5;");
        
        // 标题
        HBox headerBox = new HBox(15);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        
        Circle iconCircle = new Circle(25);
        iconCircle.setFill(Color.web("#667eea"));
        Text iconText = new Text("📄");
        iconText.setFont(Font.font(20));
        StackPane iconPane = new StackPane(iconCircle, iconText);
        
        VBox titleBox = new VBox(3);
        Label titleLabel = new Label("提交新试卷");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 22));
        titleLabel.setStyle("-fx-text-fill: #2c3e50;");
        Label hintLabel = new Label("选择PDF文件，系统将自动加密后提交");
        hintLabel.setStyle("-fx-text-fill: #718096; -fx-font-size: 13px;");
        titleBox.getChildren().addAll(titleLabel, hintLabel);
        
        headerBox.getChildren().addAll(iconPane, titleBox);
        
        // 表单卡片
        VBox formCard = new VBox(18);
        formCard.setPadding(new Insets(30));
        formCard.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 10, 0, 0, 2);"
        );
        
        // 试卷标题
        VBox titleFieldBox = createFieldBox("试卷标题 *", "例如：2024年春季期末考试A卷");
        titleField = (TextField) titleFieldBox.getChildren().get(1);
        
        // 试卷描述
        VBox descBox = new VBox(8);
        Label descLabel = new Label("试卷描述");
        descLabel.setStyle("-fx-text-fill: #4a5568; -fx-font-weight: bold;");
        descriptionArea = new TextArea();
        descriptionArea.setPromptText("可选：添加试卷说明、注意事项等");
        descriptionArea.setPrefRowCount(3);
        descriptionArea.setStyle(
            "-fx-background-color: #f8f9fc;" +
            "-fx-border-color: #e1e5eb;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;"
        );
        descBox.getChildren().addAll(descLabel, descriptionArea);
        
        // 接收人选择
        VBox receiverBox = createReceiverBox();
        
        // 文件选择区
        VBox fileBox = new VBox(10);
        Label fileBoxLabel = new Label("选择试卷文件 *");
        fileBoxLabel.setStyle("-fx-text-fill: #4a5568; -fx-font-weight: bold;");
        
        HBox fileSelectBox = new HBox(15);
        fileSelectBox.setAlignment(Pos.CENTER_LEFT);
        fileSelectBox.setPadding(new Insets(20));
        fileSelectBox.setStyle(
            "-fx-background-color: #f8f9fc;" +
            "-fx-border-color: #e1e5eb;" +
            "-fx-border-radius: 10;" +
            "-fx-border-style: dashed;"
        );
        
        VBox fileInfoBox = new VBox(5);
        fileLabel = new Label("📁 未选择文件");
        fileLabel.setStyle("-fx-text-fill: #718096;");
        Label fileHint = new Label("支持 PDF 格式");
        fileHint.setStyle("-fx-text-fill: #a0aec0; -fx-font-size: 11px;");
        fileInfoBox.getChildren().addAll(fileLabel, fileHint);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        selectFileButton = new Button("选择文件");
        selectFileButton.setStyle(
            "-fx-background-color: #667eea;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 6;" +
            "-fx-padding: 8 20;" +
            "-fx-cursor: hand;"
        );
        selectFileButton.setOnAction(e -> selectFile());
        
        fileSelectBox.getChildren().addAll(fileInfoBox, spacer, selectFileButton);
        fileBox.getChildren().addAll(fileBoxLabel, fileSelectBox);
        
        // 提交按钮
        HBox actionBox = new HBox(15);
        actionBox.setAlignment(Pos.CENTER_RIGHT);
        actionBox.setPadding(new Insets(10, 0, 0, 0));
        
        progressIndicator = new ProgressIndicator();
        progressIndicator.setMaxSize(24, 24);
        progressIndicator.setVisible(false);
        
        statusLabel = new Label();
        statusLabel.setStyle("-fx-font-size: 13px;");
        
        submitButton = new Button("🔐 加密并提交");
        submitButton.setStyle(
            "-fx-background-color: linear-gradient(to right, #667eea, #764ba2);" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 14px;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 12 30;" +
            "-fx-cursor: hand;"
        );
        submitButton.setOnAction(e -> submitPaper());
        
        actionBox.getChildren().addAll(progressIndicator, statusLabel, submitButton);
        
        formCard.getChildren().addAll(titleFieldBox, descBox, receiverBox, fileBox, actionBox);
        
        // 安全提示
        HBox securityHint = new HBox(10);
        securityHint.setAlignment(Pos.CENTER);
        securityHint.setPadding(new Insets(15, 0, 0, 0));
        Label lockIcon = new Label("🔒");
        Label securityText = new Label("试卷将使用 AES-256 加密，密钥由接收人公钥保护");
        securityText.setStyle("-fx-text-fill: #718096; -fx-font-size: 12px;");
        securityHint.getChildren().addAll(lockIcon, securityText);
        
        root.getChildren().addAll(headerBox, formCard, securityHint);
    }
    
    private VBox createFieldBox(String label, String placeholder) {
        VBox box = new VBox(8);
        Label lbl = new Label(label);
        lbl.setStyle("-fx-text-fill: #4a5568; -fx-font-weight: bold;");
        TextField field = new TextField();
        field.setPromptText(placeholder);
        field.setStyle(
            "-fx-background-color: #f8f9fc;" +
            "-fx-border-color: #e1e5eb;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 12 15;"
        );
        box.getChildren().addAll(lbl, field);
        return box;
    }
    
    private VBox createReceiverBox() {
        VBox box = new VBox(8);
        Label lbl = new Label("选择接收人 *");
        lbl.setStyle("-fx-text-fill: #4a5568; -fx-font-weight: bold;");
        
        receiverCombo = new ComboBox<>();
        receiverCombo.setPromptText("请选择接收人（系主任或院长）");
        receiverCombo.setMaxWidth(Double.MAX_VALUE);
        receiverCombo.setStyle(
            "-fx-background-color: #f8f9fc;" +
            "-fx-border-color: #e1e5eb;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;"
        );
        
        // 自定义显示格式
        receiverCombo.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(UserDTO user, boolean empty) {
                super.updateItem(user, empty);
                if (empty || user == null) {
                    setText(null);
                } else {
                    setText(getRoleIcon(user.getRole()) + " " + user.getRealName() + 
                           " (" + user.getUsername() + ") - " + getRoleName(user.getRole()));
                }
            }
        });
        
        receiverCombo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(UserDTO user, boolean empty) {
                super.updateItem(user, empty);
                if (empty || user == null) {
                    setText("请选择接收人");
                } else {
                    setText(getRoleIcon(user.getRole()) + " " + user.getRealName());
                }
            }
        });
        
        // 加载候选人
        loadReceiverCandidates();
        
        box.getChildren().addAll(lbl, receiverCombo);
        return box;
    }
    
    private void loadReceiverCandidates() {
        new Thread(() -> {
            try {
                var candidates = apiClient.getReceiverCandidates();
                javafx.application.Platform.runLater(() -> {
                    receiverCombo.getItems().clear();
                    receiverCombo.getItems().addAll(candidates);
                    if (!candidates.isEmpty()) {
                        receiverCombo.setPromptText("已加载 " + candidates.size() + " 个可选接收人");
                    } else {
                        receiverCombo.setPromptText("暂无可选接收人");
                    }
                });
            } catch (Exception e) {
                log.error("加载接收人失败", e);
                javafx.application.Platform.runLater(() -> 
                    receiverCombo.setPromptText("加载失败，请检查网络")
                );
            }
        }).start();
    }
    
    private String getRoleIcon(String role) {
        return switch (role) {
            case "HEAD" -> "👔";
            case "DEAN" -> "🎓";
            default -> "👤";
        };
    }
    
    private String getRoleName(String role) {
        return switch (role) {
            case "HEAD" -> "系主任";
            case "DEAN" -> "院长";
            default -> role;
        };
    }
    
    private void selectFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("选择试卷文件");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("PDF 文件", "*.pdf"),
            new FileChooser.ExtensionFilter("所有文件", "*.*")
        );
        
        Stage stage = (Stage) root.getScene().getWindow();
        File file = fileChooser.showOpenDialog(stage);
        
        if (file != null) {
            selectedFile = file;
            fileLabel.setText("📄 " + file.getName() + " (" + formatFileSize(file.length()) + ")");
            fileLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
        }
    }
    
    private String formatFileSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        return String.format("%.1f MB", bytes / (1024.0 * 1024.0));
    }
    
    private void submitPaper() {
        // 验证输入
        String title = titleField.getText().trim();
        UserDTO selectedReceiver = receiverCombo.getValue();
        
        if (title.isEmpty()) {
            showStatus("⚠️ 请输入试卷标题", "error");
            return;
        }
        if (selectedReceiver == null) {
            showStatus("⚠️ 请选择接收人", "error");
            return;
        }
        if (selectedFile == null) {
            showStatus("⚠️ 请选择试卷文件", "error");
            return;
        }
        
        String receiverId = selectedReceiver.getUserId();
        
        submitButton.setDisable(true);
        progressIndicator.setVisible(true);
        showStatus("📖 正在读取文件...", "info");
        
        new Thread(() -> {
            try {
                // 1. 读取文件
                byte[] fileData = Files.readAllBytes(selectedFile.toPath());
                log.info("文件读取完成: {} bytes", fileData.length);
                
                updateStatus("🔑 正在获取接收人公钥...");
                
                // 2. 获取接收人公钥
                ApiResponse<String> pubKeyResponse = apiClient.getPublicKey(receiverId);
                log.debug("公钥响应: success={}, message长度={}, data={}", 
                    pubKeyResponse.isSuccess(), 
                    pubKeyResponse.getMessage() != null ? pubKeyResponse.getMessage().length() : 0,
                    pubKeyResponse.getData() != null ? "有值" : "NULL");
                
                if (!pubKeyResponse.isSuccess()) {
                    throw new RuntimeException("获取公钥失败: " + pubKeyResponse.getMessage());
                }
                
                // 由于Jackson反序列化String类型的问题，公钥可能在data或message字段
                String receiverPubKeyBase64 = pubKeyResponse.getData();
                if ((receiverPubKeyBase64 == null || receiverPubKeyBase64.trim().isEmpty()) 
                        && pubKeyResponse.getMessage() != null 
                        && pubKeyResponse.getMessage().startsWith("MII")) {
                    // 公钥被错误地放在了message字段
                    receiverPubKeyBase64 = pubKeyResponse.getMessage();
                    log.debug("从message字段获取公钥");
                }
                
                if (receiverPubKeyBase64 == null || receiverPubKeyBase64.trim().isEmpty()) {
                    log.error("接收人公钥为空！用户ID: {}", receiverId);
                    throw new RuntimeException("接收人 " + selectedReceiver.getRealName() + 
                        " 尚未配置公钥。请让其先登录一次客户端以生成密钥。");
                }
                
                PublicKey receiverPubKey = CryptoEngine.getInstance()
                        .base64ToPublicKey(receiverPubKeyBase64);
                
                updateStatus("🔐 正在加密试卷...");
                
                // 3. 生成 AES 密钥并加密试卷
                CryptoEngine crypto = CryptoEngine.getInstance();
                SecretKey aesKey = crypto.generateAESKey();
                byte[] encryptedData = crypto.aesEncrypt(fileData, aesKey);
                
                // 4. 用接收人公钥加密 AES 密钥
                byte[] encryptedKey = crypto.rsaEncryptKey(aesKey, receiverPubKey);
                
                // 5. 用教师私钥签名
                byte[] signature = crypto.signData(fileData, keyStoreManager.getPrivateKey());
                
                updateStatus("📤 正在上传...");
                
                // 6. 构建安全包
                SecurePacket packet = SecurePacket.builder()
                        .title(title)
                        .encryptedData(Base64.getEncoder().encodeToString(encryptedData))
                        .encryptedKey(Base64.getEncoder().encodeToString(encryptedKey))
                        .signature(Base64.getEncoder().encodeToString(signature))
                        .senderPublicKey(crypto.publicKeyToBase64(keyStoreManager.getPublicKey()))
                        .receiverId(receiverId)
                        .targetUserId(receiverId)  // 后端使用此字段
                        .originalFilename(selectedFile.getName())
                        .build();
                
                // 7. 提交
                ApiResponse<PaperDTO> response = apiClient.submitPaper(packet);
                
                if (response.isSuccess()) {
                    log.info("试卷提交成功: {}", title);
                    javafx.application.Platform.runLater(() -> {
                        showStatus("✅ 提交成功！", "success");
                        progressIndicator.setVisible(false);
                        
                        // 延迟后回调
                        new Thread(() -> {
                            try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
                            javafx.application.Platform.runLater(() -> {
                                if (onSuccess != null) onSuccess.run();
                            });
                        }).start();
                    });
                } else {
                    throw new RuntimeException(response.getMessage());
                }
                
            } catch (Exception e) {
                log.error("提交失败", e);
                javafx.application.Platform.runLater(() -> {
                    showStatus("❌ " + e.getMessage(), "error");
                    submitButton.setDisable(false);
                    progressIndicator.setVisible(false);
                });
            }
        }).start();
    }
    
    private void updateStatus(String message) {
        javafx.application.Platform.runLater(() -> {
            statusLabel.setText(message);
            statusLabel.setStyle("-fx-text-fill: #3498db; -fx-font-size: 13px;");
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
    
    public Pane getView() {
        return root;
    }
}
