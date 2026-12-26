package com.autonomyegypt.ras.view;

import com.autonomyegypt.ras.controller.VehicleGuidanceHandler;
import com.autonomyegypt.ras.domain.AssistanceRequest;
import com.autonomyegypt.ras.domain.AuthorizedOperator;
import com.autonomyegypt.ras.domain.PriorityLevel;
import com.autonomyegypt.ras.domain.WorkspaceData;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Deliverable 4 Screen M1: Assistance Request Priority Queue.
 * Delegates all operations to VehicleGuidanceHandler with zero SQL or DA imports.
 */
public class AssistanceQueueWindow {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final VehicleGuidanceHandler handler;
    private final Consumer<WorkspaceData> onOpenWorkspace;

    private String selectedOperatorId = "OP-101";
    private String selectedRequestId = "REQ-24117";
    private String bannerMessage = "";

    private VBox queueRowsBox;
    private HBox accessDeniedBanner;
    private Label accessDeniedLabel;
    private ComboBox<String> operatorCombo;
    private Label operatorRoleBadge;
    private Label queueCountLabel;

    public AssistanceQueueWindow(VehicleGuidanceHandler handler,
                                 Consumer<WorkspaceData> onOpenWorkspace) {
        this.handler = handler;
        this.onOpenWorkspace = onOpenWorkspace;
    }

    public Scene createScene() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + UiTheme.BG_ROOT + ";");

        root.setLeft(buildSidebar());
        root.setTop(buildTopBar());
        root.setCenter(buildMainContent());

        loadQueue();
        return new Scene(root, 1280, 800);
    }

    public void selectOperator(String operatorId) {
        this.selectedOperatorId = operatorId;
        if (operatorCombo != null) {
            for (String item : operatorCombo.getItems()) {
                if (item.startsWith(operatorId)) {
                    operatorCombo.setValue(item);
                    break;
                }
            }
        }
        updateOperatorBadge();
        loadQueue();
    }

    public void selectRequest(String requestId, String operatorId) {
        this.selectedRequestId = requestId;
        this.selectedOperatorId = operatorId;
        loadQueue();
        openSelectedRequest();
    }

    public void showAccessDenied(String message) {
        this.bannerMessage = message == null ? "" : message;
        if (accessDeniedBanner != null && accessDeniedLabel != null) {
            boolean visible = !this.bannerMessage.isBlank();
            accessDeniedLabel.setText(this.bannerMessage);
            accessDeniedBanner.setVisible(visible);
            accessDeniedBanner.setManaged(visible);
        }
    }

    private void openSelectedRequest() {
        showAccessDenied("");
        try {
            WorkspaceData data = handler.openAssistanceRequest(selectedRequestId, selectedOperatorId);
            if (onOpenWorkspace != null) {
                onOpenWorkspace.accept(data);
            }
        } catch (SecurityException ex) {
            showAccessDenied("ACCESS DENIED: " + ex.getMessage());
        } catch (RuntimeException ex) {
            showAccessDenied("ERROR: " + ex.getMessage());
        }
    }

    private VBox buildSidebar() {
        VBox side = new VBox(8);
        side.setPrefWidth(210);
        side.setPadding(new Insets(18, 12, 18, 12));
        side.setStyle("-fx-background-color: " + UiTheme.BG_SURFACE + ";"
                + "-fx-border-color: " + UiTheme.BORDER_SUBTLE + ";"
                + "-fx-border-width: 0 1 0 0;");

        Label brand = new Label("AUTONOMY EGYPT");
        brand.setStyle("-fx-text-fill: " + UiTheme.ACCENT_TEAL + ";"
                + "-fx-font-size: 13px; -fx-font-weight: bold; -fx-font-family: " + UiTheme.FONT_STACK + ";");
        Label sub = new Label("Remote Assistance Ops");
        sub.setStyle("-fx-text-fill: " + UiTheme.TEXT_MUTED + ";"
                + "-fx-font-size: 11px; -fx-font-family: " + UiTheme.FONT_STACK + ";");

        VBox brandBox = new VBox(2, brand, sub);
        brandBox.setPadding(new Insets(0, 6, 16, 6));

        side.getChildren().addAll(
                brandBox,
                sidebarItem("M1  Assistance Queue", true),
                sidebarItem("M2  Vehicle Guidance", false),
                sidebarItem("M3  Safety Escalations", false),
                sidebarItem("M4  Interrupted Trips", false),
                sidebarItem("M5  Field Support", false),
                sidebarItem("M6  Regulatory Reports", false)
        );

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        VBox legend = new VBox(5);
        legend.setPadding(new Insets(12));
        legend.setStyle("-fx-background-color: " + UiTheme.BG_ELEVATED + ";"
                + "-fx-border-color: " + UiTheme.BORDER_SUBTLE + ";"
                + "-fx-border-width: 1; -fx-border-radius: 6; -fx-background-radius: 6;");
        Label legendTitle = new Label("PRIORITY ORDER");
        legendTitle.setStyle("-fx-text-fill: " + UiTheme.TEXT_SECONDARY + ";"
                + "-fx-font-size: 10px; -fx-font-weight: bold;");
        legend.getChildren().addAll(
                legendTitle,
                legendLine("P1", "Dangerous Stop", UiTheme.ACCENT_ROSE),
                legendLine("P2", "Passenger Safety", UiTheme.ACCENT_ORANGE),
                legendLine("P3", "Blocked Traffic", UiTheme.ACCENT_SKY),
                legendLine("P4", "Comfort", UiTheme.ACCENT_TEAL)
        );

        side.getChildren().addAll(spacer, legend);
        return side;
    }

    private HBox legendLine(String code, String label, String colorHex) {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);
        Label c = new Label(code);
        c.setStyle("-fx-text-fill: " + colorHex + "; -fx-font-size: 11px; -fx-font-weight: bold; "
                + "-fx-font-family: " + UiTheme.FONT_MONO + ";");
        Label t = new Label(label);
        t.setStyle("-fx-text-fill: " + UiTheme.TEXT_SECONDARY + "; -fx-font-size: 11px;");
        row.getChildren().addAll(c, t);
        return row;
    }

    private Label sidebarItem(String text, boolean active) {
        Label lbl = new Label(text);
        lbl.setMaxWidth(Double.MAX_VALUE);
        lbl.setPadding(new Insets(9, 12, 9, 12));
        if (active) {
            lbl.setStyle("-fx-background-color: rgba(37,99,235,0.20);"
                    + "-fx-border-color: " + UiTheme.ACCENT_BLUE + ";"
                    + "-fx-border-width: 0 0 0 3;"
                    + "-fx-background-radius: 4;"
                    + "-fx-text-fill: " + UiTheme.TEXT_PRIMARY + ";"
                    + "-fx-font-size: 12px; -fx-font-weight: bold; -fx-font-family: " + UiTheme.FONT_STACK + ";");
        } else {
            lbl.setStyle("-fx-text-fill: " + UiTheme.TEXT_SECONDARY + ";"
                    + "-fx-font-size: 12px; -fx-font-family: " + UiTheme.FONT_STACK + ";");
        }
        return lbl;
    }

    private HBox buildTopBar() {
        HBox top = new HBox(14);
        top.setPadding(new Insets(12, 20, 12, 20));
        top.setAlignment(Pos.CENTER_LEFT);
        top.setStyle("-fx-background-color: " + UiTheme.BG_SURFACE + ";"
                + "-fx-border-color: " + UiTheme.BORDER_SUBTLE + ";"
                + "-fx-border-width: 0 0 1 0;");

        Label screenTitle = new Label("Screen M1  |  Assistance Request Queue");
        screenTitle.setStyle("-fx-text-fill: " + UiTheme.TEXT_PRIMARY + ";"
                + "-fx-font-size: 15px; -fx-font-weight: bold; -fx-font-family: " + UiTheme.FONT_STACK + ";");

        Label liveBadge = new Label("LINK OK");
        liveBadge.setStyle(UiTheme.badgeStyle(
                UiTheme.ACCENT_TEAL, "rgba(45,212,191,0.14)", "rgba(45,212,191,0.45)"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label opLbl = new Label("Active Operator:");
        opLbl.setStyle("-fx-text-fill: " + UiTheme.TEXT_SECONDARY + "; -fx-font-size: 12px;");

        operatorCombo = new ComboBox<>();
        operatorCombo.getItems().addAll(
                "OP-101 | Karim Adel (Remote Assistant)",
                "OP-201 | Nadia Kamel (Shift Supervisor)",
                "OP-102 | Mariam Said (Remote Assistant)"
        );
        operatorCombo.setValue("OP-101 | Karim Adel (Remote Assistant)");
        operatorCombo.setStyle("-fx-background-color: " + UiTheme.BG_ELEVATED + ";"
                + "-fx-text-fill: " + UiTheme.TEXT_PRIMARY + ";"
                + "-fx-border-color: " + UiTheme.BORDER_SUBTLE + ";"
                + "-fx-border-radius: 5; -fx-background-radius: 5; -fx-font-size: 12px;");
        operatorCombo.setButtonCell(new javafx.scene.control.ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item);
                setStyle("-fx-text-fill: " + UiTheme.TEXT_PRIMARY + ";"
                        + "-fx-background-color: transparent;"
                        + "-fx-font-size: 12px;");
            }
        });
        operatorCombo.setCellFactory(lv -> new javafx.scene.control.ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item);
                setStyle("-fx-text-fill: " + UiTheme.TEXT_PRIMARY + ";"
                        + "-fx-background-color: " + UiTheme.BG_ELEVATED + ";"
                        + "-fx-font-size: 12px; -fx-padding: 6 10 6 10;");
            }
        });
        operatorCombo.setOnAction(e -> {
            String val = operatorCombo.getValue();
            if (val != null && val.contains(" | ")) {
                selectedOperatorId = val.substring(0, val.indexOf(" | "));
                updateOperatorBadge();
                loadQueue();
            }
        });

        operatorRoleBadge = new Label();
        updateOperatorBadge();

        top.getChildren().addAll(screenTitle, liveBadge, spacer, opLbl, operatorCombo, operatorRoleBadge);
        return top;
    }

    private void updateOperatorBadge() {
        if (operatorRoleBadge == null) {
            return;
        }
        AuthorizedOperator op = handler.findOperator(selectedOperatorId);
        if (op != null && op.getClass().getSimpleName().equals("ShiftSupervisor")) {
            operatorRoleBadge.setText("SUPERVISOR (P1 UNASSIGNED ONLY)");
            operatorRoleBadge.setStyle(UiTheme.badgeStyle(
                    UiTheme.ACCENT_ORANGE, "rgba(251,146,60,0.14)", "rgba(251,146,60,0.5)"));
        } else {
            operatorRoleBadge.setText("REMOTE ASSISTANT");
            operatorRoleBadge.setStyle(UiTheme.badgeStyle(
                    UiTheme.ACCENT_BLUE, "rgba(37,99,235,0.18)", "rgba(37,99,235,0.55)"));
        }
    }

    private VBox buildMainContent() {
        VBox content = new VBox(16);
        content.setPadding(new Insets(20, 24, 20, 24));

        // Summary KPI strip
        HBox kpiStrip = new HBox(12);
        queueCountLabel = new Label("4 Open Requests");
        kpiStrip.getChildren().addAll(
                kpiCard("OPEN QUEUE", queueCountLabel, UiTheme.ACCENT_SKY),
                kpiValueCard("PRIORITY RULE", "P1 > P2 > P3 > P4", UiTheme.ACCENT_TEAL),
                kpiValueCard("SUPERVISOR POLICY", "Assumption 1: P1 Unassigned Only", UiTheme.ACCENT_ORANGE),
                kpiValueCard("LATENCY LIMIT", "500 ms (Path Draw)", UiTheme.ACCENT_VIOLET)
        );
        for (int i = 0; i < kpiStrip.getChildren().size(); i++) {
            HBox.setHgrow(kpiStrip.getChildren().get(i), Priority.ALWAYS);
        }

        // Rose Access Denied banner
        accessDeniedBanner = new HBox(12);
        accessDeniedBanner.setAlignment(Pos.CENTER_LEFT);
        accessDeniedBanner.setPadding(new Insets(12, 16, 12, 16));
        accessDeniedBanner.setStyle("-fx-background-color: rgba(244,63,94,0.16);"
                + "-fx-border-color: " + UiTheme.ACCENT_ROSE + ";"
                + "-fx-border-width: 1.5; -fx-border-radius: 6; -fx-background-radius: 6;");
        Label denyIcon = new Label("BLOCKED");
        denyIcon.setStyle(UiTheme.badgeStyle(
                "#FFFFFF", UiTheme.ACCENT_ROSE, UiTheme.ACCENT_ROSE));
        accessDeniedLabel = new Label();
        accessDeniedLabel.setWrapText(true);
        accessDeniedLabel.setStyle("-fx-text-fill: #FECDD3; -fx-font-size: 13px; -fx-font-weight: bold;");
        accessDeniedBanner.getChildren().addAll(denyIcon, accessDeniedLabel);
        accessDeniedBanner.setVisible(false);
        accessDeniedBanner.setManaged(false);

        // Queue table container
        VBox tableCard = new VBox(0);
        tableCard.setStyle(UiTheme.cardStyle());

        HBox tableTitleBar = new HBox(12);
        tableTitleBar.setPadding(new Insets(14, 18, 12, 18));
        tableTitleBar.setAlignment(Pos.CENTER_LEFT);
        tableTitleBar.setStyle("-fx-border-color: " + UiTheme.BORDER_SUBTLE + "; -fx-border-width: 0 0 1 0;");
        Label tblTitle = new Label("Live Priority Queue (SQLite Persisted)");
        tblTitle.setStyle("-fx-text-fill: " + UiTheme.TEXT_PRIMARY + "; -fx-font-size: 14px; -fx-font-weight: bold;");
        Label tblHint = new Label("Select a request row and click Open Workspace to launch M2.");
        tblHint.setStyle("-fx-text-fill: " + UiTheme.TEXT_SECONDARY + "; -fx-font-size: 12px;");
        Region tSpacer = new Region();
        HBox.setHgrow(tSpacer, Priority.ALWAYS);
        Button refreshBtn = new Button("Refresh Queue");
        refreshBtn.setStyle(UiTheme.actionButtonStyle(UiTheme.BG_ELEVATED, UiTheme.TEXT_PRIMARY, false));
        refreshBtn.setOnAction(e -> loadQueue());
        tableTitleBar.getChildren().addAll(tblTitle, tblHint, tSpacer, refreshBtn);

        GridPane headerRow = createQueueGrid();
        headerRow.setPadding(new Insets(10, 18, 10, 18));
        headerRow.setStyle("-fx-background-color: " + UiTheme.BG_ELEVATED + ";"
                + "-fx-border-color: " + UiTheme.BORDER_SUBTLE + "; -fx-border-width: 0 0 1 0;");
        String[] headers = {"PRIORITY", "REQUEST ID", "VEHICLE", "PROBLEM TYPE", "STATUS", "ASSIGNED TO", "VIDEO AGE", "RAISED", "ACCESS"};
        for (int i = 0; i < headers.length; i++) {
            Label h = new Label(headers[i]);
            h.setStyle("-fx-text-fill: " + UiTheme.TEXT_SECONDARY + "; -fx-font-size: 10px; -fx-font-weight: bold;");
            headerRow.add(h, i, 0);
        }

        queueRowsBox = new VBox(0);
        tableCard.getChildren().addAll(tableTitleBar, headerRow, queueRowsBox);

        // Action bar
        HBox actionBar = new HBox(12);
        actionBar.setAlignment(Pos.CENTER_RIGHT);
        actionBar.setPadding(new Insets(4, 0, 0, 0));

        Label ruleNote = new Label("ShiftSupervisor temporary access is revoked immediately when a RemoteAssistant claims the request.");
        ruleNote.setStyle("-fx-text-fill: " + UiTheme.TEXT_MUTED + "; -fx-font-size: 11px;");
        Region aSpacer = new Region();
        HBox.setHgrow(aSpacer, Priority.ALWAYS);

        Button openBtn = new Button("Open Workspace  [Enter]");
        openBtn.setStyle(UiTheme.actionButtonStyle(UiTheme.ACCENT_BLUE, "#FFFFFF", false));
        openBtn.setOnAction(e -> selectRequest(selectedRequestId, selectedOperatorId));

        actionBar.getChildren().addAll(ruleNote, aSpacer, openBtn);

        content.getChildren().addAll(kpiStrip, accessDeniedBanner, tableCard, actionBar);
        return content;
    }

    private VBox kpiCard(String title, Label valueLabel, String accent) {
        VBox box = new VBox(4);
        box.setPadding(new Insets(12, 16, 12, 16));
        box.setStyle(UiTheme.cardStyle());
        Label t = new Label(title);
        t.setStyle("-fx-text-fill: " + UiTheme.TEXT_MUTED + "; -fx-font-size: 10px; -fx-font-weight: bold;");
        valueLabel.setStyle("-fx-text-fill: " + accent + "; -fx-font-size: 14px; -fx-font-weight: bold;");
        box.getChildren().addAll(t, valueLabel);
        return box;
    }

    private VBox kpiValueCard(String title, String val, String accent) {
        return kpiCard(title, new Label(val), accent);
    }

    private GridPane createQueueGrid() {
        GridPane g = new GridPane();
        g.setHgap(10);
        double[] widths = {8, 12, 9, 16, 12, 15, 9, 9, 10};
        for (double w : widths) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(w);
            g.getColumnConstraints().add(cc);
        }
        return g;
    }

    public void loadQueue() {
        if (queueRowsBox == null) {
            return;
        }
        queueRowsBox.getChildren().clear();
        List<AssistanceRequest> list = handler.getPriorityQueue();
        AuthorizedOperator activeOp = handler.findOperator(selectedOperatorId);
        if (queueCountLabel != null) {
            queueCountLabel.setText(list.size() + " Open Requests");
        }

        for (AssistanceRequest req : list) {
            boolean selected = req.getRequestId().equals(selectedRequestId);
            boolean authorized = activeOp != null && req.isAuthorized(activeOp);

            GridPane row = createQueueGrid();
            row.setPadding(new Insets(13, 18, 13, 18));
            String rowBg = selected ? "rgba(37,99,235,0.14)" : UiTheme.BG_SURFACE;
            String borderLeft = selected ? UiTheme.ACCENT_BLUE : "transparent";
            row.setStyle("-fx-background-color: " + rowBg + ";"
                    + "-fx-border-color: " + UiTheme.BORDER_SUBTLE + " " + UiTheme.BORDER_SUBTLE
                    + " " + UiTheme.BORDER_SUBTLE + " " + borderLeft + ";"
                    + "-fx-border-width: 0 0 1 3;"
                    + "-fx-cursor: hand;");
            row.setOnMouseClicked(e -> {
                selectedRequestId = req.getRequestId();
                showAccessDenied("");
                loadQueue();
            });

            Label pBadge = priorityBadge(req.getPriorityLevel());
            Label idLbl = monoCell(req.getRequestId(), UiTheme.TEXT_PRIMARY, true);
            Label vehLbl = monoCell(req.getVehicle() == null ? "-" : req.getVehicle().getVehicleId(),
                    UiTheme.ACCENT_SKY, true);
            Label probLbl = textCell(req.getProblemType().getDisplayName(), UiTheme.TEXT_PRIMARY);
            Label statusLbl = statusBadge(req.getStatus().getDisplayName());
            String assignedStr = req.getAssignedOperator() == null
                    ? "Unassigned"
                    : req.getAssignedOperator().getFullName();
            Label assignedLbl = textCell(assignedStr,
                    req.getAssignedOperator() == null ? UiTheme.ACCENT_TEAL : UiTheme.TEXT_SECONDARY);
            Label delayLbl = monoCell(req.getVideoDelayMs() + " ms",
                    req.getVideoDelayMs() > 500 ? UiTheme.ACCENT_ROSE : UiTheme.ACCENT_TEAL, false);
            Label raisedLbl = monoCell(req.getRaisedAt() == null ? "-" : req.getRaisedAt().format(TIME_FMT),
                    UiTheme.TEXT_SECONDARY, false);
            Label accessLbl = authorized
                    ? makeBadge("ALLOWED", UiTheme.ACCENT_TEAL, "rgba(45,212,191,0.14)", "rgba(45,212,191,0.45)")
                    : makeBadge("DENIED", UiTheme.ACCENT_ROSE, "rgba(244,63,94,0.16)", "rgba(244,63,94,0.5)");

            row.add(pBadge, 0, 0);
            row.add(idLbl, 1, 0);
            row.add(vehLbl, 2, 0);
            row.add(probLbl, 3, 0);
            row.add(statusLbl, 4, 0);
            row.add(assignedLbl, 5, 0);
            row.add(delayLbl, 6, 0);
            row.add(raisedLbl, 7, 0);
            row.add(accessLbl, 8, 0);

            queueRowsBox.getChildren().add(row);
        }
    }

    private Label priorityBadge(PriorityLevel level) {
        switch (level) {
            case P1_DANGEROUS:
                return makeBadge("P1", UiTheme.ACCENT_ROSE, "rgba(244,63,94,0.18)", "rgba(244,63,94,0.55)");
            case P2_SAFETY:
                return makeBadge("P2", UiTheme.ACCENT_ORANGE, "rgba(251,146,60,0.16)", "rgba(251,146,60,0.5)");
            case P3_BLOCKED:
                return makeBadge("P3", UiTheme.ACCENT_SKY, "rgba(56,189,248,0.16)", "rgba(56,189,248,0.5)");
            default:
                return makeBadge("P4", UiTheme.ACCENT_TEAL, "rgba(45,212,191,0.14)", "rgba(45,212,191,0.45)");
        }
    }

    private Label statusBadge(String text) {
        return makeBadge(text.toUpperCase(), UiTheme.TEXT_PRIMARY,
                "rgba(139,148,158,0.14)", "rgba(139,148,158,0.35)");
    }

    private Label makeBadge(String text, String fg, String bg, String border) {
        Label l = new Label(text);
        l.setStyle(UiTheme.badgeStyle(fg, bg, border));
        return l;
    }

    private Label monoCell(String text, String fg, boolean bold) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: " + fg + "; -fx-font-size: 12px; -fx-font-family: " + UiTheme.FONT_MONO + ";"
                + (bold ? "-fx-font-weight: bold;" : ""));
        return l;
    }

    private Label textCell(String text, String fg) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: " + fg + "; -fx-font-size: 12px; -fx-font-family: " + UiTheme.FONT_STACK + ";");
        return l;
    }
}
