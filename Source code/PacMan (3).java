import java.awt.*;
import java.awt.event.*;

/*
 * PacMan.java
 * This file controls almost everything in the game.
 * The logic is written step by step so it was easier
 * for me to understand while learning Java.
 * Using only AWT components as taught in class.
 */
public class PacMan extends Frame {

    // values for grid
    int tileSize = 32;
    int rowCount = 21;
    int colCount = 19;

    // pacman location
    int pacmanX = tileSize;
    int pacmanY = tileSize;

    // direction values
    int dirX = 0;
    int dirY = 0;

    int points = 0;
    boolean finishedGame = false;
    boolean gameRunning = true;

    // 1 = wall, 0 = dot, 2 = empty
    int[][] map = {
        {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1},
        {1,0,0,0,0,0,0,0,0,1,0,0,0,0,0,0,0,0,1},
        {1,0,1,1,0,1,1,1,0,1,0,1,1,1,0,1,1,0,1},
        {1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1},
        {1,0,1,1,0,1,0,1,1,1,1,1,0,1,0,1,1,0,1},
        {1,0,0,0,0,1,0,0,0,1,0,0,0,1,0,0,0,0,1},
        {1,1,1,1,0,1,1,1,0,1,0,1,1,1,0,1,1,1,1},
        {1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1},
        {1,0,1,1,0,1,0,1,1,1,1,1,0,1,0,1,1,0,1},
        {1,0,0,0,0,0,0,0,0,1,0,0,0,0,0,0,0,0,1},
        {1,1,1,1,0,1,1,1,0,1,0,1,1,1,0,1,1,1,1},
        {1,0,0,0,0,1,0,0,0,0,0,0,0,1,0,0,0,0,1},
        {1,0,1,1,0,1,0,1,1,1,1,1,0,1,0,1,1,0,1},
        {1,0,0,0,0,0,0,0,0,1,0,0,0,0,0,0,0,0,1},
        {1,1,1,1,0,1,1,1,0,1,0,1,1,1,0,1,1,1,1},
        {1,0,0,0,0,1,0,0,0,1,0,0,0,1,0,0,0,0,1},
        {1,0,1,1,0,1,0,1,1,1,1,1,0,1,0,1,1,0,1},
        {1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1},
        {1,0,1,1,0,1,1,1,0,1,0,1,1,1,0,1,1,0,1},
        {1,0,0,0,0,0,0,0,0,1,0,0,0,0,0,0,0,0,1},
        {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1}
    };

    public PacMan() {
        // Set up the frame
        setTitle("PacMan Game");
        setSize(colCount * tileSize, rowCount * tileSize);
        setBackground(Color.BLACK);
        
        // Make sure we can get keyboard focus
        setFocusable(true);
        
        // Add key listener for controlling PacMan
        addKeyListener(new MyKeyListener());
        
        // Add window listener to close the frame
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                gameRunning = false;
                System.exit(0);
            }
        });
        
        // Make frame visible
        setVisible(true);
        
        // Start game loop
        startGameLoop();
    }
    
    // Inner class for key listener
    class MyKeyListener extends KeyAdapter {
        public void keyPressed(KeyEvent e) {
            int keyPressed = e.getKeyCode();

            if (keyPressed == KeyEvent.VK_UP) {
                dirX = 0;
                dirY = -1;
            }

            if (keyPressed == KeyEvent.VK_DOWN) {
                dirX = 0;
                dirY = 1;
            }

            if (keyPressed == KeyEvent.VK_LEFT) {
                dirX = -1;
                dirY = 0;
            }

            if (keyPressed == KeyEvent.VK_RIGHT) {
                dirX = 1;
                dirY = 0;
            }
        }
    }
    
    // Simple game loop
    void startGameLoop() {
        Thread gameThread = new Thread() {
            public void run() {
                while (gameRunning) {
                    if (!finishedGame) {
                        movePlayer();
                        checkIfFinished();
                    }
                    repaint();
                    
                    try {
                        // This delay felt okay after testing a few values
                        Thread.sleep(160);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }
        };
        gameThread.start();
    }
    
    public void paint(Graphics g) {
        drawBoard(g);
        drawPacman(g);
        drawInfo(g);

        if (finishedGame) {
            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, 24));
            g.drawString("Game Done!", getWidth() / 2 - 60, getHeight() / 2);
        }
    }

    void drawBoard(Graphics g) {
        for (int r = 0; r < rowCount; r++) {
            for (int c = 0; c < colCount; c++) {
                int valueHere = map[r][c]; // stored just for clarity

                if (valueHere == 1) {
                    g.setColor(Color.BLUE);
                    g.fillRect(c * tileSize, r * tileSize, tileSize, tileSize);
                } else {
                    g.setColor(Color.BLACK);
                    g.fillRect(c * tileSize, r * tileSize, tileSize, tileSize);

                    if (valueHere == 0) {
                        g.setColor(Color.WHITE);
                        g.fillOval(c * tileSize + 13, r * tileSize + 13, 5, 5);
                    }
                }
            }
        }
    }

    void drawPacman(Graphics g) {
        g.setColor(Color.YELLOW);
        g.fillOval(pacmanX, pacmanY, tileSize, tileSize);
    }

    void drawInfo(Graphics g) {
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.PLAIN, 14));
        g.drawString("Score = " + points, 10, 20);
    }

    void movePlayer() {
        int tryX = pacmanX + dirX * tileSize;
        int tryY = pacmanY + dirY * tileSize;

        boolean canMoveNow = canGoHere(tryX, tryY);

        if (canMoveNow) {
            pacmanX = tryX;
            pacmanY = tryY;

            int rr = pacmanY / tileSize;
            int cc = pacmanX / tileSize;

            if (map[rr][cc] == 0) {
                map[rr][cc] = 2;
                points = points + 10;
            }
        }
    }

    boolean canGoHere(int x, int y) {
        int rowCheck = y / tileSize;
        int colCheck = x / tileSize;

        // checking bounds separately to avoid errors
        if (rowCheck < 0 || colCheck < 0) return false;
        if (rowCheck >= rowCount || colCheck >= colCount) return false;

        int cellValue = map[rowCheck][colCheck];
        return cellValue != 1;
    }

    void checkIfFinished() {
        for (int r = 0; r < rowCount; r++) {
            for (int c = 0; c < colCount; c++) {
                if (map[r][c] == 0) {
                    return; // still food left
                }
            }
        }
        finishedGame = true;
    }

    // Main method to run the game
    public static void main(String[] args) {
        new PacMan();
    }
}