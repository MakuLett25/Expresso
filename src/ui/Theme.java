package ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.io.File;

public class Theme {
    public static boolean isDarkRoast = false;

    // Custom Font Loader (falls back cleanly to Segoe UI / Consolas if .ttf files are absent)
    private static Font uiRegularBase;
    private static Font uiBoldBase;
    private static Font monoBase;

    static {
        uiRegularBase = loadFontFile("assets/fonts/PlusJakartaSans-Regular.ttf", "Segoe UI", Font.PLAIN);
        uiBoldBase    = loadFontFile("assets/fonts/PlusJakartaSans-Bold.ttf",    "Segoe UI", Font.BOLD);
        monoBase      = loadFontFile("assets/fonts/JetBrainsMono-Regular.ttf",   "Consolas", Font.PLAIN);
    }

    private static Font loadFontFile(String path, String fallbackFamily, int fallbackStyle) {
        try {
            File f = new File(path);
            if (f.exists()) {
                Font custom = Font.createFont(Font.TRUETYPE_FONT, f);
                GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(custom);
                return custom;
            }
        } catch (Exception ignored) {
            // Fall back cleanly if the font file is missing or unreadable
        }
        return new Font(fallbackFamily, fallbackStyle, 14);
    }

    public static Font uiRegular(float size) {
        return uiRegularBase.deriveFont(Font.PLAIN, size);
    }

    public static Font uiBold(float size) {
        return uiBoldBase.deriveFont(Font.BOLD, size);
    }

    public static Font mono(float size, boolean bold) {
        return monoBase.deriveFont(bold ? Font.BOLD : Font.PLAIN, size);
    }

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

    // Typography (Projector-safe scale + full compatibility across all UI panels)
    public static final Font FONT_BRAND        = uiBold(19f);        // Sidebar brand wordmark
    public static final Font FONT_PAGE_TITLE   = uiBold(22f);        // Top screen titles
    public static final Font FONT_TITLE        = FONT_PAGE_TITLE;    // Alias
    public static final Font FONT_KPI          = uiBold(28f);        // Big Revenue / Profit / Queue numbers
    public static final Font FONT_METRIC       = FONT_KPI;           // KPI card metric numbers
    public static final Font FONT_CARD_TITLE   = uiBold(15.5f);      // Card & modal headers
    public static final Font FONT_SUBTITLE     = uiRegular(13f);     // Subtitles & helper descriptions
    public static final Font FONT_BODY         = uiRegular(13.5f);   // Table rows, inputs, menu item names
    public static final Font FONT_BOLD         = uiBold(13f);        // Buttons, nav tabs, status badges
    public static final Font FONT_BUTTON       = FONT_BOLD;          // Alias
    public static final Font FONT_LABEL        = FONT_BOLD;          // Alias
    public static final Font FONT_SMALL        = uiBold(11.5f);      // Table column headers, tiny labels
    public static final Font FONT_TABLE_HEADER = FONT_SMALL;         // Alias
    public static final Font FONT_MONO         = mono(12.5f, false); // Prices, IDs, DSA Inspector, Receipt
    public static final Font FONT_MONO_BOLD    = mono(12.5f, true);  // Bold receipt totals & IDs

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