package com.autonomyegypt.ras.view;

import com.autonomyegypt.ras.controller.VehicleGuidanceHandler;
import com.autonomyegypt.ras.domain.AssistanceRequest;
import com.autonomyegypt.ras.domain.Instruction;
import com.autonomyegypt.ras.domain.InstructionResult;
import com.autonomyegypt.ras.domain.InstructionType;
import com.autonomyegypt.ras.domain.Passenger;
import com.autonomyegypt.ras.domain.Recording;
import com.autonomyegypt.ras.domain.RequestStatus;
import com.autonomyegypt.ras.domain.ResolutionResult;
import com.autonomyegypt.ras.domain.Trip;
import com.autonomyegypt.ras.domain.WorkspaceData;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Deliverable 4 Screen M2: Unified Vehicle Guidance Workspace.
 * Displays 4-camera grid (with RIGHT CAM 3 unavailable hatching), map panel,
 * numeric VIDEO AGE latency indicator, passenger & accessibility info,
 * recording transparency banner, session log, and non-driving command bar.
 */
public class VehicleGuidanceWindow {
    private static final DateTimeFormatter LOG_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final VehicleGuidanceHandler handler;
    private static final String DEFAULT_NEED = "wheelchair step-free / ramp access";
    private static final String DEFAULT_DROPOFF = "Gate 3, South 90th St (Step-free bay)";

    private final InCarDisplayWindow inCarDisplay;
    private final Runnable onBackToQueue;

    private WorkspaceData currentData;
    private String activeRequestId;
    private String activeOperatorId;
    private int currentDelayMs = 180;
    private boolean pathBlocked = false;
    private boolean recordingStopped = false;
    private String lastActionBanner = "";
    private boolean lastActionSuccess = true;

    private StackPane rootStack;
    private HBox latencyBanner;
    private Label latencyBannerText;
    private Label topStatusBadge;
    private Label topDelayBadge;
    private Label videoAgeNumber;
    private Label videoAgeState;
    private VBox videoAgeCard;
    private Label recTitleLabel;
    private Label recDetailLabel;
    private Label feedbackBanner;
    private VBox logListBox;

    private Button confirmPathBtn;
    private Button drawPathBtn;
    private Button waitBtn;
    private Button endTripBtn;
    private Button resolveBtn;

    private StackPane modalOverlay;
    private StackPane inCarOverlayContainer;
    private CheckBox chkRamp;
    private CheckBox chkLane;
    private CheckBox chkInformed;
    private TextField dropoffField;
    private Label modalErrorLabel;
    private Label modalNeedLabel;

    public VehicleGuidanceWindow(VehicleGuidanceHandler handler,
                                 InCarDisplayWindow inCarDisplay,
                                 Runnable onBackToQueue) {
        this.handler = handler;
        this.inCarDisplay = inCarDisplay;
        this.onBackToQueue = onBackToQueue;
    }

    public Scene createScene(WorkspaceData data) {
        displayWorkspace(data);
        return new Scene(rootStack, 1280, 800);
    }

    public void displayWorkspace(WorkspaceData data) {
        this.currentData = data;
        this.activeRequestId = data.getRequest().getRequestId();
        this.activeOperatorId = data.getOperator().getOperatorId();
        this.currentDelayMs = data.getRequest().getVideoDelayMs();
        this.pathBlocked = data.isPathDrawingBlocked();
        this.recordingStopped = data.getRecording() != null && !data.getRecording().isRecordingActive();

        rootStack = new StackPane();
        rootStack.setStyle("-fx-background-color: " + UiTheme.BG_ROOT + ";");

        BorderPane layout = new BorderPane();
        layout.setLeft(buildCompactSidebar());
        layout.setTop(buildTopChrome());
        layout.setCenter(buildCenterWorkspace());
        layout.setRight(buildRightTelemetryPanel());
        layout.setBottom(buildBottomCommandBar());

        modalOverlay = buildAccessibilityModal();
        modalOverlay.setVisible(false);
        modalOverlay.setManaged(false);

        inCarOverlayContainer = new StackPane();
        inCarOverlayContainer.setPickOnBounds(false);
        inCarOverlayContainer.setVisible(false);
        inCarOverlayContainer.setManaged(false);

        rootStack.getChildren().addAll(layout, modalOverlay, inCarOverlayContainer);

        syncAllViews();
    }

    public void latencyUpdate(int videoDelayMs) {
        boolean blocked = handler.checkVideoDelay(activeRequestId, videoDelayMs);
        updateLatencyStatus(videoDelayMs, blocked);
    }

    public void updateLatencyStatus(int videoDelayMs, boolean blocked) {
        this.pathBlocked = blocked;
        this.currentDelayMs = videoDelayMs;
        if (pathBlocked) {
            setFeedback("Latency lockout engaged: " + videoDelayMs
                    + " ms exceeds 500 ms limit. [2] Draw Short Path is disabled.", false);
        } else {
            setFeedback("Video age normalized to " + videoDelayMs + " ms. All 4 guidance commands enabled.", true);
        }
        syncAllViews();
    }

    public void onSubmitInstruction(InstructionType instructionType, String pathData) {
        InstructionResult result = handler.submitInstruction(
                activeRequestId, activeOperatorId, instructionType, pathData);
        if (result.isBlockedByAccessibility()) {
            promptAccessibilityModal(DEFAULT_NEED, DEFAULT_DROPOFF);
            showEndTripBlocked(result.getMessage());
            return;
        }
        if (result.isSuccess()) {
            refreshFromHandler();
            showInstructionLogged(result);
        } else {
            setFeedback(result.getMessage(), false);
        }
        syncAllViews();
    }

    public void showInstructionLogged(InstructionResult result) {
        setFeedback(result.getMessage(), true);
    }

    public void showEndTripBlocked(String message) {
        setFeedback(message, false);
    }

    public void promptAccessibilityModal(String accessibilityNeed, String dropoffLocation) {
        if (modalOverlay != null) {
            Trip trip = currentData.getTrip();
            if (trip != null && dropoffField != null) {
                dropoffField.setText(dropoffLocation);
            }
            if (modalNeedLabel != null) {
                modalNeedLabel.setText(needText(accessibilityNeed));
            }
            if (modalErrorLabel != null) {
                modalErrorLabel.setText("");
            }
            modalOverlay.setVisible(true);
            modalOverlay.setManaged(true);
        }
    }

    public void closeAccessibilityModal() {
        if (modalOverlay != null) {
            modalOverlay.setVisible(false);
            modalOverlay.setManaged(false);
        }
    }

    public void setModalChecks(boolean ramp, boolean lane, boolean informed) {
        if (chkRamp != null) {
            chkRamp.setSelected(ramp);
        }
        if (chkLane != null) {
            chkLane.setSelected(lane);
        }
        if (chkInformed != null) {
            chkInformed.setSelected(informed);
        }
    }

    public void onResolveRequest(String notes) {
        ResolutionResult res = handler.resolveRequest(activeRequestId, activeOperatorId, notes);
        this.recordingStopped = res.isRecordingStopped();
        refreshFromHandler();
        setFeedback(res.getMessage(), true);
        syncAllViews();
    }

    public void embedInCarDisplayOverlay() {
        if (inCarOverlayContainer == null || inCarDisplay == null) {
            return;
        }
        inCarOverlayContainer.getChildren().clear();
        VBox panel = inCarDisplay.buildDisplayPanel();
        panel.setPrefWidth(390);
        panel.setMaxWidth(390);
        panel.setMaxHeight(Region.USE_PREF_SIZE);
        StackPane.setAlignment(panel, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(panel, new Insets(0, 326, 86, 0));
        inCarOverlayContainer.getChildren().add(panel);
        inCarOverlayContainer.setVisible(true);
        inCarOverlayContainer.setManaged(true);
    }

    private void refreshFromHandler() {
        AssistanceRequest latestReq = handler.findRequest(activeRequestId);
        if (latestReq != null) {
            currentData = new WorkspaceData(
                    latestReq,
                    currentData.getOperator(),
                    latestReq.getRecording(),
                    latestReq.getInstructions(),
                    currentData.getNoticeMessage());
            currentDelayMs = latestReq.getVideoDelayMs();
            pathBlocked = !latestReq.canDrawPath();
            recordingStopped = latestReq.getRecording() != null && !latestReq.getRecording().isRecordingActive();
        }
    }

    private void setFeedback(String msg, boolean success) {
        this.lastActionBanner = msg;
        this.lastActionSuccess = success;
    }

    private VBox buildCompactSidebar() {
        VBox side = new VBox(10);
        side.setPrefWidth(62);
        side.setAlignment(Pos.TOP_CENTER);
        side.setPadding(new Insets(14, 6, 14, 6));
        side.setStyle("-fx-background-color: " + UiTheme.BG_SURFACE + ";"
                + "-fx-border-color: " + UiTheme.BORDER_SUBTLE + ";"
                + "-fx-border-width: 0 1 0 0;");

        Label logo = new Label("AE");
        logo.setStyle("-fx-text-fill: " + UiTheme.ACCENT_TEAL + "; -fx-font-size: 16px; -fx-font-weight: bold;");
        logo.setPadding(new Insets(2, 0, 12, 0));

        Button m1 = navIcon("M1", false);
        m1.setOnAction(e -> {
            if (onBackToQueue != null) {
                onBackToQueue.run();
            }
        });
        Button m2 = navIcon("M2", true);
        Button m3 = navIcon("M3", false);
        Button m4 = navIcon("M4", false);
        Button m5 = navIcon("M5", false);

        side.getChildren().addAll(logo, m1, m2, m3, m4, m5);
        return side;
    }

    private Button navIcon(String code, boolean active) {
        Button b = new Button(code);
        b.setPrefSize(44, 38);
        if (active) {
            b.setStyle("-fx-background-color: rgba(37,99,235,0.28);"
                    + "-fx-border-color: " + UiTheme.ACCENT_BLUE + ";"
                    + "-fx-border-width: 1.5; -fx-border-radius: 6; -fx-background-radius: 6;"
                    + "-fx-text-fill: " + UiTheme.TEXT_PRIMARY + "; -fx-font-size: 11px; -fx-font-weight: bold;");
        } else {
            b.setStyle("-fx-background-color: transparent; -fx-text-fill: " + UiTheme.TEXT_SECONDARY + ";"
                    + "-fx-font-size: 11px; -fx-cursor: hand;");
        }
        return b;
    }

    private VBox buildTopChrome() {
        VBox chrome = new VBox(0);

        HBox topBar = new HBox(12);
        topBar.setPadding(new Insets(10, 18, 10, 18));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-background-color: " + UiTheme.BG_SURFACE + ";"
                + "-fx-border-color: " + UiTheme.BORDER_SUBTLE + "; -fx-border-width: 0 0 1 0;");

        Label title = new Label("Screen M2  |  Vehicle Guidance Workspace");
        title.setStyle("-fx-text-fill: " + UiTheme.TEXT_PRIMARY + "; -fx-font-size: 14px; -fx-font-weight: bold;");

        Label reqBadge = new Label(activeRequestId + "  |  " + currentData.getVehicle().getVehicleId());
        reqBadge.setStyle(UiTheme.badgeStyle(UiTheme.ACCENT_SKY, "rgba(56,189,248,0.14)", "rgba(56,189,248,0.45)"));

        topStatusBadge = new Label();
        topDelayBadge = new Label();

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Label opInfo = new Label("Operator: " + currentData.getOperator().getFullName()
                + " (" + currentData.getOperator().getOperatorId() + ")");
        opInfo.setStyle("-fx-text-fill: " + UiTheme.TEXT_SECONDARY + "; -fx-font-size: 12px;");

        topBar.getChildren().addAll(title, reqBadge, topStatusBadge, topDelayBadge, sp, opInfo);

        HBox crumbBar = new HBox(8);
        crumbBar.setPadding(new Insets(6, 18, 6, 18));
        crumbBar.setAlignment(Pos.CENTER_LEFT);
        crumbBar.setStyle("-fx-background-color: " + UiTheme.BG_ROOT + ";"
                + "-fx-border-color: " + UiTheme.BORDER_SUBTLE + "; -fx-border-width: 0 0 1 0;");
        Label crumb = new Label("Assistance Queue  >  " + activeRequestId + "  >  "
                + currentData.getRequest().getProblemType().getDisplayName()
                + "  (" + currentData.getRequest().getPriorityLevel().getShortLabel() + ")");
        crumb.setStyle("-fx-text-fill: " + UiTheme.TEXT_MUTED + "; -fx-font-size: 11px;");
        crumbBar.getChildren().add(crumb);

        // Latency Lockout Warning Banner
        latencyBanner = new HBox(12);
        latencyBanner.setPadding(new Insets(9, 18, 9, 18));
        latencyBanner.setAlignment(Pos.CENTER_LEFT);
        latencyBanner.setStyle("-fx-background-color: rgba(251,146,60,0.18);"
                + "-fx-border-color: " + UiTheme.ACCENT_ORANGE + ";"
                + "-fx-border-width: 0 0 1.5 0;");
        Label warnTag = new Label("LATENCY LOCKOUT");
        warnTag.setStyle(UiTheme.badgeStyle("#0D1117", UiTheme.ACCENT_ORANGE, UiTheme.ACCENT_ORANGE));
        latencyBannerText = new Label();
        latencyBannerText.setStyle("-fx-text-fill: #FFEDD5; -fx-font-size: 12px; -fx-font-weight: bold;");
        latencyBanner.getChildren().addAll(warnTag, latencyBannerText);
        latencyBanner.setVisible(false);
        latencyBanner.setManaged(false);

        chrome.getChildren().addAll(topBar, crumbBar, latencyBanner);
        return chrome;
    }

    private VBox buildCenterWorkspace() {
        VBox center = new VBox(10);
        center.setPadding(new Insets(10, 12, 10, 14));

        // 2x2 Camera Grid
        GridPane camGrid = new GridPane();
        camGrid.setHgap(8);
        camGrid.setVgap(8);

        camGrid.add(buildCameraTile("FRONT CAM 1", "LIVE  |  30 fps", true, "blocked"), 0, 0);
        camGrid.add(buildCameraTile("LEFT CAM 2", "LIVE  |  30 fps", true, "left"), 1, 0);
        camGrid.add(buildCameraTile("RIGHT CAM 3: FEED UNAVAILABLE", "SIGNAL LOST", false, "lost"), 0, 1);
        camGrid.add(buildCameraTile("REAR CAM 4", "LIVE  |  30 fps", true, "rear"), 1, 1);

        // Route Map Panel
        VBox mapCard = new VBox(6);
        mapCard.setPadding(new Insets(8, 10, 10, 10));
        mapCard.setStyle(UiTheme.cardStyle());
        HBox mapHdr = new HBox(10);
        mapHdr.setAlignment(Pos.CENTER_LEFT);
        Label mapTitle = new Label("HD ROUTE MAP  |  South 90th St, New Cairo (Proposed Bypass Highlighted)");
        mapTitle.setStyle("-fx-text-fill: " + UiTheme.TEXT_PRIMARY + "; -fx-font-size: 11px; -fx-font-weight: bold;");
        Region msp = new Region();
        HBox.setHgrow(msp, Priority.ALWAYS);
        Label confLbl = new Label("AV Confidence: " + Math.round(currentData.getRequest().getConfidenceScore() * 100) + "%");
        confLbl.setStyle(UiTheme.badgeStyle(UiTheme.ACCENT_SKY, "rgba(56,189,248,0.12)", "rgba(56,189,248,0.4)"));
        mapHdr.getChildren().addAll(mapTitle, msp, confLbl);

        Canvas mapCanvas = drawRouteMapCanvas(860, 188);
        mapCard.getChildren().addAll(mapHdr, mapCanvas);

        center.getChildren().addAll(camGrid, mapCard);
        return center;
    }

    private VBox buildCameraTile(String label, String status, boolean live, String mode) {
        VBox tile = new VBox(0);
        tile.setStyle("-fx-background-color: #090D12;"
                + "-fx-border-color: " + (live ? UiTheme.BORDER_SUBTLE : UiTheme.ACCENT_ROSE) + ";"
                + "-fx-border-width: 1; -fx-border-radius: 5; -fx-background-radius: 5;");

        HBox bar = new HBox(8);
        bar.setPadding(new Insets(5, 10, 5, 10));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setStyle("-fx-background-color: " + UiTheme.BG_ELEVATED + ";"
                + "-fx-border-color: " + UiTheme.BORDER_SUBTLE + "; -fx-border-width: 0 0 1 0;");
        Label title = new Label(label);
        title.setStyle("-fx-text-fill: " + (live ? UiTheme.TEXT_PRIMARY : UiTheme.ACCENT_ROSE) + ";"
                + "-fx-font-size: 10px; -fx-font-weight: bold; -fx-font-family: " + UiTheme.FONT_MONO + ";");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        Label st = new Label(status);
        st.setStyle("-fx-text-fill: " + (live ? UiTheme.ACCENT_TEAL : UiTheme.ACCENT_ROSE) + ";"
                + "-fx-font-size: 10px; -fx-font-family: " + UiTheme.FONT_MONO + ";");
        bar.getChildren().addAll(title, sp, st);

        Canvas canvas = new Canvas(428, 152);
        drawCameraScene(canvas.getGraphicsContext2D(), 428, 152, mode);
        tile.getChildren().addAll(bar, canvas);
        return tile;
    }

    private void drawCameraScene(GraphicsContext gc, double w, double h, String mode) {
        if ("lost".equals(mode)) {
            gc.setFill(Color.web("#14171D"));
            gc.fillRect(0, 0, w, h);
            gc.setStroke(Color.web("#2B1A22"));
            gc.setLineWidth(6);
            for (double x = -h; x < w + h; x += 22) {
                gc.strokeLine(x, 0, x + h, h);
            }
            gc.setStroke(Color.web(UiTheme.ACCENT_ROSE, 0.55));
            gc.setLineWidth(1.5);
            gc.strokeRect(10, 10, w - 20, h - 20);
            gc.setFill(Color.web(UiTheme.ACCENT_ROSE));
            gc.setFont(Font.font("Consolas", FontWeight.BOLD, 14));
            gc.fillText("RIGHT CAM 3: FEED UNAVAILABLE", 88, h / 2 - 4);
            gc.setFill(Color.web(UiTheme.TEXT_SECONDARY));
            gc.setFont(Font.font("Consolas", 11));
            gc.fillText("DEGRADED SENSOR  |  NO TELEMETRY PACKETS", 78, h / 2 + 16);
            return;
        }

        // Sky / horizon gradient feel
        gc.setFill(Color.web("#131B26"));
        gc.fillRect(0, 0, w, h * 0.44);
        gc.setFill(Color.web("#1E242D"));
        gc.fillRect(0, h * 0.44, w, h * 0.56);

        // Buildings silhouettes
        gc.setFill(Color.web("#0D131B"));
        gc.fillRect(20, 22, 65, 45);
        gc.fillRect(100, 14, 48, 53);
        gc.fillRect(265, 18, 72, 49);
        gc.fillRect(352, 26, 62, 41);

        // Road lanes perspective
        gc.setFill(Color.web("#252C36"));
        gc.fillPolygon(
                new double[]{w * 0.36, w * 0.64, w * 0.96, w * 0.04},
                new double[]{h * 0.44, h * 0.44, h, h}, 4);
        gc.setStroke(Color.web("#8B949E", 0.5));
        gc.setLineWidth(1.8);
        gc.setLineDashes(10, 8);
        gc.strokeLine(w * 0.5, h * 0.46, w * 0.5, h);
        gc.setLineDashes();

        if ("blocked".equals(mode)) {
            // Double-parked delivery van + cones
            gc.setFill(Color.web("#334155"));
            gc.fillRoundRect(w * 0.41, h * 0.46, 86, 42, 6, 6);
            gc.setStroke(Color.web(UiTheme.ACCENT_ORANGE));
            gc.setLineWidth(1.8);
            gc.strokeRoundRect(w * 0.39, h * 0.44, 94, 48, 6, 6);
            gc.setFill(Color.web(UiTheme.ACCENT_ORANGE));
            gc.setFont(Font.font("Consolas", FontWeight.BOLD, 10));
            gc.fillText("OBSTACLE 0.94", w * 0.39 + 4, h * 0.41);
            // Teal bypass arc
            gc.setStroke(Color.web(UiTheme.ACCENT_TEAL));
            gc.setLineWidth(2.6);
            gc.setLineDashes(7, 5);
            gc.strokeLine(w * 0.36, h * 0.92, w * 0.25, h * 0.56);
            gc.strokeLine(w * 0.25, h * 0.56, w * 0.42, h * 0.45);
            gc.setLineDashes();
            // Cones
            gc.setFill(Color.web(UiTheme.ACCENT_ORANGE));
            gc.fillOval(w * 0.36, h * 0.63, 7, 7);
            gc.fillOval(w * 0.34, h * 0.72, 7, 7);
        } else if ("left".equals(mode)) {
            gc.setStroke(Color.web(UiTheme.ACCENT_TEAL, 0.75));
            gc.setLineWidth(1.6);
            gc.strokeRect(42, 74, 82, 46);
            gc.setFill(Color.web(UiTheme.ACCENT_TEAL));
            gc.setFont(Font.font("Consolas", 10));
            gc.fillText("ADJ LANE CLEAR", 44, 69);
        } else if ("rear".equals(mode)) {
            gc.setFill(Color.web("#2B3544"));
            gc.fillRoundRect(w * 0.44, h * 0.55, 52, 28, 5, 5);
            gc.setStroke(Color.web(UiTheme.ACCENT_SKY, 0.7));
            gc.setLineWidth(1.4);
            gc.strokeRect(w * 0.42, h * 0.53, 60, 32);
            gc.setFill(Color.web(UiTheme.ACCENT_SKY));
            gc.setFont(Font.font("Consolas", 10));
            gc.fillText("VEH 18m", w * 0.42, h * 0.50);
        }

        gc.setFill(Color.web(UiTheme.TEXT_SECONDARY, 0.85));
        gc.setFont(Font.font("Consolas", 10));
        gc.fillText("14:22:08 EET  |  HD 1080p", 10, h - 8);
    }

    private Canvas drawRouteMapCanvas(double w, double h) {
        Canvas canvas = new Canvas(w, h);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        gc.setFill(Color.web("#0E141C"));
        gc.fillRect(0, 0, w, h);

        // Subtle grid
        gc.setStroke(Color.web("#1C2430"));
        gc.setLineWidth(1);
        for (double x = 0; x < w; x += 40) {
            gc.strokeLine(x, 0, x, h);
        }
        for (double y = 0; y < h; y += 40) {
            gc.strokeLine(0, y, w, y);
        }

        // Main avenue horizontal
        gc.setFill(Color.web("#1F2937"));
        gc.fillRect(0, 62, w, 64);
        gc.setStroke(Color.web("#374151"));
        gc.setLineWidth(1.5);
        gc.strokeLine(0, 62, w, 62);
        gc.strokeLine(0, 126, w, 126);
        gc.setStroke(Color.web("#6B7280", 0.6));
        gc.setLineDashes(12, 10);
        gc.strokeLine(0, 94, w, 94);
        gc.setLineDashes();

        // Cross street
        gc.setFill(Color.web("#1F2937"));
        gc.fillRect(580, 0, 56, h);

        // Blocked zone
        gc.setFill(Color.web(UiTheme.ACCENT_ORANGE, 0.28));
        gc.fillRoundRect(350, 98, 125, 24, 5, 5);
        gc.setStroke(Color.web(UiTheme.ACCENT_ORANGE));
        gc.strokeRoundRect(350, 98, 125, 24, 5, 5);
        gc.setFill(Color.web("#FFEDD5"));
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 10));
        gc.fillText("BLOCKED VAN / CONES", 358, 114);

        // Proposed short bypass route
        gc.setStroke(Color.web(UiTheme.ACCENT_TEAL));
        gc.setLineWidth(3.5);
        gc.setLineDashes(9, 6);
        gc.strokePolyline(
                new double[]{180, 290, 340, 495, 545, 760},
                new double[]{110, 110, 78, 78, 110, 110}, 6);
        gc.setLineDashes();

        // Robotaxi marker
        gc.setFill(Color.web(UiTheme.ACCENT_BLUE));
        gc.fillRoundRect(138, 99, 44, 22, 6, 6);
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(138, 99, 44, 22, 6, 6);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 10));
        gc.fillText("RT-017", 142, 114);

        // Accessible drop-off bay
        gc.setFill(Color.web(UiTheme.ACCENT_SKY, 0.22));
        gc.fillRoundRect(685, 132, 132, 24, 5, 5);
        gc.setStroke(Color.web(UiTheme.ACCENT_SKY));
        gc.strokeRoundRect(685, 132, 132, 24, 5, 5);
        gc.setFill(Color.web(UiTheme.ACCENT_SKY));
        gc.fillText("GATE 3 STEP-FREE", 695, 148);

        // Street labels
        gc.setFill(Color.web(UiTheme.TEXT_SECONDARY));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
        gc.fillText("SOUTH 90TH ST (EASTBOUND)", 16, 48);
        gc.fillText("PROPOSED SHORT PATH (+14m)", 338, 52);
        return canvas;
    }

    private VBox buildRightTelemetryPanel() {
        VBox right = new VBox(10);
        right.setPrefWidth(306);
        right.setPadding(new Insets(10, 14, 10, 4));

        // Numeric VIDEO AGE Card
        videoAgeCard = new VBox(5);
        videoAgeCard.setPadding(new Insets(12, 14, 12, 14));
        videoAgeCard.setStyle(UiTheme.cardStyle());
        Label ageTitle = new Label("VIDEO AGE  (MAX 500 ms)");
        ageTitle.setStyle("-fx-text-fill: " + UiTheme.TEXT_SECONDARY + "; -fx-font-size: 10px; -fx-font-weight: bold;");
        HBox ageRow = new HBox(10);
        ageRow.setAlignment(Pos.BOTTOM_LEFT);
        videoAgeNumber = new Label();
        videoAgeNumber.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-font-family: " + UiTheme.FONT_MONO + ";");
        videoAgeState = new Label();
        ageRow.getChildren().addAll(videoAgeNumber, videoAgeState);
        HBox simBtns = new HBox(6);
        Button okSim = new Button("180 ms OK");
        okSim.setStyle(UiTheme.actionButtonStyle(UiTheme.BG_ELEVATED, UiTheme.ACCENT_TEAL, false));
        okSim.setOnAction(e -> latencyUpdate(180));
        Button lagSim = new Button("742 ms Lag");
        lagSim.setStyle(UiTheme.actionButtonStyle(UiTheme.BG_ELEVATED, UiTheme.ACCENT_ORANGE, false));
        lagSim.setOnAction(e -> latencyUpdate(742));
        simBtns.getChildren().addAll(okSim, lagSim);
        videoAgeCard.getChildren().addAll(ageTitle, ageRow, simBtns);

        // Passenger & Accessibility Card
        VBox paxCard = new VBox(6);
        paxCard.setPadding(new Insets(12, 14, 12, 14));
        paxCard.setStyle(UiTheme.cardStyle());
        Label paxTitle = new Label("PASSENGER & TRIP");
        paxTitle.setStyle("-fx-text-fill: " + UiTheme.TEXT_SECONDARY + "; -fx-font-size: 10px; -fx-font-weight: bold;");
        Passenger pax = currentData.getPassenger();
        Trip trip = currentData.getTrip();
        if (pax != null && trip != null) {
            Label nameLine = new Label(pax.getFullName() + "  (" + currentData.getPassengerLanguage() + ")");
            nameLine.setStyle("-fx-text-fill: " + UiTheme.TEXT_PRIMARY + "; -fx-font-size: 13px; -fx-font-weight: bold;");
            Label tripLine = new Label(trip.getTripId() + "  |  " + trip.getPickupLocation() + " -> " + trip.getDropoffLocation());
            tripLine.setWrapText(true);
            tripLine.setStyle("-fx-text-fill: " + UiTheme.TEXT_SECONDARY + "; -fx-font-size: 11px;");
            paxCard.getChildren().addAll(paxTitle, nameLine, tripLine);
            if (currentData.isAccessibilityRequired()) {
                Label accBadge = new Label("WHEELCHAIR ACCESS REQUIRED");
                accBadge.setStyle(UiTheme.badgeStyle(
                        UiTheme.ACCENT_SKY, "rgba(56,189,248,0.16)", "rgba(56,189,248,0.55)"));
                Label accDetail = new Label(pax.getAccessibilityNeeds());
                accDetail.setWrapText(true);
                accDetail.setStyle("-fx-text-fill: #BAE6FD; -fx-font-size: 11px;");
                paxCard.getChildren().addAll(accBadge, accDetail);
            }
            Label consentBadge = new Label(trip.hasAudioConsent()
                    ? "AUDIO CONSENT: GRANTED"
                    : "AUDIO CONSENT: DECLINED");
            consentBadge.setStyle(UiTheme.badgeStyle(
                    trip.hasAudioConsent() ? UiTheme.ACCENT_TEAL : UiTheme.ACCENT_ORANGE,
                    trip.hasAudioConsent() ? "rgba(45,212,191,0.14)" : "rgba(251,146,60,0.14)",
                    trip.hasAudioConsent() ? "rgba(45,212,191,0.45)" : "rgba(251,146,60,0.45)"));
            paxCard.getChildren().add(consentBadge);
        } else {
            Label empty = new Label("Empty Vehicle (No Active Passenger Trip)");
            empty.setStyle("-fx-text-fill: " + UiTheme.TEXT_SECONDARY + "; -fx-font-size: 12px;");
            paxCard.getChildren().addAll(paxTitle, empty);
        }

        // Violet Recording Notice Banner
        VBox recCard = new VBox(4);
        recCard.setPadding(new Insets(10, 14, 10, 14));
        recCard.setStyle("-fx-background-color: rgba(167,139,250,0.12);"
                + "-fx-border-color: rgba(167,139,250,0.55);"
                + "-fx-border-width: 1; -fx-border-radius: 6; -fx-background-radius: 6;");
        recTitleLabel = new Label();
        recTitleLabel.setStyle("-fx-text-fill: " + UiTheme.ACCENT_VIOLET + "; -fx-font-size: 11px; -fx-font-weight: bold;");
        recDetailLabel = new Label();
        recDetailLabel.setWrapText(true);
        recDetailLabel.setStyle("-fx-text-fill: " + UiTheme.TEXT_PRIMARY + "; -fx-font-size: 11px;");
        recCard.getChildren().addAll(recTitleLabel, recDetailLabel);

        // Feedback Banner
        feedbackBanner = new Label();
        feedbackBanner.setWrapText(true);
        feedbackBanner.setMaxWidth(Double.MAX_VALUE);
        feedbackBanner.setPadding(new Insets(8, 12, 8, 12));
        feedbackBanner.setVisible(false);
        feedbackBanner.setManaged(false);

        // Session Instruction Log
        VBox logCard = new VBox(6);
        logCard.setPadding(new Insets(10, 12, 10, 12));
        logCard.setStyle(UiTheme.cardStyle());
        VBox.setVgrow(logCard, Priority.ALWAYS);
        Label logTitle = new Label("SESSION INSTRUCTION LOG");
        logTitle.setStyle("-fx-text-fill: " + UiTheme.TEXT_SECONDARY + "; -fx-font-size: 10px; -fx-font-weight: bold;");
        logListBox = new VBox(5);
        logCard.getChildren().addAll(logTitle, logListBox);

        right.getChildren().addAll(videoAgeCard, paxCard, recCard, feedbackBanner, logCard);
        return right;
    }

    private VBox buildBottomCommandBar() {
        VBox bottom = new VBox(5);
        bottom.setPadding(new Insets(9, 16, 10, 16));
        bottom.setStyle("-fx-background-color: " + UiTheme.BG_SURFACE + ";"
                + "-fx-border-color: " + UiTheme.BORDER_SUBTLE + "; -fx-border-width: 1 0 0 0;");

        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);

        confirmPathBtn = new Button("[1] Confirm Path");
        confirmPathBtn.setOnAction(e -> onSubmitInstruction(InstructionType.CONFIRM_PATH, "lane:center-left-clear"));

        drawPathBtn = new Button("[2] Draw Short Path");
        drawPathBtn.setOnAction(e -> onSubmitInstruction(InstructionType.DRAW_SHORT_PATH, "bypass:14m-left-lane"));

        waitBtn = new Button("[3] Wait / Hold");
        waitBtn.setOnAction(e -> onSubmitInstruction(InstructionType.WAIT, "hold:safe-position"));

        endTripBtn = new Button("[4] End Trip");
        endTripBtn.setOnAction(e -> {
            if (currentData.isAccessibilityRequired()
                    && (currentData.getTrip() == null || !currentData.getTrip().isAccessibleDropoffConfirmed())) {
                promptAccessibilityModal(DEFAULT_NEED, DEFAULT_DROPOFF);
            } else {
                onSubmitInstruction(InstructionType.END_TRIP, "dropoff:Gate 3, South 90th St");
            }
        });

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Button fieldSupportBtn = new Button("Field Support");
        fieldSupportBtn.setStyle(UiTheme.actionButtonStyle(UiTheme.BG_ELEVATED, UiTheme.TEXT_PRIMARY, false));
        fieldSupportBtn.setOnAction(e -> setFeedback("Field support escalation ticket queued (UC05).", true));

        resolveBtn = new Button("Resolve Request [R]");
        resolveBtn.setOnAction(e -> onResolveRequest("Vehicle cleared obstacle and resumed normal route."));

        row.getChildren().addAll(confirmPathBtn, drawPathBtn, waitBtn, endTripBtn, sp, fieldSupportBtn, resolveBtn);

        Label safetyNote = new Label("Non-driving supervisory commands only. Direct steering, throttle, and braking are prohibited by policy (FR-08 / UC06).");
        safetyNote.setStyle("-fx-text-fill: " + UiTheme.TEXT_MUTED + "; -fx-font-size: 10px;");

        bottom.getChildren().addAll(row, safetyNote);
        return bottom;
    }

    private static String needText(String accessibilityNeed) {
        return "Passenger Salma H. (PAS-001) requires " + accessibilityNeed + ". "
                + "All three checks must be confirmed before End Trip is allowed (Assumption 4).";
    }

    private StackPane buildAccessibilityModal() {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(5, 8, 13, 0.78);");

        VBox card = new VBox(12);
        card.setMaxWidth(490);
        card.setMaxHeight(Region.USE_PREF_SIZE);
        card.setPadding(new Insets(22, 24, 22, 24));
        card.setStyle("-fx-background-color: " + UiTheme.BG_SURFACE + ";"
                + "-fx-border-color: " + UiTheme.ACCENT_SKY + ";"
                + "-fx-border-width: 1.5; -fx-border-radius: 10; -fx-background-radius: 10;"
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.78), 28, 0.3, 0, 10);");

        HBox hdr = new HBox(8);
        hdr.setAlignment(Pos.CENTER_LEFT);
        Label f4 = new Label("MODAL F4 / F4A");
        f4.setStyle(UiTheme.badgeStyle(UiTheme.ACCENT_SKY, "rgba(56,189,248,0.16)", "rgba(56,189,248,0.5)"));
        Label title = new Label("3-Point Accessible Drop-Off Verification");
        title.setStyle("-fx-text-fill: " + UiTheme.TEXT_PRIMARY + "; -fx-font-size: 15px; -fx-font-weight: bold;");
        hdr.getChildren().addAll(f4, title);

        Label sub = new Label(needText(DEFAULT_NEED));
        modalNeedLabel = sub;
        sub.setWrapText(true);
        sub.setStyle("-fx-text-fill: " + UiTheme.TEXT_SECONDARY + "; -fx-font-size: 12px;");

        Label locLbl = new Label("Drop-off Location:");
        locLbl.setStyle("-fx-text-fill: " + UiTheme.TEXT_PRIMARY + "; -fx-font-size: 12px; -fx-font-weight: bold;");
        dropoffField = new TextField(DEFAULT_DROPOFF);
        dropoffField.setStyle("-fx-background-color: " + UiTheme.BG_ELEVATED + ";"
                + "-fx-text-fill: " + UiTheme.TEXT_PRIMARY + ";"
                + "-fx-border-color: " + UiTheme.BORDER_SUBTLE + "; -fx-border-radius: 5; -fx-padding: 7 10 7 10;");

        chkRamp = styledCheck("1. Curb ramp is clear, level, and step-free");
        chkLane = styledCheck("2. Traffic lane is clear and vehicle hazard lights are active");
        chkInformed = styledCheck("3. Passenger informed via In-Car Display (English)");

        modalErrorLabel = new Label();
        modalErrorLabel.setWrapText(true);
        modalErrorLabel.setStyle("-fx-text-fill: " + UiTheme.ACCENT_ROSE + "; -fx-font-size: 11px; -fx-font-weight: bold;");

        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER_RIGHT);
        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle(UiTheme.actionButtonStyle(UiTheme.BG_ELEVATED, UiTheme.TEXT_PRIMARY, false));
        cancelBtn.setOnAction(e -> closeAccessibilityModal());

        Button confirmBtn = new Button("Confirm 3-Point Check & Unlock End Trip");
        confirmBtn.setStyle(UiTheme.actionButtonStyle(UiTheme.ACCENT_SKY, "#0D1117", false));
        confirmBtn.setOnAction(e -> {
            boolean ok = handler.confirmDropoffSuitability(
                    activeRequestId,
                    dropoffField.getText(),
                    chkRamp.isSelected(),
                    chkLane.isSelected(),
                    chkInformed.isSelected());
            if (!ok) {
                modalErrorLabel.setText("All three accessibility checks are required before ending the trip.");
            } else {
                refreshFromHandler();
                closeAccessibilityModal();
                setFeedback("3-point accessible drop-off verified and persisted. End Trip unlocked.", true);
                syncAllViews();
            }
        });
        actions.getChildren().addAll(cancelBtn, confirmBtn);

        card.getChildren().addAll(hdr, sub, locLbl, dropoffField, chkRamp, chkLane, chkInformed, modalErrorLabel, actions);
        overlay.getChildren().add(card);
        return overlay;
    }

    private CheckBox styledCheck(String text) {
        CheckBox cb = new CheckBox(text);
        cb.setStyle("-fx-text-fill: " + UiTheme.TEXT_PRIMARY + "; -fx-font-size: 12px; -fx-padding: 3 0 3 0;");
        return cb;
    }

    public void syncAllViews() {
        RequestStatus st = currentData.getRequest().getStatus();
        boolean isResolved = st == RequestStatus.RESOLVED;

        if (topStatusBadge != null) {
            String fg = isResolved ? UiTheme.ACCENT_TEAL : UiTheme.ACCENT_BLUE;
            String bg = isResolved ? "rgba(45,212,191,0.16)" : "rgba(37,99,235,0.20)";
            String bd = isResolved ? "rgba(45,212,191,0.5)" : "rgba(37,99,235,0.55)";
            topStatusBadge.setText(st.getDisplayName().toUpperCase());
            topStatusBadge.setStyle(UiTheme.badgeStyle(fg, bg, bd));
        }
        if (topDelayBadge != null) {
            topDelayBadge.setText(currentDelayMs + " ms");
            topDelayBadge.setStyle(UiTheme.badgeStyle(
                    pathBlocked ? UiTheme.ACCENT_ORANGE : UiTheme.ACCENT_TEAL,
                    pathBlocked ? "rgba(251,146,60,0.18)" : "rgba(45,212,191,0.14)",
                    pathBlocked ? "rgba(251,146,60,0.55)" : "rgba(45,212,191,0.45)"));
        }

        if (videoAgeNumber != null) {
            videoAgeNumber.setText(currentDelayMs + " ms");
            videoAgeNumber.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-font-family: " + UiTheme.FONT_MONO + ";"
                    + "-fx-text-fill: " + (pathBlocked ? UiTheme.ACCENT_ORANGE : UiTheme.ACCENT_TEAL) + ";");
            videoAgeState.setText(pathBlocked ? "LOCKED (> 500 ms)" : "OK (<= 500 ms)");
            videoAgeState.setStyle(UiTheme.badgeStyle(
                    pathBlocked ? UiTheme.ACCENT_ORANGE : UiTheme.ACCENT_TEAL,
                    pathBlocked ? "rgba(251,146,60,0.18)" : "rgba(45,212,191,0.14)",
                    pathBlocked ? "rgba(251,146,60,0.55)" : "rgba(45,212,191,0.45)"));
            videoAgeCard.setStyle("-fx-background-color: " + UiTheme.BG_SURFACE + ";"
                    + "-fx-border-color: " + (pathBlocked ? UiTheme.ACCENT_ORANGE : UiTheme.BORDER_SUBTLE) + ";"
                    + "-fx-border-width: " + (pathBlocked ? "1.5" : "1") + ";"
                    + "-fx-border-radius: 6; -fx-background-radius: 6;");
        }

        if (latencyBanner != null) {
            latencyBanner.setVisible(pathBlocked);
            latencyBanner.setManaged(pathBlocked);
            latencyBannerText.setText("Video delay is " + currentDelayMs
                    + " ms (> 500 ms safety threshold). [2] Draw Short Path is locked (UC17 / E17). "
                    + "Confirm Path, Wait / Hold, and End Trip remain available.");
        }

        Recording rec = currentData.getRecording();
        if (recTitleLabel != null) {
            if (recordingStopped || (rec != null && !rec.isRecordingActive())) {
                recTitleLabel.setText("RECORDING STOPPED  |  " + (rec == null ? "-" : rec.getRecordingId()));
                recDetailLabel.setText("Session ended. Retention: 30 days unless legal hold is applied.");
            } else if (rec != null) {
                recTitleLabel.setText("REC ACTIVE  |  " + rec.getRecordingId()
                        + (rec.isHasCabinAudio() ? "  (VIDEO + AUDIO)" : "  (VIDEO-ONLY)"));
                recDetailLabel.setText("Visible notice displayed on in-car screen. Expiry: 30 days.");
            } else {
                recTitleLabel.setText("RECORDING PENDING");
                recDetailLabel.setText("Waiting for active stream URI.");
            }
        }

        if (feedbackBanner != null) {
            boolean show = lastActionBanner != null && !lastActionBanner.isBlank();
            feedbackBanner.setVisible(show);
            feedbackBanner.setManaged(show);
            feedbackBanner.setText(lastActionBanner);
            String fg = lastActionSuccess ? UiTheme.ACCENT_TEAL : "#FECDD3";
            String bg = lastActionSuccess ? "rgba(45,212,191,0.14)" : "rgba(244,63,94,0.16)";
            String bd = lastActionSuccess ? "rgba(45,212,191,0.5)" : UiTheme.ACCENT_ROSE;
            feedbackBanner.setStyle("-fx-text-fill: " + fg + "; -fx-background-color: " + bg + ";"
                    + "-fx-border-color: " + bd + "; -fx-border-width: 1; -fx-border-radius: 5;"
                    + "-fx-background-radius: 5; -fx-font-size: 11px; -fx-font-weight: bold;");
        }

        if (logListBox != null) {
            logListBox.getChildren().clear();
            List<Instruction> items = currentData.getInstructions();
            if (items.isEmpty()) {
                Label empty = new Label("No instructions logged yet.");
                empty.setStyle("-fx-text-fill: " + UiTheme.TEXT_MUTED + "; -fx-font-size: 11px;");
                logListBox.getChildren().add(empty);
            } else {
                for (Instruction ins : items) {
                    VBox entry = new VBox(2);
                    entry.setPadding(new Insets(6, 8, 6, 8));
                    entry.setStyle("-fx-background-color: " + UiTheme.BG_ELEVATED + ";"
                            + "-fx-border-color: " + UiTheme.BORDER_SUBTLE + ";"
                            + "-fx-border-width: 1; -fx-border-radius: 4; -fx-background-radius: 4;");
                    String time = ins.getIssuedAt() == null ? "-" : ins.getIssuedAt().format(LOG_FMT);
                    Label head = new Label((ins.getInstructionId() == null ? "INS" : ins.getInstructionId())
                            + "  |  " + ins.getInstructionType().getDisplayName());
                    head.setStyle("-fx-text-fill: " + UiTheme.ACCENT_TEAL + "; -fx-font-size: 11px; -fx-font-weight: bold;");
                    Label meta = new Label(time + "  |  " + ins.getVideoDelayMs() + " ms  |  " + ins.getPathData());
                    meta.setWrapText(true);
                    meta.setStyle("-fx-text-fill: " + UiTheme.TEXT_SECONDARY + "; -fx-font-size: 10px; -fx-font-family: " + UiTheme.FONT_MONO + ";");
                    entry.getChildren().addAll(head, meta);
                    logListBox.getChildren().add(entry);
                }
            }
        }

        // Command buttons
        boolean disableAll = isResolved;
        confirmPathBtn.setDisable(disableAll);
        confirmPathBtn.setStyle(UiTheme.actionButtonStyle(UiTheme.ACCENT_TEAL, "#0D1117", disableAll));

        boolean drawDisabled = disableAll || pathBlocked;
        drawPathBtn.setDisable(drawDisabled);
        drawPathBtn.setText(pathBlocked ? "[2] Draw Path LOCKED" : "[2] Draw Short Path");
        drawPathBtn.setStyle(UiTheme.actionButtonStyle(UiTheme.ACCENT_BLUE, "#FFFFFF", drawDisabled));

        waitBtn.setDisable(disableAll);
        waitBtn.setStyle(UiTheme.actionButtonStyle(UiTheme.ACCENT_ORANGE, "#0D1117", disableAll));

        endTripBtn.setDisable(disableAll);
        endTripBtn.setStyle(UiTheme.actionButtonStyle(UiTheme.ACCENT_ROSE, "#FFFFFF", disableAll));

        resolveBtn.setDisable(isResolved);
        resolveBtn.setText(isResolved ? "Resolved" : "Resolve Request [R]");
        resolveBtn.setStyle(UiTheme.actionButtonStyle(
                isResolved ? UiTheme.BG_ELEVATED : "#1F6FEB", "#FFFFFF", isResolved));

        if (inCarDisplay != null) {
            Trip trip = currentData.getTrip();
            String lang = currentData.getPassengerLanguage();
            inCarDisplay.setTripDetails(
                    currentData.getVehicle().getVehicleId(),
                    trip == null ? null : trip.getTripId(),
                    isResolved
                            ? "Obstacle cleared. Your trip is continuing normally."
                            : "Specialist " + currentData.getOperator().getFullName() + " is assisting your vehicle.");
            inCarDisplay.showRecordingNotice(lang, currentData.isAudioRecordingActive());
            if (recordingStopped || (rec != null && !rec.isRecordingActive())) {
                inCarDisplay.showRecordingEnded();
            }
            inCarDisplay.showRequestStatus(lang, st);
        }
    }
}
