package com.genkaki.examshield.client.view;

import com.genkaki.examshield.client.ClientApplication;
import com.genkaki.examshield.client.api.ApiClient;
import com.genkaki.examshield.client.crypto.KeyStoreManager;
import com.genkaki.examshield.client.model.ApiResponse;
import com.genkaki.examshield.client.model.PaperDTO;
import com.genkaki.examshield.client.model.UserDTO;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Predicate;

/**
 * 主控制台视图 - 桌面端适配版
 */
public class DashboardView {
    
    private static final Logger log = LoggerFactory.getLogger(DashboardView.class);
    
    private BorderPane root;
    private UserDTO currentUser;
    private KeyStoreManager keyStoreManager;
    private ApiClient apiClient;
    
    private TableView<PaperDTO> paperTable;
    private ObservableList<PaperDTO> paperList;
    private FilteredList<PaperDTO> filteredData;
    private Label statusLabel;
    private TextField searchField;
    
    // 统计标签
    private Label totalPaperLabel;
    private Label pendingPaperLabel;
    private Label approvedPaperLabel;
    
    public DashboardView(UserDTO user, KeyStoreManager keyStoreManager, ApiClient apiClient) {
        this.currentUser = user;
        this.keyStoreManager = keyStoreManager;
        this.apiClient = apiClient;
        createView();
        loadPapers();
    }
    
    private void createView() {
        root = new BorderPane();
        root.getStyleClass().add("dashboard-view");
        
        // 左侧导航栏
        root.setLeft(createSidebar());
        
        // 顶部标题栏
        root.setTop(createTopBar());
        
        // 中间内容区域
        root.setCenter(createContent());
        
        // 底部状态栏
        root.setBottom(createFooter());
    }
    
    private VBox createSidebar() {
        VBox sidebar = new VBox();
        sidebar.getStyleClass().add("sidebar");
        
        // Logo 区域
        HBox logoBox = new HBox(12);
        logoBox.getStyleClass().add("sidebar-header");
        Circle logoCircle = new Circle(16, Color.web("#667eea"));
        Label logoLabel = new Label("ExamShield");
        logoLabel.getStyleClass().add("app-logo-text");
        logoBox.getChildren().addAll(logoCircle, logoLabel);
        
        // 用户信息区
        VBox userBox = new VBox(5);
        userBox.getStyleClass().add("user-profile");
        Label nameLabel = new Label(currentUser.getRealName());
        nameLabel.getStyleClass().add("user-name");
        Label roleLabel = new Label(getRoleDisplayName(currentUser.getRole()));
        roleLabel.getStyleClass().add("user-role");
        userBox.getChildren().addAll(nameLabel, roleLabel);
        
        // 导航按钮
        VBox navBox = new VBox(5);
        navBox.setPadding(new Insets(20, 0, 0, 0));
        
        Button homeBtn = createNavButton("📊  概览", true);
        Button papersBtn = createNavButton("📄  试卷管理", false);
        Button settingsBtn = createNavButton("⚙  设置", false);
        
        // 导航事件
        homeBtn.setOnAction(e -> {
            setActiveNav(homeBtn, navBox);
            root.setCenter(createContent());
        });
        
        papersBtn.setOnAction(e -> {
            setActiveNav(papersBtn, navBox);
            PaperManagementView paperView = new PaperManagementView(currentUser, keyStoreManager, apiClient);
            root.setCenter(paperView.getView());
        });
        
        settingsBtn.setOnAction(e -> {
            setActiveNav(settingsBtn, navBox);
            SettingsView settingsView = new SettingsView(currentUser, keyStoreManager);
            root.setCenter(settingsView.getView());
        });
        
        // 退出按钮 (底部)
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        
        Button logoutBtn = createNavButton("🚪  退出登录", false);
        logoutBtn.setOnAction(e -> handleLogout());
        
        navBox.getChildren().addAll(homeBtn, papersBtn, settingsBtn);
        sidebar.getChildren().addAll(logoBox, userBox, navBox, spacer, logoutBtn);
        
        return sidebar;
    }
    
    private void setActiveNav(Button activeBtn, VBox navBox) {
        navBox.getChildren().forEach(node -> {
            if (node instanceof Button btn) {
                btn.getStyleClass().remove("active");
            }
        });
        activeBtn.getStyleClass().add("active");
    }
    
    private Button createNavButton(String text, boolean isActive) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.getStyleClass().add("nav-button");
        if (isActive) {
            btn.getStyleClass().add("active");
        }
        return btn;
    }
    
    private HBox createTopBar() {
        HBox topBar = new HBox(20);
        topBar.getStyleClass().add("top-bar");
        topBar.setAlignment(Pos.CENTER_LEFT);
        
        Label pageTitle = new Label("控制台概览");
        pageTitle.getStyleClass().add("page-title");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        // 搜索框
        searchField = new TextField();
        searchField.setPromptText("🔍 搜索试卷标题...");
        searchField.getStyleClass().add("search-field");
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(createSearchPredicate(newValue));
        });
        
        // 刷新按钮
        Button refreshBtn = new Button("🔄");
        refreshBtn.getStyleClass().add("toolbar-button");
        refreshBtn.setTooltip(new Tooltip("刷新数据"));
        refreshBtn.setOnAction(e -> loadPapers());
        
        topBar.getChildren().addAll(pageTitle, spacer, searchField, refreshBtn);
        return topBar;
    }
    
    private ScrollPane createContent() {
        VBox content = new VBox(25);
        content.getStyleClass().add("content-area");
        
        // 统计卡片区
        HBox statsBox = new HBox(20);
        statsBox.setAlignment(Pos.CENTER_LEFT);
        
        totalPaperLabel = new Label("0");
        pendingPaperLabel = new Label("0");
        approvedPaperLabel = new Label("0");
        
        statsBox.getChildren().addAll(
            createStatCard("总试卷数", totalPaperLabel, "blue"),
            createStatCard("待审核", pendingPaperLabel, "orange"),
            createStatCard("已通过", approvedPaperLabel, "green")
        );
        
        // 操作栏
        HBox actionBar = new HBox(15);
        actionBar.setAlignment(Pos.CENTER_LEFT);
        
        Label tableTitle = new Label(currentUser.getRole().equals("TEACHER") ? "我的提交记录" : "待处理试卷");
        tableTitle.setFont(Font.font("System", FontWeight.BOLD, 16));
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        if ("TEACHER".equals(currentUser.getRole())) {
            Button submitButton = new Button("+ 提交新试卷");
            submitButton.getStyleClass().add("action-button");
            submitButton.setOnAction(e -> openSubmitPaperView());
            actionBar.getChildren().addAll(tableTitle, spacer, submitButton);
        } else {
            actionBar.getChildren().addAll(tableTitle, spacer);
        }
        
        // 试卷表格
        paperTable = createTable();
        VBox.setVgrow(paperTable, Priority.ALWAYS);
        // 让表格至少显示一定高度
        paperTable.setMinHeight(400);
        
        content.getChildren().addAll(statsBox, actionBar, paperTable);
        
        // 包装在滚动窗格中
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");
        return scrollPane;
    }
    
    private Node createStatCard(String title, Label valueLabel, String colorTheme) {
        VBox card = new VBox(10);
        card.getStyleClass().add("stat-card");
        HBox.setHgrow(card, Priority.ALWAYS);
        
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("stat-label");
        
        valueLabel.getStyleClass().add("stat-value");
        
        card.getChildren().addAll(titleLabel, valueLabel);
        
        // 添加装饰性的底部条
        Region bar = new Region();
        bar.setMaxHeight(4);
        bar.setMinHeight(4);
        String color = switch (colorTheme) {
            case "orange" -> "#f39c12";
            case "green" -> "#27ae60";
            default -> "#667eea";
        };
        bar.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 2;");
        card.getChildren().add(bar);
        
        return card;
    }
    
    private TableView<PaperDTO> createTable() {
        TableView<PaperDTO> table = new TableView<>();
        table.getStyleClass().add("paper-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        // ID列
        TableColumn<PaperDTO, Long> idCol = new TableColumn<>("编号");
        idCol.setCellValueFactory(new PropertyValueFactory<>("paperId"));
        idCol.setMaxWidth(60);
        
        // 标题列
        TableColumn<PaperDTO, String> titleCol = new TableColumn<>("试卷标题");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleCol.setMinWidth(200);
        titleCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(item);
                    setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50;");
                }
            }
        });
        
        // 提交人
        TableColumn<PaperDTO, String> uploaderCol = new TableColumn<>("提交人");
        uploaderCol.setCellValueFactory(new PropertyValueFactory<>("uploaderName"));
        
        // 时间
        TableColumn<PaperDTO, LocalDateTime> timeCol = new TableColumn<>("提交时间");
        timeCol.setCellValueFactory(new PropertyValueFactory<>("createTime"));
        timeCol.setCellFactory(column -> new TableCell<>() {
            private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            @Override
            protected void updateItem(LocalDateTime time, boolean empty) {
                super.updateItem(time, empty);
                setText(empty || time == null ? null : time.format(formatter));
            }
        });
        
        // 状态列
        TableColumn<PaperDTO, String> statusCol = new TableColumn<>("当前状态");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setGraphic(null);
                } else {
                    Label badge = new Label(getStatusDisplayName(status));
                    badge.getStyleClass().add("status-badge");
                    
                    switch (status) {
                        case "PENDING" -> badge.setStyle("-fx-background-color: #fff3cd; -fx-text-fill: #856404;");
                        case "APPROVED" -> badge.setStyle("-fx-background-color: #d4edda; -fx-text-fill: #155724;");
                        case "REJECTED" -> badge.setStyle("-fx-background-color: #f8d7da; -fx-text-fill: #721c24;");
                        default -> badge.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #4a5568;");
                    }
                    setGraphic(badge);
                    setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
                }
            }
        });
        
        // 操作列
        TableColumn<PaperDTO, Void> actionCol = new TableColumn<>("操作");
        actionCol.setCellFactory(column -> new TableCell<>() {
            private final Button viewBtn = new Button("👁 查看");
            private final Button approveBtn = new Button("✓ 通过");
            private final Button rejectBtn = new Button("✕ 驳回");
            private final HBox box = new HBox(8);
            
            {
                viewBtn.getStyleClass().addAll("table-action-btn", "view-btn");
                approveBtn.getStyleClass().addAll("table-action-btn", "approve-btn");
                rejectBtn.getStyleClass().addAll("table-action-btn", "reject-btn");
                
                viewBtn.setOnAction(e -> openSecureViewer(getTableView().getItems().get(getIndex())));
                approveBtn.setOnAction(e -> handleApprove(getTableView().getItems().get(getIndex())));
                rejectBtn.setOnAction(e -> handleReject(getTableView().getItems().get(getIndex())));
                
                box.setAlignment(Pos.CENTER);
            }
            
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    PaperDTO paper = getTableView().getItems().get(getIndex());
                    box.getChildren().clear();
                    
                    if ("TEACHER".equals(currentUser.getRole())) {
                        box.getChildren().add(viewBtn);
                    } else if ("PENDING".equals(paper.getStatus())) {
                        box.getChildren().addAll(viewBtn, approveBtn, rejectBtn);
                    } else {
                        box.getChildren().add(viewBtn);
                    }
                    setGraphic(box);
                }
            }
        });
        
        table.getColumns().addAll(idCol, titleCol, uploaderCol, timeCol, statusCol, actionCol);
        
        // 初始化数据列表
        paperList = FXCollections.observableArrayList();
        filteredData = new FilteredList<>(paperList, p -> true);
        table.setItems(filteredData);
        
        return table;
    }
    
    private void loadPapers() {
        setStatus("正在刷新数据...");
        
        new Thread(() -> {
            try {
                List<PaperDTO> papers;
                if ("TEACHER".equals(currentUser.getRole())) {
                    ApiResponse<List<PaperDTO>> response = apiClient.getSubmittedPapers();
                    papers = response.isSuccess() ? response.getData() : List.of();
                } else {
                    ApiResponse<List<PaperDTO>> response = apiClient.getPendingPapers();
                    papers = response.isSuccess() ? response.getData() : List.of();
                }
                
                // 计算统计数据
                long total = papers.size();
                long pending = papers.stream().filter(p -> "PENDING".equals(p.getStatus())).count();
                long approved = papers.stream().filter(p -> "APPROVED".equals(p.getStatus())).count();
                
                Platform.runLater(() -> {
                    paperList.clear();
                    if (papers != null) {
                        paperList.addAll(papers);
                    }
                    
                    // 更新统计卡片
                    totalPaperLabel.setText(String.valueOf(total));
                    pendingPaperLabel.setText(String.valueOf(pending));
                    approvedPaperLabel.setText(String.valueOf(approved));
                    
                    setStatus("数据已更新");
                });
            } catch (Exception e) {
                log.error("加载数据失败", e);
                Platform.runLater(() -> setStatus("加载失败: " + e.getMessage()));
            }
        }).start();
    }
    
    private Predicate<PaperDTO> createSearchPredicate(String searchText) {
        return paper -> {
            if (searchText == null || searchText.isEmpty()) {
                return true;
            }
            String lowerCaseFilter = searchText.toLowerCase();
            if (paper.getTitle().toLowerCase().contains(lowerCaseFilter)) {
                return true;
            }
            if (paper.getUploaderName() != null && paper.getUploaderName().toLowerCase().contains(lowerCaseFilter)) {
                return true;
            }
            return false;
        };
    }
    
    private HBox createFooter() {
        HBox footer = new HBox();
        footer.getStyleClass().add("footer");
        statusLabel = new Label("系统就绪");
        statusLabel.getStyleClass().add("footer-status");
        footer.getChildren().add(statusLabel);
        return footer;
    }
    
    // ... 其他辅助方法保持不变 (openSecureViewer, handleApprove 等)
    
    private void openSubmitPaperView() {
        log.info("打开提交试卷视图");
        
        // 创建对话框
        Stage dialog = new Stage();
        dialog.initModality(javafx.stage.Modality.APPLICATION_MODAL);
        dialog.setTitle("提交新试卷");
        dialog.setMinWidth(550);
        dialog.setMinHeight(600);
        
        SubmitPaperView submitView = new SubmitPaperView(currentUser, keyStoreManager, apiClient, () -> {
            dialog.close();
            loadPapers(); // 刷新列表
        });
        
        Scene scene = new Scene(submitView.getView(), 550, 650);
        dialog.setScene(scene);
        dialog.showAndWait();
    }
    
    private void openSecureViewer(PaperDTO paper) {
        setStatus("正在准备安全环境...");
        log.info("打开安全查看器: {}", paper.getTitle());
        
        SecureDocumentViewer viewer = new SecureDocumentViewer(paper, keyStoreManager, apiClient);
        viewer.show();
        
        setStatus("就绪");
    }
    
    private void handleApprove(PaperDTO paper) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("审批确认");
        alert.setHeaderText("确认通过此试卷?");
        alert.setContentText("试卷: " + paper.getTitle());
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // TODO: 调用API
                setStatus("已批准: " + paper.getTitle());
            }
        });
    }
    
    private void handleReject(PaperDTO paper) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("驳回试卷");
        dialog.setHeaderText("请输入驳回原因");
        dialog.setContentText("原因:");
        dialog.showAndWait().ifPresent(reason -> {
            // TODO: 调用API
            setStatus("已驳回: " + paper.getTitle());
        });
    }
    
    private void handleLogout() {
        if (keyStoreManager != null) {
            keyStoreManager.clearPassword();
        }
        LoginView loginView = new LoginView();
        Scene scene = new Scene(loginView.getView(),
                ClientApplication.DEFAULT_WIDTH, ClientApplication.DEFAULT_HEIGHT);
        ClientApplication.setScene(scene);
    }
    
    private void setStatus(String message) {
        if (statusLabel != null) {
            statusLabel.setText(message);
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
    
    private String getStatusDisplayName(String status) {
        return switch (status) {
            case "PENDING" -> "⏳ 待审核";
            case "APPROVED" -> "✅ 已通过";
            case "REJECTED" -> "❌ 已驳回";
            default -> status;
        };
    }
    
    public Pane getView() {
        return root;
    }
}
