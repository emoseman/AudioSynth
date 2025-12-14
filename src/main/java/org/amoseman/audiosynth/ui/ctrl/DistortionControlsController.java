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
    private void onDriveClick(MouseEvent event) {
        double result = showDoubleDialog("Drive", drive, -20, 20, (Node) event.getSource());
        if (!Double.isNaN(result)) {
            drive = result;
            driveValue.setText(String.format("%.2f", drive));
        }
    }

    @FXML
    private void onBetaClick(MouseEvent event) {
        double result = showDoubleDialog("Beta", beta, 0, 5, (Node) event.getSource());
        if (!Double.isNaN(result)) {
            beta = result;
            betaValue.setText(String.format("%.2f", beta));
        }
    }

    @FXML
    private void onMixClick(MouseEvent event) {
        double result = showPercentDialog("Mix", mix, (Node) event.getSource());
        if (!Double.isNaN(result)) {
            mix = result;
            mixValue.setText(String.format("%.0f%%", mix));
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
        dialog.initOwner(driveCell.getScene().getWindow());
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
