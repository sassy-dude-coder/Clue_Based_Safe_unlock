package safe;

import safe.ui.GameFrame;
import safe.ui.Theme;

import javax.swing.*;
import java.awt.*;

/**
 * Application entry point.
 *
 * <p>Run from the project root:
 * <pre>
 *   javac -d out -sourcepath src src/safe/Main.java
 *   java  -cp out safe.Main
 * </pre>
 */
public final class Main {

    private Main() { /* no instantiation */ }

    public static void main(String[] args) {
        // Apply system LAF baseline for native font rendering, then override colors
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) { /* fall back to Metal */ }

        // Global UI defaults for our dark theme
        UIManager.put("OptionPane.background",         Theme.BG_MID);
        UIManager.put("Panel.background",              Theme.BG_MID);
        UIManager.put("OptionPane.messageForeground",  Theme.TEXT_PRIMARY);
        UIManager.put("Button.background",             Theme.BG_SURFACE);
        UIManager.put("Button.foreground",             Theme.TEXT_PRIMARY);
        UIManager.put("CheckBox.background",           Theme.BG_MID);
        UIManager.put("CheckBox.foreground",           Theme.TEXT_SECONDARY);
        UIManager.put("ScrollPane.background",         Theme.BG_MID);
        UIManager.put("Viewport.background",           Theme.BG_MID);

        SwingUtilities.invokeLater(() -> {
            GameFrame frame = new GameFrame();
            frame.setVisible(true);
            // Give focus to the dials
            frame.requestFocus();
        });
    }
}
