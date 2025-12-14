package org.amoseman.audiosynth.ui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class AudioSynthApp extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        stage.setTitle("Audio Synth");
        stage.setMinWidth(1280);
        stage.setMinHeight(1100);

        try {
            FXMLLoader loader = new FXMLLoader(
                    AudioSynthApp.class.getResource("/org/amoseman/audiosynth/ui/main.fxml"));

            Scene scene = new Scene(loader.load(), 1280, 1100);
            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            // Fail fast with a clear message if the FXML cannot be loaded
            throw new IllegalStateException("Unable to load UI layout", e);
        }
    }
}
