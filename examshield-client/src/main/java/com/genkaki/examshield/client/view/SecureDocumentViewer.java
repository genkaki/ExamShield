package com.genkaki.examshield.client.view;

import com.genkaki.examshield.client.api.ApiClient;
import com.genkaki.examshield.client.crypto.CryptoEngine;
import com.genkaki.examshield.client.crypto.KeyStoreManager;
import com.genkaki.examshield.client.model.ApiResponse;
import com.genkaki.examshield.client.model.PaperDTO;
import com.genkaki.examshield.client.model.SecurePacket;
import com.genkaki.examshield.client.security.MemoryManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.SecretKey;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.security.PublicKey;
import java.util.Base64;

/**
 * 安全文档查看器 - 在内存中解密和渲染PDF
 */
public class SecureDocumentViewer {
    
    private static final Logger log = LoggerFactory.getLogger(SecureDocumentViewer.class);
    
    private final PaperDTO paper;
    private final KeyStoreManager keyStoreManager;
    private final ApiClient apiClient;
    
    private Stage stage;
    private BorderPane root;
    private StackPane contentPane;
    private Label statusLabel;
    private ProgressIndicator progressIndicator;
    private ScrollPane scrollPane;
    private VBox pagesContainer;
    
    private byte[] decryptedData;
    private int currentPage = 0;
    private int totalPages = 0;
    
    public SecureDocumentViewer(PaperDTO paper, KeyStoreManager keyStoreManager, ApiClient apiClient) {
        this.paper = paper;
        this.keyStoreManager = keyStoreManager;
        this.apiClient = apiClient;
    }
    
    public void show() {
        stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("🔐 安全查看器 - " + paper.getTitle());
        stage.setMinWidth(800);
        stage.setMinHeight(600);
        
        createView();
        
        Scene scene = new Scene(root, 1000, 700);
        stage.setScene(scene);
        
        // 窗口关闭时清理内存
        stage.setOnCloseRequest(e -> cleanup());
        
        stage.show();
        
        // 开始加载
        loadAndDecrypt();
    }
    
    private void createView() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: #2c3e50;");
        
        // 顶部工具栏
        HBox toolbar = new HBox(15);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(12, 20, 12, 20));
        toolbar.setStyle("-fx-background-color: #34495e;");
        
        Label titleLabel = new Label("📄 " + paper.getTitle());
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        titleLabel.setTextFill(Color.WHITE);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        statusLabel = new Label();
        statusLabel.setTextFill(Color.web("#bdc3c7"));
        
        progressIndicator = new ProgressIndicator();
        progressIndicator.setMaxSize(20, 20);
        
        Button closeBtn = new Button("关闭");
        closeBtn.setStyle(
            "-fx-background-color: #e74c3c;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 5;" +
            "-fx-padding: 6 15;" +
            "-fx-cursor: hand;"
        );
        closeBtn.setOnAction(e -> {
            cleanup();
            stage.close();
        });
        
        toolbar.getChildren().addAll(titleLabel, spacer, statusLabel, progressIndicator, closeBtn);
        root.setTop(toolbar);
        
        // 内容区
        contentPane = new StackPane();
        contentPane.setStyle("-fx-background-color: #1a252f;");
        
        // 初始加载提示
        VBox loadingBox = new VBox(15);
        loadingBox.setAlignment(Pos.CENTER);
        Label loadingLabel = new Label("🔐 正在安全加载文档...");
        loadingLabel.setFont(Font.font(16));
        loadingLabel.setTextFill(Color.WHITE);
        loadingBox.getChildren().addAll(new ProgressIndicator(), loadingLabel);
        contentPane.getChildren().add(loadingBox);
        
        root.setCenter(contentPane);
        
        // 底部信息栏
        HBox footer = new HBox(20);
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(10, 20, 10, 20));
        footer.setStyle("-fx-background-color: #34495e;");
        
        Label securityNote = new Label("🔒 文档仅在内存中解密，窗口关闭后自动清除");
        securityNote.setTextFill(Color.web("#95a5a6"));
        securityNote.setFont(Font.font(12));
        
        footer.getChildren().add(securityNote);
        root.setBottom(footer);
    }
    
    private void loadAndDecrypt() {
        new Thread(() -> {
            try {
                updateStatus("📥 正在下载加密包...");
                
                // 1. 下载密文包
                ApiResponse<SecurePacket> response = apiClient.downloadPaper(paper.getPaperId());
                if (!response.isSuccess() || response.getData() == null) {
                    throw new RuntimeException("下载失败: " + response.getMessage());
                }
                
                SecurePacket packet = response.getData();
                
                updateStatus("🔓 正在解密...");
                
                // 2. 解密 AES 密钥
                byte[] encryptedKey = Base64.getDecoder().decode(packet.getEncryptedKey());
                CryptoEngine crypto = CryptoEngine.getInstance();
                SecretKey aesKey = crypto.rsaDecryptKey(encryptedKey, keyStoreManager.getPrivateKey());
                
                // 3. 解密数据
                byte[] encryptedData = Base64.getDecoder().decode(packet.getEncryptedData());
                decryptedData = crypto.aesDecrypt(encryptedData, aesKey);
                
                // 4. 验证签名
                updateStatus("✔️ 正在验证签名...");
                if (packet.getSignature() != null && packet.getSenderPublicKey() != null) {
                    byte[] signature = Base64.getDecoder().decode(packet.getSignature());
                    PublicKey senderPubKey = crypto.base64ToPublicKey(packet.getSenderPublicKey());
                    boolean valid = crypto.verifySignature(decryptedData, signature, senderPubKey);
                    if (!valid) {
                        throw new RuntimeException("签名验证失败，文档可能被篡改！");
                    }
                    log.info("签名验证通过");
                }
                
                updateStatus("📖 正在渲染文档...");
                
                // 5. 渲染 PDF
                renderPdf();
                
                javafx.application.Platform.runLater(() -> {
                    progressIndicator.setVisible(false);
                    statusLabel.setText("✅ 文档加载完成");
                });
                
            } catch (Exception e) {
                log.error("加载文档失败", e);
                javafx.application.Platform.runLater(() -> {
                    progressIndicator.setVisible(false);
                    statusLabel.setText("❌ " + e.getMessage());
                    showError(e.getMessage());
                });
            }
        }).start();
    }
    
    private void renderPdf() throws Exception {
        try (PDDocument document = Loader.loadPDF(decryptedData)) {
            PDFRenderer renderer = new PDFRenderer(document);
            totalPages = document.getNumberOfPages();
            
            javafx.application.Platform.runLater(() -> {
                contentPane.getChildren().clear();
                
                pagesContainer = new VBox(20);
                pagesContainer.setAlignment(Pos.CENTER);
                pagesContainer.setPadding(new Insets(20));
                
                scrollPane = new ScrollPane(pagesContainer);
                scrollPane.setFitToWidth(true);
                scrollPane.setStyle("-fx-background-color: #1a252f; -fx-background: #1a252f;");
                
                contentPane.getChildren().add(scrollPane);
            });
            
            // 渲染每一页
            for (int i = 0; i < totalPages; i++) {
                final int pageNum = i;
                BufferedImage bImg = renderer.renderImageWithDPI(i, 150);
                
                // 转换为 JavaFX Image
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                javax.imageio.ImageIO.write(bImg, "png", baos);
                byte[] imageBytes = baos.toByteArray();
                Image fxImage = new Image(new ByteArrayInputStream(imageBytes));
                
                // 清除临时数据
                baos.reset();
                
                javafx.application.Platform.runLater(() -> {
                    ImageView imageView = new ImageView(fxImage);
                    imageView.setPreserveRatio(true);
                    imageView.setFitWidth(800);
                    
                    // 页面容器
                    VBox pageBox = new VBox(5);
                    pageBox.setAlignment(Pos.CENTER);
                    pageBox.setStyle(
                        "-fx-background-color: white;" +
                        "-fx-background-radius: 5;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 10, 0, 0, 3);"
                    );
                    pageBox.setPadding(new Insets(10));
                    
                    Label pageLabel = new Label("第 " + (pageNum + 1) + " / " + totalPages + " 页");
                    pageLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 11px;");
                    
                    pageBox.getChildren().addAll(imageView, pageLabel);
                    pagesContainer.getChildren().add(pageBox);
                });
                
                updateStatus("渲染中... " + (i + 1) + "/" + totalPages);
            }
        }
    }
    
    private void showError(String message) {
        contentPane.getChildren().clear();
        
        VBox errorBox = new VBox(15);
        errorBox.setAlignment(Pos.CENTER);
        
        Label icon = new Label("❌");
        icon.setFont(Font.font(48));
        
        Label errorLabel = new Label("加载失败");
        errorLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
        errorLabel.setTextFill(Color.WHITE);
        
        Label msgLabel = new Label(message);
        msgLabel.setTextFill(Color.web("#e74c3c"));
        msgLabel.setWrapText(true);
        
        errorBox.getChildren().addAll(icon, errorLabel, msgLabel);
        contentPane.getChildren().add(errorBox);
    }
    
    private void updateStatus(String message) {
        javafx.application.Platform.runLater(() -> statusLabel.setText(message));
    }
    
    private void cleanup() {
        log.info("清理安全查看器内存");
        
        // 安全擦除解密数据
        if (decryptedData != null) {
            MemoryManager.secureErase(decryptedData);
            decryptedData = null;
        }
        
        // 清空容器
        if (pagesContainer != null) {
            pagesContainer.getChildren().clear();
        }
        
        // 建议 GC
        System.gc();
    }
}
