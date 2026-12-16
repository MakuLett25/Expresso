package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

public class EspressoLogo extends JPanel {

    private final int size;
    private float phase = 0.15f;
    private Timer steamTimer;

    public EspressoLogo(int size) {
        this(size, true);
    }

    public EspressoLogo(int size, boolean animated) {
        this.size = size;
        setOpaque(false);
        setPreferredSize(new Dimension(size, size));
        setMinimumSize(new Dimension(size, size));
        setMaximumSize(new Dimension(size, size));

        if (animated) {
            // javax.swing.Timer keeps zero java.util usage and runs safely on the EDT
            steamTimer = new Timer(33, e -> {
                phase += 0.012f;
                if (phase >= 1.0f) {
                    phase -= 1.0f;
                }
                repaint();
            });
            steamTimer.start();
        }
    }

    @Override
    public void removeNotify() {
        if (steamTimer != null && steamTimer.isRunning()) {
            steamTimer.stop();
        }
        super.removeNotify();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        drawLogo(g2, size, phase);
        g2.dispose();
    }

    /**
     * Generates a crisp static icon for MainFrame.setIconImage(...) or ReceiptDialog.
     */
    public static Image createWindowIcon(int iconSize) {
        BufferedImage img = new BufferedImage(iconSize, iconSize, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        drawLogo(g2, iconSize, 0.18f);
        g2.dispose();
        return img;
    }

    /**
     * Core vector artwork designed on a 48x48 canvas, scaled cleanly to any size.
     */
    public static void drawLogo(Graphics2D g2, int targetSize, float animPhase) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        double scale = targetSize / 48.0;
        g2.scale(scale, scale);

        // 1. Brand Badge (fixed espresso roast gradient so it pops in Light AND Dark Roast)
        RoundRectangle2D badge = new RoundRectangle2D.Double(2.0, 2.0, 44.0, 44.0, 13.0, 13.0);
        GradientPaint bgGrad = new GradientPaint(
                2f, 2f, new Color(74, 44, 29),
                46f, 46f, new Color(33, 19, 12)
        );
        g2.setPaint(bgGrad);
        g2.fill(badge);

        // Subtle crema-gold rim
        g2.setColor(new Color(212, 163, 115, 175));
        g2.setStroke(new BasicStroke(1.3f));
        g2.draw(badge);

        // 2. Animated Steam Wisps (3 staggered sinusoidal paths)
        double[] baseXs = {17.5, 22.2, 26.9};
        for (int i = 0; i < 3; i++) {
            float p = (animPhase + i * 0.33f) % 1.0f;
            float fade = (float) Math.sin(p * Math.PI); // 0 at bottom -> 1 mid -> 0 at top
            int alpha = Math.max(0, Math.min(220, (int) (fade * 215)));

            double startY = 20.5 - (p * 6.8);
            double x = baseXs[i];
            double sway = Math.sin((p * Math.PI * 2.0) + (i * 1.4)) * 1.4;

            Path2D.Double wisp = new Path2D.Double();
            wisp.moveTo(x + sway * 0.4, startY);
            wisp.curveTo(
                    x - 1.6 + sway, startY - 2.2,
                    x + 1.6 - sway, startY - 4.4,
                    x + sway * 0.6, startY - 6.6
            );

            g2.setColor(new Color(235, 198, 152, alpha));
            g2.setStroke(new BasicStroke(1.55f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(wisp);
        }

        // 3. Cup Handle (drawn right before cup body so joints tuck seamlessly behind it)
        g2.setColor(new Color(250, 245, 238));
        g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Arc2D.Double(26.6, 23.8, 8.8, 7.6, -90, 180, Arc2D.OPEN));

        // 4. Tapered Espresso Demitasse Cup
        Path2D.Double cup = new Path2D.Double();
        cup.moveTo(13.2, 22.0);
        cup.lineTo(31.2, 22.0);
        cup.curveTo(31.2, 29.2, 29.6, 33.8, 26.8, 34.0);
        cup.lineTo(17.6, 34.0);
        cup.curveTo(14.8, 33.8, 13.2, 29.2, 13.2, 22.0);
        cup.closePath();

        g2.setColor(new Color(250, 245, 238));
        g2.fill(cup);

        // Subtle crema line right on the cup lip
        g2.setColor(new Color(212, 163, 115));
        g2.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(14, 22, 30, 22);

        // 5. Gold Saucer
        g2.setColor(new Color(212, 163, 115));
        g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(11, 37, 34, 37);
    }
}