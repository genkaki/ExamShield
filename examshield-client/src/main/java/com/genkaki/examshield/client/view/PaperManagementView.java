package com.genkaki.examshield.client.view;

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
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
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
 * 试卷管理视图 - 完整的试卷管理功能
 */
public class PaperManagementView {
    
    private static final Logger log = LoggerFactory.getLogger(PaperManagementView.class);
    
    private final UserDTO currentUser;
    private final KeyStoreManager keyStoreManager;
    private final ApiClient apiClient;
    
    private VBox root;
    private TableView<PaperDTO> paperTable;
    private ObservableList<PaperDTO> paperList;
    private FilteredList<PaperDTO> filteredData;
    
    private TextField searchField;
    private ComboBox<String> statusFilter;
    private Label totalLabel;
    private Label statusLabel;
    private ProgressIndicator progressIndicator;
    
    public PaperManagementView(UserDTO user, KeyStoreManager keyStoreManager, ApiClient apiClient) {
        this.currentUser = user;
        this.keyStoreManager = keyStoreManager;
        this.apiClient = apiClient;
        createView();
        loadPapers();
    }
    
    private void createView() {
        root = new VBox(20);
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: #f0f2f5;");
        
        // 标题栏
        HBox headerBox = new HBox(15);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        
        Label titleLabel = new Label("📋 试卷管理");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 22));
        titleLabel.setStyle("-fx-text-fill: #2c3e50;");
        
        Region spacer1 = new Region();
        HBox.setHgrow(spacer1, Priority.ALWAYS);
        
        totalLabel = new Label("共 0 份试卷");
        totalLabel.setStyle("-fx-text-fill: #718096;");
        
        headerBox.getChildren().addAll(titleLabel, spacer1, totalLabel);
        
        // 工具栏
        HBox toolBar = createToolBar();
        
        // 表格卡片
        VBox tableCard = new VBox();
        tableCard.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 10, 0, 0, 2);"
        );
        
        paperTable = createTable();
        VBox.setVgrow(paperTable, Priority.ALWAYS);
        tableCard.getChildren().add(paperTable);
        
        // 底部状态栏
        HBox statusBar = new HBox(15);
        statusBar.setAlignment(Pos.CENTER_LEFT);
        statusBar.setPadding(new Insets(10, 0, 0, 0));
        
        progressIndicator = new ProgressIndicator();
        progressIndicator.setMaxSize(18, 18);
        progressIndicator.setVisible(false);
        
        statusLabel = new Label("就绪");
        statusLabel.setStyle("-fx-text-fill: #718096; -fx-font-size: 12px;");
        
        statusBar.getChildren().addAll(progressIndicator, statusLabel);
        
        VBox.setVgrow(tableCard, Priority.ALWAYS);
        root.getChildren().addAll(headerBox, toolBar, tableCard, statusBar);
    }
    
    private HBox createToolBar() {
        HBox toolBar = new HBox(15);
        toolBar.setAlignment(Pos.CENTER_LEFT);
        toolBar.setPadding(new Insets(15));
        toolBar.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 10;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 5, 0, 0, 1);"
        );
        
        // 搜索框
        searchField = new TextField();
        searchField.setPromptText("🔍 搜索试卷标题或提交人...");
        searchField.setPrefWidth(280);
        searchField.setStyle(
            "-fx-background-color: #f8f9fc;" +
            "-fx-border-color: #e1e5eb;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 10 15;"
        );
        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());
        
        // 状态筛选
        Label filterLabel = new Label("状态:");
        filterLabel.setStyle("-fx-text-fill: #4a5568;");
        
        statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("全部", "⏳ 待审核", "✅ 已通过", "❌ 已驳回");
        statusFilter.setValue("全部");
        statusFilter.setStyle("-fx-background-radius: 8;");
        statusFilter.setOnAction(e -> applyFilters());
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        // 刷新按钮
        Button refreshBtn = new Button("🔄 刷新");
        refreshBtn.setStyle(
            "-fx-background-color: #667eea;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 8 20;" +
            "-fx-cursor: hand;"
        );
        refreshBtn.setOnAction(e -> loadPapers());
        
        // 导出按钮 (仅管理员)
        if ("ADMIN".equals(currentUser.getRole()) || "DEAN".equals(currentUser.getRole())) {
            Button exportBtn = new Button("📊 导出报表");
            exportBtn.setStyle(
                "-fx-background-color: #27ae60;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 8;" +
                "-fx-padding: 8 20;" +
                "-fx-cursor: hand;"
            );
            exportBtn.setOnAction(e -> exportReport());
            toolBar.getChildren().addAll(searchField, filterLabel, statusFilter, spacer, refreshBtn, exportBtn);
        } else {
            toolBar.getChildren().addAll(searchField, filterLabel, statusFilter, spacer, refreshBtn);
        }
        
        return toolBar;
    }
    
    private TableView<PaperDTO> createTable() {
        TableView<PaperDTO> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-background-radius: 12;");
        
        // ID列
        TableColumn<PaperDTO, Long> idCol = new TableColumn<>("编号");
        idCol.setCellValueFactory(new PropertyValueFactory<>("paperId"));
        idCol.setMaxWidth(70);
        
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
                } else {
                    setText(item);
                    setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50;");
                }
            }
        });
        
        // 提交人列
        TableColumn<PaperDTO, String> uploaderCol = new TableColumn<>("提交人");
        uploaderCol.setCellValueFactory(new PropertyValueFactory<>("uploaderName"));
        
        // 时间列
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
        TableColumn<PaperDTO, String> statusCol = new TableColumn<>("状态");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setGraphic(null);
                } else {
                    Label badge = new Label(getStatusText(status));
                    badge.setPadding(new Insets(4, 12, 4, 12));
                    badge.setStyle(getStatusStyle(status));
                    setGraphic(badge);
                    setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
                }
            }
        });
        
        // 操作列
        TableColumn<PaperDTO, Void> actionCol = new TableColumn<>("操作");
        actionCol.setCellFactory(column -> new TableCell<>() {
            private final Button viewBtn = new Button("👁 查看");
            private final Button approveBtn = new Button("✓");
            private final Button rejectBtn = new Button("✕");
            private final HBox box = new HBox(8);
            
            {
                viewBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-background-radius: 5; -fx-padding: 5 12; -fx-cursor: hand;");
                approveBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-background-radius: 5; -fx-padding: 5 10; -fx-cursor: hand;");
                rejectBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-background-radius: 5; -fx-padding: 5 10; -fx-cursor: hand;");
                
                approveBtn.setTooltip(new Tooltip("审批通过"));
                rejectBtn.setTooltip(new Tooltip("驳回"));
                
                viewBtn.setOnAction(e -> viewPaper(getTableView().getItems().get(getIndex())));
                approveBtn.setOnAction(e -> approvePaper(getTableView().getItems().get(getIndex())));
                rejectBtn.setOnAction(e -> rejectPaper(getTableView().getItems().get(getIndex())));
                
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
                    box.getChildren().add(viewBtn);
                    
                    if ("PENDING".equals(paper.getStatus()) && !currentUser.getRole().equals("TEACHER")) {
                        box.getChildren().addAll(approveBtn, rejectBtn);
                    }
                    setGraphic(box);
                }
            }
        });
        
        table.getColumns().addAll(idCol, titleCol, uploaderCol, timeCol, statusCol, actionCol);
        
        paperList = FXCollections.observableArrayList();
        filteredData = new FilteredList<>(paperList, p -> true);
        table.setItems(filteredData);
        
        // 空状态提示
        table.setPlaceholder(new Label("暂无试卷数据"));
        
        return table;
    }
    
    private void loadPapers() {
        setStatus("正在加载...", true);
        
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
                
                Platform.runLater(() -> {
                    paperList.clear();
                    if (papers != null) {
                        paperList.addAll(papers);
                    }
                    totalLabel.setText("共 " + paperList.size() + " 份试卷");
                    setStatus("加载完成", false);
                });
            } catch (Exception e) {
                log.error("加载失败", e);
                Platform.runLater(() -> setStatus("加载失败: " + e.getMessage(), false));
            }
        }).start();
    }
    
    private void applyFilters() {
        String searchText = searchField.getText().toLowerCase();
        String statusValue = statusFilter.getValue();
        
        filteredData.setPredicate(paper -> {
            boolean matchesSearch = searchText.isEmpty() ||
                paper.getTitle().toLowerCase().contains(searchText) ||
                (paper.getUploaderName() != null && paper.getUploaderName().toLowerCase().contains(searchText));
            
            boolean matchesStatus = "全部".equals(statusValue) ||
                ("⏳ 待审核".equals(statusValue) && "PENDING".equals(paper.getStatus())) ||
                ("✅ 已通过".equals(statusValue) && "APPROVED".equals(paper.getStatus())) ||
                ("❌ 已驳回".equals(statusValue) && "REJECTED".equals(paper.getStatus()));
            
            return matchesSearch && matchesStatus;
        });
        
        totalLabel.setText("显示 " + filteredData.size() + " / " + paperList.size() + " 份试卷");
    }
    
    private void viewPaper(PaperDTO paper) {
        setStatus("正在打开安全查看器...", true);
        SecureDocumentViewer viewer = new SecureDocumentViewer(paper, keyStoreManager, apiClient);
        viewer.show();
        setStatus("就绪", false);
    }
    
    private void approvePaper(PaperDTO paper) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("审批确认");
        alert.setHeaderText("确认通过此试卷?");
        alert.setContentText("试卷: " + paper.getTitle());
        
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                setStatus("正在处理审批...", true);
                new Thread(() -> {
                    try {
                        ApiResponse<PaperDTO> resp = apiClient.finalApprovePaper(paper.getPaperId());
                        Platform.runLater(() -> {
                            if (resp.isSuccess()) {
                                setStatus("审批完成", false);
                                loadPapers();
                            } else {
                                setStatus("审批失败: " + resp.getMessage(), false);
                            }
                        });
                    } catch (Exception e) {
                        Platform.runLater(() -> setStatus("审批失败: " + e.getMessage(), false));
                    }
                }).start();
            }
        });
    }
    
    private void rejectPaper(PaperDTO paper) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("驳回试卷");
        dialog.setHeaderText("请输入驳回原因");
        dialog.setContentText("原因:");
        
        dialog.showAndWait().ifPresent(reason -> {
            if (!reason.trim().isEmpty()) {
                setStatus("正在处理驳回...", true);
                new Thread(() -> {
                    try {
                        ApiResponse<PaperDTO> resp = apiClient.rejectPaper(paper.getPaperId(), reason);
                        Platform.runLater(() -> {
                            if (resp.isSuccess()) {
                                setStatus("驳回完成", false);
                                loadPapers();
                            } else {
                                setStatus("驳回失败: " + resp.getMessage(), false);
                            }
                        });
                    } catch (Exception e) {
                        Platform.runLater(() -> setStatus("驳回失败: " + e.getMessage(), false));
                    }
                }).start();
            }
        });
    }
    
    private void exportReport() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("导出报表");
        alert.setHeaderText("功能开发中");
        alert.setContentText("报表导出功能即将上线...");
        alert.showAndWait();
    }
    
    private void setStatus(String message, boolean showProgress) {
        statusLabel.setText(message);
        progressIndicator.setVisible(showProgress);
    }
    
    private String getStatusText(String status) {
        return switch (status) {
            case "PENDING" -> "⏳ 待审核";
            case "APPROVED" -> "✅ 已通过";
            case "REJECTED" -> "❌ 已驳回";
            default -> status;
        };
    }
    
    private String getStatusStyle(String status) {
        return switch (status) {
            case "PENDING" -> "-fx-background-color: #fff3cd; -fx-text-fill: #856404; -fx-background-radius: 12;";
            case "APPROVED" -> "-fx-background-color: #d4edda; -fx-text-fill: #155724; -fx-background-radius: 12;";
            case "REJECTED" -> "-fx-background-color: #f8d7da; -fx-text-fill: #721c24; -fx-background-radius: 12;";
            default -> "-fx-background-color: #e2e8f0; -fx-text-fill: #4a5568; -fx-background-radius: 12;";
        };
    }
    
    public Pane getView() {
        return root;
    }
}
