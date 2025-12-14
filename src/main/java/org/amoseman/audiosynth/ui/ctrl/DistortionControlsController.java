package org.amoseman.audiosynth.ui.ctrl;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.amoseman.audiosynth.device.Distortion;

import java.io.IOException;

public class DistortionControlsController {

    @FXML
    private StackPane driveCell;

    @FXML
    private StackPane betaCell;

    @FXML
    private StackPane mixCell;

    @FXML
    private Label driveValue;

    @FXML
    private Label betaValue;

    @FXML
    private Label mixValue;

    private Distortion device;

    private double drive = 0.0;
    private double beta = 1.0;
    private double mix = 50.0;

    public void setDevice(Distortion device) {
        this.device = device;
    }

    public Distortion getDevice() {
        return device;
    }

    @FXML
    private void onDriveClick() {
        double result = showDoubleDialog("Drive", drive, -20, 20);
        if (!Double.isNaN(result)) {
            drive = result;
            driveValue.setText(String.format("%.2f", drive));
        }
    }

    @FXML
    private void onBetaClick() {
        double result = showDoubleDialog("Beta", beta, 0, 5);
        if (!Double.isNaN(result)) {
            beta = result;
            betaValue.setText(String.format("%.2f", beta));
        }
    }

    @FXML
    private void onMixClick() {
        double result = showPercentDialog("Mix", mix);
        if (!Double.isNaN(result)) {
            mix = result;
            mixValue.setText(String.format("%.0f%%", mix));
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
        dialog.initOwner(driveCell.getScene().getWindow());
        dialog.setTitle(title);
        dialog.setScene(new Scene(root));
        return dialog;
    }
}
