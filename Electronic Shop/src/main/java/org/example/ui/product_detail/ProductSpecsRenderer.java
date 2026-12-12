package org.example.ui.product_detail;

import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ProductSpecsRenderer {

    private static final Pattern SPEC_PATTERN = Pattern.compile("\"([^\"]+)\"\\s*:");

    public static void render(Label productSpecs, String specs) {
        productSpecs.setText(null);

        if (specs == null || specs.isBlank()) {
            showEmpty(productSpecs);
            return;
        }

        String cleanedSpecs = specs.trim();

        if (cleanedSpecs.startsWith("{")) {
            cleanedSpecs = cleanedSpecs.substring(1);
        }

        if (cleanedSpecs.endsWith("}")) {
            cleanedSpecs = cleanedSpecs.substring(0, cleanedSpecs.length() - 1);
        }

        cleanedSpecs = cleanedSpecs.trim();

        if (cleanedSpecs.isEmpty()) {
            showEmpty(productSpecs);
            return;
        }

        TextFlow textFlow = new TextFlow();
        textFlow.prefWidthProperty().bind(productSpecs.widthProperty());

        String[] lines = cleanedSpecs.split("[,;](?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();

            if (line.isEmpty()) {
                continue;
            }

            Matcher matcher = SPEC_PATTERN.matcher(line);
            int lastEnd = 0;

            while (matcher.find()) {
                if (matcher.start() > lastEnd) {
                    String prefix = line.substring(lastEnd, matcher.start()).replace("\"", "");
                    textFlow.getChildren().add(new Text(prefix));
                }

                Text key = new Text(matcher.group(1).toUpperCase());
                key.setStyle("-fx-font-weight: bold;");

                textFlow.getChildren().addAll(key, new Text(": "));
                lastEnd = matcher.end();
            }

            if (lastEnd < line.length()) {
                String value = line.substring(lastEnd).trim();

                if (value.startsWith("\"") && value.endsWith("\"") && value.length() >= 2) {
                    value = value.substring(1, value.length() - 1);
                } else {
                    value = value.replace("\"", "");
                }

                textFlow.getChildren().add(new Text(value));
            }

            if (i < lines.length - 1) {
                textFlow.getChildren().add(new Text("\n"));
            }
        }

        productSpecs.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        productSpecs.setGraphic(textFlow);
    }

    private static void showEmpty(Label productSpecs) {
        productSpecs.setGraphic(null);
        productSpecs.setText("No specifications available");
    }
}