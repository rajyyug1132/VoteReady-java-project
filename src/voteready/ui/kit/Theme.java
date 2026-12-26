package voteready.ui.kit;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.font.TextAttribute;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.plaf.FontUIResource;

/**
 * Colors and fonts of the application.
 * Ink (dark blue) means "done" or "press here". Marigold means "you are here". Blue and
 * marigold are opposite colors on the color wheel of a screen, so the marigold parts stand out.
 */
public final class Theme {
    public static final Color INK_900 = new Color(0x0A1E37);
    public static final Color INK_800 = new Color(0x112F54);
    public static final Color INK_700 = new Color(0x124177);
    public static final Color INK_600 = new Color(0x235CA0);
    public static final Color INK_300 = new Color(0x92B2DC);
    public static final Color INK_200 = new Color(0xC2D4ED);
    public static final Color INK_100 = new Color(0xE5EEF8);
    public static final Color MARIGOLD = new Color(0xF9B52B);
    public static final Color GROUND = new Color(0xF5F8FC);
    public static final Color SURFACE = Color.WHITE;
    public static final Color TEXT = new Color(0x101A27);
    public static final Color MUTED = new Color(0x4C5C71);
    public static final Color LINE = new Color(0xD0DAE8);
    /** The outline of a field or a button. The contrast is 3 to 1 on each background. */
    public static final Color BORDER = new Color(0x6586B0);
    public static final Color OK = new Color(0x17693F);
    public static final Color OK_SOFT = new Color(0xDFF2E6);
    public static final Color DANGER = new Color(0xAF2217);
    public static final Color DANGER_SOFT = new Color(0xFCE8E5);

    private static final Font REGULAR = load("AnekLatin-Regular.ttf");
    private static final Font MEDIUM = load("AnekLatin-Medium.ttf");
    private static final Font SEMIBOLD = load("AnekLatin-SemiBold.ttf");
    private static final Font BOLD = load("AnekLatin-Bold.ttf");

    private Theme() {
    }

    private static Font load(String file) {
        try (InputStream in = Theme.class.getResourceAsStream("/fonts/" + file)) {
            Font font = Font.createFont(Font.TRUETYPE_FONT, in);
            return font.deriveFont(Collections.singletonMap(
                    TextAttribute.KERNING, TextAttribute.KERNING_ON));
        } catch (IOException | FontFormatException | NullPointerException e) {
            System.err.println("Font not found: " + file);
            return new Font(Font.SANS_SERIF, Font.PLAIN, 1);
        }
    }

    public static Font regular(float size) {
        return REGULAR.deriveFont(size);
    }

    public static Font medium(float size) {
        return MEDIUM.deriveFont(size);
    }

    public static Font semibold(float size) {
        return SEMIBOLD.deriveFont(size);
    }

    public static Font bold(float size) {
        return BOLD.deriveFont(size);
    }

    /** Gives the same look on Windows, macOS and Linux. Call it before a window opens. */
    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException e) {
            System.err.println("The system look is used: " + e.getMessage());
        }
        UIManager.put("ToolTip.font", new FontUIResource(medium(14)));
        UIManager.put("ToolTip.background", INK_900);
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("ToolTip.border", BorderFactory.createEmptyBorder(6, 10, 6, 10));
        UIManager.put("OptionPane.messageFont", new FontUIResource(regular(16)));
        UIManager.put("OptionPane.buttonFont", new FontUIResource(semibold(15)));
    }

    /** Returns a copy of the graphics that draws smooth shapes and text. */
    public static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        Object system = Toolkit.getDefaultToolkit().getDesktopProperty("awt.font.desktophints");
        if (system instanceof Map) {
            g2.addRenderingHints((Map<?, ?>) system);
        }
        g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS,
                RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        return g2;
    }

    public static Color mix(Color a, Color b, double t) {
        return new Color((int) Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    /** The baseline that puts capital letters in the vertical middle of a box. */
    public static float baseline(Font font, double top, double height) {
        return (float) (top + height / 2 + font.getSize2D() * 0.34);
    }

    public static void centerText(Graphics2D g, String text, Font font, double x, double width,
                                  double top, double height) {
        g.setFont(font);
        double textWidth = font.getStringBounds(text, g.getFontRenderContext()).getWidth();
        g.drawString(text, (float) (x + (width - textWidth) / 2), baseline(font, top, height));
    }

    /** Shortens a text that is too long for its box. */
    public static String fit(Graphics2D g, String text, Font font, double width) {
        String result = text;
        while (result.length() > 1
                && font.getStringBounds(result, g.getFontRenderContext()).getWidth() > width) {
            result = result.substring(0, result.length() - 2).trim() + "\u2026";
        }
        return result;
    }
}
