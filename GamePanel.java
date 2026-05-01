import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.util.Random;

public class GamePanel extends JPanel implements ActionListener {

    // --- Constants ---
    static final int SCREEN_WIDTH  = 600;
    static final int SCREEN_HEIGHT = 600;
    static final int UNIT_SIZE     = 25;  // size of each block
    static final int GAME_UNITS    = (SCREEN_WIDTH * SCREEN_HEIGHT) / (UNIT_SIZE * UNIT_SIZE);
    static final int DELAY         = 100; // speed (lower = faster)

    // --- Snake body ---
    final int[] x = new int[GAME_UNITS];
    final int[] y = new int[GAME_UNITS];

    // --- Game state ---
    int bodyParts  = 6;
    int applesEaten = 0;
    int appleX, appleY;
    char direction = 'R'; // R, L, U, D
    boolean running = false;

    Timer timer;
    Random random = new Random();

    // --- Constructor ---
    GamePanel() {
        this.setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        this.setBackground(Color.black);
        this.setFocusable(true);
        this.addKeyListener(new MyKeyAdapter());
        startGame();
    }

    void startGame() {
        placeApple();
        running = true;
        timer = new Timer(DELAY, this);
        timer.start();
    }

    void placeApple() {
        appleX = random.nextInt(SCREEN_WIDTH / UNIT_SIZE) * UNIT_SIZE;
        appleY = random.nextInt(SCREEN_HEIGHT / UNIT_SIZE) * UNIT_SIZE;
    }

    // --- Drawing ---
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    void draw(Graphics g) {
        if (running) {
            // Draw grid (optional, looks cool)
            for (int i = 0; i < SCREEN_HEIGHT / UNIT_SIZE; i++) {
                g.setColor(new Color(30, 30, 30));
                g.drawLine(i * UNIT_SIZE, 0, i * UNIT_SIZE, SCREEN_HEIGHT);
                g.drawLine(0, i * UNIT_SIZE, SCREEN_WIDTH, i * UNIT_SIZE);
            }

            // Draw apple
            g.setColor(Color.red);
            g.fillOval(appleX, appleY, UNIT_SIZE, UNIT_SIZE);

            // Draw snake
            for (int i = 0; i < bodyParts; i++) {
                if (i == 0) {
                    g.setColor(new Color(0, 200, 0)); // bright green head
                } else {
                    g.setColor(new Color(0, 150, 0)); // darker green body
                }
                g.fillRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE);
            }

            // Draw score
            g.setColor(Color.white);
            g.setFont(new Font("Arial", Font.BOLD, 18));
            g.drawString("Score: " + applesEaten, 10, 20);

        } else {
            gameOver(g);
        }
    }

    void gameOver(Graphics g) {
        // Score
        g.setColor(Color.white);
        g.setFont(new Font("Arial", Font.BOLD, 18));
        g.drawString("Score: " + applesEaten, 10, 20);

        // Game Over text
        g.setColor(Color.red);
        g.setFont(new Font("Arial", Font.BOLD, 60));
        FontMetrics metrics = getFontMetrics(g.getFont());
        g.drawString("Game Over!",
            (SCREEN_WIDTH - metrics.stringWidth("Game Over!")) / 2,
            SCREEN_HEIGHT / 2);

        // Restart hint
        g.setColor(Color.white);
        g.setFont(new Font("Arial", Font.PLAIN, 20));
        g.drawString("Press SPACE to restart",
            (SCREEN_WIDTH - metrics.stringWidth("Press SPACE to restart")) / 2 - 20,
            SCREEN_HEIGHT / 2 + 50);
    }

    // --- Game Logic ---
    void move() {
        for (int i = bodyParts; i > 0; i--) {
            x[i] = x[i - 1];
            y[i] = y[i - 1];
        }
        switch (direction) {
            case 'U': y[0] -= UNIT_SIZE; break;
            case 'D': y[0] += UNIT_SIZE; break;
            case 'L': x[0] -= UNIT_SIZE; break;
            case 'R': x[0] += UNIT_SIZE; break;
        }
    }

    void checkApple() {
        if (x[0] == appleX && y[0] == appleY) {
            bodyParts++;
            applesEaten++;
            placeApple();
        }
    }

    void checkCollisions() {
        // Head hits body
        for (int i = bodyParts; i > 0; i--) {
            if (x[0] == x[i] && y[0] == y[i]) {
                running = false;
            }
        }
        // Head hits walls
        if (x[0] < 0 || x[0] >= SCREEN_WIDTH ||
            y[0] < 0 || y[0] >= SCREEN_HEIGHT) {
            running = false;
        }
        if (!running) timer.stop();
    }

    void restartGame() {
        bodyParts   = 6;
        applesEaten = 0;
        direction   = 'R';
        // Reset snake position
        for (int i = 0; i < GAME_UNITS; i++) {
            x[i] = 0;
            y[i] = 0;
        }
        placeApple();
        running = true;
        timer.start();
    }

    // --- Game Loop ---
    @Override
    public void actionPerformed(ActionEvent e) {
        if (running) {
            move();
            checkApple();
            checkCollisions();
        }
        repaint();
    }

    // --- Keyboard Input ---
    class MyKeyAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_LEFT:
                    if (direction != 'R') direction = 'L'; break;
                case KeyEvent.VK_RIGHT:
                    if (direction != 'L') direction = 'R'; break;
                case KeyEvent.VK_UP:
                    if (direction != 'D') direction = 'U'; break;
                case KeyEvent.VK_DOWN:
                    if (direction != 'U') direction = 'D'; break;
                case KeyEvent.VK_SPACE:
                    if (!running) restartGame(); break;
            }
        }
    }
}