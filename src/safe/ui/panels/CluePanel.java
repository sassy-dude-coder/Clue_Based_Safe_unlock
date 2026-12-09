package safe.ui.panels;

import safe.model.Clue;
import safe.model.PuzzleModel;
import safe.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

/**
 * CluePanel – displays a vertical stack of clue cards.
 * <p>
 * Each card shows:
 * <ul>
 *   <li>The sample digits (amber numerals)</li>
 *   <li>A row of indicator icons: green dot (placed), amber dot (misplaced),
 *       gray X (wrong)</li>
 *   <li>A human-readable hint text</li>
 * </ul>
 */
public final class CluePanel extends JPanel {

    private PuzzleModel model;

    public CluePanel(PuzzleModel model) {
        this.model = model;
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        rebuild();
    }

    /** Replaces the displayed puzzle (e.g. on Next Puzzle). */
    public void setModel(PuzzleModel model) {
        this.model = model;
        rebuild();
    }

    /** Rebuilds all clue cards from the current model. */
    public void rebuild() {
        removeAll();
        List<Clue> clues = model.getClues();
        for (Clue clue : clues) {
            add(new ClueCard(clue, model.getCodeLength()));
            add(Box.createVerticalStrut(6));
        }
        revalidate();
        repaint();
    }

    // =========================================================================
    // Inner: ClueCard
    // =========================================================================

    /** A single rendered clue card. */
    private static final class ClueCard extends JPanel {

        private final Clue clue;
        private final int  codeLength;

        ClueCard(Clue clue, int codeLength) {
            this.clue       = clue;
            this.codeLength = codeLength;
            setOpaque(false);
            setPreferredSize(new Dimension(260, Theme.CLUE_CARD_H));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.CLUE_CARD_H));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                                RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);

            int w = getWidth(), h = getHeight();

            // ---- Card background ----
            g2.setColor(Theme.BG_SURFACE);
            g2.fill(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, Theme.ARC_RADIUS, Theme.ARC_RADIUS));
            g2.setColor(Theme.BG_LIGHT);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new RoundRectangle2D.Float(0, 0, w - 2, h - 2, Theme.ARC_RADIUS, Theme.ARC_RADIUS));

            // ---- Sample digits ----
            int[] digits = clue.getSampleDigits();
            g2.setFont(Theme.FONT_DIGIT_SM);
            int xd = 14, yd = h / 2 + 6;
            for (int i = 0; i < digits.length; i++) {
                g2.setColor(Theme.DIGIT_AMBER);
                g2.drawString(String.valueOf(digits[i]), xd + i * 22, yd);
            }

            // ---- Separator ----
            int sepX = xd + codeLength * 22 + 6;
            g2.setColor(Theme.BG_LIGHT);
            g2.setStroke(new BasicStroke(1f));
            g2.drawLine(sepX, 8, sepX, h - 8);

            // ---- Indicator dots ----
            int ix = sepX + 12;
            int iy = h / 2 - 7;
            int dotR = 8;
            // Green placed dots
            for (int p = 0; p < clue.getCorrectPlaced(); p++) {
                paintDot(g2, ix, iy, dotR, Theme.CLUE_PLACED);
                ix += dotR * 2 + 4;
            }
            // Amber misplaced dots
            for (int m = 0; m < clue.getCorrectMisplaced(); m++) {
                paintDot(g2, ix, iy, dotR, Theme.CLUE_MISPLACED);
                ix += dotR * 2 + 4;
            }
            // Gray X (wrong)
            int wrong = codeLength - clue.getCorrectPlaced() - clue.getCorrectMisplaced();
            for (int x = 0; x < wrong; x++) {
                paintX(g2, ix, iy, dotR, Theme.CLUE_WRONG);
                ix += dotR * 2 + 4;
            }

            // ---- Text legend ----
            g2.setFont(Theme.FONT_LABEL);
            g2.setColor(Theme.TEXT_SECONDARY);
            String legend = buildLegend();
            g2.drawString(legend, sepX + 12, h - 8);

            g2.dispose();
        }

        private static void paintDot(Graphics2D g2, int x, int y, int r, Color c) {
            g2.setColor(c);
            g2.fill(new Ellipse2D.Float(x, y, r * 2, r * 2));
            g2.setColor(c.brighter());
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new Ellipse2D.Float(x, y, r * 2, r * 2));
        }

        private static void paintX(Graphics2D g2, int x, int y, int r, Color c) {
            g2.setColor(c);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(x + 2, y + 2, x + r * 2 - 2, y + r * 2 - 2);
            g2.drawLine(x + r * 2 - 2, y + 2, x + 2, y + r * 2 - 2);
        }

        private String buildLegend() {
            int p = clue.getCorrectPlaced();
            int m = clue.getCorrectMisplaced();
            int w = codeLength - p - m;
            if (p == 0 && m == 0) return "Nothing correct";
            StringBuilder sb = new StringBuilder();
            if (p > 0) sb.append(p).append(" placed");
            if (m > 0) {
                if (!sb.isEmpty()) sb.append(", ");
                sb.append(m).append(" misplaced");
            }
            if (w > 0 && (p > 0 || m > 0)) {
                // shown implicitly by gray X
            }
            return sb.toString();
        }
    }
}
