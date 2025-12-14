package org.amoseman.audiosynth.ui.ctrl;

import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import org.amoseman.audiosynth.AudioProcessorListener;

public class VisualizerController implements AudioProcessorListener {

    private static final double MAX_CANVAS_SIZE = 16000.0;

    @FXML
    private StackPane visualizerRoot;

    @FXML
    private Canvas waveformCanvas;

    private double[] samples = new double[0];
    private double idlePhase = 0.0;

    private final AnimationTimer animator = new AnimationTimer() {
        @Override
        public void handle(long now) {
            renderFrame();
        }
    };

    @FXML
    private void initialize() {
        visualizerRoot.widthProperty().addListener((obs, oldV, newV) -> resizeCanvas(newV.doubleValue(), waveformCanvas.getHeight()));
        visualizerRoot.heightProperty().addListener((obs, oldV, newV) -> resizeCanvas(waveformCanvas.getWidth(), newV.doubleValue()));
        resizeCanvas(visualizerRoot.getWidth(), visualizerRoot.getHeight());
        animator.start();
    }

    @Override
    public void onFull(byte[] leftSampleBuffer, byte[] rightSampleBuffer) {
        double[] merged = mergeSamples(leftSampleBuffer, rightSampleBuffer);
        Platform.runLater(() -> samples = merged);
    }

    private double[] mergeSamples(byte[] left, byte[] right) {
        int len = Math.min(left.length, right.length);
        if (len < 2) {
            return new double[0];
        }
        double[] merged = new double[len / 2];
        for (int i = 0, j = 0; i < len - 1; i += 2, j++) {
            short l = (short) (((left[i] & 0xff) << 8) | (left[i + 1] & 0xff));
            short r = (short) (((right[i] & 0xff) << 8) | (right[i + 1] & 0xff));
            merged[j] = ((l + r) / 2.0) / Short.MAX_VALUE;
        }
        return merged;
    }

    private void renderFrame() {
        double width = waveformCanvas.getWidth();
        double height = waveformCanvas.getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }
        GraphicsContext gc = waveformCanvas.getGraphicsContext2D();
        gc.setFill(Color.web("#0f121a"));
        gc.fillRect(0, 0, width, height);

        drawTicks(gc, width, height);

        double[] data = samples;
        if (data == null || data.length == 0) {
            data = idleSamples((int) Math.max(64, width / 2));
        }

        drawWave(gc, data, width, height);
    }

    private double[] idleSamples(int count) {
        double[] buffer = new double[count];
        idlePhase += 0.035;
        double phase = idlePhase;
        for (int i = 0; i < count; i++) {
            double t = (double) i / (double) count;
            buffer[i] = Math.sin((t * 8.0) + phase) * 0.35 * (0.7 + 0.3 * Math.sin(phase * 0.5));
        }
        return buffer;
    }

    private void drawWave(GraphicsContext gc, double[] wave, double width, double height) {
        int sampleCount = wave.length;
        if (sampleCount == 0) {
            return;
        }
        double centerY = height / 2.0;
        double amplitude = height * 0.4;

        gc.setStroke(Color.web("#4f7cff"));
        gc.setLineWidth(2.0);

        double prevX = 0.0;
        double prevY = centerY;
        int steps = (int) Math.max(1, width);
        for (int x = 0; x < steps; x++) {
            double position = (double) x / (double) steps;
            int sampleIndex = (int) Math.min(sampleCount - 1, Math.round(position * (sampleCount - 1)));
            double sample = clamp(wave[sampleIndex], -1.0, 1.0);
            double y = centerY - sample * amplitude;

            if (x > 0) {
                gc.strokeLine(prevX, prevY, x, y);
            }
            prevX = x;
            prevY = y;
        }

        gc.setStroke(Color.web("#9ad0ff55"));
        gc.setLineWidth(1.0);
        gc.strokeLine(0, centerY, width, centerY);
    }

    private void drawTicks(GraphicsContext gc, double width, double height) {
        double spacing = Math.max(40.0, width / 12.0);
        gc.setStroke(Color.web("#1f2634"));
        gc.setLineWidth(1.0);
        double bottom = height - 8.0;
        double top = height - 18.0;
        for (double x = 0; x <= width; x += spacing) {
            gc.strokeLine(x, top, x, bottom);
        }
        double centerY = height / 2.0;
        double midTop = centerY - 10.0;
        double midBottom = centerY + 10.0;
        gc.strokeLine(0, midTop, 0, midBottom);
        gc.strokeLine(width, midTop, width, midBottom);
    }

    private void resizeCanvas(double width, double height) {
        if (Double.isNaN(width) || Double.isNaN(height) || Double.isInfinite(width) || Double.isInfinite(height)) {
            return;
        }
        double clampedWidth = clamp(width, 1.0, MAX_CANVAS_SIZE);
        double clampedHeight = clamp(height, 1.0, MAX_CANVAS_SIZE);
        waveformCanvas.setWidth(clampedWidth);
        waveformCanvas.setHeight(clampedHeight);
    }

    private double clamp(double value, double min, double max) {
        if (value < min) {
            return min;
        }
        if (value > max) {
            return max;
        }
        return value;
    }
}
