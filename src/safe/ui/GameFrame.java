package safe.ui;

import safe.model.Difficulty;
import safe.model.EvalResult;
import safe.model.PuzzleLibrary;
import safe.model.PuzzleModel;
import safe.solver.RandomPuzzleGenerator;
import safe.ui.panels.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * GameFrame – the single top-level window; MVC controller.
 *
 * <p>Layout:
 * <pre>
 * ┌─────────────────────────────────────────────────────────┐
 * │  Title bar                                              │
 * ├──────────────────────────────┬──────────────────────────┤
 * │  Left: CluePanel + DialPanel │  Right: SafePanel        │
 * ├──────────────────────────────┴──────────────────────────┤
 * │  HudPanel (buttons, attempts, timer)                    │
 * └─────────────────────────────────────────────────────────┘
 * </pre>
 */
public final class GameFrame extends JFrame {

    // -------------------------------------------------------------------------
    // State
    // -------------------------------------------------------------------------
    private int          puzzleIndex  = 0;
    private PuzzleModel  model;

    // -------------------------------------------------------------------------
    // Panels (replaced on puzzle change where necessary)
    // -------------------------------------------------------------------------
    private DialPanel  dialPanel;
    private CluePanel  cluePanel;
    private SafePanel  safePanel;
    private HudPanel   hudPanel;

    /** Container for left column so we can swap out dialPanel easily */
    private final JPanel leftColumn = new JPanel(new BorderLayout(0, 12));

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    public GameFrame() {
        super("Clue-Based Safe Unlock");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        // Background panel with painted gradient
        JPanel bg = new JPanel(new BorderLayout(0, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(
                    0, 0, Theme.BG_DARK,
                    getWidth(), getHeight(), new Color(22, 25, 32));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        bg.setPreferredSize(new Dimension(Theme.WINDOW_WIDTH, Theme.WINDOW_HEIGHT));
        bg.setBorder(new EmptyBorder(12, 14, 8, 14));
        setContentPane(bg);

        // Load first puzzle
        model = PuzzleLibrary.get(puzzleIndex);
        model.startTimer();

        // Build panels
        dialPanel = new DialPanel(model);
        cluePanel = new CluePanel(model);
        safePanel = new SafePanel();
        hudPanel  = new HudPanel(model);

        // ---- Title bar ----
        bg.add(buildTitleBar(), BorderLayout.NORTH);

        // ---- Center split ----
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                                          buildLeftColumn(), buildRightColumn());
        split.setOpaque(false);
        split.setDividerSize(0);
        split.setDividerLocation(560);
        split.setBorder(null);
        bg.add(split, BorderLayout.CENTER);

        // ---- HUD ----
        bg.add(hudPanel, BorderLayout.SOUTH);

        // ---- Wire buttons ----
        wireButtons();

        pack();
        setLocationRelativeTo(null);
    }

    // -------------------------------------------------------------------------
    // Layout helpers
    // -------------------------------------------------------------------------

    private JPanel buildTitleBar() {
        JPanel bar = new JPanel(new BorderLayout(10, 0));
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(0, 0, 10, 0));

        JLabel title = new JLabel("⚙  CLUE-BASED SAFE UNLOCK");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Theme.BRASS_LIGHT);

        // Puzzle selector menu
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);

        JButton btnRandom = makeSmallButton("Random Puzzle");
        right.add(btnRandom);

        // Difficulty filter buttons
        for (Difficulty d : Difficulty.values()) {
            JButton btn = makeSmallButton(d.getLabel());
            btn.addActionListener(e -> loadByDifficulty(d));
            right.add(btn);
        }

        btnRandom.addActionListener(e -> loadRandom());

        bar.add(title, BorderLayout.WEST);
        bar.add(right,  BorderLayout.EAST);
        return bar;
    }

    private JPanel buildLeftColumn() {
        leftColumn.setOpaque(false);
        leftColumn.setBorder(new EmptyBorder(0, 0, 0, 12));

        // Clue panel in a scroll container
        JScrollPane clueScroll = new JScrollPane(cluePanel);
        clueScroll.setOpaque(false);
        clueScroll.getViewport().setOpaque(false);
        clueScroll.setBorder(null);
        clueScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        clueScroll.getVerticalScrollBar().setUnitIncrement(16);
        styleScrollBar(clueScroll);

        JLabel clueTitle = new JLabel("CLUES");
        clueTitle.setFont(Theme.FONT_LABEL);
        clueTitle.setForeground(Theme.TEXT_MUTED);
        clueTitle.setBorder(new EmptyBorder(0, 4, 4, 0));

        JLabel dialTitle = new JLabel("SET THE CODE");
        dialTitle.setFont(Theme.FONT_LABEL);
        dialTitle.setForeground(Theme.TEXT_MUTED);
        dialTitle.setBorder(new EmptyBorder(4, 4, 4, 0));

        leftColumn.add(clueTitle,   BorderLayout.NORTH);
        leftColumn.add(clueScroll,  BorderLayout.CENTER);

        JPanel dialSection = new JPanel(new BorderLayout(0, 4));
        dialSection.setOpaque(false);
        dialSection.add(dialTitle, BorderLayout.NORTH);
        dialSection.add(dialPanel, BorderLayout.CENTER);
        leftColumn.add(dialSection, BorderLayout.SOUTH);

        return leftColumn;
    }

    private JPanel buildRightColumn() {
        JPanel right = new JPanel(new BorderLayout());
        right.setOpaque(false);

        JLabel safeTitle = new JLabel("VAULT");
        safeTitle.setFont(Theme.FONT_LABEL);
        safeTitle.setForeground(Theme.TEXT_MUTED);
        safeTitle.setBorder(new EmptyBorder(0, 4, 4, 0));

        right.add(safeTitle, BorderLayout.NORTH);
        right.add(safePanel, BorderLayout.CENTER);
        return right;
    }

    // -------------------------------------------------------------------------
    // Button wiring (MVC controller logic)
    // -------------------------------------------------------------------------

    private void wireButtons() {
        hudPanel.btnTryCode.addActionListener(e -> onTryCode());
        hudPanel.btnHint   .addActionListener(e -> onHint());
        hudPanel.btnReset  .addActionListener(e -> dialPanel.resetAll());
        hudPanel.btnNext   .addActionListener(e -> loadNextPuzzle());
    }

    /** Player presses "Try Code". */
    private void onTryCode() {
        if (model.isGameOver()) return;

        int[] guess = dialPanel.getValues();
        PuzzleModel.SubmitResult result = model.submit(guess);
        hudPanel.onAttemptUsed(model);

        switch (result) {
            case CORRECT -> {
                dialPanel.showSuccess();
                safePanel.triggerOpen();
                hudPanel.setStatus(Theme.LIGHT_GREEN);
                hudPanel.setGameOver(true);
                hudPanel.setFeedbackText("VAULT OPEN!");
                // Show result after brief animation delay
                Timer delay = new Timer(1200, ev -> showResult(true));
                delay.setRepeats(false);
                delay.start();
            }
            case WRONG -> {
                dialPanel.flashError();
                safePanel.repaint();   // no change to safe on wrong attempt
                hudPanel.setStatus(Theme.LIGHT_AMBER);

                if (hudPanel.chkFeedback.isSelected()) {
                    EvalResult er = model.evaluate(guess);
                    hudPanel.setFeedbackText(
                        "↑ " + er.wellPlaced + " placed, " + er.misplaced + " misplaced");
                }
                // Shake the dials
                shakeComponent(dialPanel);
            }
            case LOCKED_OUT -> {
                dialPanel.flashError();
                safePanel.triggerLockedOut();
                hudPanel.setStatus(Theme.LIGHT_RED);
                hudPanel.setGameOver(true);
                hudPanel.setFeedbackText("Locked out! Answer revealed.");
                Timer delay = new Timer(800, ev -> showResult(false));
                delay.setRepeats(false);
                delay.start();
            }
        }
    }

    /** Player presses "Hint". */
    private void onHint() {
        if (model.isGameOver() || model.getHintsLeft() <= 0) return;
        // Focus the first dial that hasn't been correctly identified
        int pos = 0;  // default to position 0
        String hint = model.requestHint(pos);
        hudPanel.onAttemptUsed(model);
        JOptionPane.showMessageDialog(this, hint, "Hint", JOptionPane.INFORMATION_MESSAGE);
    }

    // -------------------------------------------------------------------------
    // Puzzle navigation
    // -------------------------------------------------------------------------

    private void loadNextPuzzle() {
        puzzleIndex = (puzzleIndex + 1) % PuzzleLibrary.size();
        loadPuzzle(PuzzleLibrary.get(puzzleIndex));
    }

    private void loadByDifficulty(Difficulty diff) {
        for (int i = 0; i < PuzzleLibrary.size(); i++) {
            if (PuzzleLibrary.get(i).getDifficulty() == diff) {
                puzzleIndex = i;
                loadPuzzle(PuzzleLibrary.get(i));
                return;
            }
        }
    }

    private void loadRandom() {
        try {
            RandomPuzzleGenerator gen = new RandomPuzzleGenerator();
            Difficulty[] diffs = Difficulty.values();
            Difficulty d = diffs[(int)(Math.random() * diffs.length)];
            loadPuzzle(gen.generate(d));
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this,
                "Could not generate puzzle: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadPuzzle(PuzzleModel newModel) {
        model = newModel;
        model.startTimer();

        // Rebuild DialPanel with new code length
        leftColumn.remove(getDialSection());
        dialPanel = new DialPanel(model);

        JPanel dialSection = new JPanel(new BorderLayout(0, 4));
        dialSection.setOpaque(false);
        JLabel dialTitle = new JLabel("SET THE CODE");
        dialTitle.setFont(Theme.FONT_LABEL);
        dialTitle.setForeground(Theme.TEXT_MUTED);
        dialTitle.setBorder(new EmptyBorder(4, 4, 4, 0));
        dialSection.add(dialTitle, BorderLayout.NORTH);
        dialSection.add(dialPanel, BorderLayout.CENTER);
        leftColumn.add(dialSection, BorderLayout.SOUTH);

        cluePanel.setModel(model);
        safePanel.reset();
        hudPanel.setModel(model);
        hudPanel.setGameOver(false);
        hudPanel.setFeedbackText(" ");

        // Rewire Try Code button
        for (var l : hudPanel.btnTryCode.getActionListeners())
            hudPanel.btnTryCode.removeActionListener(l);
        hudPanel.btnTryCode.addActionListener(e -> onTryCode());

        leftColumn.revalidate();
        leftColumn.repaint();
    }

    /** Helper to locate the dial section panel (SOUTH child of leftColumn). */
    private Component getDialSection() {
        BorderLayout bl = (BorderLayout) leftColumn.getLayout();
        return bl.getLayoutComponent(BorderLayout.SOUTH);
    }

    // -------------------------------------------------------------------------
    // Result dialog
    // -------------------------------------------------------------------------

    private void showResult(boolean won) {
        ResultDialog.Action action = ResultDialog.show(this, model, won);
        if (action == ResultDialog.Action.RETRY) {
            model.reset();
            model.startTimer();
            dialPanel.resetAll();
            dialPanel.resetColors();
            safePanel.reset();
            hudPanel.setModel(model);
            hudPanel.setGameOver(false);
            hudPanel.setFeedbackText(" ");
            // Rewire
            for (var l : hudPanel.btnTryCode.getActionListeners())
                hudPanel.btnTryCode.removeActionListener(l);
            hudPanel.btnTryCode.addActionListener(e -> onTryCode());
        } else {
            loadNextPuzzle();
        }
    }

    // -------------------------------------------------------------------------
    // Shake animation
    // -------------------------------------------------------------------------

    private void shakeComponent(JComponent comp) {
        Point origin = comp.getLocation();
        int[]  offsets  = {-6, 6, -5, 5, -3, 3, -2, 2, 0};
        int[]  idx      = {0};
        Timer shake = new Timer(Theme.ANIM_SHAKE_MS, null);
        shake.addActionListener(e -> {
            if (idx[0] >= offsets.length) {
                comp.setLocation(origin);
                shake.stop();
                return;
            }
            comp.setLocation(origin.x + offsets[idx[0]], origin.y);
            idx[0]++;
        });
        shake.start();
    }

    // -------------------------------------------------------------------------
    // Small button factory (title bar)
    // -------------------------------------------------------------------------

    private static JButton makeSmallButton(String text) {
        JButton b = new JButton(text);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(true);
        b.setFocusPainted(false);
        b.setFont(Theme.FONT_HUD);
        b.setForeground(Theme.BRASS_LIGHT);
        b.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BRASS_DARK, 1, true),
            BorderFactory.createEmptyBorder(3, 10, 3, 10)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // -------------------------------------------------------------------------
    // Scrollbar styling
    // -------------------------------------------------------------------------

    private static void styleScrollBar(JScrollPane sp) {
        sp.getVerticalScrollBar().setBackground(Theme.BG_MID);
        sp.getVerticalScrollBar().setForeground(Theme.BG_LIGHT);
    }
}
