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
import org.amoseman.audiosynth.device.Reverb;

import java.io.IOException;

public class ReverbControlsController {

    @FXML
    private StackPane delayLengthCell;

    @FXML
    private StackPane delayCountCell;

    @FXML
    private StackPane delayPercentCell;

    @FXML
    private Label delayLengthValue;

    @FXML
    private Label delayCountValue;

    @FXML
    private Label delayPercentValue;

    private Reverb device;

    // Current values (replace with device getters/setters when available)
    private double delayLengthMs = 50.0;
    private int delayCount = 4;
    private double delayPercent = 30.0;

    public void setDevice(Reverb device) {
        this.device = device;
    }

    public Reverb getDevice() {
        return device;
    }

    @FXML
    private void onDelayLengthClick(MouseEvent event) {
        double result = showDoubleDialog("Delay Length (ms)", delayLengthMs, -100, 200, (Node) event.getSource());
        if (!Double.isNaN(result)) {
            delayLengthMs = result;
            // apply to device if available
            delayLengthValue.setText(String.format("%.0f ms", delayLengthMs));
        }
    }

    @FXML
    private void onDelayCountClick(MouseEvent event) {
        Integer result = showIntDialog("Delay Count", delayCount, 1, 16, (Node) event.getSource());
        if (result != null) {
            delayCount = result;
            // apply to device if available
            delayCountValue.setText(Integer.toString(delayCount));
        }
    }

    @FXML
    private void onDelayPercentClick(MouseEvent event) {
        double result = showPercentDialog("Delay %", delayPercent, (Node) event.getSource());
        if (!Double.isNaN(result)) {
            delayPercent = result;
            // apply to device if available
            delayPercentValue.setText(String.format("%.0f%%", delayPercent));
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
        // Use any of the cells as the owner; they share the same Scene
        dialog.initOwner(delayLengthCell.getScene().getWindow());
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
