package safe.ui.panels;

import safe.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * SafePanel – draws and animates the vault door using Graphics2D.
 *
 * <h3>States</h3>
 * <ul>
 *   <li>LOCKED – door closed, bolts extended, handle upright</li>
 *   <li>OPENING – handle rotates, bolts retract, door swings open</li>
 *   <li>OPEN – door ajar, sparkle particles, "VAULT OPEN" glow text</li>
 *   <li>LOCKED_OUT – door intact, red indicator, locked-out overlay</li>
 * </ul>
 */
public final class SafePanel extends JPanel {

    // -------------------------------------------------------------------------
    // Animation state
    // -------------------------------------------------------------------------
    public enum DoorState { LOCKED, OPENING, OPEN, LOCKED_OUT }

    private DoorState state      = DoorState.LOCKED;
    private float     openAngle  = 0f;    // 0..1 door swing progress
    private float     boltRetract= 0f;    // 0..1 bolt retraction progress
    private float     handleAngle= 0f;    // degrees handle has rotated
    private int       flashPhase = 0;     // for locked-out flash

    // Sparkle particles
    private final List<Particle> particles = new ArrayList<>();
    private final Random         rng       = new Random();

    // Timers
    private final Timer openTimer;
    private final Timer sparkleTimer;
    private final Timer flashTimer;

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    public SafePanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(Theme.SAFE_PANEL_W, Theme.SAFE_PANEL_W));

        openTimer = new Timer(Theme.ANIM_OPEN_MS, e -> tickOpen());
        sparkleTimer = new Timer(Theme.ANIM_SPARKLE_MS, e -> {
            tickParticles();
            repaint();
        });
        flashTimer = new Timer(Theme.ANIM_FLASH_MS, e -> {
            flashPhase = (flashPhase + 1) % 6;
            repaint();
        });
    }

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    /** Start the door-opening animation. */
    public void triggerOpen() {
        state       = DoorState.OPENING;
        openAngle   = 0f;
        boltRetract = 0f;
        handleAngle = 0f;
        particles.clear();
        openTimer.start();
    }

    /** Show the locked-out state with red flash. */
    public void triggerLockedOut() {
        state = DoorState.LOCKED_OUT;
        openTimer.stop();
        sparkleTimer.stop();
        flashPhase = 0;
        flashTimer.start();
        repaint();
    }

    /** Reset to fully locked / idle. */
    public void reset() {
        openTimer.stop();
        sparkleTimer.stop();
        flashTimer.stop();
        state       = DoorState.LOCKED;
        openAngle   = 0f;
        boltRetract = 0f;
        handleAngle = 0f;
        flashPhase  = 0;
        particles.clear();
        repaint();
    }

    // -------------------------------------------------------------------------
    // Animation ticks
    // -------------------------------------------------------------------------

    private void tickOpen() {
        if (handleAngle < 90f) {
            handleAngle = Math.min(90f, handleAngle + 6f);
            repaint();
            return;
        }
        if (boltRetract < 1f) {
            boltRetract = Math.min(1f, boltRetract + 0.08f);
            repaint();
            return;
        }
        if (openAngle < 1f) {
            openAngle = Math.min(1f, openAngle + 0.035f);
            repaint();
            if (openAngle >= 0.5f && !sparkleTimer.isRunning()) {
                spawnParticles();
                sparkleTimer.start();
            }
            return;
        }
        // Done
        state = DoorState.OPEN;
        openTimer.stop();
        repaint();
    }

    private void spawnParticles() {
        int cx = getWidth() / 2, cy = getHeight() / 2;
        for (int i = 0; i < 35; i++) {
            particles.add(new Particle(cx, cy, rng));
        }
    }

    private void tickParticles() {
        particles.removeIf(p -> p.life <= 0);
        for (Particle p : particles) p.tick();
        if (particles.isEmpty() && state == DoorState.OPEN) {
            sparkleTimer.stop();
        }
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
        int cx = w / 2, cy = h / 2;
        int doorR = Math.min(w, h) / 2 - 20;

        // ---- Vault wall ----
        paintWall(g2, w, h, cx, cy, doorR);

        // ---- Door (conditionally swung open) ----
        if (state == DoorState.LOCKED_OUT) {
            paintDoorLocked(g2, cx, cy, doorR);
            paintLockedOutOverlay(g2, cx, cy);
        } else if (state == DoorState.OPEN) {
            paintVaultInterior(g2, cx, cy, doorR);
            paintDoorOpen(g2, cx, cy, doorR);
            paintParticles(g2);
        } else {
            // LOCKED or OPENING
            double swing = -openAngle * Math.PI / 2.2;  // up to ~80° swing
            Graphics2D g2d = (Graphics2D) g2.create();
            g2d.rotate(swing, cx, cy);
            paintDoor(g2d, cx, cy, doorR);
            g2d.dispose();
        }

        g2.dispose();
    }

    // ---- Sub-painters ----

    private void paintWall(Graphics2D g2, int w, int h, int cx, int cy, int doorR) {
        // Wall gradient (dark steel)
        RadialGradientPaint wallGrad = new RadialGradientPaint(
            new Point(cx, cy), Math.max(w, h),
            new float[]{0f, 1f},
            new Color[]{new Color(38, 42, 52), Theme.BG_DARK});
        g2.setPaint(wallGrad);
        g2.fillRect(0, 0, w, h);

        // Outer rim (embossed circle)
        int rimR = doorR + 22;
        g2.setColor(new Color(0, 0, 0, 80));
        g2.fillOval(cx - rimR - 3, cy - rimR - 3, (rimR + 3) * 2, (rimR + 3) * 2);
        GradientPaint rimGrad = new GradientPaint(
            cx - rimR, cy - rimR, Theme.BG_LIGHT,
            cx + rimR, cy + rimR, Theme.BG_MID);
        g2.setPaint(rimGrad);
        g2.fillOval(cx - rimR, cy - rimR, rimR * 2, rimR * 2);

        // Brass trim ring
        g2.setColor(Theme.BRASS_DARK);
        g2.setStroke(new BasicStroke(4f));
        g2.drawOval(cx - rimR, cy - rimR, rimR * 2, rimR * 2);
    }

    private void paintDoor(Graphics2D g2, int cx, int cy, int doorR) {
        // Door body gradient
        GradientPaint doorGrad = new GradientPaint(
            cx - doorR, cy - doorR, Theme.DOOR_RIM,
            cx + doorR, cy + doorR, Theme.DOOR_BODY);
        g2.setPaint(doorGrad);
        g2.fillOval(cx - doorR, cy - doorR, doorR * 2, doorR * 2);

        // Door rim
        g2.setColor(Theme.BG_LIGHT);
        g2.setStroke(new BasicStroke(3f));
        g2.drawOval(cx - doorR, cy - doorR, doorR * 2, doorR * 2);

        // Concentric ring detail
        g2.setColor(new Color(255, 255, 255, 15));
        g2.setStroke(new BasicStroke(2f));
        int innerR = (int)(doorR * 0.78);
        g2.drawOval(cx - innerR, cy - innerR, innerR * 2, innerR * 2);

        // Bolts (4 cardinal positions)
        paintBolts(g2, cx, cy, doorR, boltRetract);

        // Handle
        paintHandle(g2, cx, cy, doorR, handleAngle);

        // Center hub
        int hubR = doorR / 6;
        g2.setColor(Theme.BRASS_DARK);
        g2.fillOval(cx - hubR, cy - hubR, hubR * 2, hubR * 2);
        g2.setColor(Theme.BRASS_LIGHT);
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval(cx - hubR, cy - hubR, hubR * 2, hubR * 2);
    }

    private void paintDoorLocked(Graphics2D g2, int cx, int cy, int doorR) {
        // Flash red overlay on even flash phase
        Graphics2D g2c = (Graphics2D) g2.create();
        paintDoor(g2c, cx, cy, doorR);
        if (flashPhase % 2 == 0) {
            g2c.setColor(new Color(200, 20, 20, 50));
            g2c.fillOval(cx - doorR, cy - doorR, doorR * 2, doorR * 2);
        }
        g2c.dispose();
    }

    private void paintDoorOpen(Graphics2D g2, int cx, int cy, int doorR) {
        // Draw door swung ~80° to the side (simplified: to left edge)
        Graphics2D g2d = (Graphics2D) g2.create();
        g2d.rotate(-Math.PI / 2.2, cx, cy);
        paintDoor(g2d, cx, cy, doorR);
        g2d.dispose();
    }

    private void paintVaultInterior(Graphics2D g2, int cx, int cy, int doorR) {
        // Dark interior circle
        g2.setColor(new Color(12, 14, 18));
        g2.fillOval(cx - doorR, cy - doorR, doorR * 2, doorR * 2);

        // Glow emanating from interior
        RadialGradientPaint glow = new RadialGradientPaint(
            new Point(cx, cy), doorR,
            new float[]{0f, 0.6f, 1f},
            new Color[]{
                new Color(80, 220, 100, 90),
                new Color(50, 180, 80, 30),
                new Color(0, 0, 0, 0)
            });
        g2.setPaint(glow);
        g2.fillOval(cx - doorR, cy - doorR, doorR * 2, doorR * 2);

        // "VAULT OPEN" text
        g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
        FontMetrics fm = g2.getFontMetrics();
        String msg = "VAULT OPEN";
        int tw = fm.stringWidth(msg);
        // Glow text
        g2.setColor(new Color(80, 230, 100, 140));
        for (int d = 3; d >= 1; d--) {
            g2.drawString(msg, cx - tw / 2 - d, cy + 8 + d);
            g2.drawString(msg, cx - tw / 2 + d, cy + 8 - d);
        }
        g2.setColor(Theme.DIGIT_GREEN);
        g2.drawString(msg, cx - tw / 2, cy + 8);
    }

    private void paintBolts(Graphics2D g2, int cx, int cy, int doorR, float retract) {
        int boltLen = 18;
        int[][] dirs = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};  // N E S W
        double rimFrac = 0.88;
        for (int[] dir : dirs) {
            int bx = (int)(cx + dir[0] * doorR * rimFrac);
            int by = (int)(cy + dir[1] * doorR * rimFrac);
            int ex = (int)(bx + dir[0] * boltLen * (1 - retract));
            int ey = (int)(by + dir[1] * boltLen * (1 - retract));
            g2.setColor(Theme.DOOR_BOLT);
            g2.setStroke(new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(bx, by, ex, ey);
            g2.setColor(Theme.BG_LIGHT);
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(bx, by, ex, ey);
        }
    }

    private void paintHandle(Graphics2D g2, int cx, int cy, int doorR, float angleDeg) {
        // Handle is an arc bar rotating around door center
        Graphics2D g2h = (Graphics2D) g2.create();
        g2h.rotate(Math.toRadians(angleDeg), cx, cy);

        int hLen  = (int)(doorR * 0.45);
        int hY    = (int)(cy - doorR * 0.30);
        int thick = 10;

        // Handle bar
        g2h.setColor(Theme.BRASS);
        g2h.setStroke(new BasicStroke(thick, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2h.drawLine(cx - hLen, hY, cx + hLen, hY);

        // End knobs
        g2h.setColor(Theme.BRASS_LIGHT);
        g2h.fillOval(cx - hLen - 7, hY - 7, 14, 14);
        g2h.fillOval(cx + hLen - 7, hY - 7, 14, 14);

        g2h.dispose();
    }

    private void paintLockedOutOverlay(Graphics2D g2, int cx, int cy) {
        // Red "LOCKED" text overlay
        g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
        FontMetrics fm = g2.getFontMetrics();
        String msg = "LOCKED OUT";
        int tw = fm.stringWidth(msg);
        g2.setColor(new Color(200, 30, 30, 180));
        g2.drawString(msg, cx - tw / 2, cy + 80);
    }

    private void paintParticles(Graphics2D g2) {
        for (Particle p : particles) {
            float alpha = Math.max(0f, p.life / (float) Particle.MAX_LIFE);
            g2.setColor(new Color(p.r, p.g, p.b, (int)(alpha * 220)));
            g2.fillOval((int) p.x - p.size / 2, (int) p.y - p.size / 2,
                        p.size, p.size);
        }
    }

    // -------------------------------------------------------------------------
    // Particle
    // -------------------------------------------------------------------------

    private static final class Particle {
        static final int MAX_LIFE = 40;
        float x, y, vx, vy;
        int   r, g, b, size;
        int   life = MAX_LIFE;

        Particle(float ox, float oy, Random rng) {
            x    = ox;
            y    = oy;
            double angle = rng.nextDouble() * Math.PI * 2;
            float speed  = 1.5f + rng.nextFloat() * 3.5f;
            vx   = (float)(Math.cos(angle) * speed);
            vy   = (float)(Math.sin(angle) * speed) - 1.5f;
            // Colors: gold, white, green
            int[] palette = {0xFFD700, 0xFFFFFF, 0x50E678, 0xFFAA00};
            int col = palette[rng.nextInt(palette.length)];
            r    = (col >> 16) & 0xFF;
            g    = (col >> 8)  & 0xFF;
            b    =  col        & 0xFF;
            size = 3 + rng.nextInt(5);
        }

        void tick() {
            x += vx;
            y += vy;
            vy += 0.12f;  // gravity
            life--;
        }
    }
}
