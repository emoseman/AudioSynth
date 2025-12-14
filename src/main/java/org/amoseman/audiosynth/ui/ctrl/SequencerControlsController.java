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
import org.amoseman.audiosynth.device.Sequencer;

import java.io.IOException;

public class SequencerControlsController {

    @FXML
    private StackPane stepsCell;

    @FXML
    private StackPane tempoCell;

    @FXML
    private StackPane swingCell;

    @FXML
    private Label stepsValue;

    @FXML
    private Label tempoValue;

    @FXML
    private Label swingValue;

    private Sequencer device;

    private int steps = 16;
    private int tempo = 120;
    private double swing = 0.0;

    public void setDevice(Sequencer device) {
        this.device = device;
    }

    public Sequencer getDevice() {
        return device;
    }

    @FXML
    private void onStepsClick(MouseEvent event) {
        Integer result = showIntDialog("Step Count", steps, 1, 64, (Node) event.getSource());
        if (result != null) {
            steps = result;
            stepsValue.setText(Integer.toString(steps));
        }
    }

    @FXML
    private void onTempoClick(MouseEvent event) {
        Integer result = showIntDialog("Tempo (BPM)", tempo, 40, 240, (Node) event.getSource());
        if (result != null) {
            tempo = result;
            tempoValue.setText(Integer.toString(tempo));
        }
    }

    @FXML
    private void onSwingClick(MouseEvent event) {
        double result = showPercentDialog("Swing (%)", swing, (Node) event.getSource());
        if (!Double.isNaN(result)) {
            swing = result;
            swingValue.setText(String.format("%.0f%%", swing));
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
        dialog.initOwner(stepsCell.getScene().getWindow());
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
