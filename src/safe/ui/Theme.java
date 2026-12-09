package safe.ui;

import java.awt.Color;
import java.awt.Font;

/**
 * Central definition of all visual constants used throughout the game.
 * Changing a value here propagates everywhere — do not hard-code colors/sizes
 * in component classes.
 */
public final class Theme {

    private Theme() { /* constants only */ }

    // -------------------------------------------------------------------------
    // Window
    // -------------------------------------------------------------------------
    public static final int WINDOW_WIDTH  = 980;
    public static final int WINDOW_HEIGHT = 740;

    // -------------------------------------------------------------------------
    // Background / structural colors (dark steel)
    // -------------------------------------------------------------------------
    public static final Color BG_DARK        = new Color(18,  20,  24);   // near-black steel
    public static final Color BG_MID         = new Color(30,  33,  40);   // panel background
    public static final Color BG_SURFACE     = new Color(40,  44,  54);   // card surfaces
    public static final Color BG_LIGHT       = new Color(55,  60,  74);   // raised elements

    // -------------------------------------------------------------------------
    // Accent / brass
    // -------------------------------------------------------------------------
    public static final Color BRASS          = new Color(190, 148,  70);   // main brass
    public static final Color BRASS_LIGHT    = new Color(220, 185, 100);   // highlight
    public static final Color BRASS_DARK     = new Color(140, 108,  40);   // shadow

    // -------------------------------------------------------------------------
    // Digit glow colors
    // -------------------------------------------------------------------------
    public static final Color DIGIT_AMBER    = new Color(255, 185,  40);   // default glow
    public static final Color DIGIT_GREEN    = new Color( 80, 230, 120);   // success glow
    public static final Color DIGIT_RED      = new Color(230,  60,  60);   // error glow

    // -------------------------------------------------------------------------
    // Clue indicator colors
    // -------------------------------------------------------------------------
    public static final Color CLUE_PLACED    = new Color( 80, 210, 100);   // green dot
    public static final Color CLUE_MISPLACED = new Color(230, 170,  40);   // amber dot
    public static final Color CLUE_WRONG     = new Color(100, 105, 120);   // gray X

    // -------------------------------------------------------------------------
    // Text
    // -------------------------------------------------------------------------
    public static final Color TEXT_PRIMARY   = new Color(230, 230, 235);
    public static final Color TEXT_SECONDARY = new Color(160, 165, 180);
    public static final Color TEXT_MUTED     = new Color(100, 105, 120);
    public static final Color TEXT_BRASS     = BRASS_LIGHT;

    // -------------------------------------------------------------------------
    // Status lights
    // -------------------------------------------------------------------------
    public static final Color LIGHT_IDLE     = new Color( 60,  65,  80);
    public static final Color LIGHT_GREEN    = new Color( 50, 220,  90);
    public static final Color LIGHT_RED      = new Color(220,  50,  50);
    public static final Color LIGHT_AMBER    = new Color(220, 170,  40);

    // -------------------------------------------------------------------------
    // Safe door
    // -------------------------------------------------------------------------
    public static final Color DOOR_BODY      = new Color( 45,  50,  62);
    public static final Color DOOR_RIM       = new Color( 80,  86, 100);
    public static final Color DOOR_HANDLE    = BRASS;
    public static final Color DOOR_BOLT      = new Color(170, 180, 195);

    // -------------------------------------------------------------------------
    // Fonts
    // -------------------------------------------------------------------------
    public static final Font FONT_UI         = new Font("Segoe UI",    Font.PLAIN,  14);
    public static final Font FONT_UI_BOLD    = new Font("Segoe UI",    Font.BOLD,   14);
    public static final Font FONT_DIGIT      = new Font("Monospaced",  Font.BOLD,   42);
    public static final Font FONT_DIGIT_SM   = new Font("Monospaced",  Font.BOLD,   18);
    public static final Font FONT_TITLE      = new Font("Segoe UI",    Font.BOLD,   20);
    public static final Font FONT_LABEL      = new Font("Segoe UI",    Font.BOLD,   12);
    public static final Font FONT_HUD        = new Font("Segoe UI",    Font.PLAIN,  13);

    // -------------------------------------------------------------------------
    // Sizes
    // -------------------------------------------------------------------------
    public static final int DIAL_WIDTH       = 82;
    public static final int DIAL_HEIGHT      = 110;
    public static final int DIAL_GAP         =  8;
    public static final int SAFE_PANEL_W     = 340;
    public static final int CLUE_CARD_H      =  62;
    public static final int ARC_RADIUS       =  14;

    // -------------------------------------------------------------------------
    // Animation timings (ms)
    // -------------------------------------------------------------------------
    public static final int ANIM_ROLL_MS     = 180;   // dial roll per tick
    public static final int ANIM_SHAKE_MS    =  60;   // shake frame interval
    public static final int ANIM_SHAKE_COUNT =   8;   // number of shake frames
    public static final int ANIM_OPEN_MS     =  30;   // safe door open frame interval
    public static final int ANIM_SPARKLE_MS  =  40;   // sparkle particle interval
    public static final int ANIM_FLASH_MS    =  80;   // flash frame interval
    public static final int ANIM_FLASH_COUNT =   6;   // flash frames

    // -------------------------------------------------------------------------
    // Gameplay
    // -------------------------------------------------------------------------
    public static final int ATTEMPTS_DEFAULT =   5;
    public static final int HINTS_MAX        =   2;
}
