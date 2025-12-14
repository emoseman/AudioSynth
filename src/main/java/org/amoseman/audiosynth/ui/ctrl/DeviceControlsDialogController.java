package org.amoseman.audiosynth.ui.ctrl;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.stage.Stage;

public class DeviceControlsDialogController {

    @FXML
    private Slider percentSlider;

    @FXML
    private Label percentValueLabel;

    private double percent = 50.0;
    private boolean saved;

    @FXML
    private void initialize() {
        percentSlider.valueProperty().addListener((obs, oldVal, newVal) -> updateDisplay(newVal.doubleValue()));
        updateDisplay(percentSlider.getValue());
    }

    @FXML
    private void onCancel() {
        saved = false;
        close();
    }

    @FXML
    private void onSave() {
        saved = true;
        percent = percentSlider.getValue();
        close();
    }

    public boolean isSaved() {
        return saved;
    }

    public double getPercent() {
        return percent;
    }

    public void setPercent(double percent) {
        this.percent = percent;
        if (percentSlider != null) {
            percentSlider.setValue(percent);
            updateDisplay(percent);
        }
    }

    private void updateDisplay(double value) {
        percentValueLabel.setText(String.format("%.0f%%", value));
    }

    private void close() {
        Stage stage = (Stage) percentValueLabel.getScene().getWindow();
        stage.close();
    }
}
