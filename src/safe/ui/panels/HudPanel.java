package safe.ui.panels;

import safe.model.PuzzleModel;
import safe.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

/**
 * HudPanel – the heads-up display strip at the bottom of the game window.
 *
 * <p>Shows:
 * <ul>
 *   <li>Puzzle title and difficulty badge</li>
 *   <li>Remaining-attempts row (lock icons that "crack" when used)</li>
 *   <li>Live elapsed-time display</li>
 *   <li>Feedback toggle checkbox</li>
 *   <li>Action buttons: Try Code, Hint, Reset Dials, Next Puzzle</li>
 *   <li>Status indicator light (idle / green / red)</li>
 * </ul>
 */
public final class HudPanel extends JPanel {

    // -------------------------------------------------------------------------
    // Buttons (public so GameFrame can wire listeners)
    // -------------------------------------------------------------------------
    public final JButton btnTryCode   = makeButton("Try Code",    Theme.BRASS);
    public final JButton btnHint      = makeButton("Hint",        Theme.BG_LIGHT);
    public final JButton btnReset     = makeButton("Reset Dials", Theme.BG_LIGHT);
    public final JButton btnNext      = makeButton("Next Puzzle", Theme.BG_LIGHT);

    /** When selected, per-attempt feedback (well-placed count) is shown. */
    public final JCheckBox chkFeedback = new JCheckBox("Show feedback", true);

    // -------------------------------------------------------------------------
    // Labels
    // -------------------------------------------------------------------------
    private final JLabel lblTitle      = new JLabel();
    private final JLabel lblDifficulty = new JLabel();
    private final JLabel lblHints      = new JLabel();
    private final JLabel lblTime       = new JLabel("0:00");
    private final JLabel lblFeedback   = new JLabel(" ");

    // -------------------------------------------------------------------------
    // Attempt lights
    // -------------------------------------------------------------------------
    private final AttemptsBar attemptsBar = new AttemptsBar(5);

    // -------------------------------------------------------------------------
    // Status light
    // -------------------------------------------------------------------------
    private Color statusColor = Theme.LIGHT_IDLE;

    // -------------------------------------------------------------------------
    // Timer for clock display
    // -------------------------------------------------------------------------
    private PuzzleModel currentModel;
    private final Timer clockTimer = new Timer(500, e -> refreshTime());

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    public HudPanel(PuzzleModel model) {
        setOpaque(false);
        setLayout(new BorderLayout(8, 4));
        setBorder(new EmptyBorder(10, 14, 10, 14));

        add(buildTopRow(),    BorderLayout.NORTH);
        add(buildMiddleRow(), BorderLayout.CENTER);
        add(buildBottomRow(), BorderLayout.SOUTH);

        setModel(model);
        styleCheckbox(chkFeedback);
        clockTimer.start();
    }

    // -------------------------------------------------------------------------
    // Layout helpers
    // -------------------------------------------------------------------------

    private JPanel buildTopRow() {
        JPanel p = transparent();
        p.setLayout(new BorderLayout(8, 0));

        lblTitle.setFont(Theme.FONT_TITLE);
        lblTitle.setForeground(Theme.TEXT_BRASS);

        lblDifficulty.setFont(Theme.FONT_LABEL);
        lblDifficulty.setForeground(Theme.TEXT_PRIMARY);

        JPanel left = transparent();
        left.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.add(lblTitle);
        left.add(lblDifficulty);

        JPanel right = transparent();
        right.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JLabel lblTimePrefix = new JLabel("Time: ");
        lblTimePrefix.setFont(Theme.FONT_HUD);
        lblTimePrefix.setForeground(Theme.TEXT_SECONDARY);
        right.add(lblTimePrefix);
        right.add(lblTime);

        lblTime.setFont(Theme.FONT_HUD);
        lblTime.setForeground(Theme.DIGIT_AMBER);

        p.add(left,  BorderLayout.WEST);
        p.add(right, BorderLayout.EAST);
        return p;
    }

    private JPanel buildMiddleRow() {
        JPanel p = transparent();
        p.setLayout(new BorderLayout(8, 0));

        // Attempts bar
        JPanel left = transparent();
        left.setLayout(new FlowLayout(FlowLayout.LEFT, 6, 2));
        JLabel lblAtt = new JLabel("Attempts:");
        lblAtt.setFont(Theme.FONT_HUD);
        lblAtt.setForeground(Theme.TEXT_SECONDARY);
        left.add(lblAtt);
        left.add(attemptsBar);

        // Hints label
        JPanel right = transparent();
        right.setLayout(new FlowLayout(FlowLayout.RIGHT, 6, 2));
        right.add(lblHints);
        lblHints.setFont(Theme.FONT_HUD);
        lblHints.setForeground(Theme.TEXT_SECONDARY);

        p.add(left,  BorderLayout.WEST);
        p.add(right, BorderLayout.EAST);
        return p;
    }

    private JPanel buildBottomRow() {
        JPanel p = transparent();
        p.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 4));

        p.add(btnTryCode);
        p.add(btnHint);
        p.add(btnReset);
        p.add(btnNext);
        p.add(chkFeedback);
        p.add(lblFeedback);

        // Status indicator (right-aligned)
        JPanel statusDot = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(statusColor);
                g2.fill(new Ellipse2D.Float(2, 2, 14, 14));
                g2.dispose();
            }
        };
        statusDot.setOpaque(false);
        statusDot.setPreferredSize(new Dimension(18, 18));
        p.add(Box.createHorizontalStrut(12));
        p.add(statusDot);

        return p;
    }

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    /** Loads a new puzzle into the HUD. */
    public void setModel(PuzzleModel model) {
        this.currentModel = model;
        lblTitle.setText(model.getTitle());
        lblDifficulty.setText("[" + model.getDifficulty().getLabel() + "]");
        attemptsBar.setTotal(model.getMaxAttempts());
        attemptsBar.setUsed(0);
        refreshHints(model);
        setStatus(Theme.LIGHT_IDLE);
        setFeedbackText(" ");
        repaint();
    }

    /** Updates the display after each attempt. */
    public void onAttemptUsed(PuzzleModel model) {
        attemptsBar.setUsed(model.getAttemptsUsed());
        refreshHints(model);
    }

    /** Switches the status indicator light. */
    public void setStatus(Color c) {
        statusColor = c;
        repaint();
    }

    /** Shows a per-attempt feedback message. */
    public void setFeedbackText(String text) {
        lblFeedback.setText(text);
        lblFeedback.setForeground(Theme.DIGIT_AMBER);
    }

    /** Disables all action buttons (game over). */
    public void setGameOver(boolean gameOver) {
        btnTryCode.setEnabled(!gameOver);
        btnHint.setEnabled(!gameOver);
        btnReset.setEnabled(!gameOver);
    }

    // -------------------------------------------------------------------------
    // Internal helpers
    // -------------------------------------------------------------------------

    private void refreshTime() {
        if (currentModel != null) {
            long ms  = currentModel.getElapsedMs();
            long sec = ms / 1000;
            lblTime.setText(String.format("%d:%02d", sec / 60, sec % 60));
        }
    }

    private void refreshHints(PuzzleModel model) {
        lblHints.setText("Hints: " + model.getHintsLeft() + " / " + PuzzleModel.MAX_HINTS);
    }

    // -------------------------------------------------------------------------
    // Button factory
    // -------------------------------------------------------------------------

    private static JButton makeButton(String text, Color bg) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = getModel().isPressed()  ? bg.darker()
                        : getModel().isRollover() ? bg.brighter()
                        : bg;
                g2.setColor(c);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.setColor(Theme.BRASS_DARK);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 10, 10));
                super.paintComponent(g);
                g2.dispose();
            }
        };
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setFont(Theme.FONT_UI_BOLD);
        btn.setForeground(Theme.TEXT_PRIMARY);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(120, 32));
        return btn;
    }

    private static void styleCheckbox(JCheckBox cb) {
        cb.setOpaque(false);
        cb.setForeground(Theme.TEXT_SECONDARY);
        cb.setFont(Theme.FONT_HUD);
        cb.setFocusPainted(false);
    }

    private static JPanel transparent() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        return p;
    }

    // =========================================================================
    // AttemptsBar – row of lock icons
    // =========================================================================

    private static final class AttemptsBar extends JPanel {
        private int total = 5;
        private int used  = 0;

        AttemptsBar(int total) {
            this.total = total;
            setOpaque(false);
            setPreferredSize(new Dimension(total * 24, 22));
        }

        void setTotal(int total) {
            this.total = total;
            setPreferredSize(new Dimension(total * 24, 22));
            repaint();
        }

        void setUsed(int used) {
            this.used = used;
            repaint();
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);
            for (int i = 0; i < total; i++) {
                boolean cracked = (i < used);
                paintLock(g2, i * 24 + 2, 1, cracked);
            }
            g2.dispose();
        }

        private void paintLock(Graphics2D g2, int x, int y, boolean cracked) {
            // Shackle
            g2.setColor(cracked ? new Color(100, 40, 40) : Theme.BRASS);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            if (!cracked) {
                g2.drawArc(x + 3, y, 12, 10, 0, 180);
            } else {
                // Broken shackle
                g2.drawLine(x + 3, y + 9, x + 3, y + 3);
                g2.drawLine(x + 15, y + 9, x + 13, y + 2);
            }
            // Body
            Color bodyCol = cracked ? new Color(90, 30, 30) : Theme.BG_SURFACE;
            g2.setColor(bodyCol);
            g2.fillRoundRect(x + 1, y + 9, 16, 11, 3, 3);
            g2.setColor(cracked ? new Color(140, 50, 50) : Theme.BRASS_DARK);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(x + 1, y + 9, 16, 11, 3, 3);
            // Keyhole
            g2.setColor(cracked ? new Color(180, 60, 60, 120) : Theme.BG_DARK);
            g2.fillOval(x + 7, y + 11, 4, 4);
        }
    }
}
