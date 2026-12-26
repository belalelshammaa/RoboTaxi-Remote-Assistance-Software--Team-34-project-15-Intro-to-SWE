package com.autonomyegypt.ras.view;

/**
 * Dark Ops UI color palette and reusable inline JavaFX style snippets
 * matching Deliverable 4 screens M1 and M2.
 */
public final class UiTheme {
    public static final String BG_ROOT = "#0D1117";
    public static final String BG_SURFACE = "#161B22";
    public static final String BG_ELEVATED = "#21262D";
    public static final String BORDER_SUBTLE = "#30363D";

    public static final String ACCENT_BLUE = "#2563EB";
    public static final String ACCENT_TEAL = "#2DD4BF";
    public static final String ACCENT_ROSE = "#F43F5E";
    public static final String ACCENT_ORANGE = "#FB923C";
    public static final String ACCENT_SKY = "#38BDF8";
    public static final String ACCENT_VIOLET = "#A78BFA";

    public static final String TEXT_PRIMARY = "#F0F6FC";
    public static final String TEXT_SECONDARY = "#8B949E";
    public static final String TEXT_MUTED = "#6E7681";

    public static final String FONT_STACK = "'Segoe UI', 'Inter', Arial, sans-serif";
    public static final String FONT_MONO = "'Consolas', 'Cascadia Mono', monospace";

    private UiTheme() {
    }

    public static String badgeStyle(String fgHex, String bgRgba, String borderRgba) {
        return "-fx-background-color: " + bgRgba + ";"
                + "-fx-border-color: " + borderRgba + ";"
                + "-fx-border-width: 1;"
                + "-fx-border-radius: 4;"
                + "-fx-background-radius: 4;"
                + "-fx-padding: 3 8 3 8;"
                + "-fx-text-fill: " + fgHex + ";"
                + "-fx-font-size: 11px;"
                + "-fx-font-weight: bold;"
                + "-fx-font-family: " + FONT_STACK + ";";
    }

    public static String cardStyle() {
        return "-fx-background-color: " + BG_SURFACE + ";"
                + "-fx-border-color: " + BORDER_SUBTLE + ";"
                + "-fx-border-width: 1;"
                + "-fx-border-radius: 6;"
                + "-fx-background-radius: 6;";
    }

    public static String actionButtonStyle(String bgHex, String textHex, boolean disabled) {
        if (disabled) {
            return "-fx-background-color: #1A1F26;"
                    + "-fx-border-color: #30363D;"
                    + "-fx-border-width: 1;"
                    + "-fx-border-radius: 6;"
                    + "-fx-background-radius: 6;"
                    + "-fx-text-fill: #6E7681;"
                    + "-fx-font-size: 12px;"
                    + "-fx-font-weight: bold;"
                    + "-fx-padding: 9 12 9 12;"
                    + "-fx-font-family: " + FONT_STACK + ";";
        }
        return "-fx-background-color: " + bgHex + ";"
                + "-fx-border-color: " + bgHex + ";"
                + "-fx-border-width: 1;"
                + "-fx-border-radius: 6;"
                + "-fx-background-radius: 6;"
                + "-fx-text-fill: " + textHex + ";"
                + "-fx-font-size: 12px;"
                + "-fx-font-weight: bold;"
                + "-fx-padding: 9 12 9 12;"
                + "-fx-cursor: hand;"
                + "-fx-font-family: " + FONT_STACK + ";";
    }
}
