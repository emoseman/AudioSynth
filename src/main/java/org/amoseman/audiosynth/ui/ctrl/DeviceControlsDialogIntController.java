package org.amoseman.audiosynth.ui.ctrl;

import javafx.fxml.FXML;
import javafx.scene.control.Slider;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.stage.Stage;

public class DeviceControlsDialogIntController {

    @FXML
    private Slider intSlider;

    @FXML
    private Spinner<Integer> intSpinner;

    private int value = 50;
    private boolean saved;

    @FXML
    private void initialize() {
        // Initialize factory if not provided in FXML
        if (intSpinner.getValueFactory() == null) {
            intSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 100, value));
        }

        // Sync spinner to slider
        intSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            int intVal = (int) Math.round(newVal.doubleValue());
            intSpinner.getValueFactory().setValue(intVal);
        });

        // Sync slider to spinner
        intSpinner.valueProperty().addListener((obs, oldVal, newVal) -> {
            intSlider.setValue(newVal);
        });

        intSlider.setMin(((SpinnerValueFactory.IntegerSpinnerValueFactory) intSpinner.getValueFactory()).getMin());
        intSlider.setMax(((SpinnerValueFactory.IntegerSpinnerValueFactory) intSpinner.getValueFactory()).getMax());
        intSlider.setValue(value);
    }

    @FXML
    private void onCancel() {
        saved = false;
        close();
    }

    @FXML
    private void onSave() {
        saved = true;
        value = intSpinner.getValue();
        close();
    }

    public boolean isSaved() {
        return saved;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
        if (intSlider != null) {
            intSlider.setValue(value);
        }
        if (intSpinner != null && intSpinner.getValueFactory() != null) {
            intSpinner.getValueFactory().setValue(value);
        }
    }

    public void setBounds(int min, int max) {
        intSlider.setMin(min);
        intSlider.setMax(max);
        if (intSpinner.getValueFactory() instanceof SpinnerValueFactory.IntegerSpinnerValueFactory factory) {
            factory.setMin(min);
            factory.setMax(max);
        }
    }

    private void close() {
        Stage stage = (Stage) intSpinner.getScene().getWindow();
        stage.close();
    }
}
