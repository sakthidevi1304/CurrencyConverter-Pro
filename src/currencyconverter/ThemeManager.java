package currencyconverter;

import java.awt.Color;
import java.io.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Owns the colour palettes and persists the active theme to
 * {@code theme.properties}.
 */
public final class ThemeManager {

    /** A complete colour palette for one theme. */
    public static final class Palette {
        public final String name;
        public final Color primary, accent, background, card, text, subText, border,
                headerStart, headerEnd, success, warning, error, scrollThumb;
        public final boolean dark;

        public Palette(String name, boolean dark, int primary, int accent, int background, int card,
                       int text, int subText, int border, int headerStart, int headerEnd, int scrollThumb) {
            this.name = name;
            this.dark = dark;
            this.primary = new Color(primary);
            this.accent = new Color(accent);
            this.background = new Color(background);
            this.card = new Color(card);
            this.text = new Color(text);
            this.subText = new Color(subText);
            this.border = new Color(border);
            this.headerStart = new Color(headerStart);
            this.headerEnd = new Color(headerEnd);
            this.scrollThumb = new Color(scrollThumb);
            this.success = new Color(0x9C82B6);
            this.warning = new Color(0xB49ACB);
            this.error = new Color(0x573B6F);
        }
    }

    private static final File FILE = new File("theme.properties");
    private static final Map<String, Palette> THEMES = new LinkedHashMap<>();

    static {
        // White and dark lavender are shared across both active themes.
        THEMES.put("Light",   new Palette("Light",   false, 0x63477D, 0x81649B, 0xFFFFFF, 0xF7F4FA,
                0x39284D, 0x756B80, 0xDDD5E5, 0x63477D, 0x63477D, 0xBBAFC7));
        THEMES.put("Dark",    new Palette("Dark",    true,  0xB49ACB, 0xC8B5D9, 0x352642, 0x463354,
                0xFFFFFF, 0xE0D6EA, 0x69577A, 0x352642, 0x352642, 0x897A98));
        THEMES.put("Blue",    new Palette("Blue",    false, 0x326A91, 0x4B91B8, 0xF2F6F9, 0xFFFFFF,
                0x1D3442, 0x687B87, 0xDCE6EC, 0x244C69, 0x326A91, 0xB9CBD5));
        THEMES.put("Emerald", new Palette("Emerald", false, 0x16845B, 0x28A878, 0xF2F8F4, 0xFFFFFF,
                0x18382B, 0x6C8074, 0xDCE9DF, 0x155B43, 0x16845B, 0xB9D1C1));
        THEMES.put("Purple",  new Palette("Purple",  true,  0xA78BFA, 0xC4B5FD, 0x211D2B, 0x302A3B,
                0xF5F1FA, 0xB8ADC5, 0x494154, 0x302044, 0x6D4B91, 0x746681));
    }

    private Palette current = THEMES.get("Light");

    public ThemeManager() {
        load();
    }

    public static String[] themeNames() {
        return THEMES.keySet().toArray(new String[0]);
    }

    public Palette getPalette() { return current; }

    public String getThemeName() { return current.name; }

    public boolean isDark() { return current.dark; }

    /** Applies a theme by name and stores it on disk. */
    public void applyTheme(String name) {
        Palette palette = THEMES.get(name);
        if (palette == null) return;
        current = palette;
        save();
    }

    /** Toggles between the Light and Dark palettes. */
    public void toggleDarkMode() {
        applyTheme(current.dark ? "Light" : "Dark");
    }

    private void load() {
        if (!FILE.exists()) {
            save();
            return;
        }
        Properties properties = new Properties();
        try (InputStream in = new FileInputStream(FILE)) {
            properties.load(in);
            Palette palette = THEMES.get(properties.getProperty("theme", "Light"));
            if (palette != null) current = palette;
        } catch (IOException ex) {
            /* Keep the default theme when the file cannot be read. */
        }
    }

    private void save() {
        Properties properties = new Properties();
        properties.setProperty("theme", current.name);
        try (OutputStream out = new FileOutputStream(FILE)) {
            properties.store(out, "Currency Converter Pro - active theme");
        } catch (IOException ex) {
            /* Ignore: theme persistence is best effort. */
        }
    }
}
