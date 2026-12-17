package cerevia.ui.components;

import javax.swing.JPanel;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Lateral view (frontal pole on the left) of a human brain.
 * The anatomy is rendered procedurally once, off the EDT, into cached images
 * with per-pixel lighting. Each frame only composites those images and draws
 * the animated neural activity. No assets or libraries required.
 */
public class BrainVisual extends JPanel {

    // Design space; everything is scaled to fit the component.
    private static final int W = 1000, H = 820;
    private static final int FRAME_MS = 30;

    private final Timer timer;
    private final long start = System.nanoTime();
    private boolean stopped;
    private Layers layers;

    // Images pre-scaled to screen pixels, rebuilt only when the size changes.
    private BufferedImage cachedSky, cachedBrain, cachedHalo;
    private double cachedScale;

    private final List<Signal> signals = new ArrayList<>();
    private final List<Point2D.Double> synapses = new ArrayList<>();
    private final double[][] particles = new double[90][5];

    private final BufferedImage violetDot = glowSprite(new Color(150, 90, 255));
    private final BufferedImage whiteDot = glowSprite(new Color(215, 185, 255));

    public BrainVisual() {
        setOpaque(false);
        setPreferredSize(new Dimension(700, 620));

        Random r = new Random(11);
        for (double[] p : particles) {
            p[0] = r.nextDouble() * W;
            p[1] = r.nextDouble() * H;
            p[2] = 6 + r.nextDouble() * 16;   // rise speed
            p[3] = 4 + r.nextDouble() * 9;    // size
            p[4] = r.nextDouble() * 6.28;     // phase
        }

        timer = new Timer(FRAME_MS, e -> {
            if (isShowing()) repaint();
        });
        timer.setCoalesce(true);

        new SwingWorker<Layers, Void>() {
            @Override
            protected Layers doInBackground() {
                return Layers.build();
            }

            @Override
            protected void done() {
                try {
                    layers = get();
                    initActivity();
                    repaint();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        }.execute();
    }

    // ---------------------------------------------------------------- lifecycle

    @Override
    public void addNotify() {
        super.addNotify();
        if (!stopped) timer.start();
    }

    @Override
    public void removeNotify() {
        timer.stop();
        super.removeNotify();
    }

    public void stopAnimation() {
        stopped = true;
        timer.stop();
    }

    // ---------------------------------------------------------------- activity

    private void initActivity() {
        Random r = new Random(5);

        // Signals follow the major sulci and association pathways.
        List<double[]> paths = new ArrayList<>();
        for (double[] s : Layers.SULCI) paths.add(s);
        paths.add(new double[]{140, 370, 260, 260, 420, 215, 600, 235, 740, 300, 850, 400});
        paths.add(new double[]{590, 740, 610, 640, 560, 500, 440, 330, 300, 270, 180, 320});
        paths.add(new double[]{300, 540, 440, 520, 580, 470, 700, 400, 760, 270, 660, 160});

        for (int i = 0; i < paths.size(); i++) {
            double[][] pts = sample(paths.get(i), 120);
            signals.add(new Signal(pts, r.nextDouble(), 0.09 + r.nextDouble() * 0.09));
        }

        while (synapses.size() < 42) {
            double x = 100 + r.nextDouble() * 800, y = 100 + r.nextDouble() * 500;
            if (!layers.cortex.contains(x - 14, y - 14, 28, 28)) continue;
            boolean close = false;
            for (Point2D.Double p : synapses) close |= p.distance(x, y) < 55;
            if (!close) synapses.add(new Point2D.Double(x, y));
        }
    }

    private static class Signal {
        final double[][] pts;
        final double offset, speed;

        Signal(double[][] pts, double offset, double speed) {
            this.pts = pts;
            this.offset = offset;
            this.speed = speed;
        }
    }

    // ---------------------------------------------------------------- painting

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        int w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;

        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

            // The brain spans about 820 x 690 units, so fit to that region.
            double scale = Math.min(w / 900.0, h / 770.0);
            g.translate(w / 2.0, h / 2.0);
            g.scale(scale, scale);
            g.translate(-W / 2.0, -H / 2.0);

            double t = (System.nanoTime() - start) / 1e9;
            double breath = 0.5 + 0.5 * Math.sin(t * 1.15);

            AffineTransform device = g.getTransform();
            updateCache(device.getScaleX());
            blit(g, device, cachedSky, 0, 0, 1);
            drawOrbits(g, t, false);
            drawParticles(g, t);

            if (layers != null) {
                // Gentle floating, snapped to whole screen pixels for a fast copy.
                double unit = device.getScaleX();
                double dx = Math.rint(2.5 * Math.sin(t * 0.37) * unit) / unit;
                double dy = Math.rint(7 * Math.sin(t * 0.75) * unit) / unit;
                blit(g, device, cachedHalo, dx, dy, 0.55 + 0.45 * breath);
                blit(g, device, cachedBrain, dx, dy, 1);

                Graphics2D b = (Graphics2D) g.create();
                b.translate(dx, dy);
                drawSweep(b, t);
                drawSignals(b, t);
                drawSynapses(b, t);
                b.dispose();
            }

            drawOrbits(g, t, true);
        } finally {
            g.dispose();
        }
    }

    private void updateCache(double scale) {
        if (scale != cachedScale) {
            cachedScale = scale;
            cachedSky = scaled(null, scale);
            Graphics2D g = cachedSky.createGraphics();
            g.scale(scale, scale);
            g.setPaint(new RadialGradientPaint(new Point2D.Double(W / 2.0, H / 2.0 - 10),
                    420f, new float[]{0f, 0.45f, 1f}, new Color[]{
                    new Color(75, 40, 160, 95), new Color(24, 22, 82, 80), new Color(8, 10, 40, 0)}));
            g.fillRect(0, 0, W, H);
            g.dispose();
            cachedBrain = cachedHalo = null;
        }
        if (layers != null && cachedBrain == null) {
            cachedBrain = scaled(layers.brain, scale);
            cachedHalo = scaled(layers.halo, scale);
        }
    }

    /** A design-space sized image at screen resolution, optionally filled from src. */
    private static BufferedImage scaled(BufferedImage src, double scale) {
        int w = Math.max(1, (int) Math.ceil(W * scale)), h = Math.max(1, (int) Math.ceil(H * scale));
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB_PRE);
        if (src != null) {
            Graphics2D g = out.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(src, 0, 0, w, h, null);
            g.dispose();
        }
        return out;
    }

    // Draws a cached image 1:1 in screen pixels at a design-space offset.
    private static void blit(Graphics2D g, AffineTransform device, BufferedImage img,
                             double dx, double dy, double a) {
        Graphics2D c = (Graphics2D) g.create();
        Point2D p = device.transform(new Point2D.Double(dx, dy), null);
        c.setTransform(AffineTransform.getTranslateInstance(
                Math.rint(p.getX()), Math.rint(p.getY())));
        c.setComposite(alpha(a));
        c.drawImage(img, 0, 0, null);
        c.dispose();
    }

    private void drawOrbits(Graphics2D g, double t, boolean front) {
        double[][] orbits = {{465, 120, -0.20, 0.33, 0}, {430, 170, 0.33, -0.23, 2.4}};
        for (double[] o : orbits) {
            Graphics2D c = (Graphics2D) g.create();
            c.translate(W / 2.0, H / 2.0 - 20);
            c.rotate(o[2]);
            c.setStroke(new BasicStroke(1.2f));
            c.setColor(new Color(165, 130, 255, front ? 55 : 28));
            c.draw(new Arc2D.Double(-o[0], -o[1], o[0] * 2, o[1] * 2,
                    front ? 180 : 0, 180, Arc2D.OPEN));

            // Comet with a fading tail; positive sin(a) is the near side.
            for (int i = 18; i >= 0; i--) {
                double a = t * o[3] + o[4] - Math.signum(o[3]) * i * 0.022;
                if ((Math.sin(a) > 0) != front) continue;
                double k = 1 - i / 19.0;
                dot(c, i == 0 ? whiteDot : violetDot, Math.cos(a) * o[0], Math.sin(a) * o[1],
                        i == 0 ? 30 : 6 + 14 * k, k * (front ? 1 : 0.5));
            }
            c.dispose();
        }
    }

    private void drawParticles(Graphics2D g, double t) {
        for (double[] p : particles) {
            double y = H - ((H - p[1] + t * p[2]) % H);
            double x = p[0] + 12 * Math.sin(t * 0.4 + p[4]);
            double fade = Math.sin(Math.PI * y / H);
            dot(g, violetDot, x, y, p[3], fade * (0.35 + 0.3 * Math.sin(t * 1.4 + p[4])));
        }
    }

    // A soft band of light that slowly scans across the cortex.
    private void drawSweep(Graphics2D g, double t) {
        float x = (float) ((t * 95) % 1900) - 300;
        Graphics2D c = (Graphics2D) g.create();
        c.clip(layers.cortex);
        c.setPaint(new LinearGradientPaint(x, 0, x + 240, 0,
                new float[]{0f, 0.5f, 1f}, new Color[]{
                new Color(190, 150, 255, 0), new Color(200, 170, 255, 34), new Color(190, 150, 255, 0)}));
        c.fillRect((int) x - 20, 0, 300, H);
        c.dispose();
    }

    private void drawSignals(Graphics2D g, double t) {
        for (Signal s : signals) {
            int n = s.pts.length;

            // Faint pathway, so activity appears to run inside the grooves.
            Path2D.Double path = new Path2D.Double();
            path.moveTo(s.pts[0][0], s.pts[0][1]);
            for (int i = 1; i < n; i++) path.lineTo(s.pts[i][0], s.pts[i][1]);
            g.setStroke(new BasicStroke(1.1f));
            g.setColor(new Color(180, 140, 255, 26));
            g.draw(path);

            double head = ((t * s.speed + s.offset) % 1.0) * (n + 40) - 1;
            for (int i = 0; i < 30; i++) {
                int a = (int) head - i;
                if (a < 1 || a >= n) continue;
                double k = 1 - i / 30.0;
                double fade = Math.min(1, Math.min(a, n - a) / 14.0);
                g.setStroke(new BasicStroke((float) (0.6 + 2.6 * k),
                        BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
                g.setColor(new Color(205, 165, 255, (int) (210 * k * k * fade)));
                g.draw(new Line2D.Double(s.pts[a - 1][0], s.pts[a - 1][1], s.pts[a][0], s.pts[a][1]));
                if (i == 0) {
                    dot(g, violetDot, s.pts[a][0], s.pts[a][1], 42, fade);
                    dot(g, whiteDot, s.pts[a][0], s.pts[a][1], 17, fade);
                }
            }
        }
    }

    private void drawSynapses(Graphics2D g, double t) {
        for (int i = 0; i < synapses.size(); i++) {
            Point2D.Double p = synapses.get(i);
            double pulse = Math.pow(0.5 + 0.5 * Math.sin(t * (1.1 + i % 5 * 0.23) + i * 2.1), 4);
            dot(g, violetDot, p.x, p.y, 10 + 24 * pulse, 0.25 + 0.7 * pulse);
            dot(g, whiteDot, p.x, p.y, 5 + 6 * pulse, 0.35 + 0.65 * pulse);

            // Occasional brief discharge to a neighbouring synapse.
            double cycle = (t * 0.22 + i * 0.137) % 1.0;
            if (cycle > 0.12) continue;
            for (int j = 0; j < synapses.size(); j++) {
                Point2D.Double q = synapses.get(j);
                if (j == i || p.distance(q) > 110) continue;
                double mx = (p.x + q.x) / 2 + (q.y - p.y) * 0.22;
                double my = (p.y + q.y) / 2 - (q.x - p.x) * 0.22;
                g.setStroke(new BasicStroke(1.3f));
                g.setColor(new Color(225, 200, 255, (int) (170 * Math.sin(Math.PI * cycle / 0.12))));
                g.draw(new QuadCurve2D.Double(p.x, p.y, mx, my, q.x, q.y));
                break;
            }
        }
    }

    // ---------------------------------------------------------------- helpers

    private static AlphaComposite alpha(double a) {
        return AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) clamp(a, 0, 1));
    }

    private static void dot(Graphics2D g, BufferedImage sprite, double x, double y, double size, double a) {
        Composite old = g.getComposite();
        g.setComposite(alpha(a));
        AffineTransform at = AffineTransform.getTranslateInstance(x - size / 2, y - size / 2);
        at.scale(size / sprite.getWidth(), size / sprite.getHeight());
        g.drawImage(sprite, at, null);
        g.setComposite(old);
    }

    private static BufferedImage glowSprite(Color c) {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setPaint(new RadialGradientPaint(32, 32, 32, new float[]{0f, 0.22f, 0.5f, 1f}, new Color[]{
                new Color(255, 250, 255, 255),
                new Color(c.getRed(), c.getGreen(), c.getBlue(), 220),
                new Color(c.getRed(), c.getGreen(), c.getBlue(), 60),
                new Color(c.getRed(), c.getGreen(), c.getBlue(), 0)}));
        g.fillRect(0, 0, 64, 64);
        g.dispose();
        return img;
    }

    private static double clamp(double v, double lo, double hi) {
        return v < lo ? lo : Math.min(v, hi);
    }

    /** Catmull-Rom point at u in [0,1] through x,y pairs. */
    private static double[][] sample(double[] p, int count) {
        int n = p.length / 2;
        double[][] out = new double[count][2];
        for (int s = 0; s < count; s++) {
            double u = (double) s / (count - 1) * (n - 1);
            int i = Math.min((int) u, n - 2);
            double f = u - i;
            for (int d = 0; d < 2; d++) {
                double a = p[Math.max(i - 1, 0) * 2 + d], b = p[i * 2 + d];
                double c = p[(i + 1) * 2 + d], e = p[Math.min(i + 2, n - 1) * 2 + d];
                out[s][d] = 0.5 * (2 * b + (c - a) * f + (2 * a - 5 * b + 4 * c - e) * f * f
                        + (3 * b - a - 3 * c + e) * f * f * f);
            }
        }
        return out;
    }

    // ================================================================ anatomy

    private static final class Layers {
        BufferedImage brain, halo;
        Shape cortex;

        // Cortex is folded on a half-resolution grid.
        private static final int GW = W / 2, GH = H / 2;

        static final double[][] SULCI = {
                // lateral (Sylvian) fissure and its anterior ramus
                {262, 482, 330, 468, 420, 448, 510, 412, 590, 372, 660, 330, 690, 298},
                {345, 464, 325, 425, 330, 388},
                // central, precentral, postcentral
                {505, 92, 478, 150, 492, 205, 450, 265, 452, 325, 415, 385, 405, 432},
                {425, 100, 400, 165, 410, 215, 368, 280, 375, 335, 340, 385},
                {590, 100, 568, 158, 578, 215, 540, 275, 545, 320, 505, 375},
                // superior and inferior frontal
                {410, 165, 330, 180, 255, 215, 190, 275, 140, 320},
                {370, 290, 300, 290, 240, 330, 185, 370, 135, 395},
                // intraparietal, parieto-occipital
                {565, 200, 640, 205, 710, 235, 770, 285, 835, 330},
                {765, 165, 755, 215, 775, 250},
                // superior and inferior temporal
                {290, 530, 390, 522, 480, 500, 570, 455, 650, 415, 715, 355, 725, 300},
                {345, 578, 440, 572, 540, 548, 640, 510, 725, 478, 800, 455},
        };

        static Layers build() {
            Shape cerebrum = smooth(new double[]{
                    92, 385, 108, 290, 170, 205, 270, 132, 400, 90, 540, 84, 672, 106, 788, 170,
                    868, 260, 910, 365, 905, 445, 858, 502, 780, 520, 705, 535, 630, 575, 540, 604,
                    440, 618, 345, 606, 278, 570, 247, 520, 258, 482, 292, 462, 240, 468,
                    170, 460, 115, 435});
            Shape cerebellum = smooth(new double[]{
                    615, 545, 700, 500, 800, 482, 868, 505, 878, 555, 842, 615, 772, 658,
                    690, 668, 632, 645, 605, 600});
            Shape stem = smooth(new double[]{
                    520, 560, 600, 555, 665, 580, 668, 625, 645, 665, 640, 715, 648, 772,
                    618, 786, 590, 772, 580, 718, 562, 678, 522, 652, 508, 605});

            Layers l = new Layers();
            l.cortex = cerebrum;
            l.brain = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);

            paintPart(l.brain, stem, stemRelief(), 38, 0.78, 0);
            paintPart(l.brain, cerebellum, cerebellumRelief(), 58, 0.86, 3);
            paintPart(l.brain, cerebrum, cortexRelief(cerebrum), 135, 1.0, 3.5);
            l.halo = makeHalo(l.brain);
            return l;
        }

        /** Relief value per full-res pixel: 0 = bottom of a groove, 1 = crest. */
        private static float[] cortexRelief(Shape shape) {
            // Labyrinth pattern (iterated band-pass) seeded with noise. The major
            // sulci are pinned, so neighbouring gyri run parallel to them.
            BufferedImage lines = new BufferedImage(GW, GH, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = lines.createGraphics();
            g.scale(0.5, 0.5);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < SULCI.length; i++) {
                // The lateral fissure and central sulcus are the widest landmarks.
                float width = i == 0 ? 17f : i == 2 ? 12f : 9f;
                g.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(path(sample(SULCI[i], 90), 3.5));
            }
            g.setStroke(new BasicStroke(9f));
            g.draw(shape);
            g.dispose();

            float[] pin = new float[GW * GH];
            float[] u = new float[GW * GH];
            Random r = new Random(23);
            for (int i = 0; i < u.length; i++) {
                pin[i] = (lines.getRGB(i % GW, i / GW) >>> 24) / 255f;
                u[i] = r.nextFloat() - 0.5f;
            }
            for (int it = 0; it < 32; it++) {
                for (int i = 0; i < u.length; i++) u[i] = u[i] * (1 - pin[i]) - pin[i];
                float[] a = blur(blur(u, GW, GH, 3), GW, GH, 2);
                float[] b = blur(blur(u, GW, GH, 7), GW, GH, 6);
                for (int i = 0; i < u.length; i++) u[i] = (float) Math.tanh(5 * (a[i] - b[i]));
            }
            for (int i = 0; i < u.length; i++) u[i] = u[i] * (1 - pin[i]) - pin[i];
            u = blur(u, GW, GH, 1);

            float[] out = new float[W * H];
            for (int y = 0; y < H; y++) {
                for (int x = 0; x < W; x++) {
                    // Slight domain warp gives the folds organic irregularity.
                    double wx = x + 22 * (noise(x / 40.0, y / 40.0) - 0.5) + 8 * (noise(x / 15.0, y / 15.0) - 0.5);
                    double wy = y + 22 * (noise(x / 40.0 + 40, y / 40.0) - 0.5)
                            + 8 * (noise(x / 15.0, y / 15.0 + 40) - 0.5);
                    double v = bilinear(u, wx / 2 - 0.25, wy / 2 - 0.25);
                    double s = clamp((v + 0.95) / 1.35, 0, 1);
                    // Shallow secondary creases break up the crowns of the gyri.
                    double crease = clamp(1 - Math.abs(noise(wx / 24.0, wy / 24.0) - 0.5) * 13, 0, 1);
                    out[y * W + x] = (float) (Math.sqrt(1 - (1 - s) * (1 - s)) * (1 - 0.18 * crease));
                }
            }
            return out;
        }

        // Fine, nearly parallel folia plus the deep horizontal fissure.
        private static float[] cerebellumRelief() {
            float[] out = new float[W * H];
            for (int y = 450; y < 700; y++) {
                for (int x = 580; x < 900; x++) {
                    double curve = y + (x - 750) * (x - 750) / 520.0 + (x - 750) * 0.24
                            + 9 * noise(x / 45.0, y / 45.0);
                    double folia = Math.pow(Math.abs(Math.sin(curve * Math.PI / 12.5)), 0.45);
                    double fissure = clamp(Math.abs(curve - 592) / 8.0, 0, 1);
                    out[y * W + x] = (float) (folia * fissure);
                }
            }
            return out;
        }

        // Pons has transverse fibres; the medulla has longitudinal ones.
        private static float[] stemRelief() {
            float[] out = new float[W * H];
            for (int y = 540; y < H; y++) {
                for (int x = 480; x < 700; x++) {
                    double k = clamp((y - 645) / 25.0, 0, 1);
                    double pons = Math.abs(Math.sin((y - (x - 590) * 0.3) / 4.6));
                    double medulla = Math.abs(Math.sin((x - (y - 700) * 0.14) / 6.0));
                    out[y * W + x] = (float) (0.55 + 0.45 * Math.sqrt(pons * (1 - k) + medulla * k));
                }
            }
            return out;
        }

        /** Builds a height field (rounded volume + relief) and lights it per pixel. */
        private static void paintPart(BufferedImage target, Shape shape, float[] relief,
                                      double radius, double tone, double notch) {
            BufferedImage mask = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = mask.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(Color.WHITE);
            g.fill(shape);
            g.dispose();
            int[] m = mask.getRGB(0, 0, W, H, null, 0, W);

            float[] d = distance(m);
            float[] height = new float[W * H];
            for (int i = 0; i < height.length; i++) {
                double e = 1 - Math.min(d[i] / radius, 1);
                double dome = radius * 0.85 * Math.sqrt(1 - e * e);
                double edge = Math.min(d[i] / 12.0, 1);
                height[i] = (float) (dome + 12.0 * relief[i] * edge);
            }
            height = blur(height, W, H, 1);

            int[] out = target.getRGB(0, 0, W, H, null, 0, W);
            for (int y = 1; y < H - 1; y++) {
                for (int x = 1; x < W - 1; x++) {
                    int i = y * W + x;
                    int a = m[i] >>> 24;
                    // Grooves notch the silhouette, giving a folded contour.
                    if (notch > 0 && d[i] < notch) {
                        a = (int) (a * clamp((d[i] - notch * (1 - relief[i]) + 1) / 2.0, 0, 1));
                    }
                    if (a == 0) continue;

                    double nx = (height[i - 1] - height[i + 1]) * 0.5;
                    double ny = (height[i - W] - height[i + W]) * 0.5;
                    double len = Math.sqrt(nx * nx + ny * ny + 1);
                    nx /= len;
                    ny /= len;
                    double nz = 1 / len;

                    double key = Math.max(0, -0.45 * nx - 0.62 * ny + 0.64 * nz);
                    double rim = Math.pow(1 - nz, 1.6) * Math.max(0, 0.9 * nx + 0.3 * ny + 0.25);
                    double edge = Math.pow(1 - clamp(d[i] / 26.0, 0, 1), 2);
                    double spec = Math.pow(Math.max(0, -0.25 * nx - 0.35 * ny + 0.9 * nz), 34);

                    double s = relief[i];
                    double ao = 0.34 + 0.66 * s;                 // grooves stay dark
                    double grain = 0.94 + 0.12 * noise(x / 3.0, y / 3.0);
                    double mottle = noise(x / 70.0, y / 70.0);   // subtle hue variation
                    double light = (0.20 + 0.98 * key) * ao * grain * tone;

                    double red = (128 + 36 * mottle) * light + 80 * rim + 115 * spec * s + 60 * edge;
                    double green = (92 + 10 * mottle) * light + 55 * rim + 95 * spec * s + 35 * edge;
                    double blue = 232 * light + 18 + 205 * rim + 150 * spec * s + 115 * edge;

                    int rgb = ((int) clamp(red, 0, 255) << 16)
                            | ((int) clamp(green, 0, 255) << 8)
                            | (int) clamp(blue, 0, 255);

                    // Alpha-composite over parts already painted behind.
                    double sa = a / 255.0;
                    int under = out[i];
                    double da = (under >>> 24) / 255.0;
                    double oa = sa + da * (1 - sa);
                    int result = (int) (oa * 255) << 24;
                    for (int shift = 0; shift <= 16; shift += 8) {
                        double c = (((rgb >> shift) & 255) * sa
                                + ((under >> shift) & 255) * da * (1 - sa)) / oa;
                        result |= (int) c << shift;
                    }
                    out[i] = result;
                }
            }
            target.setRGB(0, 0, W, H, out, 0, W);
        }

        private static BufferedImage makeHalo(BufferedImage brain) {
            float[] a = new float[GW * GH];
            for (int y = 0; y < GH; y++) {
                for (int x = 0; x < GW; x++) a[y * GW + x] = (brain.getRGB(x * 2, y * 2) >>> 24) / 255f;
            }
            float[] tight = blur(blur(a, GW, GH, 6), GW, GH, 6);
            float[] wide = blur(blur(blur(a, GW, GH, 18), GW, GH, 18), GW, GH, 18);
            BufferedImage img = new BufferedImage(GW, GH, BufferedImage.TYPE_INT_ARGB);
            for (int i = 0; i < a.length; i++) {
                int alpha = (int) clamp(tight[i] * 130 + wide[i] * 150, 0, 210);
                img.setRGB(i % GW, i / GW, alpha << 24 | 0x8A4DFF);
            }
            return img;
        }

        // ---- geometry and image maths

        private static Path2D path(double[][] pts, double wobble) {
            Path2D.Double p = new Path2D.Double();
            for (int i = 0; i < pts.length; i++) {
                double x = pts[i][0] + wobble * 2 * (noise(i / 5.0, pts[0][0]) - 0.5);
                double y = pts[i][1] + wobble * 2 * (noise(i / 5.0, pts[0][1]) - 0.5);
                if (i == 0) p.moveTo(x, y);
                else p.lineTo(x, y);
            }
            return p;
        }

        private static Shape smooth(double[] p) {
            int n = p.length / 2;
            Path2D.Double path = new Path2D.Double();
            path.moveTo(p[0], p[1]);
            for (int i = 0; i < n; i++) {
                int a = (i + n - 1) % n, b = i, c = (i + 1) % n, e = (i + 2) % n;
                path.curveTo(
                        p[b * 2] + (p[c * 2] - p[a * 2]) / 6, p[b * 2 + 1] + (p[c * 2 + 1] - p[a * 2 + 1]) / 6,
                        p[c * 2] - (p[e * 2] - p[b * 2]) / 6, p[c * 2 + 1] - (p[e * 2 + 1] - p[b * 2 + 1]) / 6,
                        p[c * 2], p[c * 2 + 1]);
            }
            path.closePath();
            return path;
        }

        // Two-pass chamfer distance to the outside of the mask.
        private static float[] distance(int[] mask) {
            float[] d = new float[W * H];
            for (int i = 0; i < d.length; i++) d[i] = (mask[i] >>> 24) > 127 ? 1e6f : 0;
            for (int y = 1; y < H - 1; y++) {
                for (int x = 1; x < W - 1; x++) {
                    int i = y * W + x;
                    d[i] = Math.min(d[i], Math.min(Math.min(d[i - 1] + 1, d[i - W] + 1),
                            Math.min(d[i - W - 1] + 1.414f, d[i - W + 1] + 1.414f)));
                }
            }
            for (int y = H - 2; y > 0; y--) {
                for (int x = W - 2; x > 0; x--) {
                    int i = y * W + x;
                    d[i] = Math.min(d[i], Math.min(Math.min(d[i + 1] + 1, d[i + W] + 1),
                            Math.min(d[i + W + 1] + 1.414f, d[i + W - 1] + 1.414f)));
                }
            }
            return d;
        }

        private static float[] blur(float[] src, int w, int h, int r) {
            float[] tmp = new float[w * h], out = new float[w * h];
            float norm = 1f / (2 * r + 1);
            for (int y = 0; y < h; y++) {
                float sum = 0;
                for (int k = -r; k <= r; k++) sum += src[y * w + Math.max(0, Math.min(w - 1, k))];
                for (int x = 0; x < w; x++) {
                    tmp[y * w + x] = sum * norm;
                    sum += src[y * w + Math.min(w - 1, x + r + 1)] - src[y * w + Math.max(0, x - r)];
                }
            }
            for (int x = 0; x < w; x++) {
                float sum = 0;
                for (int k = -r; k <= r; k++) sum += tmp[Math.max(0, Math.min(h - 1, k)) * w + x];
                for (int y = 0; y < h; y++) {
                    out[y * w + x] = sum * norm;
                    sum += tmp[Math.min(h - 1, y + r + 1) * w + x] - tmp[Math.max(0, y - r) * w + x];
                }
            }
            return out;
        }

        private static double bilinear(float[] f, double x, double y) {
            x = clamp(x, 0, GW - 1.001);
            y = clamp(y, 0, GH - 1.001);
            int xi = (int) x, yi = (int) y, i = yi * GW + xi;
            double fx = x - xi, fy = y - yi;
            return (f[i] * (1 - fx) + f[i + 1] * fx) * (1 - fy)
                    + (f[i + GW] * (1 - fx) + f[i + GW + 1] * fx) * fy;
        }

        private static double noise(double x, double y) {
            int xi = (int) Math.floor(x), yi = (int) Math.floor(y);
            double fx = x - xi, fy = y - yi;
            fx = fx * fx * (3 - 2 * fx);
            fy = fy * fy * (3 - 2 * fy);
            double top = hash(xi, yi) + (hash(xi + 1, yi) - hash(xi, yi)) * fx;
            double bottom = hash(xi, yi + 1) + (hash(xi + 1, yi + 1) - hash(xi, yi + 1)) * fx;
            return top + (bottom - top) * fy;
        }

        private static double hash(int x, int y) {
            int n = x * 374761393 + y * 668265263;
            n = (n ^ (n >>> 13)) * 1274126177;
            return ((n ^ (n >>> 16)) & 0x7fffffff) / (double) 0x7fffffff;
        }
    }
}