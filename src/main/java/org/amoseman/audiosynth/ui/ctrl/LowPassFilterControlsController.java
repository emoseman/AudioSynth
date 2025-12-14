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
    private void onCutoffClick(MouseEvent event) {
        double result = showDoubleDialog("Cutoff (Hz)", cutoff, 20, 20000, (Node) event.getSource());
        if (!Double.isNaN(result)) {
            cutoff = result;
            cutoffValue.setText(String.format("%.0f Hz", cutoff));
        }
    }

    @FXML
    private void onRcClick(MouseEvent event) {
        double result = showDoubleDialog("RC", rc, 0, 2000, (Node) event.getSource());
        if (!Double.isNaN(result)) {
            rc = result;
            rcValue.setText(String.format("%.0f", rc));
        }
    }

    @FXML
    private void onResonanceClick(MouseEvent event) {
        double result = showPercentDialog("Resonance", resonance, (Node) event.getSource());
        if (!Double.isNaN(result)) {
            resonance = result;
            resonanceValue.setText(String.format("%.0f%%", resonance));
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
        dialog.initOwner(cutoffCell.getScene().getWindow());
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
