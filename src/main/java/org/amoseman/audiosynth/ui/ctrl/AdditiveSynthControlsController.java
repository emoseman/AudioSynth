package org.amoseman.audiosynth.ui.ctrl;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.amoseman.audiosynth.device.AdditiveSynth;

import java.io.IOException;

public class AdditiveSynthControlsController {

    @FXML
    private StackPane freqCell;

    @FXML
    private StackPane ampCell;

    @FXML
    private StackPane oscCell;

    @FXML
    private Label freqValue;

    @FXML
    private Label ampValue;

    @FXML
    private Label oscValue;

    private AdditiveSynth device;

    private double frequency = 440.0;
    private double amplitude = 50.0;
    private int oscillators = 3;

    public void setDevice(AdditiveSynth device) {
        this.device = device;
    }

    public AdditiveSynth getDevice() {
        return device;
    }

    @FXML
    private void onFreqClick(MouseEvent event) {
        double result = showDoubleDialog("Frequency (Hz)", frequency, 20, 20000, (Node) event.getSource());
        if (!Double.isNaN(result)) {
            frequency = result;
            freqValue.setText(String.format("%.0f Hz", frequency));
        }
    }

    @FXML
    private void onAmpClick(MouseEvent event) {
        double result = showPercentDialog("Amplitude", amplitude, (Node) event.getSource());
        if (!Double.isNaN(result)) {
            amplitude = result;
            ampValue.setText(String.format("%.0f%%", amplitude));
        }
    }

    @FXML
    private void onOscClick(MouseEvent event) {
        Integer result = showIntDialog("Oscillators", oscillators, 1, 16, (Node) event.getSource());
        if (result != null) {
            oscillators = result;
            oscValue.setText(Integer.toString(oscillators));
        }
    }

    private double showDoubleDialog(String title, double current, double min, double max, Node anchor) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/amoseman/audiosynth/ui/device-controls-dialog-double.fxml"));
            Parent root = loader.load();
            DeviceControlsDialogDoubleController ctrl = loader.getController();
            ctrl.setRange(min, max);
            ctrl.setValue(current);

            Stage dialog = buildDialog(title, root, anchor);
            dialog.showAndWait();

            return ctrl.isSaved() ? ctrl.getValue() : Double.NaN;
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load double dialog", e);
        }
    }

    private Integer showIntDialog(String title, int current, int min, int max, Node anchor) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/amoseman/audiosynth/ui/device-controls-dialog-int.fxml"));
            Parent root = loader.load();
            DeviceControlsDialogIntController ctrl = loader.getController();
            ctrl.setBounds(min, max);
            ctrl.setValue(current);

            Stage dialog = buildDialog(title, root, anchor);
            dialog.showAndWait();

            return ctrl.isSaved() ? ctrl.getValue() : null;
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load int dialog", e);
        }
    }

    private double showPercentDialog(String title, double current, Node anchor) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/amoseman/audiosynth/ui/device-controls-dialog.fxml"));
            Parent root = loader.load();
            DeviceControlsDialogController ctrl = loader.getController();
            ctrl.setPercent(current);

            Stage dialog = buildDialog(title, root, anchor);
            dialog.showAndWait();

            return ctrl.isSaved() ? ctrl.getPercent() : Double.NaN;
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load percent dialog", e);
        }
    }

    private Stage buildDialog(String title, Parent root, Node anchor) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.initOwner(freqCell.getScene().getWindow());
        dialog.setTitle(title);
        dialog.setScene(new Scene(root));
        dialog.setOnShown(e -> alignDialogAbove(dialog, anchor));
        return dialog;
    }

    private void alignDialogAbove(Stage dialog, Node anchor) {
        if (anchor == null || anchor.getScene() == null) {
            return;
        }
        Bounds anchorBounds = anchor.localToScreen(anchor.getBoundsInLocal());
        if (anchorBounds == null) {
            return;
        }
        double targetX = anchorBounds.getMinX() + (anchorBounds.getWidth() - dialog.getWidth()) / 2.0;
        double targetY = anchorBounds.getMinY() - dialog.getHeight() - 8.0;
        if (targetY < 0) {
            targetY = anchorBounds.getMaxY() + 8.0;
        }
        dialog.setX(targetX);
        dialog.setY(targetY);
    }
}
