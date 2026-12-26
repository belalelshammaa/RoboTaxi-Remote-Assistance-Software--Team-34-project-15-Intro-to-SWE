package com.autonomyegypt.ras.view;

import com.autonomyegypt.ras.controller.VehicleGuidanceHandler;
import com.autonomyegypt.ras.domain.InstructionType;
import com.autonomyegypt.ras.domain.WorkspaceData;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.stage.Stage;
import javax.imageio.ImageIO;

/**
 * Drives the real VehicleGuidanceHandler and real JavaFX screens against a fresh
 * seeded SQLite database, capturing 5 high-resolution 1280x800 PNG screenshots.
 */
public class Uc06ScreenshotCapture extends Application {
    @Override
    public void start(Stage stage) {
        Path outDir = Paths.get(getParameters().getRaw().isEmpty()
                ? "../screenshots"
                : getParameters().getRaw().get(0)).toAbsolutePath();

        VehicleGuidanceHandler handler = null;
        Path tempDb = null;
        try {
            Files.createDirectories(outDir);
            tempDb = Files.createTempFile("ras_uc06_capture_", ".db");
            handler = VehicleGuidanceHandler.createForDatabase(tempDb.toString());

            InCarDisplayWindow inCar = new InCarDisplayWindow();

            // 1. Fig_8_2a_Queue_AccessDenied.png
            AssistanceQueueWindow queueWindow = new AssistanceQueueWindow(handler, d -> {});
            Scene s1 = queueWindow.createScene();
            queueWindow.selectOperator("OP-201");
            queueWindow.selectRequest("REQ-24117", "OP-201");
            captureScene(stage, s1, outDir.resolve("Fig_8_2a_Queue_AccessDenied.png"));

            // 2. Fig_8_2b_Workspace_Normal.png
            WorkspaceData wsData = handler.openAssistanceRequest("REQ-24117", "OP-101");
            VehicleGuidanceWindow wsWindow = new VehicleGuidanceWindow(handler, inCar, () -> {});
            Scene s2 = wsWindow.createScene(wsData);
            wsWindow.latencyUpdate(180);
            captureScene(stage, s2, outDir.resolve("Fig_8_2b_Workspace_Normal.png"));

            // 3. Fig_8_2c_LatencyLockout.png
            wsWindow.latencyUpdate(742);
            captureScene(stage, s2, outDir.resolve("Fig_8_2c_LatencyLockout.png"));

            // 4. Fig_8_2d_AccessibilityModal.png
            wsWindow.latencyUpdate(180);
            wsWindow.onSubmitInstruction(InstructionType.END_TRIP, "dropoff:Gate 3, South 90th St");
            wsWindow.setModalChecks(true, true, false);
            captureScene(stage, s2, outDir.resolve("Fig_8_2d_AccessibilityModal.png"));

            // 5. Fig_8_2e_Resolved_InCar.png
            wsWindow.closeAccessibilityModal();
            handler.confirmDropoffSuitability("REQ-24117", "Gate 3, South 90th St (Step-free bay)", true, true, true);
            wsWindow.onSubmitInstruction(InstructionType.CONFIRM_PATH, "lane:center-left-clear");
            wsWindow.onResolveRequest("Obstacle cleared safely; vehicle resumed route.");
            wsWindow.embedInCarDisplayOverlay();
            captureScene(stage, s2, outDir.resolve("Fig_8_2e_Resolved_InCar.png"));

            System.out.println("Captured 5 screenshots to " + outDir);
        } catch (Exception ex) {
            ex.printStackTrace();
            System.exit(1);
        } finally {
            if (handler != null) {
                handler.closeDatabase();
            }
            if (tempDb != null) {
                try {
                    Files.deleteIfExists(tempDb);
                } catch (Exception ignored) {
                    // Best effort cleanup
                }
            }
            Platform.exit();
        }
    }

    private void captureScene(Stage stage, Scene scene, Path dest) throws Exception {
        stage.setScene(scene);
        stage.setWidth(1280);
        stage.setHeight(800);
        scene.getRoot().applyCss();
        scene.getRoot().layout();
        WritableImage image = scene.snapshot(null);
        int width = (int) image.getWidth();
        int height = (int) image.getHeight();
        BufferedImage buffered = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        PixelReader reader = image.getPixelReader();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                buffered.setRGB(x, y, reader.getArgb(x, y));
            }
        }
        File file = dest.toFile();
        ImageIO.write(buffered, "png", file);
        System.out.println("Saved: " + file.getAbsolutePath() + " (" + width + "x" + height + ")");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
