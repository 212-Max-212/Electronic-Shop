package org.example.ui.main_page;

import javafx.geometry.Insets;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.TilePane;

public class ResponsiveTile {

    private static final int MAX_CARD_WIDTH = 270;
    private static final double GAP = 15;

    private ResponsiveTile() {
    }

    public static void install(ScrollPane scrollPane, TilePane tilePane) {
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        tilePane.setVgap(GAP);
        tilePane.setHgap(GAP);
        tilePane.setPadding(new Insets(GAP));

        scrollPane.viewportBoundsProperty().addListener((obs, old, bounds) -> update(tilePane, bounds.getWidth()));
        update(tilePane, scrollPane.getViewportBounds().getWidth());
    }

    private static void update(TilePane tilePane, double viewportWidth) {
        Insets p = tilePane.getPadding();
        double available = viewportWidth - p.getLeft() - p.getRight();
        if (available <= 0) return;

        int cards = (int) Math.ceil((available + GAP) / (MAX_CARD_WIDTH + GAP));
        double cardWidth = Math.floor((available - GAP * (cards - 1)) / cards);

        tilePane.setPrefColumns(cards);
        tilePane.setPrefTileWidth(cardWidth);
    }
}
