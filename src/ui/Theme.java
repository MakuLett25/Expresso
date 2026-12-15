package ui;

import java.awt.Color;
import java.awt.Font;

public class Theme {
    public static boolean isDarkRoast = false;

    // Dynamic Surface & Text Tokens (Switch automatically between Light Roast & Dark Roast)
    public static Color CANVAS_CREAM   = new Color(244, 237, 228);
    public static Color SIDEBAR_LATTE  = new Color(230, 217, 204);
    public static Color CARD_IVORY     = new Color(252, 249, 245);
    public static Color INPUT_BG       = Color.WHITE;
    public static Color BORDER_TAN     = new Color(218, 203, 188);
    public static Color CARAMEL_ACCENT = new Color(141, 111, 87);
    public static Color ROAST_MEDIUM   = new Color(92, 68, 49);
    public static Color ESPRESSO_DARK  = new Color(46, 30, 18);
    public static Color TEXT_MUTED     = new Color(122, 102, 86);
    public static Color TABLE_HOVER    = new Color(238, 228, 216);

    // Semantic Pill & Status Colors
    public static Color SAGE_TEXT      = new Color(34, 102, 54);
    public static Color SAGE_PILL_BG   = new Color(223, 242, 228);
    public static Color RUST_TEXT      = new Color(168, 46, 36);
    public static Color RUST_PILL_BG   = new Color(252, 228, 225);
    public static Color AMBER_TEXT     = new Color(156, 94, 18);
    public static Color AMBER_PILL_BG  = new Color(253, 240, 216);

    // Typography
    public static final Font FONT_BRAND      = new Font("Serif", Font.BOLD, 24);
    public static final Font FONT_PAGE_TITLE = new Font("SansSerif", Font.BOLD, 22);
    public static final Font FONT_CARD_TITLE = new Font("SansSerif", Font.BOLD, 16);
    public static final Font FONT_SUBTITLE   = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font FONT_BODY       = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_BOLD       = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_BUTTON     = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_METRIC     = new Font("SansSerif", Font.BOLD, 24);

    public static void setDarkRoast(boolean dark) {
        isDarkRoast = dark;
        if (dark) {
            // Dark Roast (Evening Shift Mode)
            CANVAS_CREAM   = new Color(26, 20, 16);    // Deep roasted charcoal-brown
            SIDEBAR_LATTE  = new Color(36, 28, 22);    // Dark mocha sidebar
            CARD_IVORY     = new Color(46, 36, 29);    // Elevated espresso card
            INPUT_BG       = new Color(34, 26, 20);    // Recessed input box
            BORDER_TAN     = new Color(74, 58, 46);    // Warm bronze border
            CARAMEL_ACCENT = new Color(196, 154, 118); // Warm golden caramel
            ROAST_MEDIUM   = new Color(184, 140, 102); // Highlighted active toggle
            ESPRESSO_DARK  = new Color(245, 236, 226); // High-contrast cream text
            TEXT_MUTED     = new Color(176, 158, 142); // Soft latte muted text
            TABLE_HOVER    = new Color(60, 47, 38);

            SAGE_TEXT      = new Color(134, 214, 154);
            SAGE_PILL_BG   = new Color(34, 64, 42);
            RUST_TEXT      = new Color(245, 142, 132);
            RUST_PILL_BG   = new Color(74, 34, 30);
            AMBER_TEXT     = new Color(245, 194, 112);
            AMBER_PILL_BG  = new Color(72, 54, 28);
        } else {
            // Light Roast (Morning Shift Mode)
            CANVAS_CREAM   = new Color(244, 237, 228);
            SIDEBAR_LATTE  = new Color(230, 217, 204);
            CARD_IVORY     = new Color(252, 249, 245);
            INPUT_BG       = Color.WHITE;
            BORDER_TAN     = new Color(218, 203, 188);
            CARAMEL_ACCENT = new Color(141, 111, 87);
            ROAST_MEDIUM   = new Color(92, 68, 49);
            ESPRESSO_DARK  = new Color(46, 30, 18);
            TEXT_MUTED     = new Color(122, 102, 86);
            TABLE_HOVER    = new Color(238, 228, 216);

            SAGE_TEXT      = new Color(34, 102, 54);
            SAGE_PILL_BG   = new Color(223, 242, 228);
            RUST_TEXT      = new Color(168, 46, 36);
            RUST_PILL_BG   = new Color(252, 228, 225);
            AMBER_TEXT     = new Color(156, 94, 18);
            AMBER_PILL_BG  = new Color(253, 240, 216);
        }
    }
}