import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.Duration;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.prefs.Preferences;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class HappyNewYear2027Gui extends JPanel {

      private enum Pattern {
            AUTO("Mixed (Random)"),
            BURST("Classic Burst"),
            RING("Halo Ring"),
            HEART("Heart"),
            FINALE("Multi-Stage Finale");

            final String label;

            Pattern(String label) {
                  this.label = label;
            }
      }

      private static final int TARGET_YEAR = 2027;
      private static final String PREF_PATTERN_KEY = "selected_pattern";
      private static final String PREF_SHAKE_FLASH_KEY = "impact_effects_enabled";
      private static final Color[] PALETTE = {
                  new Color(255, 82, 82),
                  new Color(255, 214, 10),
                  new Color(48, 209, 88),
                  new Color(64, 156, 255),
                  new Color(191, 90, 242),
                  new Color(255, 159, 10)
      };

      private final Preferences prefs = Preferences.userNodeForPackage(HappyNewYear2027Gui.class);
      private final ZoneId zone = ZoneId.systemDefault();
      private final ZonedDateTime target = ZonedDateTime.of(TARGET_YEAR, 1, 1, 0, 0, 0, 0, zone);
      private final Random random = new Random();

      private final List<Rocket> rockets = new ArrayList<>();
      private final List<Particle> particles = new ArrayList<>();
      private final List<Particle> queuedSubParticles = new ArrayList<>();

      private Pattern selectedPattern;
      private boolean celebrationActive = false;
      private boolean finaleMode = false;
      private boolean impactEffectsEnabled;
      private int finaleRemainingFrames = 0;
      private int launchCooldownFrames = 0;
      private double shakeMagnitude = 0.0;
      private float skyFlashAlpha = 0.0f;
      private Color skyFlashColor = new Color(255, 238, 190);
      private String countdownText = "Syncing clock...";

      public HappyNewYear2027Gui() {
            loadPreferences();
            setPreferredSize(new Dimension(960, 600));
            setBackground(new Color(8, 10, 24));
            setLayout(new BorderLayout());

            add(buildControlBar(), BorderLayout.SOUTH);
            installMouseListeners();

            // ~60 FPS animation & countdown timer
            Timer loopTimer = new Timer(16, e -> stepSimulation());
            loopTimer.start();
      }

      private void loadPreferences() {
            impactEffectsEnabled = prefs.getBoolean(PREF_SHAKE_FLASH_KEY, true);
            String savedName = prefs.get(PREF_PATTERN_KEY, Pattern.AUTO.name());
            try {
                  selectedPattern = Pattern.valueOf(savedName);
            } catch (IllegalArgumentException ex) {
                  selectedPattern = Pattern.AUTO;
            }
      }

      private void savePreferences() {
            prefs.put(PREF_PATTERN_KEY, selectedPattern.name());
            prefs.putBoolean(PREF_SHAKE_FLASH_KEY, impactEffectsEnabled);
      }

      private JPanel buildControlBar() {
            JPanel bar = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
            bar.setOpaque(false);

            JLabel patternLabel = new JLabel("Pattern:");
            patternLabel.setForeground(new Color(220, 228, 250));

            JComboBox<Pattern> patternBox = new JComboBox<>(Pattern.values());
            patternBox.setSelectedItem(selectedPattern);
            patternBox.setRenderer(new DefaultListCellRenderer() {
                  @Override
                  public Component getListCellRendererComponent(
                              JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                        super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                        if (value instanceof Pattern p) {
                              setText(p.label);
                        }
                        return this;
                  }
            });
            patternBox.addActionListener(e -> {
                  Pattern chosen = (Pattern) patternBox.getSelectedItem();
                  if (chosen != null) {
                        selectedPattern = chosen;
                        savePreferences();
                  }
            });

            JCheckBox shakeFlashToggle = new JCheckBox("Shake & Flash", impactEffectsEnabled);
            shakeFlashToggle.setOpaque(false);
            shakeFlashToggle.setForeground(new Color(220, 228, 250));
            shakeFlashToggle.setFocusPainted(false);
            shakeFlashToggle.addActionListener(e -> {
                  impactEffectsEnabled = shakeFlashToggle.isSelected();
                  if (!impactEffectsEnabled) {
                        shakeMagnitude = 0.0;
                        skyFlashAlpha = 0.0f;
                  }
                  savePreferences();
            });

            JButton burstButton = new JButton("Launch Volley");
            burstButton.addActionListener(e -> spawnVolley(5));

            JButton finaleButton = new JButton("Grand Finale");
            finaleButton.addActionListener(e -> triggerGrandFinale());

            JButton celebrateNowButton = new JButton("Celebrate 2027 Now");
            celebrateNowButton.addActionListener(e -> {
                  celebrationActive = true;
                  spawnVolley(6);
            });

            bar.add(patternLabel);
            bar.add(patternBox);
            bar.add(shakeFlashToggle);
            bar.add(burstButton);
            bar.add(finaleButton);
            bar.add(celebrateNowButton);
            return bar;
      }

      private void triggerGrandFinale() {
            celebrationActive = true;
            finaleMode = true;
            finaleRemainingFrames = 240; // ~4 seconds of rapid multi-stage shells
            launchCooldownFrames = 0;
            triggerImpactFeedback(6.5, 0.22f, new Color(255, 228, 165));
            spawnVolley(6);
      }

      private void triggerImpactFeedback(double shake, float flashAlpha, Color flashColor) {
            if (!impactEffectsEnabled) {
                  return;
            }
            shakeMagnitude = Math.min(9.0, Math.max(shakeMagnitude, shake));
            skyFlashAlpha = Math.min(0.28f, Math.max(skyFlashAlpha, flashAlpha));
            skyFlashColor = flashColor;
      }

      private void installMouseListeners() {
            addMouseListener(new MouseAdapter() {
                  @Override
                  public void mousePressed(MouseEvent e) {
                        if (e.getY() > getHeight() - 52) {
                              return; // Ignore clicks on the control bar
                        }
                        Color color = PALETTE[random.nextInt(PALETTE.length)];
                        Pattern pattern = resolvePattern();
                        if (SwingUtilities.isRightMouseButton(e) || e.isShiftDown()) {
                              explode(e.getX(), e.getY(), color, pattern);
                        } else {
                              double startX = getWidth() * (0.25 + random.nextDouble() * 0.5);
                              rockets.add(new Rocket(startX, getHeight() - 45, e.getX(), e.getY(), color, pattern));
                        }
                  }
            });
      }

      private Pattern resolvePattern() {
            if (finaleMode && random.nextFloat() < 0.7f) {
                  return Pattern.FINALE;
            }
            if (selectedPattern != Pattern.AUTO) {
                  return selectedPattern;
            }
            int roll = random.nextInt(8);
            if (roll == 0)
                  return Pattern.HEART;
            if (roll <= 2)
                  return Pattern.RING;
            if (roll <= 4)
                  return Pattern.FINALE;
            return Pattern.BURST;
      }

      private void stepSimulation() {
            ZonedDateTime now = ZonedDateTime.now(zone);
            if (!now.isBefore(target)) {
                  celebrationActive = true;
            }

            if (finaleRemainingFrames > 0) {
                  finaleRemainingFrames--;
                  if (finaleRemainingFrames == 0) {
                        finaleMode = false;
                  }
            }

            if (celebrationActive) {
                  countdownText = finaleMode
                              ? "GRAND FINALE — HAPPY NEW YEAR " + TARGET_YEAR + "!"
                              : "HAPPY NEW YEAR " + TARGET_YEAR + "!";
                  if (launchCooldownFrames <= 0) {
                        spawnRocket();
                        launchCooldownFrames = finaleMode ? (6 + random.nextInt(8)) : (18 + random.nextInt(22));
                  } else {
                        launchCooldownFrames--;
                  }
            } else {
                  Duration rem = Duration.between(now, target);
                  countdownText = String.format(
                              "Countdown to %d: %02dh %02dm %02ds",
                              TARGET_YEAR, rem.toHours(), rem.toMinutesPart(), rem.toSecondsPart());
            }

            updateRockets();
            updateParticles();
            decayEffects();
            repaint();
      }

      private void decayEffects() {
            if (!impactEffectsEnabled) {
                  shakeMagnitude = 0.0;
                  skyFlashAlpha = 0.0f;
                  return;
            }
            shakeMagnitude *= 0.82;
            if (shakeMagnitude < 0.12) {
                  shakeMagnitude = 0.0;
            }
            skyFlashAlpha *= 0.84f;
            if (skyFlashAlpha < 0.008f) {
                  skyFlashAlpha = 0.0f;
            }
      }

      private void spawnVolley(int count) {
            for (int i = 0; i < count; i++) {
                  spawnRocket();
            }
      }

      private void spawnRocket() {
            int width = Math.max(getWidth(), 400);
            int height = Math.max(getHeight(), 300);
            double startX = width * (0.15 + random.nextDouble() * 0.7);
            double targetX = width * (0.18 + random.nextDouble() * 0.64);
            double targetY = height * (0.18 + random.nextDouble() * 0.30);
            Color color = PALETTE[random.nextInt(PALETTE.length)];
            rockets.add(new Rocket(startX, height - 45, targetX, targetY, color, resolvePattern()));
      }

      private void explode(double x, double y, Color baseColor, Pattern pattern) {
            switch (pattern) {
                  case RING -> spawnRing(x, y, baseColor);
                  case HEART -> spawnHeart(x, y, baseColor);
                  case FINALE -> {
                        spawnMultiStageFinale(x, y, baseColor);
                        triggerImpactFeedback(4.2, 0.14f, blendWithWhite(baseColor));
                  }
                  case BURST, AUTO -> spawnBurst(x, y, baseColor);
            }
      }

      private Color blendWithWhite(Color base) {
            return new Color(
                        (base.getRed() + 255) / 2,
                        (base.getGreen() + 255) / 2,
                        (base.getBlue() + 255) / 2);
      }

      private void spawnBurst(double x, double y, Color baseColor) {
            int count = 55 + random.nextInt(35);
            for (int i = 0; i < count; i++) {
                  double angle = (Math.PI * 2 * i) / count + (random.nextDouble() - 0.5) * 0.25;
                  double speed = 1.6 + random.nextDouble() * 5.2;
                  double vx = Math.cos(angle) * speed;
                  double vy = Math.sin(angle) * speed;
                  Color tint = random.nextFloat() < 0.25f ? Color.WHITE : baseColor;
                  particles.add(new Particle(x, y, vx, vy, tint, 0.965, 0.085, 45 + random.nextInt(35), 0, false));
            }
      }

      private void spawnRing(double x, double y, Color baseColor) {
            int count = 48;
            double speed = 4.2;
            for (int i = 0; i < count; i++) {
                  double angle = (Math.PI * 2 * i) / count;
                  double vx = Math.cos(angle) * speed;
                  double vy = Math.sin(angle) * speed;
                  Color tint = (i % 6 == 0) ? Color.WHITE : baseColor;
                  particles.add(new Particle(x, y, vx, vy, tint, 0.955, 0.045, 50 + random.nextInt(15), 0, false));
            }
      }

      private void spawnHeart(double x, double y, Color baseColor) {
            int count = 64;
            double scale = 0.22;
            for (int i = 0; i < count; i++) {
                  double t = (Math.PI * 2 * i) / count;
                  double hx = 16 * Math.pow(Math.sin(t), 3);
                  double hy = -(13 * Math.cos(t) - 5 * Math.cos(2 * t) - 2 * Math.cos(3 * t) - Math.cos(4 * t));
                  double vx = hx * scale;
                  double vy = hy * scale;
                  Color tint = (i % 8 == 0) ? Color.WHITE : baseColor;
                  particles.add(new Particle(x, y, vx, vy, tint, 0.962, 0.035, 58 + random.nextInt(18), 0, false));
            }
      }

      private void spawnMultiStageFinale(double x, double y, Color baseColor) {
            Color secondaryColor = PALETTE[(random.nextInt(PALETTE.length - 1) + 1) % PALETTE.length];
            int primaryCount = 28;
            for (int i = 0; i < primaryCount; i++) {
                  double angle = (Math.PI * 2 * i) / primaryCount + (random.nextDouble() - 0.5) * 0.15;
                  double speed = 3.2 + random.nextDouble() * 2.8;
                  double vx = Math.cos(angle) * speed;
                  double vy = Math.sin(angle) * speed;
                  boolean spawnsSubBurst = (i % 3 == 0);
                  int fuse = spawnsSubBurst ? (18 + random.nextInt(12)) : 0;
                  Color tint = spawnsSubBurst ? Color.WHITE : baseColor;
                  particles.add(new Particle(
                              x, y, vx, vy, tint, 0.96, 0.075, 42 + random.nextInt(18), fuse, spawnsSubBurst));
            }
            spawnSubBurst(x, y, secondaryColor, 12, 1.8);
      }

      private void spawnSubBurst(double x, double y, Color color, int count, double maxSpeed) {
            for (int i = 0; i < count; i++) {
                  double angle = (Math.PI * 2 * i) / count + (random.nextDouble() - 0.5) * 0.3;
                  double speed = 0.8 + random.nextDouble() * maxSpeed;
                  double vx = Math.cos(angle) * speed;
                  double vy = Math.sin(angle) * speed;
                  Color tint = random.nextFloat() < 0.3f ? Color.WHITE : color;
                  queuedSubParticles
                              .add(new Particle(x, y, vx, vy, tint, 0.95, 0.09, 26 + random.nextInt(16), 0, false));
            }
      }

      private void updateRockets() {
            Iterator<Rocket> it = rockets.iterator();
            while (it.hasNext()) {
                  Rocket r = it.next();
                  r.trail.add(new double[] { r.x, r.y });
                  if (r.trail.size() > 8) {
                        r.trail.remove(0);
                  }
                  r.x += (r.targetX - r.x) * 0.08;
                  r.y += r.vy;
                  r.vy += 0.085;
                  if (r.y <= r.targetY || r.vy >= 0) {
                        explode(r.x, r.y, r.color, r.pattern);
                        it.remove();
                  }
            }
      }

      private void updateParticles() {
            queuedSubParticles.clear();
            Iterator<Particle> it = particles.iterator();
            while (it.hasNext()) {
                  Particle p = it.next();
                  p.trail.add(new double[] { p.x, p.y });
                  if (p.trail.size() > 5) {
                        p.trail.remove(0);
                  }
                  p.x += p.vx;
                  p.y += p.vy;
                  p.vx *= p.drag;
                  p.vy = p.vy * p.drag + p.gravity;
                  p.life--;

                  if (p.canSubBurst && p.subBurstDelay > 0) {
                        p.subBurstDelay--;
                        if (p.subBurstDelay == 0) {
                              Color subColor = PALETTE[random.nextInt(PALETTE.length)];
                              spawnSubBurst(p.x, p.y, subColor, 14, 2.5);
                              if (finaleMode) {
                                    triggerImpactFeedback(1.8, 0.055f, blendWithWhite(subColor));
                              }
                              p.canSubBurst = false;
                        }
                  }

                  if (p.life <= 0) {
                        it.remove();
                  }
            }
            particles.addAll(queuedSubParticles);
      }

      @Override
      protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // Sky gradient + subtle finale flash (drawn before shake so edges stay
            // anchored)
            g2.setPaint(new GradientPaint(0, 0, new Color(6, 8, 20), 0, h, new Color(24, 14, 48)));
            g2.fillRect(0, 0, w, h);

            if (impactEffectsEnabled && skyFlashAlpha > 0.0f) {
                  g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, skyFlashAlpha));
                  g2.setColor(skyFlashColor);
                  g2.fillRect(0, 0, w, h);
                  g2.setComposite(AlphaComposite.SrcOver);
            }

            // Apply subtle screen-shake to the fireworks layer
            Graphics2D skyLayer = (Graphics2D) g2.create();
            if (impactEffectsEnabled && shakeMagnitude > 0.0) {
                  double dx = (random.nextDouble() * 2.0 - 1.0) * shakeMagnitude;
                  double dy = (random.nextDouble() * 2.0 - 1.0) * shakeMagnitude;
                  skyLayer.translate(dx, dy);
            }

            skyLayer.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (Rocket r : rockets) {
                  skyLayer.setColor(r.color.darker());
                  for (int i = 1; i < r.trail.size(); i++) {
                        double[] a = r.trail.get(i - 1);
                        double[] b = r.trail.get(i);
                        skyLayer.drawLine((int) a[0], (int) a[1], (int) b[0], (int) b[1]);
                  }
                  skyLayer.fillOval((int) r.x - 3, (int) r.y - 3, 6, 6);
            }

            for (Particle p : particles) {
                  float alpha = Math.max(0f, Math.min(1f, p.life / (float) p.maxLife));
                  skyLayer.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
                  skyLayer.setColor(p.color);
                  skyLayer.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                  for (int i = 1; i < p.trail.size(); i++) {
                        double[] a = p.trail.get(i - 1);
                        double[] b = p.trail.get(i);
                        skyLayer.drawLine((int) a[0], (int) a[1], (int) b[0], (int) b[1]);
                  }
                  skyLayer.fillOval((int) p.x - 2, (int) p.y - 2, 5, 5);
            }
            skyLayer.dispose();

            drawBanner(g2, w);
            g2.dispose();
      }

      private void drawBanner(Graphics2D g2, int width) {
            String title = countdownText;
            g2.setFont(new Font("SansSerif", Font.BOLD, celebrationActive ? 40 : 32));
            FontMetrics fm = g2.getFontMetrics();
            int x = (width - fm.stringWidth(title)) / 2;
            int y = 92;

            g2.setColor(new Color(0, 0, 0, 150));
            g2.drawString(title, x + 3, y + 3);

            g2.setColor(celebrationActive ? new Color(255, 224, 102) : Color.WHITE);
            g2.drawString(title, x, y);

            String sub = "Target: " + target.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z"))
                        + "  |  Left-click: launch to cursor  |  Right-click: instant burst";
            g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
            FontMetrics subFm = g2.getFontMetrics();
            g2.setColor(new Color(200, 210, 240));
            g2.drawString(sub, (width - subFm.stringWidth(sub)) / 2, y + 30);
      }

      private static class Rocket {
            double x, y, targetX, targetY, vy;
            Color color;
            Pattern pattern;
            List<double[]> trail = new ArrayList<>();

            Rocket(double x, double y, double targetX, double targetY, Color color, Pattern pattern) {
                  this.x = x;
                  this.y = y;
                  this.targetX = targetX;
                  this.targetY = targetY;
                  this.vy = -10.5;
                  this.color = color;
                  this.pattern = pattern;
            }
      }

      private static class Particle {
            double x, y, vx, vy, drag, gravity;
            int life, maxLife, subBurstDelay;
            boolean canSubBurst;
            Color color;
            List<double[]> trail = new ArrayList<>();

            Particle(
                        double x, double y, double vx, double vy, Color color,
                        double drag, double gravity, int life, int subBurstDelay, boolean canSubBurst) {
                  this.x = x;
                  this.y = y;
                  this.vx = vx;
                  this.vy = vy;
                  this.color = color;
                  this.drag = drag;
                  this.gravity = gravity;
                  this.life = life;
                  this.maxLife = life;
                  this.subBurstDelay = subBurstDelay;
                  this.canSubBurst = canSubBurst;
            }
      }

      public static void main(String[] args) {
            SwingUtilities.invokeLater(() -> {
                  JFrame frame = new JFrame("Happy New Year 2027 — Fireworks GUI");
                  frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                  frame.setContentPane(new HappyNewYear2027Gui());
                  frame.pack();
                  frame.setLocationRelativeTo(null);
                  frame.setVisible(true);
            });
      }
}