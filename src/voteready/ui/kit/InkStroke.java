package voteready.ui.kit;

import java.awt.Shape;
import java.awt.geom.Path2D;

/** Makes the shape of an ink mark: one downward stroke of a flat brush. */
public final class InkStroke {
    /** How far each hair of the brush goes past the end of the stroke. */
    private static final double[] HAIRS = {0.10, 0.34, 0.16, 0.42, 0.20};

    private InkStroke() {
    }

    public static Shape vertical(double x, double top, double bottom, double width) {
        int points = Math.max(2, (int) Math.round((bottom - top) / (width * 0.9)));
        double step = (bottom - top) / points;
        double left = x - width / 2;
        double right = x + width / 2;
        Path2D path = new Path2D.Double();
        path.moveTo(left + width * 0.06, top + width * 0.1);
        path.quadTo(x, top - width * 0.12, right - width * 0.04, top + width * 0.06);
        for (int i = 1; i <= points; i++) {
            path.quadTo(right + width * 0.05 * Math.sin(i * 2.1), top + step * (i - 0.5),
                    right - width * 0.02 * (i % 2), top + step * i);
        }
        double hair = width / HAIRS.length;
        for (int i = 0; i < HAIRS.length; i++) {
            double end = right - hair * (i + 1);
            path.quadTo(right - hair * (i + 0.45), bottom + width * HAIRS[i] * 1.7,
                    end, i == HAIRS.length - 1 ? bottom : bottom + width * 0.05);
        }
        for (int i = points - 1; i >= 1; i--) {
            path.quadTo(left - width * 0.05 * Math.sin(i * 1.7), top + step * (i + 0.5),
                    left + width * 0.02 * (i % 2), top + step * i);
        }
        path.closePath();
        return path;
    }
}
