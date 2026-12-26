package com.autonomyegypt.ras.view;

import com.autonomyegypt.ras.domain.RequestStatus;
import javafx.geometry.Insets;
import javafx.geometry.NodeOrientation;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Secondary passenger-facing In-Car Display window (Deliverable 4 + UC22/UC06).
 * Displays recording transparency notice and localized EN/AR status message.
 */
public class InCarDisplayWindow {
    private Stage stage;
    private String vehicleId = "RT-017";
    private String tripId = "TRP-88210";
    private String language = "English";
    private boolean audioActive = true;
    private RequestStatus status = RequestStatus.GUIDANCE_ACTIVE;
    private String detailText = "A remote specialist is assisting your vehicle.";
    private boolean recordingStopped = false;

    private Label titleLabel;
    private Label recordingBadge;
    private Label recordingDesc;
    private Label statusChip;
    private Label messageHeadline;
    private Label messageDetail;
    private Label tripMeta;
    private VBox messageBox;

    public void showRequestStatus(String language, RequestStatus status) {
        setLanguage(language);
        this.status = status == null ? RequestStatus.PENDING : status;
        refreshNodes();
    }

    public void showRecordingNotice(String language, boolean hasAudio) {
        setLanguage(language);
        this.audioActive = hasAudio;
        this.recordingStopped = false;
        refreshNodes();
    }

    public void showRecordingEnded() {
        this.recordingStopped = true;
        refreshNodes();
    }

    public void setTripDetails(String vehicleId, String tripId, String detailText) {
        this.vehicleId = vehicleId == null ? "-" : vehicleId;
        this.tripId = tripId == null ? "Empty Vehicle" : tripId;
        this.detailText = detailText == null ? "" : detailText;
        refreshNodes();
    }

    private void setLanguage(String language) {
        this.language = (language == null || language.isBlank()) ? "Arabic" : language;
    }

    public VBox buildDisplayPanel() {
        VBox root = new VBox(12);
        root.setPadding(new Insets(16));
        root.setPrefWidth(360);
        root.setStyle("-fx-background-color: #0B1220;"
                + "-fx-border-color: " + UiTheme.ACCENT_SKY + ";"
                + "-fx-border-width: 1.5;"
                + "-fx-border-radius: 10;"
                + "-fx-background-radius: 10;"
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.72), 22, 0.25, 0, 8);");

        HBox header = new HBox(8);
        header.setAlignment(Pos.CENTER_LEFT);
        titleLabel = new Label("IN-CAR PASSENGER DISPLAY");
        titleLabel.setStyle("-fx-text-fill: " + UiTheme.ACCENT_SKY + ";"
                + "-fx-font-size: 11px; -fx-font-weight: bold; -fx-font-family: " + UiTheme.FONT_STACK + ";");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        tripMeta = new Label();
        tripMeta.setStyle("-fx-text-fill: " + UiTheme.TEXT_SECONDARY + ";"
                + "-fx-font-size: 11px; -fx-font-family: " + UiTheme.FONT_MONO + ";");
        header.getChildren().addAll(titleLabel, spacer, tripMeta);

        VBox recBox = new VBox(4);
        recBox.setPadding(new Insets(10, 12, 10, 12));
        recBox.setStyle("-fx-background-color: rgba(167,139,250,0.12);"
                + "-fx-border-color: rgba(167,139,250,0.55);"
                + "-fx-border-width: 1; -fx-border-radius: 6; -fx-background-radius: 6;");
        recordingBadge = new Label();
        recordingBadge.setStyle("-fx-text-fill: " + UiTheme.ACCENT_VIOLET + ";"
                + "-fx-font-size: 11px; -fx-font-weight: bold; -fx-font-family: " + UiTheme.FONT_STACK + ";");
        recordingDesc = new Label();
        recordingDesc.setWrapText(true);
        recordingDesc.setStyle("-fx-text-fill: " + UiTheme.TEXT_PRIMARY + ";"
                + "-fx-font-size: 11px; -fx-font-family: " + UiTheme.FONT_STACK + ";");
        recBox.getChildren().addAll(recordingBadge, recordingDesc);

        messageBox = new VBox(8);
        messageBox.setPadding(new Insets(14));
        messageBox.setStyle("-fx-background-color: " + UiTheme.BG_SURFACE + ";"
                + "-fx-border-color: " + UiTheme.BORDER_SUBTLE + ";"
                + "-fx-border-width: 1; -fx-border-radius: 8; -fx-background-radius: 8;");

        statusChip = new Label();
        messageHeadline = new Label();
        messageHeadline.setWrapText(true);
        messageHeadline.setStyle("-fx-text-fill: " + UiTheme.TEXT_PRIMARY + ";"
                + "-fx-font-size: 16px; -fx-font-weight: bold; -fx-font-family: " + UiTheme.FONT_STACK + ";");
        messageDetail = new Label();
        messageDetail.setWrapText(true);
        messageDetail.setStyle("-fx-text-fill: " + UiTheme.TEXT_SECONDARY + ";"
                + "-fx-font-size: 12px; -fx-font-family: " + UiTheme.FONT_STACK + ";");

        messageBox.getChildren().addAll(statusChip, messageHeadline, messageDetail);

        Label footer = new Label("Language: English / Arabic  |  AutonomyEgypt Safety Notice");
        footer.setStyle("-fx-text-fill: " + UiTheme.TEXT_MUTED + ";"
                + "-fx-font-size: 10px; -fx-font-family: " + UiTheme.FONT_STACK + ";");

        root.getChildren().addAll(header, recBox, messageBox, footer);
        refreshNodes();
        return root;
    }

    public void showWindow(double x, double y) {
        if (stage == null) {
            stage = new Stage();
            stage.setTitle("In-Car Display - " + vehicleId);
            Scene scene = new Scene(buildDisplayPanel(), 390, 290);
            stage.setScene(scene);
        }
        stage.setX(x);
        stage.setY(y);
        if (!stage.isShowing()) {
            stage.show();
        }
        refreshNodes();
    }

    private void refreshNodes() {
        if (tripMeta == null) {
            return;
        }
        boolean isArabic = "Arabic".equalsIgnoreCase(language) || "ar".equalsIgnoreCase(language);
        tripMeta.setText(vehicleId + " | " + tripId);

        if (recordingStopped) {
            recordingBadge.setText("RECORDING ENDED");
            recordingDesc.setText(isArabic
                    ? "Session ended. Recording stopped."
                    : "Assistance session ended. Cabin recording has stopped.");
        } else if (audioActive) {
            recordingBadge.setText("REC ACTIVE: VIDEO + AUDIO");
            recordingDesc.setText(isArabic
                    ? "Notice: Video and cabin audio recording active (consent granted)."
                    : "Notice: Video + Audio recording active (passenger consent granted).");
        } else {
            recordingBadge.setText("REC ACTIVE: VIDEO-ONLY");
            recordingDesc.setText(isArabic
                    ? "Notice: Video-only recording active (no cabin audio)."
                    : "Notice: Video-Only recording active (no cabin audio consent).");
        }

        String chipColor = UiTheme.ACCENT_BLUE;
        String chipBg = "rgba(37,99,235,0.18)";
        String chipBorder = "rgba(37,99,235,0.55)";
        if (status == RequestStatus.RESOLVED) {
            chipColor = UiTheme.ACCENT_TEAL;
            chipBg = "rgba(45,212,191,0.16)";
            chipBorder = "rgba(45,212,191,0.55)";
        } else if (status == RequestStatus.SAFE_STOP) {
            chipColor = UiTheme.ACCENT_ORANGE;
            chipBg = "rgba(251,146,60,0.16)";
            chipBorder = "rgba(251,146,60,0.55)";
        }
        statusChip.setStyle(UiTheme.badgeStyle(chipColor, chipBg, chipBorder));
        statusChip.setText(isArabic ? arabicStatus(status) : status.getDisplayName().toUpperCase());

        messageBox.setNodeOrientation(isArabic ? NodeOrientation.RIGHT_TO_LEFT : NodeOrientation.LEFT_TO_RIGHT);
        messageHeadline.setText(isArabic ? arabicHeadline(status) : englishHeadline(status));
        if (detailText.isBlank()) {
            messageDetail.setText(isArabic
                    ? "AutonomyEgypt remote operations team is monitoring your trip."
                    : "AutonomyEgypt remote operations team is monitoring your trip.");
        } else {
            messageDetail.setText(detailText);
        }
    }

    private String englishHeadline(RequestStatus st) {
        switch (st) {
            case PENDING:
                return "Connecting you with a specialist...";
            case ASSIGNED:
                return "Specialist assigned to your vehicle.";
            case GUIDANCE_ACTIVE:
                return "Remote guidance is active.";
            case SAFE_STOP:
                return "Vehicle is stopping safely.";
            case RESOLVED:
                return "Issue resolved. Thank you for riding.";
            default:
                return "Vehicle status updated.";
        }
    }

    private String arabicStatus(RequestStatus st) {
        switch (st) {
            case PENDING:
                return "\u0642\u064A\u062F \u0627\u0644\u0627\u0646\u062A\u0638\u0627\u0631";
            case ASSIGNED:
                return "\u062A\u0645 \u0627\u0644\u062A\u0639\u064A\u064A\u0646";
            case GUIDANCE_ACTIVE:
                return "\u0627\u0644\u062A\u0648\u062C\u064A\u0647 \u0646\u0634\u0637";
            case SAFE_STOP:
                return "\u062A\u0648\u0642\u0641 \u0622\u0645\u0646";
            case RESOLVED:
                return "\u062A\u0645 \u0627\u0644\u062D\u0644";
            default:
                return st.getDisplayName();
        }
    }

    private String arabicHeadline(RequestStatus st) {
        switch (st) {
            case RESOLVED:
                return "\u062A\u0645 \u062D\u0644 \u0627\u0644\u0645\u0634\u0643\u0644\u0629. \u0634\u0643\u0631\u0627 \u0644\u0627\u0633\u062A\u062E\u062F\u0627\u0645\u0643 \u0627\u0644\u062E\u062F\u0645\u0629.";
            case SAFE_STOP:
                return "\u0627\u0644\u0645\u0631\u0643\u0628\u0629 \u062A\u062A\u0648\u0642\u0641 \u0628\u0634\u0643\u0644 \u0622\u0645\u0646.";
            default:
                return "\u0641\u0631\u064A\u0642 \u0627\u0644\u062F\u0639\u0645 \u0639\u0646 \u0628\u0639\u062F \u064A\u062A\u0627\u0628\u0639 \u0631\u062D\u0644\u062A\u0643.";
        }
    }
}
