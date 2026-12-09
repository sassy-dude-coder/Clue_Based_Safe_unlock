package safe.ui;

import safe.model.PuzzleModel;
import safe.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * ResultDialog – shown after each puzzle ends (win or lose).
 *
 * <p>Displays:
 * <ul>
 *   <li>Win/Lose headline with icon</li>
 *   <li>Star rating (1-3 animated stars on win)</li>
 *   <li>Score, time, attempts used, hints used</li>
 *   <li>The secret code (always shown on loss; shown on win too)</li>
 *   <li>Buttons: Retry, Next Puzzle</li>
 * </ul>
 */
public final class ResultDialog extends JDialog {

    public enum Action { RETRY, NEXT }
    private Action chosen = Action.RETRY;

    /**
     * Creates and immediately shows the result dialog.
     *
     * @param owner  parent frame
     * @param model  finished puzzle model
     * @param won    true if the player solved the puzzle
     * @return the action chosen by the player
     */
    public static Action show(Frame owner, PuzzleModel model, boolean won) {
        ResultDialog d = new ResultDialog(owner, model, won);
        d.setVisible(true);
        return d.chosen;
    }

    private ResultDialog(Frame owner, PuzzleModel model, boolean won) {
        super(owner, won ? "Vault Cracked!" : "Locked Out!", true);
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));

        JPanel root = new JPanel(new BorderLayout(0, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BG_MID);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 24, 24));
                g2.setColor(won ? Theme.CLUE_PLACED : Theme.DIGIT_RED);
                g2.setStroke(new java.awt.BasicStroke(2f));
                g2.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 3, getHeight() - 3, 24, 24));
                g2.dispose();
            }
        };
        root.setOpaque(false);
        root.setBorder(BorderFactory.createEmptyBorder(28, 36, 24, 36));

        // Header
        JLabel icon = new JLabel(won ? "🔓" : "🔒");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 42));
        icon.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel headline = new JLabel(won ? "VAULT CRACKED!" : "LOCKED OUT");
        headline.setFont(new Font("Segoe UI", Font.BOLD, 24));
        headline.setForeground(won ? Theme.DIGIT_GREEN : Theme.DIGIT_RED);
        headline.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel header = new JPanel(new BorderLayout(4, 6));
        header.setOpaque(false);
        header.add(icon, BorderLayout.NORTH);
        header.add(headline, BorderLayout.CENTER);

        // Stars
        JPanel starsRow = buildStars(won ? model.starRating() : 0);

        // Stats grid
        JPanel stats = buildStats(model, won);

        // Secret code reveal
        JPanel secretRow = buildSecretRow(model);

        // Buttons
        JButton btnRetry = makeBtn("Retry",       new Color(70, 76, 90));
        JButton btnNext  = makeBtn("Next Puzzle", Theme.BRASS);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        buttons.setOpaque(false);
        buttons.add(btnRetry);
        buttons.add(btnNext);

        btnRetry.addActionListener(e -> { chosen = Action.RETRY; dispose(); });
        btnNext .addActionListener(e -> { chosen = Action.NEXT;  dispose(); });

        // Layout
        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.add(Box.createVerticalStrut(10));
        center.add(starsRow);
        center.add(Box.createVerticalStrut(14));
        center.add(stats);
        center.add(Box.createVerticalStrut(10));
        center.add(secretRow);
        center.add(Box.createVerticalStrut(18));
        center.add(buttons);

        root.add(header, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);

        setContentPane(root);
        pack();
        setLocationRelativeTo(owner);
    }

    // -------------------------------------------------------------------------
    // Sub-builders
    // -------------------------------------------------------------------------

    private static JPanel buildStars(int count) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        p.setOpaque(false);
        for (int i = 1; i <= 3; i++) {
            JLabel star = new JLabel(i <= count ? "★" : "☆");
            star.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 30));
            star.setForeground(i <= count ? new Color(255, 210, 30) : new Color(80, 85, 100));
            p.add(star);
        }
        return p;
    }

    private static JPanel buildStats(PuzzleModel model, boolean won) {
        JPanel grid = new JPanel(new GridLayout(0, 2, 14, 6));
        grid.setOpaque(false);

        long sec = model.getElapsedMs() / 1000;
        String time = String.format("%d:%02d", sec / 60, sec % 60);

        addRow(grid, "Attempts used:", String.valueOf(model.getAttemptsUsed()));
        addRow(grid, "Hints used:",    String.valueOf(model.getHintsUsed()));
        addRow(grid, "Time:",          time);
        if (won) addRow(grid, "Score:", String.valueOf(model.computeScore()));

        return grid;
    }

    private static void addRow(JPanel grid, String label, String value) {
        JLabel l = new JLabel(label);
        l.setFont(Theme.FONT_HUD);
        l.setForeground(Theme.TEXT_SECONDARY);

        JLabel v = new JLabel(value);
        v.setFont(Theme.FONT_UI_BOLD);
        v.setForeground(Theme.TEXT_PRIMARY);

        grid.add(l);
        grid.add(v);
    }

    private static JPanel buildSecretRow(PuzzleModel model) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        p.setOpaque(false);

        JLabel lbl = new JLabel("Code: ");
        lbl.setFont(Theme.FONT_UI_BOLD);
        lbl.setForeground(Theme.TEXT_SECONDARY);
        p.add(lbl);

        for (int d : model.getSecret()) {
            JLabel dl = new JLabel(String.valueOf(d));
            dl.setFont(new Font("Monospaced", Font.BOLD, 28));
            dl.setForeground(Theme.DIGIT_AMBER);
            dl.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
            p.add(dl);
        }
        return p;
    }

    private static JButton makeBtn(String text, Color bg) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = getModel().isRollover() ? bg.brighter() : bg;
                g2.setColor(c);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                super.paintComponent(g);
                g2.dispose();
            }
        };
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setFont(Theme.FONT_UI_BOLD);
        b.setForeground(Theme.TEXT_PRIMARY);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(130, 36));
        return b;
    }
}
