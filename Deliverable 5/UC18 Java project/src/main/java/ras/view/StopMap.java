package ras.view;

import java.util.List;
import java.util.Set;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.Rectangle;
import javafx.scene.control.Label;
import ras.domain.SafeStop;

/** Schematic map with the car, the offered stops and the walking route to the chosen one. */
class StopMap extends Pane {

    private static final double HEIGHT = 230;

    StopMap(double width, String vehicleId, List<SafeStop> stops, Set<String> rejected, String chosen) {
        getStyleClass().add("map");
        setMinSize(width, HEIGHT);
        setPrefSize(width, HEIGHT);
        setMaxSize(width, HEIGHT);
        setClip(new Rectangle(width, HEIGHT));
        for (int i = -1; i < 9; i++) street(i * width / 7.0 - 14, -10, i * width / 7.0 + 22, HEIGHT + 10);
        for (int i = 0; i < 6; i++) street(-10, 26 + i * 44, width + 10, 4 + i * 44);

        // The longest walk sets the scale. The car stays in the lower left corner.
        double carX = width * 0.2, carY = HEIGHT * 0.8;
        int longest = stops.stream().mapToInt(SafeStop::distanceMetres).max().orElse(1);
        double scale = Math.min(width * 0.55, HEIGHT * 0.95) / longest;
        for (int i = 0; i < stops.size(); i++) {
            SafeStop stop = stops.get(i);
            double angle = Math.toRadians(stops.size() == 1 ? 38 : 40 - i * 4);
            double x = carX + Math.cos(angle) * stop.distanceMetres() * scale * 1.15, y = carY - Math.sin(angle) * stop.distanceMetres() * scale;
            boolean isRejected = rejected.contains(stop.coordinates());
            if (stop.coordinates().equals(chosen)) {
                Polyline route = new Polyline(carX, carY, x, carY - 8, x, y);
                route.getStyleClass().add("route");
                getChildren().add(route);
            }
            marker(x, y, letter(i) + " " + (isRejected ? "Rejected" : shortName(stop)), isRejected ? "rejected" : "stop");
        }
        marker(carX, carY, vehicleId, "car");
    }

    static String letter(int index) { return String.valueOf((char) ('A' + index)); }

    static String shortName(SafeStop stop) { return stop.name().split(",")[0]; }

    private void street(double x1, double y1, double x2, double y2) {
        Line line = new Line(x1, y1, x2, y2);
        line.getStyleClass().add("street");
        getChildren().add(line);
    }

    private void marker(double x, double y, String text, String style) {
        Circle dot = new Circle(x, y, 6);
        dot.getStyleClass().addAll("dot", style);
        Label tag = Ui.label(text, "map-tag", style);
        tag.setLayoutY(y - 36);
        tag.widthProperty().addListener((o, a, w) -> tag.setLayoutX(x - w.doubleValue() / 2));
        getChildren().addAll(dot, tag);
    }
}
