package com.autonomyegypt.ras.view;

import com.autonomyegypt.ras.controller.VehicleGuidanceHandler;
import com.autonomyegypt.ras.domain.WorkspaceData;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Interactive JavaFX entry point for UC06: Provide Vehicle Guidance.
 */
public class RasUc06App extends Application {
    private VehicleGuidanceHandler handler;
    private Stage primaryStage;
    private InCarDisplayWindow inCarDisplay;
    private AssistanceQueueWindow queueWindow;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.handler = VehicleGuidanceHandler.createDefault();
        this.inCarDisplay = new InCarDisplayWindow();
        this.queueWindow = new AssistanceQueueWindow(handler, this::showWorkspace);

        stage.setTitle("AutonomyEgypt RAS - UC06 Provide Vehicle Guidance");
        showQueue();
        stage.show();
    }

    private void showQueue() {
        Scene scene = queueWindow.createScene();
        primaryStage.setScene(scene);
        primaryStage.setWidth(1296);
        primaryStage.setHeight(840);
    }

    private void showWorkspace(WorkspaceData data) {
        VehicleGuidanceWindow workspace = new VehicleGuidanceWindow(handler, inCarDisplay, this::showQueue);
        Scene scene = workspace.createScene(data);
        primaryStage.setScene(scene);
        inCarDisplay.showWindow(primaryStage.getX() + 920, primaryStage.getY() + 120);
    }

    @Override
    public void stop() {
        if (handler != null) {
            handler.closeDatabase();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
