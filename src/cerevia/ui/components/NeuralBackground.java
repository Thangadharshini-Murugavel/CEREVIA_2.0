
package cerevia.ui.components;

import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class NeuralBackground extends JPanel {

    private final Random random = new Random();
    private final int NODE_COUNT = 65;

    private final float[] x = new float[NODE_COUNT];
    private final float[] y = new float[NODE_COUNT];
    private final float[] speed = new float[NODE_COUNT];

    private float pulse = 0;

    public NeuralBackground() {

        setOpaque(true);
        setBackground(new Color(10, 8, 27));

        for (int i = 0; i < NODE_COUNT; i++) {
            x[i] = random.nextFloat();
            y[i] = random.nextFloat();
            speed[i] = 0.0003f + random.nextFloat() * 0.0008f;
        }

        Timer timer = new Timer(35, e -> {
            pulse += 0.035f;

            for (int i = 0; i < NODE_COUNT; i++) {
                y[i] += speed[i];

                if (y[i] > 1f) {
                    y[i] = 0;
                    x[i] = random.nextFloat();
                }
            }

            repaint();
        });

        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        int w = getWidth();
        int h = getHeight();

        GradientPaint gradient = new GradientPaint(
            0, 0, new Color(10, 8, 27),
            w, h, new Color(35, 15, 67)
        );

        g2.setPaint(gradient);
        g2.fillRect(0, 0, w, h);

        // Central violet glow
        RadialGradientPaint glow = new RadialGradientPaint(
            new Point(w / 2, h / 2),
            Math.max(1, Math.min(w, h) * 0.65f),
            new float[]{0f, 1f},
            new Color[]{
                new Color(120, 55, 210, 65),
                new Color(10, 8, 27, 0)
            }
        );

        g2.setPaint(glow);
        g2.fillRect(0, 0, w, h);

        // Neural connections
        for (int i = 0; i < NODE_COUNT; i++) {

            for (int j = i + 1; j < NODE_COUNT; j++) {

                float dx = (x[i] - x[j]) * w;
                float dy = (y[i] - y[j]) * h;

                double distance = Math.sqrt(dx * dx + dy * dy);

                if (distance < 145) {

                    int alpha = (int) (
                        35 * (1 - distance / 145)
                    );

                    g2.setColor(
                        new Color(155, 105, 255, alpha)
                    );

                    g2.setStroke(new BasicStroke(1f));

                    g2.drawLine(
                        (int) (x[i] * w),
                        (int) (y[i] * h),
                        (int) (x[j] * w),
                        (int) (y[j] * h)
                    );
                }
            }
        }

        // Neural nodes
        for (int i = 0; i < NODE_COUNT; i++) {

            int px = (int) (x[i] * w);
            int py = (int) (y[i] * h);

            float brightness = 0.5f +
                0.5f * (float) Math.sin(pulse + i);

            int alpha = 70 + (int) (130 * brightness);

            g2.setColor(
                new Color(180, 130, 255, alpha / 3)
            );

            g2.fillOval(px - 9, py - 9, 18, 18);

            g2.setColor(
                new Color(210, 180, 255, alpha)
            );

            g2.fillOval(px - 2, py - 2, 4, 4);
        }

        g2.dispose();
    }
}
