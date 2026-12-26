package voteready.ui;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import voteready.ui.kit.InkStroke;
import voteready.ui.kit.Theme;

/** Draws the icon of the window: an ink mark on marigold. */
final class AppIcon {
    private static final int[] SIZES = {16, 24, 32, 48, 64, 128, 256};

    private AppIcon() {
    }

    static List<Image> images() {
        List<Image> images = new ArrayList<>();
        for (int size : SIZES) {
            BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = Theme.smooth(image.getGraphics());
            g2.setColor(Theme.MARIGOLD);
            g2.fill(new RoundRectangle2D.Double(0, 0, size, size, size * 0.4, size * 0.4));
            g2.setColor(Theme.INK_900);
            g2.fill(InkStroke.vertical(size * 0.5, size * 0.17, size * 0.72, size * 0.32));
            g2.dispose();
            images.add(image);
        }
        return images;
    }
}
