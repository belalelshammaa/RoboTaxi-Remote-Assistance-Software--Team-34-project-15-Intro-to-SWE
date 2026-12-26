package ras.view;

import java.nio.file.Path;
import javafx.application.Application;
import javafx.stage.Stage;
import ras.dataaccess.DatabaseConnection;
import ras.domain.InterruptedTripHandler;

/** Starts the console. The database file is created with demo data on the first run. Delete it to start again. */
public class RasApplication extends Application {

    private DatabaseConnection database;

    @Override
    public void start(Stage stage) {
        Ui.loadFonts();
        database = new DatabaseConnection(Path.of(System.getProperty("ras.db", "data/ras.db")));
        InCarDisplayWindow inCarDisplay = new InCarDisplayWindow();
        InterruptedTripHandler handler = new InterruptedTripHandler(database, inCarDisplay);
        new InterruptedTripWindow(handler, inCarDisplay).show(stage);
    }

    @Override
    public void stop() {
        if (database != null) database.close();
    }
}
