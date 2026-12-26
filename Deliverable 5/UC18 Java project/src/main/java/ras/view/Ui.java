package ras.view;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Font;

/** Small building blocks shared by the screens. */
final class Ui {

    static final String CHECK = "M20 6 9 17l-5-5";
    static final String RIGHT = "M5 12h14 M12 5l7 7-7 7";
    static final String LEFT = "M19 12H5 M12 19l-7-7 7-7";
    static final String CHEVRON = "M9 18l6-6-6-6";
    static final String CIRCLE = "M22 12a10 10 0 1 1-20 0 10 10 0 0 1 20 0z ";
    static final String BAN = CIRCLE + "M4.9 4.9 19.1 19.1";
    static final String INFO = CIRCLE + "M12 16v-4 M12 8h.01";
    static final String OK = CIRCLE + "M16 9.5l-5 5-2.5-2.5";
    static final String ALERT = "M10.29 3.86 1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z M12 9v4 M12 17h.01";
    static final String USER = "M19 21v-2a4 4 0 0 0-4-4H9a4 4 0 0 0-4 4v2 M16 7a4 4 0 1 1-8 0 4 4 0 0 1 8 0z";
    static final String PIN = "M20 10c0 6-8 12-8 12s-8-6-8-12a8 8 0 0 1 16 0z M15 10a3 3 0 1 1-6 0 3 3 0 0 1 6 0z";
    static final String SCREEN = "M4 3h16a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2z M8 21h8 M12 17v4";
    static final String LINK = "M10 13a5 5 0 0 0 7.54.54l3-3a5 5 0 0 0-7.07-7.07l-1.72 1.71 M14 11a5 5 0 0 0-7.54-.54l-3 3a5 5 0 0 0 7.07 7.07l1.71-1.71";
    static final String LAYERS = "M12 2 2 7l10 5 10-5-10-5z M2 17l10 5 10-5 M2 12l10 5 10-5";
    static final String FLAG = "M4 15s1-1 4-1 5 2 8 2 4-1 4-1V3s-1 1-4 1-5-2-8-2-4 1-4 1z M4 22v-7";
    static final String UNDO = "M9 14 4 9l5-5 M4 9h10.5a5.5 5.5 0 0 1 0 11H11";
    static final String ROUTE = "M9 19a3 3 0 1 1-6 0 3 3 0 0 1 6 0z M21 5a3 3 0 1 1-6 0 3 3 0 0 1 6 0z M12 19h4.5a3.5 3.5 0 0 0 0-7h-8a3.5 3.5 0 0 1 0-7H12";
    static final String WRENCH = "M14.7 6.3a1 1 0 0 0 0 1.4l1.6 1.6a1 1 0 0 0 1.4 0l3.77-3.77a6 6 0 0 1-7.94 7.94l-6.91 6.91a2.12 2.12 0 0 1-3-3l6.91-6.91a6 6 0 0 1 7.94-7.94l-3.76 3.76z";
    static final String REPEAT = "M17 1l4 4-4 4 M3 11V9a4 4 0 0 1 4-4h14 M7 23l-4-4 4-4 M21 13v2a4 4 0 0 1-4 4H3";
    static final String FILE = "M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z M14 2v6h6 M8 17v-3 M12 17v-6 M16 17v-2";
    static final String CAR = "M19 17h2c.6 0 1-.4 1-1v-3c0-.9-.7-1.7-1.5-1.9C18.7 10.6 16 10 16 10s-1.3-1.4-2.2-2.3c-.5-.4-1.1-.7-1.8-.7H5c-.6 0-1.1.4-1.4.9l-1.4 2.9A3.7 3.7 0 0 0 2 12v4c0 .6.4 1 1 1h2 M9 17a2 2 0 1 1-4 0 2 2 0 0 1 4 0z M9 17h6 M19 17a2 2 0 1 1-4 0 2 2 0 0 1 4 0z";
    static final String ACCESS = "M17 4a1 1 0 1 1-2 0 1 1 0 0 1 2 0z M18 19l1-7-6 1 M5 8l3-3 5.5 3-2.36 3.5 M4.24 14.5a5 5 0 0 0 6.88 6 M13.76 17.5a5 5 0 0 0-6.88-6";

    private Ui() { }

    static void loadFonts() {
        for (String name : new String[] { "inter400", "inter600", "inter700", "ibm-plex-mono500", "ibm-plex-mono600", "noto-sans-arabic600" }) {
            Font.loadFont(Ui.class.getResourceAsStream("/fonts/" + name + ".ttf"), 14);
        }
    }

    static Scene scene(Parent root, double width, double height) {
        Scene scene = new Scene(root, width, height);
        scene.getStylesheets().add(Ui.class.getResource("/console.css").toExternalForm());
        return scene;
    }

    static Label label(String text, String... styles) {
        Label label = new Label(text);
        label.getStyleClass().addAll(styles);
        return label;
    }

    static Label text(String text, String... styles) {
        Label label = label(text, styles);
        label.setWrapText(true);
        label.setMinHeight(Region.USE_PREF_SIZE);
        return label;
    }

    static Node icon(String path, double size, String... styles) {
        SVGPath svg = new SVGPath();
        svg.setContent(path);
        svg.getStyleClass().add("icon");
        svg.getStyleClass().addAll(styles);
        svg.setScaleX(size / 24);
        svg.setScaleY(size / 24);
        StackPane box = new StackPane(svg);
        box.setMinSize(size, size);
        box.setPrefSize(size, size);
        box.setMaxSize(size, size);
        return box;
    }

    static Label chip(String text, String icon, String... styles) {
        Label chip = label(text, "chip");
        chip.getStyleClass().addAll(styles);
        if (icon != null) chip.setGraphic(icon(icon, 13));
        return chip;
    }

    static Button button(String id, String text, String icon, String style, Runnable action) {
        Button button = new Button(text);
        button.setId(id);
        button.getStyleClass().add(style);
        if (icon != null) button.setGraphic(icon(icon, 15));
        button.setOnAction(e -> action.run());
        return button;
    }

    static Region gap() {
        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        return gap;
    }

    static HBox row(double spacing, Node... children) {
        HBox row = new HBox(spacing, children);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** One "name ... value" line of a details card. */
    static HBox detail(String name, String value, String... styles) {
        Label right = label(value, "value");
        right.getStyleClass().addAll(styles);
        return row(12, label(name, "muted"), gap(), right);
    }

    static VBox card(Node... children) {
        VBox card = new VBox(14, children);
        card.getStyleClass().add("card");
        return card;
    }

    static HBox banner(String style, String icon, String title, String body) {
        VBox words = new VBox(3, label(title, "banner-title"), text(body, "body"));
        HBox.setHgrow(words, Priority.ALWAYS);
        HBox banner = row(12, icon(icon, 18), words);
        banner.getStyleClass().addAll("banner", style);
        return banner;
    }

    static Region line() {
        Region line = new Region();
        line.getStyleClass().add("line");
        return line;
    }
}
