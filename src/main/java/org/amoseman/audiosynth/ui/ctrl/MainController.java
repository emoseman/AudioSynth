package org.amoseman.audiosynth.ui.ctrl;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.FlowPane;
import javafx.stage.Stage;

import java.io.IOException;

public class MainController {

    @FXML
    private Label statusLabel;

    @FXML
    private ComboBox<String> deviceCombo;

    @FXML
    private FlowPane deviceContainer;

    @FXML
    private ScrollPane deviceScrollPane;

    @FXML
    private void initialize() {
        statusLabel.setText("JavaFX FXML skeleton ready.");
        deviceCombo.getItems().setAll(
                "Additive Synth",
                "Distortion",
                "Low Pass Filter",
                "Reverb",
                "Sequencer"
        );
        deviceCombo.getSelectionModel().selectFirst();

        // Wrap devices to the available scroll width so they stay inside the window
        if (deviceScrollPane != null && deviceContainer != null) {
            deviceContainer.prefWrapLengthProperty()
                           .bind(deviceScrollPane.widthProperty().subtract(32));
            deviceContainer.prefWidthProperty()
                           .bind(deviceScrollPane.widthProperty().subtract(24));
            deviceContainer.maxWidthProperty()
                           .bind(deviceScrollPane.widthProperty().subtract(24));
        }
    }

    @FXML
    private void onAddDevice() {
        String selection = deviceCombo.getValue();
        if (selection == null || selection.isBlank()) {
            showError("Select a device type first.");
            return;
        }
        try {
            Parent controls = loadControlsFor(selection);
            if (controls == null) {
                showError("No controls found for: " + selection);
                return;
            }
            Parent card = buildDeviceCard(selection, controls);
            deviceContainer.getChildren().add(card);
        } catch (Exception e) {
            showError("Failed to add device: " + selection, e);
        }
    }

    @FXML
    private void onExit() {
        // Close the window that owns this controller
        Stage stage = (Stage) statusLabel.getScene().getWindow();
        stage.close();
    }

    private Parent buildDeviceCard(String title, Parent controls) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/amoseman/audiosynth/ui/device-card.fxml"));
        Parent root = loader.load();
        DeviceCardController controller = loader.getController();
        controller.setTitle(title);
        controller.setContent(controls);
        return root;
    }

    private Parent loadControlsFor(String selection) throws IOException {
        String fxml;
        switch (selection) {
            case "Additive Synth" -> fxml = "/org/amoseman/audiosynth/ui/additive-synth-controls.fxml";
            case "Distortion" -> fxml = "/org/amoseman/audiosynth/ui/distortion-controls.fxml";
            case "Low Pass Filter" -> fxml = "/org/amoseman/audiosynth/ui/lowpassfilter-controls.fxml";
            case "Reverb" -> fxml = "/org/amoseman/audiosynth/ui/reverb-controls.fxml";
            case "Sequencer" -> fxml = "/org/amoseman/audiosynth/ui/sequencer-controls.fxml";
            default -> fxml = null;
        }
        if (fxml == null) {
            return null;
        }
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
        return loader.load();
    }

    private void showError(String message) {
        showError(message, null);
    }

    private void showError(String message, Throwable t) {
        statusLabel.setText(message);
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(message);
        if (t != null) {
            String detail = t.getClass().getSimpleName() + ": " + (t.getMessage() == null ? "" : t.getMessage());
            alert.setContentText(detail);
            t.printStackTrace();
        } else {
            alert.setContentText(message);
        }
        alert.showAndWait();
    }
}
