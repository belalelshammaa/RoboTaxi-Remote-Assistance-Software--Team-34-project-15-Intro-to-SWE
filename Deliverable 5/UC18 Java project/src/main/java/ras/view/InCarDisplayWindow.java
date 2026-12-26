package ras.view;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import javafx.geometry.NodeOrientation;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ras.domain.TripUpdate;

/** The screen inside the car. It owns the wording of every update in Arabic and English. */
public class InCarDisplayWindow {

    private static final Map<TripUpdate, String> ENGLISH = Map.of(
            TripUpdate.STOP_SELECTED, "We need to end this trip early. We are checking a safe exit for you at %s.",
            TripUpdate.TRIP_KEPT_ACTIVE, "Your trip is still active. We are checking another exit for you.",
            TripUpdate.TRIP_ENDED, "Your trip has ended. Your fare is cancelled. You owe 0 EGP. We are looking for a replacement car.",
            TripUpdate.REPLACEMENT_SENT, "Your fare is cancelled. You owe 0 EGP. Meet car %s at %s in %s minutes.",
            TripUpdate.NO_REPLACEMENT, "Your fare is cancelled. You owe 0 EGP. No replacement car is available now. Our customer team will contact you.");

    private static final Map<TripUpdate, String> ARABIC = Map.of(
            TripUpdate.STOP_SELECTED, "سننهي الرحلة مبكرا. نتأكد الآن من مكان نزول آمن لك: %s.",
            TripUpdate.TRIP_KEPT_ACTIVE, "رحلتك ما زالت مستمرة. نبحث لك عن مخرج آخر.",
            TripUpdate.TRIP_ENDED, "انتهت رحلتك. ألغينا الأجرة بالكامل، ولن تدفع أي مبلغ. نبحث لك عن سيارة بديلة.",
            TripUpdate.REPLACEMENT_SENT, "ألغينا أجرة رحلتك بالكامل. ستصل السيارة البديلة %s إلى %s خلال %s دقائق.",
            TripUpdate.NO_REPLACEMENT, "ألغينا أجرة رحلتك بالكامل. لا توجد سيارة بديلة الآن. سيتواصل معك فريق خدمة العملاء.");

    private String vehicleId = "";
    private String message = "";
    private String language = "English";
    private String deliveredAt = "";
    private Stage stage;
    private Label messageLabel;
    private Label footer;

    public void showTripUpdate(String language, TripUpdate update, String... details) {
        this.language = language;
        this.message = String.format((isArabic() ? ARABIC : ENGLISH).get(update), (Object[]) details);
        this.deliveredAt = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        render();
    }

    /** Opens the screen of the given car next to the console. */
    void open(Stage owner, String vehicleId) {
        this.vehicleId = vehicleId;
        if (stage == null) {
            messageLabel = Ui.label("", "in-car-message");
            messageLabel.setWrapText(true);
            footer = Ui.label("", "muted");
            VBox root = new VBox(18, new HBox(Ui.label("AUTONOMY EGYPT MOBILITY", "section")), messageLabel, footer);
            root.getStyleClass().add("in-car");
            stage = new Stage();
            stage.initOwner(owner);
            stage.setScene(Ui.scene(root, 560, 300));
            stage.setX(owner.getX() + owner.getWidth() - 590);
            stage.setY(owner.getY() + owner.getHeight() - 340);
        }
        message = "";
        deliveredAt = "";
        render();
    }

    private void render() {
        if (stage == null) return;
        stage.setTitle("In-car screen " + vehicleId);
        messageLabel.setText(message);
        messageLabel.getStyleClass().remove("arabic");
        if (isArabic()) messageLabel.getStyleClass().add("arabic");
        messageLabel.getParent().setNodeOrientation(isArabic() ? NodeOrientation.RIGHT_TO_LEFT : NodeOrientation.LEFT_TO_RIGHT);
        footer.setText(vehicleId + "  " + deliveredAt);
        if (!message.isEmpty() && !stage.isShowing()) stage.show();
    }

    boolean isArabic() { return "Arabic".equalsIgnoreCase(language); }
    String getMessage() { return message; }
    String getLanguage() { return language; }
    String getDeliveredAt() { return deliveredAt; }
    Stage getStage() { return stage; }
}
