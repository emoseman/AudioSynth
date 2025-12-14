package org.amoseman.audiosynth.ui.ctrl;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.amoseman.audiosynth.device.LowPassFilter;

import java.io.IOException;

public class LowPassFilterControlsController {

    @FXML
    private StackPane cutoffCell;

    @FXML
    private StackPane rcCell;

    @FXML
    private StackPane resonanceCell;

    @FXML
    private Label cutoffValue;

    @FXML
    private Label rcValue;

    @FXML
    private Label resonanceValue;

    private LowPassFilter device;

    private double cutoff = 1000.0;
    private double rc = 500.0;
    private double resonance = 0.0;

    public void setDevice(LowPassFilter device) {
        this.device = device;
    }

    public LowPassFilter getDevice() {
        return device;
    }

    @FXML
    private void onCutoffClick() {
        double result = showDoubleDialog("Cutoff (Hz)", cutoff, 20, 20000);
        if (!Double.isNaN(result)) {
            cutoff = result;
            cutoffValue.setText(String.format("%.0f Hz", cutoff));
        }
    }

    @FXML
    private void onRcClick() {
        double result = showDoubleDialog("RC", rc, 0, 2000);
        if (!Double.isNaN(result)) {
            rc = result;
            rcValue.setText(String.format("%.0f", rc));
        }
    }

    @FXML
    private void onResonanceClick() {
        double result = showPercentDialog("Resonance", resonance);
        if (!Double.isNaN(result)) {
            resonance = result;
            resonanceValue.setText(String.format("%.0f%%", resonance));
        }
    }

    private double showDoubleDialog(String title, double current, double min, double max) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/amoseman/audiosynth/ui/device-controls-dialog-double.fxml"));
            Parent root = loader.load();
            DeviceControlsDialogDoubleController ctrl = loader.getController();
            ctrl.setRange(min, max);
            ctrl.setValue(current);

            Stage dialog = buildDialog(title, root);
            dialog.showAndWait();

            return ctrl.isSaved() ? ctrl.getValue() : Double.NaN;
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load double dialog", e);
        }
    }

    private double showPercentDialog(String title, double current) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/amoseman/audiosynth/ui/device-controls-dialog.fxml"));
            Parent root = loader.load();
            DeviceControlsDialogController ctrl = loader.getController();
            ctrl.setPercent(current);

            Stage dialog = buildDialog(title, root);
            dialog.showAndWait();

            return ctrl.isSaved() ? ctrl.getPercent() : Double.NaN;
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load percent dialog", e);
        }
    }

    private Stage buildDialog(String title, Parent root) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.initOwner(cutoffCell.getScene().getWindow());
        dialog.setTitle(title);
        dialog.setScene(new Scene(root));
        return dialog;
    }
}
