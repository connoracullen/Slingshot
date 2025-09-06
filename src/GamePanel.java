import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;



class GamePanel extends JPanel implements MouseListener, MouseMotionListener, ActionListener {

    private int slingshotBaseX = 200; // Centered horizontally near the bottom of the screen
    private int slingshotBaseY = 600; // Position near the bottom for phone layout
    private int rockX = slingshotBaseX, rockY = slingshotBaseY - 30; // Initial position of the rock just above the base
    private boolean isDragging = false;
    private int releaseX, releaseY; // Release coordinates
    private double velocityX, velocityY; // Initial velocity of the rock
    private Timer timer;
    private Timer countdownTimer;
    private List<Target> targets;
    private List<Particle> particles; // For explosion effect
    private int level = 1;
    private int xp = 0;
    private int timeRemaining = 20; // Initial time limit in seconds

    public GamePanel() {
        this.setPreferredSize(new Dimension(400, 700));
        this.setBackground(new Color(135, 206, 250)); // Light blue sky
        this.addMouseListener(this);
        this.addMouseMotionListener(this);
        timer = new Timer(16, this); // 60 FPS game loop

        // Timer for countdown
        countdownTimer = new Timer(1000, e -> {
            timeRemaining--;
            if (timeRemaining <= 0) {
                gameOver();
            }
            repaint();
        });

        // Initialize targets and particles
        targets = new ArrayList<>();
        particles = new ArrayList<>();
        spawnTargets(); // Spawn initial targets
        countdownTimer.start();
    }

    private void spawnTargets() {
        Random rand = new Random();
        targets.clear(); // Clear existing targets
        int targetCount = 3 + (level / 2); // Add an extra target every 2 levels
        for (int i = 0; i < targetCount; i++) {
            int x = rand.nextInt(300) + 50; // Random x-position within the screen width
            int y = slingshotBaseY - 200;   // Place targets along the same horizon
            targets.add(new Target(x, y));
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw ground
        g2d.setColor(new Color(34, 139, 34)); // Green ground
        g2d.fillRect(0, slingshotBaseY + 20, getWidth(), getHeight() - slingshotBaseY - 20);

        // Draw the slingshot arms (with a slight curve)
        g2d.setColor(new Color(139, 69, 19)); // Dark brown for wooden slingshot
        Path2D leftArm = new Path2D.Double();
        leftArm.moveTo(slingshotBaseX - 15, slingshotBaseY);
        leftArm.curveTo(slingshotBaseX - 30, slingshotBaseY - 50, slingshotBaseX - 30, slingshotBaseY - 100, slingshotBaseX - 15, slingshotBaseY - 100);
        g2d.fill(leftArm);

        Path2D rightArm = new Path2D.Double();
        rightArm.moveTo(slingshotBaseX + 15, slingshotBaseY);
        rightArm.curveTo(slingshotBaseX + 30, slingshotBaseY - 50, slingshotBaseX + 30, slingshotBaseY - 100, slingshotBaseX + 15, slingshotBaseY - 100);
        g2d.fill(rightArm);

        // Draw the elastic bands (thicker for realism)
        g2d.setColor(Color.BLACK);
        if (isDragging) {
            g2d.setStroke(new BasicStroke(3));
            g2d.drawLine(slingshotBaseX - 15, slingshotBaseY - 95, rockX, rockY); // Left elastic
            g2d.drawLine(slingshotBaseX + 15, slingshotBaseY - 95, rockX, rockY); // Right elastic
        } else {
            g2d.setStroke(new BasicStroke(3));
            g2d.drawLine(slingshotBaseX - 15, slingshotBaseY - 95, slingshotBaseX, slingshotBaseY - 30);
            g2d.drawLine(slingshotBaseX + 15, slingshotBaseY - 95, slingshotBaseX, slingshotBaseY - 30);
        }

        // Draw the leather pouch holding the rock
        g2d.setColor(new Color(160, 82, 45)); // Saddle brown for the leather pouch
        g2d.fillRoundRect(rockX - 12, rockY - 5, 24, 10, 5, 5);

        // Draw the rock
        g2d.setColor(Color.GRAY);
        g2d.fill(new Ellipse2D.Double(rockX - 8, rockY - 8, 16, 16)); // Smaller rock for better realism

        // Draw targets (as bullseye circles) and stands
        for (Target target : targets) {
            target.draw(g2d);
        }

        // Draw explosion particles
        for (Particle particle : particles) {
            particle.draw(g2d);
        }

        // Draw level and XP info
        g2d.setColor(Color.BLACK);
        g2d.drawString("Level: " + level, 10, 20);
        g2d.drawString("XP: " + xp, 10, 40);
        g2d.drawString("Time: " + timeRemaining + "s", 10, 60);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!isDragging) {
            rockX += velocityX;
            rockY += velocityY;
            velocityY += 0.5;

            Iterator<Target> iterator = targets.iterator();
            while (iterator.hasNext()) {
                Target target = iterator.next();
                if (target.checkCollision(rockX, rockY)) {
                    iterator.remove(); // Remove the target
                    createExplosion(target.x, target.y); // Center of the target
                    xp += 10; // Increase XP
                    resetRock();
                    break;
                }
            }

            if (targets.isEmpty()) {
                levelUp();
            }

            if (rockX < 0 || rockX > getWidth() || rockY > getHeight()) {
                resetRock();
            }
        }

        Iterator<Particle> particleIterator = particles.iterator();
        while (particleIterator.hasNext()) {
            Particle particle = particleIterator.next();
            if (!particle.update()) {
                particleIterator.remove(); // Remove particle if it’s faded out
            }
        }

        repaint();
    }

    private void levelUp() {
        level++;
        timeRemaining = Math.max(10, 20 - (level * 2)); // Reduce time with each level, minimum 10s
        spawnTargets(); // Respawn targets in random positions
    }

    private void createExplosion(int x, int y) {
        Random rand = new Random();
        for (int i = 0; i < 20; i++) {
            particles.add(new Particle(x, y, rand.nextDouble() * 4 - 2, rand.nextDouble() * 4 - 2));
        }
    }

    private void resetRock() {
        rockX = slingshotBaseX;
        rockY = slingshotBaseY - 30;
        velocityX = 0;
        velocityY = 0;
        timer.stop();
    }

    private void gameOver() {
        countdownTimer.stop();
        JOptionPane.showMessageDialog(this, "Time's up! Game Over.\nFinal Level: " + level + "\nXP: " + xp);
        System.exit(0);
    }

    @Override
    public void mousePressed(MouseEvent e) {
        if (new Ellipse2D.Double(rockX - 10, rockY - 10, 20, 20).contains(e.getPoint())) {
            isDragging = true;
        }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (isDragging) {
            isDragging = false;
            releaseX = e.getX();
            releaseY = e.getY();

            velocityX = (slingshotBaseX - releaseX) * 0.2;
            velocityY = (slingshotBaseY - releaseY) * 0.2;

            timer.start();
        }
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        if (isDragging) {
            rockX = e.getX();
            rockY = e.getY();
            repaint();
        }
    }

    @Override
    public void mouseMoved(MouseEvent e) {}
    @Override
    public void mouseClicked(MouseEvent e) {}
    @Override
    public void mouseEntered(MouseEvent e) {}
    @Override
    public void mouseExited(MouseEvent e) {}
}

// Target class with bullseye and stand
class Target {
    int x, y;
    int radius = 30;

    public Target(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void draw(Graphics2D g2d) {
        // Draw stand
        g2d.setColor(new Color(139, 69, 19)); // Brown color for the stand
        g2d.fillRect(x - 10, y + radius, 20, 40); // Stand below the target

        // Draw bullseye target
        g2d.setColor(Color.RED);
        g2d.fillOval(x - radius, y - radius, radius * 2, radius * 2);
        g2d.setColor(Color.WHITE);
        g2d.fillOval(x - radius / 2, y - radius / 2, radius, radius);
        g2d.setColor(Color.RED);
        g2d.fillOval(x - radius / 6, y - radius / 6, radius / 3, radius / 3);
    }

    public boolean checkCollision(int rockX, int rockY) {
        double distance = Math.sqrt(Math.pow(x - rockX, 2) + Math.pow(y - rockY, 2));
        return distance <= radius;
    }
}

// Particle class for explosion effect remains the same as above
class Particle {
    double x, y;
    double velocityX, velocityY;
    int life = 30;

    public Particle(double x, double y, double velocityX, double velocityY) {
        this.x = x;
        this.y = y;
        this.velocityX = velocityX;
        this.velocityY = velocityY;
    }

    public boolean update() {
        x += velocityX;
        y += velocityY;
        life--;
        return life > 0;
    }

    public void draw(Graphics2D g2d) {
        g2d.setColor(new Color(255, 165, 0, life * 8));
        g2d.fill(new Ellipse2D.Double(x, y, 5, 5));
    }
}