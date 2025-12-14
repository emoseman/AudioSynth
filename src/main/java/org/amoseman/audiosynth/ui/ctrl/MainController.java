package org.amoseman.audiosynth.ui.ctrl;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.FlowPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.amoseman.audiosynth.AudioEngine;

public class MainController {

    @FXML
    private Button removeButton;

    @FXML
    private ComboBox<String> deviceCombo;

    @FXML
    private FlowPane deviceContainer;

    @FXML
    private ScrollPane deviceScrollPane;

    @FXML
    private AnchorPane visualizerHost;

    private final Set<Node> selectedCards = new LinkedHashSet<>();
    private VisualizerController visualizerController;

    @FXML
    private void initialize() {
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

        loadVisualizer();
        wireVisualizer();
        updateRemoveButtonState();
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
    private void onRemoveDevice() {
        if (selectedCards.isEmpty()) {
            if (removeButton != null) {
                removeButton.setText("Remove Device");
            }
            return;
        }

        List<Node> cardsToRemove = new ArrayList<>(selectedCards);
        clearSelection();
        deviceContainer.getChildren().removeAll(cardsToRemove);
    }

    @FXML
    private void onExit() {
        // Close the window that owns this controller
        Stage stage = (Stage) removeButton.getScene().getWindow();
        stage.close();
    }

    private Parent buildDeviceCard(String title, Parent controls) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/amoseman/audiosynth/ui/device-card.fxml"));
        Parent root = loader.load();
        DeviceCardController controller = loader.getController();
        controller.setTitle(title);
        controller.setContent(controls);
        attachSelectionHandling(root);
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

    private void attachSelectionHandling(Parent card) {
        card.setOnMouseClicked(event -> {
            if (event.getButton() != MouseButton.PRIMARY) {
                return;
            }
            event.consume();
            if (event.isShiftDown()) {
                toggleCardSelection(card);
            } else {
                clearSelection();
                selectCard(card);
            }
        });
    }

    private void toggleCardSelection(Node card) {
        if (selectedCards.contains(card)) {
            deselectCard(card);
        } else {
            selectCard(card);
        }
    }

    private void selectCard(Node card) {
        selectedCards.add(card);
        if (!card.getStyleClass().contains("card-selected")) {
            card.getStyleClass().add("card-selected");
        }
        updateRemoveButtonState();
    }

    private void deselectCard(Node card) {
        selectedCards.remove(card);
        card.getStyleClass().remove("card-selected");
        updateRemoveButtonState();
    }

    private void clearSelection() {
        selectedCards.forEach(node -> node.getStyleClass().remove("card-selected"));
        selectedCards.clear();
        updateRemoveButtonState();
    }

    private void updateRemoveButtonState() {
        if (removeButton != null) {
            removeButton.setDisable(selectedCards.isEmpty());
        }
    }

    private void loadVisualizer() {
        if (visualizerHost == null) {
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/amoseman/audiosynth/ui/visualizer.fxml"));
            Parent visualizer = loader.load();
            visualizerController = loader.getController();
            visualizerHost.getChildren().setAll(visualizer);
            AnchorPane.setTopAnchor(visualizer, 0.0);
            AnchorPane.setBottomAnchor(visualizer, 0.0);
            AnchorPane.setLeftAnchor(visualizer, 0.0);
            AnchorPane.setRightAnchor(visualizer, 0.0);
        } catch (IOException e) {
            showError("Unable to load visualizer.", e);
        }
    }

    private void wireVisualizer() {
        if (visualizerController == null) {
            return;
        }
        try {
            AudioEngine.getInstance().setAudioProcessorListener(visualizerController::onFull);
        } catch (Exception e) {
            // Fallback to demo mode; no UI status label present
            e.printStackTrace();
        }
    }

    private void showError(String message) {
        showError(message, null);
    }

    private void showError(String message, Throwable t) {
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
