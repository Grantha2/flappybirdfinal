// =============================================================================
// IMPORTS — these lines bring in pre-built Java code so we don't have to write
// it ourselves. Think of them like turning on tools before starting a project.
// =============================================================================

// java.awt = "Abstract Window Toolkit". Gives us drawing tools: Color, Font,
// Graphics, Rectangle, Image, Toolkit, Dimension. The "*" means "import EVERY
// class in this package" so we can use them without listing each one.
import java.awt.*;

// java.awt.event = event classes (things that happen, like a key press or a
// timer tick). Gives us ActionEvent, ActionListener, KeyEvent, KeyListener.
import java.awt.event.*;

// ArrayList is a resizable list (like an array, but can grow/shrink). We will
// use it to hold all the pipes currently on the screen.
import java.util.ArrayList;

// javax.swing = the GUI library built on top of AWT. Gives us JPanel, JFrame,
// Timer, ImageIcon — the building blocks of a Java desktop window.
import javax.swing.*;

// URL is used to locate a resource (file) on disk or inside the JAR.
// We use it to find the bird.gif and pipe image files.
import java.net.URL;

/**
 * =========================================================================
 * FLAPPY BIRD — TUTORIAL VERSION
 * A clone of the classic Flappy Bird game written in Java with Swing.
 * Every line is annotated below so beginners can follow along.
 * =========================================================================
 */
// "public class FlappyBird" declares a new class (a blueprint) named FlappyBird.
// "extends JPanel" means our class IS-A JPanel — a rectangular drawing area
//   that lives inside a window. We inherit all of JPanel's abilities.
// "implements ActionListener, KeyListener" means we PROMISE to provide the
//   methods those interfaces require, so Java can call us back when a timer
//   fires (ActionListener) or a key is pressed (KeyListener).
public class FlappyBird extends JPanel implements ActionListener, KeyListener {

    // -------------------------------------------------------------------------
    // 1. CONFIGURATION CONSTANTS — values that shape how the game looks/feels.
    // "final" means once set, it CANNOT be changed (a constant).
    // -------------------------------------------------------------------------

    // The window's width in pixels. The drawing area is 720 pixels across.
    final int boardWidth = 720;

    // The window's height in pixels. The drawing area is 640 pixels tall.
    final int boardHeight = 640;

    // How wide each pipe is drawn. Not "final" — you can tweak it while tuning.
    int pipeWidth = 150;

    // How tall the pipe image is drawn. Pipes are drawn off-screen partially
    // so the player only sees one end coming into the gap.
    final int pipeHeight = 450;

    // The bird is drawn as a 34x34 pixel square (width and height).
    final int birdSize = 34;

    // -------------------------------------------------------------------------
    // 2. GAME OBJECTS — the actual things that exist in the game world.
    // -------------------------------------------------------------------------

    // The bird's animated sprite. "Image" is just a generic picture in memory.
    Image birdGif;

    // The pipe sprite. We reuse this single image for every pipe drawn.
    Image pipeImg;

    // The bird's position and size. Rectangle stores x, y, width, height.
    // We use it both for drawing AND for collision detection.
    Rectangle bird;

    // A list of all pipes currently on screen. ArrayList<Rectangle> means
    // "a list that can only contain Rectangle objects". The <> is called
    // "generics" — it tells Java the type held inside the list.
    ArrayList<Rectangle> pipes;

    // -------------------------------------------------------------------------
    // 3. PHYSICS & GAME STATE — variables that change while the game runs.
    // -------------------------------------------------------------------------

    // Vertical speed of the bird in pixels per frame. Negative = moving up,
    // positive = moving down. Starts at 0 (not moving).
    int velocityY = 0;

    // How much velocity is added each frame to simulate gravity pulling down.
    int gravity = 1;

    // Flag (true/false). When true, the game freezes and shows "GAME OVER".
    boolean gameOver = false;

    // The player's score, doubled internally (one point per pipe pair passed).
    // We divide by 2 when displaying it on screen.
    int score = 0;

    // Counts how many frames have passed. Used to decide when to spawn pipes.
    int pipeCounter = 0;

    // The "heartbeat" of the game. Fires an event every 16 ms (≈60 times/sec).
    // Each tick we move things and redraw — this is what creates animation.
    Timer gameLoop;

    // =========================================================================
    // CONSTRUCTOR — runs ONCE when "new FlappyBird()" is called. Sets up
    // the panel and starts the game loop.
    // =========================================================================
    public FlappyBird() {
        // Tell Swing how big our panel should ideally be when packed in a frame.
        setPreferredSize(new Dimension(boardWidth, boardHeight));

        // Background color of the panel — sky blue (R=135, G=206, B=235).
        setBackground(new Color(135, 206, 235));

        // Allow this panel to receive keyboard focus, otherwise key events
        // won't reach it. Without this, pressing SPACE would do nothing.
        setFocusable(true);

        // Register THIS object as the listener for key events.
        // "this" refers to the current FlappyBird instance.
        addKeyListener(this);

        // Double buffering: Java draws the next frame to a hidden image first,
        // then swaps it in all at once. Prevents the screen from flickering.
        this.setDoubleBuffered(true);

        // Load the bird and pipe images from disk into memory (defined below).
        loadAssets();

        // Create the bird Rectangle: x = 1/8 across the board, y = middle,
        // size = birdSize x birdSize. This is its starting position.
        bird = new Rectangle(boardWidth / 8, boardHeight / 2, birdSize, birdSize);

        // Initialize the pipe list as an empty ArrayList — no pipes yet.
        pipes = new ArrayList<>();

        // Create the timer. First arg = delay in ms (16 ≈ 60 FPS).
        // Second arg = "this" so the timer calls our actionPerformed() method.
        gameLoop = new Timer(16, this);

        // Start ticking. The game is now alive!
        gameLoop.start();
    }

    // =========================================================================
    // loadAssets — finds the image files on disk and loads them into memory.
    // We try two locations because images might live next to the .class file
    // OR at the root of the classpath, depending on how the project is built.
    // =========================================================================
    void loadAssets() {
        // try/catch handles errors gracefully. If something goes wrong inside
        // the try block, control jumps to the catch block instead of crashing.
        try {
            // Look for "image_0.png" relative to the FlappyBird class location.
            URL pipeURL = getClass().getResource("image_0.png");
            // If we didn't find it, try the classpath root (note the leading "/").
            if (pipeURL == null) pipeURL = getClass().getResource("/image_0.png");
            // If we found it somewhere, wrap the URL in an ImageIcon and grab
            // the underlying Image object so we can draw it later.
            if (pipeURL != null) pipeImg = new ImageIcon(pipeURL).getImage();

            // Same dance for the bird animation (.gif files animate by default).
            URL birdURL = getClass().getResource("bird.gif");
            if (birdURL == null) birdURL = getClass().getResource("/bird.gif");
            if (birdURL != null) birdGif = new ImageIcon(birdURL).getImage();
        } catch (Exception e) {
            // Print the stack trace (a debug report) if anything failed.
            // The game will still run; pipes/bird just won't appear.
            e.printStackTrace();
        }
    }

    // =========================================================================
    // paintComponent — Java calls this whenever the panel needs to be drawn.
    // We override JPanel's version to do our own custom drawing.
    // The Graphics object "g" is like a digital paintbrush.
    // =========================================================================
    @Override // Tells the compiler "I am intentionally replacing JPanel's method"
    public void paintComponent(Graphics g) {
        // Always call the parent's version first — it clears the panel using
        // our background color so old frames don't smear together.
        super.paintComponent(g);

        // Cast Graphics to Graphics2D for access to richer features (rendering
        // hints, transforms, etc.). Modern Swing always passes a Graphics2D.
        Graphics2D g2 = (Graphics2D) g;

        // When images get scaled, choose smooth bilinear interpolation rather
        // than the default blocky "nearest neighbor". Reduces pixelation.
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                            RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        // ---- DRAW THE BIRD ----
        // Only draw if the image actually loaded (avoids a NullPointerException).
        if (birdGif != null) {
            // drawImage args: image, x, y, width, height, observer.
            // "this" as the observer means this panel will be notified when
            // an animated GIF advances to its next frame.
            g2.drawImage(birdGif, bird.x, bird.y, bird.width, bird.height, this);
        }

        // ---- DRAW THE PIPES ----
        // Loop through each pipe in the list. Even-indexed pipes are TOP pipes
        // (drawn upside-down), odd-indexed are BOTTOM pipes (drawn normally).
        for (int i = 0; i < pipes.size(); i++) {
            // Grab pipe number i from the list.
            Rectangle p = pipes.get(i);

            if (pipeImg != null) {
                // i % 2 == 0 means "i is even". Modulo (%) gives the remainder.
                if (i % 2 == 0) {
                    // TOP PIPE: We pass a NEGATIVE height to flip the image
                    // vertically. We also shift the y-anchor down by p.height
                    // so the flipped image lands in the right spot.
                    g2.drawImage(pipeImg, p.x, p.y + p.height, p.width, -p.height, this);
                } else {
                    // BOTTOM PIPE: drawn normally, opening points up toward gap.
                    g2.drawImage(pipeImg, p.x, p.y, p.width, p.height, this);
                }
            }
        }

        // ---- DRAW THE UI (TEXT OVERLAY) ----
        // Set the brush color to white for the score text.
        g2.setColor(Color.WHITE);
        // Choose a font: name, style (BOLD), size in points.
        g2.setFont(new Font("Arial", Font.BOLD, 25));
        // drawString args: text, x, y. y is the BASELINE of the text, not top.
        // We divide score by 2 because we increment by 1 for each pipe rectangle
        // passed, but a pipe PAIR (top+bottom) is one real point.
        g2.drawString("Score: " + (score / 2), 20, 40);

        // If the game is over, paint big red letters in the middle.
        if (gameOver) {
            g2.setColor(Color.RED);
            g2.drawString("GAME OVER", 110, 300);
        }

        // Force the OS to flush graphics changes to the screen NOW. Helps
        // prevent stutter on macOS and inside some IDEs like Eclipse.
        Toolkit.getDefaultToolkit().sync();
    }

    // =========================================================================
    // update — runs each frame to advance the simulation by one step.
    // This is the "model" half of the game; paintComponent is the "view".
    // =========================================================================
    public void update() {
        // Apply gravity: every tick the bird falls a little faster.
        velocityY += gravity;
        // Move the bird vertically by its current speed.
        bird.y += velocityY;

        // Count this frame.
        pipeCounter++;
        // Every 100 frames (~1.6 seconds at 60 FPS), spawn a new pipe pair.
        if (pipeCounter % 100 == 0) {
            // Vertical space (in pixels) between top and bottom pipe.
            int gap = 160;
            // Random Y for the top pipe. Math.random() returns 0.0–1.0,
            // we scale to 0–249 then offset to land between -350 and -100.
            // Negative Y means the top pipe extends ABOVE the screen.
            int pipeY = -350 + (int) (Math.random() * 250);

            // Add the TOP pipe at the right edge of the screen (boardWidth).
            pipes.add(new Rectangle(boardWidth, pipeY, pipeWidth, pipeHeight));
            // Add the BOTTOM pipe directly under it, leaving the gap.
            pipes.add(new Rectangle(boardWidth, pipeY + pipeHeight + gap, pipeWidth, pipeHeight));
        }

        // Move every pipe leftward and check for collisions/scoring.
        for (int i = 0; i < pipes.size(); i++) {
            Rectangle p = pipes.get(i);
            // Slide pipe 4 pixels left this frame. The bigger this number,
            // the faster the game feels.
            p.x -= 4;

            // intersects() returns true if two rectangles overlap. If the bird
            // touched a pipe, the player loses.
            if (bird.intersects(p)) gameOver = true;

            // Award a point when a pipe's right edge passes the bird's x.
            // We award per-pipe so each pair adds 2 — divided by 2 in the UI.
            if (!gameOver && p.x + p.width == bird.x) score++;
        }

        // Floor/ceiling check: if the bird falls off-screen or flies off the
        // top, end the game.
        if (bird.y > boardHeight || bird.y < 0) gameOver = true;
    }

    // =========================================================================
    // actionPerformed — required by ActionListener. Called by the Timer
    // every 16 ms. This IS the game loop tick.
    // =========================================================================
    @Override
    public void actionPerformed(ActionEvent e) {
        // Only update the world if the player hasn't lost yet.
        if (!gameOver) update();
        // repaint() asks Swing to schedule a paintComponent() call. We never
        // call paintComponent directly — Swing manages painting for us.
        repaint();
    }

    // =========================================================================
    // keyPressed — required by KeyListener. Fired when any key is pressed.
    // =========================================================================
    @Override
    public void keyPressed(KeyEvent e) {
        // VK_SPACE = "Virtual Key code for SPACE". We only care about SPACE.
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            // Flap! Set velocity to a strong upward value (-10 = up, fast).
            velocityY = -10;
            // If the game had ended, SPACE also restarts the round.
            if (gameOver) resetGame();
        }
    }

    // =========================================================================
    // resetGame — put every variable back to its starting value for a new round.
    // =========================================================================
    void resetGame() {
        bird.y = boardHeight / 2; // Bird back to vertical center.
        pipes.clear();            // Remove every pipe from the list.
        velocityY = 0;            // No initial speed.
        score = 0;                // Score back to zero.
        pipeCounter = 0;          // Frame counter back to zero.
        gameOver = false;         // The simulation is allowed to run again.
    }

    // KeyListener REQUIRES these two methods to exist, even if we don't use
    // them. Empty bodies satisfy the interface contract.
    public void keyReleased(KeyEvent e) {}
    public void keyTyped(KeyEvent e) {}

    // =========================================================================
    // main — the entry point. JVM starts here when you run the program.
    // "static" means it belongs to the class itself, not to an instance.
    // =========================================================================
    public static void main(String[] args) {
        // A JFrame is the actual OS window (with title bar, close button, etc.).
        JFrame frame = new JFrame("Flappy Bird");

        // When the user closes the window, exit the entire program.
        // Without this, the JVM would keep running in the background.
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Lock the window size — the user cannot drag the corner to resize.
        frame.setResizable(false);

        // Put a fresh FlappyBird panel inside the frame. The constructor we
        // wrote above runs here and starts the timer.
        frame.add(new FlappyBird());

        // Resize the frame to fit its contents (uses our preferred size).
        frame.pack();

        // Center the window on the screen by passing null.
        frame.setLocationRelativeTo(null);

        // Make the window appear on screen. Until this line, it's invisible.
        frame.setVisible(true);
    }
}
