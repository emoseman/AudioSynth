package org.amoseman.audiosynth.ui.ctrl;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;

public class DeviceCardController {

    @FXML
    private Label titleLabel;

    @FXML
    private Pane controlsContainer;

    public void setTitle(String title) {
        titleLabel.setText(title);
    }

    public void setContent(Node node) {
        controlsContainer.getChildren().setAll(node);
    }
}
