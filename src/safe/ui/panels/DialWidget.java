package safe.ui.panels;

import safe.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * A single numeric dial (0-9).
 * <p>
 * Features:
 * <ul>
 *   <li>Up/Down arrow buttons to increment/decrement</li>
 *   <li>Mouse wheel scrolling when hovered</li>
 *   <li>Keyboard Up/Down while focused; Left/Right moves focus to sibling dials</li>
 *   <li>Short rolling animation driven by a {@link javax.swing.Timer}</li>
 *   <li>Color-state: normal (amber), error flash (red), success (green)</li>
 * </ul>
 */
public final class DialWidget extends JPanel {

    // -------------------------------------------------------------------------
    // State
    // -------------------------------------------------------------------------
    private int  value       = 0;
    private int  displayValue = 0;   // animates toward value
    private int  rollDir     = 0;    // +1 up, -1 down
    private int  rollFrames  = 0;

    /** Color modes */
    public enum ColorMode { NORMAL, ERROR, SUCCESS }
    private ColorMode colorMode = ColorMode.NORMAL;
    private int       flashCount = 0;

    // Sibling dials for Left/Right navigation
    private DialWidget prevDial;
    private DialWidget nextDial;

    // Animation timers
    private final Timer rollTimer;
    private final Timer flashTimer;

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    public DialWidget() {
        setOpaque(false);
        setPreferredSize(new Dimension(Theme.DIAL_WIDTH, Theme.DIAL_HEIGHT));
        setFocusable(true);

        // Roll animation
        rollTimer = new Timer(Theme.ANIM_ROLL_MS / 5, e -> tickRoll());
        rollTimer.setRepeats(true);

        // Flash animation
        flashTimer = new Timer(Theme.ANIM_FLASH_MS, e -> tickFlash());
        flashTimer.setRepeats(true);

        setupInput();
    }

    // -------------------------------------------------------------------------
    // Input wiring
    // -------------------------------------------------------------------------

    private void setupInput() {
        // Mouse wheel
        addMouseWheelListener(e -> {
            if (e.getWheelRotation() < 0) increment();
            else                          decrement();
        });

        // Click to focus
        addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { requestFocusInWindow(); }
        });

        // Key bindings
        InputMap  im = getInputMap(WHEN_FOCUSED);
        ActionMap am = getActionMap();

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_UP,    0), "up");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN,  0), "down");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT,  0), "left");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "right");

        am.put("up",    new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { increment(); }
        });
        am.put("down",  new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { decrement(); }
        });
        am.put("left",  new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                if (prevDial != null) prevDial.requestFocusInWindow();
            }
        });
        am.put("right", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                if (nextDial != null) nextDial.requestFocusInWindow();
            }
        });
    }

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    /** @return current logical value (0-9) */
    public int getValue() { return value; }

    /** Sets the value without animation. */
    public void setValue(int v) {
        value        = ((v % 10) + 10) % 10;
        displayValue = value;
        rollTimer.stop();
        repaint();
    }

    /** Increments the dial by 1 with animation. */
    public void increment() {
        value = (value + 1) % 10;
        startRoll(+1);
    }

    /** Decrements the dial by 1 with animation. */
    public void decrement() {
        value = (value + 9) % 10;
        startRoll(-1);
    }

    /** Resets the dial to 0 without animation. */
    public void reset() { setValue(0); }

    /** Sets the color mode (normal / error / success). */
    public void setColorMode(ColorMode mode) {
        this.colorMode = mode;
        repaint();
    }

    /**
     * Starts a red-flash error animation then returns to normal.
     */
    public void flashError() {
        colorMode  = ColorMode.ERROR;
        flashCount = Theme.ANIM_FLASH_COUNT;
        flashTimer.start();
    }

    /**
     * Switches to success (green) glow permanently until reset.
     */
    public void showSuccess() {
        colorMode = ColorMode.SUCCESS;
        flashTimer.stop();
        repaint();
    }

    /**
     * Links sibling dials for Left/Right key navigation.
     */
    public void setPrevDial(DialWidget prev) { this.prevDial = prev; }
    public void setNextDial(DialWidget next) { this.nextDial = next; }

    // -------------------------------------------------------------------------
    // Animation helpers
    // -------------------------------------------------------------------------

    private void startRoll(int dir) {
        rollDir    = dir;
        rollFrames = 5;   // 5 intermediate frames
        if (!rollTimer.isRunning()) rollTimer.start();
    }

    private void tickRoll() {
        rollFrames--;
        // Interpolate displayValue toward value
        if (rollFrames <= 0) {
            displayValue = value;
            rollTimer.stop();
        } else {
            // show intermediate value for visual "scroll"
            displayValue = ((displayValue + rollDir) + 10) % 10;
        }
        repaint();
    }

    private void tickFlash() {
        flashCount--;
        if (flashCount <= 0) {
            colorMode = ColorMode.NORMAL;
            flashTimer.stop();
        }
        repaint();
    }

    // -------------------------------------------------------------------------
    // Painting
    // -------------------------------------------------------------------------

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);

        int w = getWidth(), h = getHeight();

        // ---- Body ----
        paintBody(g2, w, h);

        // ---- Up arrow ----
        paintArrow(g2, w / 2, 14, true);

        // ---- Down arrow ----
        paintArrow(g2, w / 2, h - 14, false);

        // ---- Digit ----
        paintDigit(g2, w, h);

        // ---- Focus ring ----
        if (isFocusOwner()) {
            g2.setColor(Theme.BRASS_LIGHT);
            g2.setStroke(new BasicStroke(2f));
            g2.draw(new RoundRectangle2D.Float(2, 2, w - 4, h - 4, 18, 18));
        }

        g2.dispose();
    }

    private void paintBody(Graphics2D g2, int w, int h) {
        // Outer casing gradient
        GradientPaint grad = new GradientPaint(0, 0, Theme.BG_LIGHT,
                                               w, h, Theme.BG_MID);
        g2.setPaint(grad);
        g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 18, 18));

        // Rim
        g2.setColor(Theme.BRASS_DARK);
        g2.setStroke(new BasicStroke(2f));
        g2.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, 18, 18));

        // Display window (inner dark rectangle)
        int winY = 24, winH = h - 48;
        g2.setColor(Theme.BG_DARK);
        g2.fill(new RoundRectangle2D.Float(8, winY, w - 16, winH, 8, 8));

        // Window inner glow based on color mode
        Color glowColor = switch (colorMode) {
            case ERROR   -> Theme.DIGIT_RED;
            case SUCCESS -> Theme.DIGIT_GREEN;
            default      -> Theme.DIGIT_AMBER;
        };
        // Soft glow around window
        g2.setColor(new Color(glowColor.getRed(), glowColor.getGreen(),
                              glowColor.getBlue(), 30));
        g2.fill(new RoundRectangle2D.Float(6, winY - 2, w - 12, winH + 4, 10, 10));
    }

    private void paintDigit(Graphics2D g2, int w, int h) {
        Color glowColor = switch (colorMode) {
            case ERROR   -> Theme.DIGIT_RED;
            case SUCCESS -> Theme.DIGIT_GREEN;
            default      -> Theme.DIGIT_AMBER;
        };
        // Digit shadow (depth effect)
        g2.setFont(Theme.FONT_DIGIT);
        g2.setColor(new Color(0, 0, 0, 120));
        FontMetrics fm = g2.getFontMetrics();
        String txt = String.valueOf(displayValue);
        int tx = (w - fm.stringWidth(txt)) / 2 + 1;
        int ty = h / 2 + fm.getAscent() / 2 - 4;
        g2.drawString(txt, tx + 1, ty + 1);

        // Digit glow
        g2.setColor(glowColor);
        g2.drawString(txt, tx, ty);
    }

    private void paintArrow(Graphics2D g2, int cx, int cy, boolean up) {
        int size = 6;
        int[] xs, ys;
        if (up) {
            xs = new int[]{cx - size, cx + size, cx};
            ys = new int[]{cy + size, cy + size, cy - size + 2};
        } else {
            xs = new int[]{cx - size, cx + size, cx};
            ys = new int[]{cy - size, cy - size, cy + size - 2};
        }
        g2.setColor(Theme.BRASS);
        g2.fillPolygon(xs, ys, 3);
    }
}
