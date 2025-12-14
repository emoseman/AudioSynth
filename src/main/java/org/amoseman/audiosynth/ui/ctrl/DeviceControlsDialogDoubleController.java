package org.amoseman.audiosynth.ui.ctrl;

import javafx.fxml.FXML;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class DeviceControlsDialogDoubleController {

    @FXML
    private Slider doubleSlider;

    @FXML
    private TextField doubleField;

    private double value = 0.0;
    private boolean saved;

    @FXML
    private void initialize() {
        doubleSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            updateField(newVal.doubleValue());
        });
        doubleField.focusedProperty().addListener((obs, wasFocused, isFocused) -> {
            if (!isFocused) {
                syncFromField();
            }
        });
        doubleField.setOnAction(e -> syncFromField());

        updateField(doubleSlider.getValue());
    }

    @FXML
    private void onCancel() {
        saved = false;
        close();
    }

    @FXML
    private void onSave() {
        syncFromField();
        saved = true;
        value = doubleSlider.getValue();
        close();
    }

    public void setValue(double value) {
        this.value = value;
        if (doubleSlider != null) {
            doubleSlider.setValue(value);
            updateField(value);
        }
    }

    public double getValue() {
        return value;
    }

    public boolean isSaved() {
        return saved;
    }

    public void setRange(double min, double max) {
        if (doubleSlider != null) {
            doubleSlider.setMin(min);
            doubleSlider.setMax(max);
            updateField(doubleSlider.getValue());
        }
    }

    private void syncFromField() {
        try {
            double parsed = Double.parseDouble(doubleField.getText().trim());
            double clamped = clamp(parsed, doubleSlider.getMin(), doubleSlider.getMax());
            doubleSlider.setValue(clamped);
            updateField(clamped);
        } catch (NumberFormatException ignored) {
            updateField(doubleSlider.getValue());
        }
    }

    private void updateField(double val) {
        doubleField.setText(String.format("%.2f", val));
    }

    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }

    private void close() {
        Stage stage = (Stage) doubleField.getScene().getWindow();
        stage.close();
    }
}
