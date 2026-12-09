package safe.ui.panels;

import safe.model.PuzzleModel;
import safe.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * DialPanel – a horizontal row of {@link DialWidget}s, one per code digit.
 * <p>
 * Provides methods to read the current dial values, reset all dials, and
 * trigger error / success feedback animations on every dial at once.
 */
public final class DialPanel extends JPanel {

    private final DialWidget[] dials;

    public DialPanel(PuzzleModel model) {
        setOpaque(false);
        int len = model.getCodeLength();
        dials = new DialWidget[len];

        setLayout(new FlowLayout(FlowLayout.CENTER, Theme.DIAL_GAP, 0));

        for (int i = 0; i < len; i++) {
            dials[i] = new DialWidget();
            add(dials[i]);
        }

        // Wire Left/Right navigation
        for (int i = 0; i < len; i++) {
            if (i > 0)       dials[i].setPrevDial(dials[i - 1]);
            if (i < len - 1) dials[i].setNextDial(dials[i + 1]);
        }

        // Focus the first dial
        SwingUtilities.invokeLater(() -> dials[0].requestFocusInWindow());
    }

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    /**
     * @return current digit values from all dials
     */
    public int[] getValues() {
        int[] values = new int[dials.length];
        for (int i = 0; i < dials.length; i++) values[i] = dials[i].getValue();
        return values;
    }

    /**
     * Resets all dials to 0.
     */
    public void resetAll() {
        for (DialWidget d : dials) d.reset();
        dials[0].requestFocusInWindow();
    }

    /**
     * Replaces the dial set for a new puzzle length.
     */
    public void setModel(PuzzleModel model) {
        removeAll();
        int len = model.getCodeLength();
        DialWidget[] newDials = new DialWidget[len];

        for (int i = 0; i < len; i++) {
            newDials[i] = new DialWidget();
            add(newDials[i]);
        }
        for (int i = 0; i < len; i++) {
            if (i > 0)      newDials[i].setPrevDial(newDials[i - 1]);
            if (i < len-1)  newDials[i].setNextDial(newDials[i + 1]);
        }
        // copy into field
        System.arraycopy(newDials, 0, dials, 0, Math.min(dials.length, len));
        revalidate();
        repaint();
        SwingUtilities.invokeLater(() -> newDials[0].requestFocusInWindow());
    }

    /**
     * Flashes all dials red (wrong attempt feedback).
     */
    public void flashError() {
        for (DialWidget d : dials) d.flashError();
    }

    /**
     * Sets all dials to success (green) glow.
     */
    public void showSuccess() {
        for (DialWidget d : dials) d.showSuccess();
    }

    /**
     * Resets all dial color modes to normal.
     */
    public void resetColors() {
        for (DialWidget d : dials) d.setColorMode(DialWidget.ColorMode.NORMAL);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
        // Subtle tray background behind dials
        int arc = 20;
        g2.setColor(new Color(0, 0, 0, 80));
        g2.fill(new RoundRectangle2D.Float(4, 4, getWidth() - 8, getHeight() - 8, arc, arc));
        g2.setColor(Theme.BRASS_DARK);
        g2.setStroke(new BasicStroke(1.5f));
        g2.draw(new RoundRectangle2D.Float(4, 4, getWidth() - 9, getHeight() - 9, arc, arc));
        g2.dispose();
    }
}
