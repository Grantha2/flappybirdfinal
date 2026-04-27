import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import javax.swing.*;
import java.net.URL;

/**
 * =========================================================================
 * FLAPPY BIRD: VARIABLE WIDTH & FLIP FIX
 * Focus: Use 'pipeWidth' to find the sweet spot for your specific image.
 * =========================================================================
 */
public class FlappyBird extends JPanel implements ActionListener, KeyListener {

    // --- 1. ADJUSTABLE DIMENSIONS ---
    final int boardWidth = 360;
    final int boardHeight = 640;
    
    // TWEAK THIS VALUE: Increase/Decrease this to fix the distortion
    int pipeWidth = 150;  
    
    final int pipeHeight = 450; 
    final int birdSize = 34; 

    Image birdGif;
    Image pipeImg;
    
    Rectangle bird;
    ArrayList<Rectangle> pipes;

    int velocityY = 0;
    int gravity = 1;
    boolean gameOver = false;
    int score = 0;
    int pipeCounter = 0;

    // 16ms = 60FPS. This is a multiple of 8, which helps sync your 8-frame GIF.
    Timer gameLoop;

    public FlappyBird() {
        setPreferredSize(new Dimension(boardWidth, boardHeight));
        setBackground(new Color(135, 206, 235));
        setFocusable(true);
        addKeyListener(this);

        // BUFFERING: Essential for preventing flicker
        this.setDoubleBuffered(true);

        loadAssets();

        bird = new Rectangle(boardWidth/8, boardHeight/2, birdSize, birdSize);
        pipes = new ArrayList<>();
        
        gameLoop = new Timer(16, this); 
        gameLoop.start();
    }

    void loadAssets() {
        try {
            // Check both local and root for image_0.png
            URL pipeURL = getClass().getResource("image_0.png");
            if (pipeURL == null) pipeURL = getClass().getResource("/image_0.png");
            if (pipeURL != null) pipeImg = new ImageIcon(pipeURL).getImage();

            URL birdURL = getClass().getResource("bird.gif");
            if (birdURL == null) birdURL = getClass().getResource("/bird.gif");
            if (birdURL != null) birdGif = new ImageIcon(birdURL).getImage();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        // RENDERING HINTS: Forces Java to smooth the pixels of the pipe image
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        // DRAW BIRD
        if (birdGif != null) {
            g2.drawImage(birdGif, bird.x, bird.y, bird.width, bird.height, this);
        }

        // DRAW PIPES
        for (int i = 0; i < pipes.size(); i++) {
            Rectangle p = pipes.get(i);
            if (pipeImg != null) {
                if (i % 2 == 0) {
                    /**
                     * TOP PIPE FIX: 
                     * We draw from p.y up to p.y + p.height. 
                     * Using a negative height (-p.height) flips the image 
                     * so the pipe opening faces DOWN toward the gap.
                     */
                    g2.drawImage(pipeImg, p.x, p.y + p.height, p.width, -p.height, this);
                } else {
                    // BOTTOM PIPE: Normal
                    g2.drawImage(pipeImg, p.x, p.y, p.width, p.height, this);
                }
            }
        }

        // UI
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 25));
        g2.drawString("Score: " + (score/2), 20, 40);

        if (gameOver) {
            g2.setColor(Color.RED);
            g2.drawString("GAME OVER", 110, 300);
        }

        // THE SYNC: This is the #1 fix for flickering on Macs/Eclipse
        Toolkit.getDefaultToolkit().sync();
    }

    public void update() {
        velocityY += gravity;
        bird.y += velocityY;

        pipeCounter++;
        if (pipeCounter % 100 == 0) { 
            int gap = 160; 
            int pipeY = -350 + (int)(Math.random() * 250);
            
            pipes.add(new Rectangle(boardWidth, pipeY, pipeWidth, pipeHeight));
            pipes.add(new Rectangle(boardWidth, pipeY + pipeHeight + gap, pipeWidth, pipeHeight));
        }

        for (int i = 0; i < pipes.size(); i++) {
            Rectangle p = pipes.get(i);
            p.x -= 4; 

            if (bird.intersects(p)) gameOver = true;
            if (!gameOver && p.x + p.width == bird.x) score++;
        }

        if (bird.y > boardHeight || bird.y < 0) gameOver = true;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!gameOver) update();
        repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            velocityY = -10;
            if (gameOver) resetGame();
        }
    }

    void resetGame() {
        bird.y = boardHeight/2;
        pipes.clear();
        velocityY = 0;
        score = 0;
        pipeCounter = 0;
        gameOver = false;
    }

    public void keyReleased(KeyEvent e) {}
    public void keyTyped(KeyEvent e) {}

    public static void main(String[] args) {
        JFrame frame = new JFrame("Flappy Bird");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.add(new FlappyBird());
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}