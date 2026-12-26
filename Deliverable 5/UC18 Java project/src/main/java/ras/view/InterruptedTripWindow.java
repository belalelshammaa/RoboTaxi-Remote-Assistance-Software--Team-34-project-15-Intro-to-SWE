package ras.view;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.NodeOrientation;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ras.dataaccess.DataAccessException;
import ras.domain.InterruptedTripHandler;
import ras.domain.InterruptionResult;
import ras.domain.LegalHoldConfirmation;
import ras.domain.SafeStop;
import ras.domain.TripContext;

/** Console screen M4, Interrupted Trips. It shows data and passes every action to the handler. */
public class InterruptedTripWindow {

    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final List<String> ACCESS_CHECKS = List.of("The kerb is level or has a usable ramp.",
            "The exit is clear of traffic and other obstructions.", "The passenger was informed on the in-car screen (%s).");
    private static final List<String> SAFETY_CHECK = List.of("The taxi can stop here and the passenger can exit safely.");

    private final InterruptedTripHandler handler;
    private final InCarDisplayWindow inCarDisplay;
    private final VBox page = new VBox(16);
    private Stage stage;

    // What is on the screen now. The business state is kept by the domain objects.
    private TripContext context;
    private String requestId;
    private String chosenCoords;
    private Boolean accessibilityNeed = false;
    private final Set<String> rejectedOnScreen = new HashSet<>();
    private final List<String[]> log = new ArrayList<>();
    private InterruptionResult result;
    private LegalHoldConfirmation evidence;

    public InterruptedTripWindow(InterruptedTripHandler handler, InCarDisplayWindow inCarDisplay) {
        this.handler = handler;
        this.inCarDisplay = inCarDisplay;
    }

    public void show(Stage stage) {
        this.stage = stage;
        page.getStyleClass().add("page");
        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        BorderPane content = new BorderPane(scroll);
        content.setTop(topBar());
        BorderPane root = new BorderPane(content);
        root.setLeft(sidebar());
        stage.setTitle("RAS Console");
        stage.setScene(Ui.scene(root, 1280, 800));
        showStartPage(null);
        stage.show();
    }

    // ---------------------------------------------------------------- actions of the remote assistant

    public void openInterruption(String tripId, String requestId, String reason) {
        try {
            context = handler.initiateTripInterruption(tripId, requestId, reason);
        } catch (IllegalArgumentException | IllegalStateException e) {
            showStartPage(e.getMessage(), tripId, requestId, reason);
            return;
        } catch (DataAccessException e) {
            showStartPage("The database is not available. Nothing was changed.", tripId, requestId, reason);
            return;
        }
        this.requestId = requestId;
        chosenCoords = null;
        rejectedOnScreen.clear();
        log.clear();
        result = null;
        evidence = null;
        inCarDisplay.open(stage, context.vehicleId());
        showStopsPage();
    }

    public void chooseStop(String locationCoords) {
        accessibilityNeed = handler.selectDropOffLocation(context.tripId(), locationCoords);
        chosenCoords = locationCoords;
        rejectedOnScreen.remove(locationCoords);
        showStopsPage();
    }

    public void confirmStop() {
        Boolean ok = accessibilityNeed ? handler.confirmAccessibleDropOff(context.tripId(), chosenCoords)
                                       : handler.confirmSafeDropOff(context.tripId(), chosenCoords);
        if (!ok) return;
        addLog(stopName(chosenCoords) + " verified by Karim Adel.", "");
        showReviewPage();
    }

    public void rejectStop() {
        Boolean stopsLeft = handler.rejectDropOffLocation(context.tripId(), chosenCoords);
        addLog(stopName(chosenCoords) + " rejected.", "warn");
        rejectedOnScreen.add(chosenCoords);
        String rejected = chosenCoords;
        chosenCoords = null;
        showStopsPage(rejected, stopsLeft);
    }

    public void keepTrip() {
        handler.keepTripActive(context.tripId());
        showKeptActivePage();
    }

    public void endTrip() {
        try {
            result = handler.finalizeInterruptedTrip(context.tripId());
        } catch (DataAccessException | IllegalStateException e) {
            showStartPage("Ending trip " + context.tripId() + " was not completed. " + e.getMessage() + " Check the trip before you try again.");
            return;
        }
        addLog("Trip ended. Fare set to 0 EGP.", "");
        addLog("Refund " + result.refundId() + " saved.", "good");
        if (result.hasReplacement()) addLog(result.replacementVehicleId() + " dispatched.", "good");
        else addLog("No car. " + result.cxEscalationId() + " opened.", "warn");
        showResultPage();
    }

    public void linkEvidence() {
        evidence = handler.linkEvidenceToIncident(context.tripId(), requestId);
        if (evidence == null) addLog("No incident or recording to link.", "warn");
        else addLog(evidence.recordingId() + " on hold for " + evidence.incidentId() + ".", "good");
        showResultPage();
    }

    // ---------------------------------------------------------------- pages

    private void showStartPage(String error) { showStartPage(error, "", "", null); }

    private void showStartPage(String error, String tripId, String requestId, String reason) {
        TextField tripField = new TextField(tripId);
        tripField.setId("tripId");
        tripField.setPromptText("TRP-88210");
        TextField requestField = new TextField(requestId);
        requestField.setId("requestId");
        requestField.setPromptText("REQ-24117");
        ComboBox<String> reasonBox = new ComboBox<>(FXCollections.observableArrayList("Road closure", "Mechanical fault", "Medical emergency", "Unsafe to continue"));
        reasonBox.setId("reason");
        reasonBox.setPromptText("Choose a reason");
        reasonBox.setValue(reason);
        reasonBox.setMaxWidth(Double.MAX_VALUE);
        Button open = Ui.button("open", "Open early drop-off", Ui.RIGHT, "primary",
                () -> openInterruption(tripField.getText().trim(), requestField.getText().trim(), reasonBox.getValue()));
        open.disableProperty().bind(tripField.textProperty().isEmpty().or(requestField.textProperty().isEmpty()).or(reasonBox.valueProperty().isNull()));
        VBox form = Ui.card(Ui.label("Trip to interrupt", "card-title"), field("Trip", tripField), field("Assistance request", requestField),
                field("Reason", reasonBox), Ui.row(0, Ui.gap(), open));
        form.setMaxWidth(560);
        page.getChildren().setAll(Ui.label("Interrupted trips", "title"),
                Ui.text("End a trip early when the car cannot continue. Nothing changes until you confirm the last step.", "muted"));
        if (error != null) page.getChildren().add(Ui.banner("critical", Ui.ALERT, "The trip was not opened", error));
        page.getChildren().add(form);
    }

    private void showStopsPage() { showStopsPage(null, true); }

    private void showStopsPage(String justRejected, Boolean stopsLeft) {
        VBox options = Ui.card(Ui.label("Drop-off options", "card-title"),
                new StopMap(480, context.vehicleId(), context.safeStops(), rejectedOnScreen, chosenCoords));
        for (int i = 0; i < context.safeStops().size(); i++) options.getChildren().add(stopRow(i, context.safeStops().get(i)));
        if (context.safeStops().isEmpty()) options.getChildren().add(Ui.text("There is no safe stop within 500 m.", "body"));

        VBox side = new VBox(16);
        if (!stopsLeft || context.safeStops().isEmpty()) {
            side.getChildren().add(Ui.card(Ui.label("End trip blocked", "card-title"),
                    Ui.banner("critical", Ui.ALERT, "No suitable stop left", "The trip and the fare are unchanged."),
                    grow(Ui.button("keepTrip", "Keep trip active", Ui.RIGHT, "primary", this::keepTrip))));
        } else if (justRejected != null) {
            SafeStop next = context.safeStops().stream().filter(s -> !rejectedOnScreen.contains(s.coordinates())).findFirst().orElseThrow();
            side.getChildren().add(Ui.card(Ui.label("End trip blocked", "card-title"),
                    Ui.banner("critical", Ui.ALERT, stopName(justRejected) + " rejected", "Choose another point. The trip and fare are unchanged."),
                    Ui.row(10, Ui.label(stopName(justRejected), "value"), Ui.gap(),
                            Ui.button("undo", "Undo rejection", Ui.UNDO, "secondary", () -> chooseStop(justRejected))),
                    grow(Ui.button("chooseNext", "Choose " + StopMap.shortName(next), Ui.RIGHT, "primary", () -> chooseStop(next.coordinates())))));
        } else if (chosenCoords == null) {
            side.getChildren().add(Ui.card(Ui.label("Choose a stop", "card-title"),
                    Ui.text("Pick the point where the passenger can leave the car. The checks appear here.", "muted")));
        } else {
            side.getChildren().add(checksCard());
        }
        side.getChildren().add(Ui.card(Ui.detail("Current fare", money(context.fareAmount())),
                Ui.text("The fare changes only when you end the trip. Selecting another point clears the checks.", "small")));
        page.getChildren().setAll(header("Early drop-off / " + context.tripId(), "Trip active", "good"), stepper(chosenCoords == null ? 1 : 2), columns(options, side));
    }

    private VBox checksCard() {
        List<String> checks = accessibilityNeed ? ACCESS_CHECKS : SAFETY_CHECK;
        List<CheckBox> boxes = new ArrayList<>();
        Label progress = Ui.label("", "small");
        Button next = Ui.button("confirmStop", "Review trip", Ui.RIGHT, "primary", this::confirmStop);
        VBox card = Ui.card(Ui.row(10, Ui.label("Check " + stopName(chosenCoords), "card-title"), Ui.gap(), Ui.chip(context.passengerLanguage(), null)));
        if (accessibilityNeed) card.getChildren().add(withIcon(Ui.label("Step-free exit required", "info-text"), Ui.ACCESS));
        for (String check : checks) {
            CheckBox box = new CheckBox(String.format(check, context.passengerLanguage()));
            box.setId("check" + boxes.size());
            box.setWrapText(true);
            box.setMaxWidth(Double.MAX_VALUE);
            box.getStyleClass().add("check-row");
            boxes.add(box);
            box.selectedProperty().addListener((o, a, b) -> refreshChecks(boxes, progress, next));
        }
        card.getChildren().addAll(boxes);
        card.getChildren().addAll(progress, Ui.row(10, Ui.button("rejectStop", "Reject point", Ui.BAN, "danger", this::rejectStop), Ui.gap(), next));
        refreshChecks(boxes, progress, next);
        return card;
    }

    private void refreshChecks(List<CheckBox> boxes, Label progress, Button next) {
        long done = boxes.stream().filter(CheckBox::isSelected).count();
        progress.setText(done + " of " + boxes.size() + " checks complete at " + stopName(chosenCoords));
        next.setDisable(done < boxes.size());
    }

    private void showReviewPage() {
        VBox review = Ui.card(Ui.label("Review before ending the trip", "card-title"),
                Ui.row(10, Ui.label(stopName(chosenCoords), "value"), Ui.gap(), Ui.chip("Verified", Ui.OK, "good")),
                new StopMap(480, context.vehicleId(), context.safeStops(), rejectedOnScreen, chosenCoords),
                Ui.line(), Ui.detail("Fare after confirmation", money(context.fareAmount()) + " to 0 EGP", "good-text"),
                Ui.text("Ending this trip cancels the fare and starts a replacement search. This action cannot be undone.", "body"),
                Ui.row(10, Ui.button("change", "Change drop-off", Ui.LEFT, "link", () -> { chosenCoords = null; showStopsPage(); }), Ui.gap(),
                        Ui.button("endTrip", "End trip and cancel fare", Ui.FLAG, "danger", this::endTrip)));
        VBox side = new VBox(16, tripDetails(), Ui.banner("info", Ui.INFO, "Trip still active", "No refund has been issued."));
        page.getChildren().setAll(header("Early drop-off / " + context.tripId(), "Trip active", "good"), stepper(3), columns(review, side));
    }

    private void showResultPage() {
        VBox main = new VBox(16, Ui.card(Ui.row(10, Ui.label("Fare cancellation", "card-title"), Ui.gap(), Ui.chip("Cancelled", Ui.OK, "good")),
                Ui.row(10, Ui.label(money(result.newFare()), "big-number"), Ui.label("was " + money(result.cancelledFare()), "muted")), Ui.line(),
                Ui.detail("Refund reference", result.refundId()), Ui.detail("Trip ended", result.endTime().format(CLOCK)), Ui.detail("Drop-off", result.dropOffLocation())));
        if (result.hasReplacement()) {
            main.getChildren().add(Ui.card(Ui.row(10, Ui.label(result.replacementVehicleId() + " is on the way", "card-title", "good-text"), Ui.gap(), Ui.chip("Dispatched", Ui.CHECK, "good")),
                    Ui.detail("Replacement trip", result.replacementTripId()), Ui.detail("Pickup", result.dropOffLocation()),
                    Ui.detail("Vehicle", context.hasAccessibilityNeed() ? "Wheelchair accessible" : "Standard"),
                    Ui.detail("Arrival estimate", result.etaMinutes() + " minutes", "info-text")));
        } else {
            main.getChildren().add(Ui.card(withIcon(Ui.label("No replacement available", "card-title", "warn-text"), Ui.ALERT),
                    Ui.text("The case was sent to Customer Experience. The fare remains cancelled.", "body"), Ui.detail("Escalation", result.cxEscalationId(), "warn-text")));
        }
        if (context.dangerousStop()) main.getChildren().add(evidenceCard());
        VBox side = new VBox(16, inCarCard(), activityLog(), grow(Ui.button("done", "Open another trip", Ui.RIGHT, "primary", () -> showStartPage(null))));
        page.getChildren().setAll(header("Interrupted trip / " + context.tripId(), "Interrupted", "warn"), stepper(4), columns(main, side));
    }

    private VBox evidenceCard() {
        if (evidence == null) {
            return Ui.card(Ui.label("Incident evidence", "card-title"), Ui.row(10, Ui.label("This request was a dangerous stop.", "muted"), Ui.gap(),
                    Ui.button("linkEvidence", "Link recording to incident", Ui.LINK, "secondary", this::linkEvidence)));
        }
        return Ui.card(Ui.row(10, Ui.label("Incident evidence", "card-title"), Ui.gap(), Ui.chip("On hold", Ui.OK, "violet")),
                Ui.detail("Incident", evidence.incidentId()), Ui.detail("Recording", evidence.recordingId()),
                Ui.text("The 30-day deletion no longer applies to this recording.", "small"));
    }

    private void showKeptActivePage() {
        VBox main = Ui.card(Ui.label("Rejected locations", "card-title"), new StopMap(480, context.vehicleId(), context.safeStops(), rejectedOnScreen, null),
                Ui.text("Keep the trip open while arranging another safe exit. Restore a point only if conditions have changed.", "body"),
                Ui.row(10, Ui.gap(), Ui.button("reviewStops", "Review stops", Ui.PIN, "secondary",
                        () -> openInterruption(context.tripId(), requestId, context.reason()))));
        page.getChildren().setAll(header("Trip kept active / " + context.tripId(), "Trip active", "good"),
                Ui.banner("good", Ui.OK, "No interruption recorded", "The original fare stays at " + money(context.fareAmount()) + "."),
                columns(main, new VBox(16, tripDetails(), inCarCard())));
    }

    // ---------------------------------------------------------------- parts of the pages

    private Node stopRow(int index, SafeStop stop) {
        boolean chosen = stop.coordinates().equals(chosenCoords), rejected = rejectedOnScreen.contains(stop.coordinates());
        String[] words = stop.name().split(", ", 2);
        VBox name = new VBox(2, Ui.label(words[0], "value"), Ui.label(stop.distanceMetres() + " m" + (words.length > 1 ? " \u2022 " + words[1] : ""), "small"));
        Node state = chosen ? Ui.chip("Selected", Ui.CHECK, "good") : rejected ? Ui.chip("Rejected", Ui.BAN, "critical") : Ui.icon(Ui.CHEVRON, 16);
        Button row = new Button();
        row.setId("stop" + StopMap.letter(index));
        row.setGraphic(Ui.row(12, Ui.label(StopMap.letter(index), "badge"), name, Ui.gap(), state));
        row.getStyleClass().add("stop-row");
        if (chosen) row.getStyleClass().add("chosen");
        row.setMaxWidth(Double.MAX_VALUE);
        ((HBox) row.getGraphic()).prefWidthProperty().bind(row.widthProperty().subtract(32));
        row.setOnAction(e -> chooseStop(stop.coordinates()));
        return row;
    }

    private Node header(String title, String status, String style) {
        HBox chips = Ui.row(8, Ui.chip(requestId, null), Ui.chip(context.vehicleId(), Ui.CAR), Ui.chip(context.passengerName(), Ui.USER), Ui.chip(status, null, style));
        return new VBox(8, Ui.label(title, "title"), chips);
    }

    private Node stepper(int current) {
        String[] names = { "Select a stop", "Confirm suitability", "End trip", "Replacement" };
        HBox bar = Ui.row(10);
        for (int i = 1; i <= names.length; i++) {
            String state = i < current ? "done" : i == current ? "now" : "later";
            Label number = Ui.label(i < current ? "" : String.valueOf(i), "step-number", state);
            if (i < current) number.setGraphic(Ui.icon(Ui.CHECK, 11));
            bar.getChildren().addAll(number, Ui.label(names[i - 1], "step", state));
            if (i < names.length) {
                Region line = Ui.line();
                HBox.setHgrow(line, Priority.ALWAYS);
                bar.getChildren().add(line);
            }
        }
        return bar;
    }

    private VBox tripDetails() {
        VBox card = Ui.card(Ui.label("Trip details", "card-title"), Ui.detail("Passenger", context.passengerName()), Ui.detail("Language", context.passengerLanguage()),
                Ui.detail("Reason", context.reason()), Ui.detail("Current fare", money(context.fareAmount())));
        if (context.hasAccessibilityNeed()) card.getChildren().addAll(Ui.line(), withIcon(Ui.label(context.accessibilityNeed(), "info-text"), Ui.ACCESS));
        return card;
    }

    private VBox inCarCard() {
        Label message = Ui.text(inCarDisplay.getMessage(), "in-car-text");
        message.setNodeOrientation(inCarDisplay.isArabic() ? NodeOrientation.RIGHT_TO_LEFT : NodeOrientation.LEFT_TO_RIGHT);
        message.setMaxWidth(Double.MAX_VALUE);
        if (inCarDisplay.isArabic()) message.getStyleClass().add("arabic");
        VBox card = Ui.card(Ui.row(10, withIcon(Ui.label("IN-CAR DISPLAY", "section"), Ui.SCREEN), Ui.gap(), Ui.chip(inCarDisplay.getLanguage(), null, "sky")),
                message, Ui.label("Delivered at " + inCarDisplay.getDeliveredAt(), "good-text"));
        card.getStyleClass().add("in-car-card");
        return card;
    }

    private VBox activityLog() {
        VBox card = Ui.card(Ui.label("Activity log", "card-title"));
        for (String[] entry : log) {
            Label text = Ui.text(entry[1], "body");
            if (!entry[2].isEmpty()) text.getStyleClass().add(entry[2] + "-text");
            card.getChildren().add(Ui.row(12, Ui.label(entry[0], "mono"), text));
        }
        return card;
    }

    private Node sidebar() {
        VBox bar = new VBox(4, Ui.row(10, Ui.label("R", "logo"), new VBox(Ui.label("RAS Console", "brand"), Ui.label("Autonomy Egypt Mobility", "small"))),
                Ui.label("LIVE OPERATIONS", "section"), menu("Assistance Queue", Ui.LAYERS, false), menu("Vehicle Guidance", Ui.ROUTE, false), menu("Field Support", Ui.WRENCH, false),
                Ui.label("TRIPS & PASSENGERS", "section"), menu("Interrupted Trips", Ui.CAR, true), Ui.label("SHIFT", "section"), menu("Shift Handover", Ui.REPEAT, false),
                Ui.label("COMPLIANCE", "section"), menu("Regulatory Reports", Ui.FILE, false));
        Region space = new Region();
        VBox.setVgrow(space, Priority.ALWAYS);
        bar.getChildren().addAll(space, Ui.line(), Ui.row(10, Ui.label("KA", "avatar"), new VBox(Ui.label("Karim Adel", "value"), Ui.label("Remote Assistant", "small"))));
        bar.getStyleClass().add("sidebar");
        return bar;
    }

    private Node menu(String name, String icon, boolean active) {
        Label item = withIcon(Ui.label(name, "menu"), icon);
        item.setMaxWidth(Double.MAX_VALUE);
        if (active) item.getStyleClass().add("active");
        return item;
    }

    private Node topBar() {
        HBox bar = Ui.row(10, Ui.label("Trips & Passengers", "muted"), Ui.icon(Ui.CHEVRON, 13), Ui.label("Interrupted Trips", "value"), Ui.gap(), Ui.chip("New Cairo", Ui.PIN), Ui.label("Evening shift", "muted"));
        bar.getStyleClass().add("top-bar");
        return bar;
    }

    private static HBox columns(VBox left, VBox right) {
        left.setPrefWidth(512);
        left.setMinWidth(512);
        HBox.setHgrow(right, Priority.ALWAYS);
        HBox columns = new HBox(16, left, right);
        columns.setAlignment(Pos.TOP_LEFT);
        columns.setPadding(new Insets(0, 0, 10, 0));
        return columns;
    }

    private static VBox field(String name, Region input) { return new VBox(6, Ui.label(name, "muted"), input); }

    private static Label withIcon(Label label, String icon) {
        label.setGraphic(Ui.icon(icon, 16));
        return label;
    }

    private static Button grow(Button button) {
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }

    private static String money(Double amount) { return Math.round(amount) + " EGP"; }

    private String stopName(String coords) {
        return context.safeStops().stream().filter(s -> s.coordinates().equals(coords)).map(StopMap::shortName).findFirst().orElse("");
    }

    private void addLog(String text, String style) { log.add(new String[] { LocalTime.now().format(CLOCK), text, style }); }
}
