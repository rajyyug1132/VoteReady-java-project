package voteready.ui.kit;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

/** Draws the icons. Each icon is an outline, so it stays sharp at each size. */
public final class Icons {
    private static final double GRID = 256;
    private static final Map<String, Path2D> SHAPES = new HashMap<>();

    static {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                Icons.class.getResourceAsStream("/icons/icons.tsv"), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.startsWith("#")) {
                    String[] parts = line.split("\t");
                    SHAPES.put(parts[0], parse(parts[1]));
                }
            }
        } catch (IOException | NullPointerException e) {
            System.err.println("The icons are not available: " + e.getMessage());
        }
    }

    private Icons() {
    }

    private static Path2D parse(String commands) {
        Path2D path = new Path2D.Double();
        try (Scanner in = new Scanner(commands).useLocale(Locale.ROOT)) {
            while (in.hasNext()) {
                switch (in.next()) {
                    case "M":
                        path.moveTo(in.nextDouble(), in.nextDouble());
                        break;
                    case "L":
                        path.lineTo(in.nextDouble(), in.nextDouble());
                        break;
                    case "C":
                        path.curveTo(in.nextDouble(), in.nextDouble(), in.nextDouble(),
                                in.nextDouble(), in.nextDouble(), in.nextDouble());
                        break;
                    default:
                        path.closePath();
                }
            }
        }
        return path;
    }

    public static void paint(Graphics2D g, String name, double x, double y, double size,
                             Color color) {
        Path2D shape = SHAPES.get(name);
        if (shape == null) {
            return;
        }
        AffineTransform place = AffineTransform.getTranslateInstance(x, y);
        place.scale(size / GRID, size / GRID);
        g.setColor(color);
        g.fill(place.createTransformedShape(shape));
    }
}
