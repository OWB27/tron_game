/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.trongame;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
/**
 *
 * @author 12251
 */

public class GamePanel extends JPanel implements ActionListener, KeyListener {
    
    public static final int WIDTH = 400;
    public static final int HEIGHT = 300;
    
    private Player player1;
    private Player player2;
    
    private String player1Name = "Player 1";
    private String player2Name = "Player 2";
    private Color player1Color = Color.RED;
    private Color player2Color = Color.BLUE;
    
    private Timer timer;
    private static final int DELAY = 100;
    
    private boolean gameStarted;
    private boolean gameOver;
    private String winner;
    
    private long startTime;
    private long passedTime;
    
    private DatabaseManager dbManager;
    
    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);
        dbManager = new DatabaseManager();
        gameStarted = false;
        StartMenu();
    }
    
    public void StartMenu() {
        String name1 = JOptionPane.showInputDialog(this, 
            "Enter Player 1 name:", 
            "Player 1", 
            JOptionPane.QUESTION_MESSAGE);
        if (name1 != null) {
            player1Name = name1;
        }
        
        Color[] colors = {Color.RED, Color.BLUE};
        String[] colorNames = {"Red", "Blue"};
        String color1 = (String) JOptionPane.showInputDialog(this,
            "Choose color for player 1:",
            "Player 1",
            JOptionPane.QUESTION_MESSAGE,
            null,
            colorNames,
            colorNames[0]);
        if (color1 != null) {
            player1Color = getColorByName(color1);
        }
        
        String name2 = JOptionPane.showInputDialog(this,
            "Enter Player 2 name:",
            "Player 2",
            JOptionPane.QUESTION_MESSAGE);
        if (name2 != null) {
            player2Name = name2;
        }
        
        String color2 = (String) JOptionPane.showInputDialog(this,
            "Choose color for player 2:",
            "Player 2 Color",
            JOptionPane.QUESTION_MESSAGE,
            null,
            colorNames,
            colorNames[1]);
        if (color2 != null) {
            player2Color = getColorByName(color2);
        }
        
        startGame();
    }
    
    public Color getColorByName(String name) {
        switch (name) {
            case "Red": return Color.RED;
            case "Blue": return Color.BLUE;
            default: return Color.WHITE;
        }
    }
    
    public void startGame() {
        gameStarted = true;
        gameOver = false;
        winner = "";
        
        startTime = System.currentTimeMillis();
        passedTime = 0;
        
        initPlayers();
        
        if (timer != null) {
            timer.stop();
        }
        timer = new Timer(DELAY, this);
        timer.start();
        
        requestFocusInWindow();
    }
    
    public void restart() {
        if (timer != null) {
            timer.stop();
        }
        StartMenu();
    }
    
    public void showHighScores() {
        java.util.List<PlayerScore> scores = dbManager.getTop10Players();
        
        StringBuilder sb = new StringBuilder();

        int rank = 1;
        for (PlayerScore ps : scores) {
            sb.append(String.format("%d. %s - %d wins\n", rank++, ps.name, ps.wins));
        }
        
        JTextArea textArea = new JTextArea(sb.toString());

        JOptionPane.showMessageDialog(this, 
            new JScrollPane(textArea), 
            "High Scores", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    public void initPlayers() {
        player1 = new Player(100, HEIGHT/2, player1Color, player1Name);
        player1.setDirection(Direction.RIGHT);
        
        player2 = new Player(WIDTH - 100, HEIGHT/2, player2Color, player2Name);
        player2.setDirection(Direction.LEFT);
    }
    
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        player1.drawTrace(g);
        player2.drawTrace(g);
        
        player1.draw(g);
        player2.draw(g);
        

        g.setColor(Color.WHITE);
        String timeText = formatTime(passedTime);
        g.drawString("Time: " + timeText, WIDTH / 2 - 30, 40);
        
        if (gameOver) {
            g.setColor(Color.BLACK);
            g.fillRect(WIDTH, HEIGHT, 400, 200);
            
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 40));
            String gameOverText = "GAME OVER";
            g.drawString(gameOverText, WIDTH / 2 - 120, HEIGHT / 2 - 40);
            
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 30));
            String winnerText = winner + " WINS";
            g.drawString(winnerText, WIDTH / 2 - 80, HEIGHT/2 + 10);
        }
    }
    
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (!gameOver && gameStarted) {
            passedTime = System.currentTimeMillis() - startTime;
            player1.move();
            player2.move();
            checkCollisions();
        }
        repaint();
    }
    
    public String formatTime(long time) {
        long seconds = time / 1000;
        long minutes = seconds / 60;
        seconds = seconds % 60;
        
        return String.format("%02d:%02d", minutes, seconds);
    }
    
    public void checkCollisions() {
        boolean player1Crash = false;
        boolean player2Crash = false;
        
        if (checkBoundaryCollision(player1) || checkTraceCollision(player1, player1) || checkTraceCollision(player1, player2)) {
            player1Crash = true;
        }
        
        if (checkBoundaryCollision(player2) || checkTraceCollision(player2, player2) || checkTraceCollision(player2, player1)) {
            player2Crash = true;
        }

        if (player1Crash) {
            winner = player2.getName();
            gameOver = true;
            timer.stop();
            dbManager.addWin(winner);
        } 
        if (player2Crash) {
            winner = player1.getName();
            gameOver = true;
            timer.stop();
            dbManager.addWin(winner);
        }
    }
    
    public boolean checkBoundaryCollision(Player player) {
        int x = player.getX();
        int y = player.getY();
        
        return x < 0 || x > WIDTH || y < 0 || y > HEIGHT;
    }
    

    public boolean checkTraceCollision(Player player, Player traceOwner) {
        int px = player.getX();
        int py = player.getY();
        
        java.util.List<Point> trace = traceOwner.getTrace();
        
        int checkUntil = trace.size();
        if (player == traceOwner) {
            checkUntil = Math.max(0, trace.size() - 5);
        }
        
        for (int i = 0; i < checkUntil; i++) {
            Point trailPoint = trace.get(i);
            
            int dx = px - trailPoint.x;
            int dy = py - trailPoint.y;
            double distance = Math.sqrt(dx * dx + dy * dy);
            
            if (distance < 8) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        
        if (gameOver || !gameStarted) {
            return;
        }
        
        if (key == KeyEvent.VK_W) {
            player1.setDirection(Direction.UP);
        } else if (key == KeyEvent.VK_S) {
            player1.setDirection(Direction.DOWN);
        } else if (key == KeyEvent.VK_A) {
            player1.setDirection(Direction.LEFT);
        } else if (key == KeyEvent.VK_D) {
            player1.setDirection(Direction.RIGHT);
        }
        
        if (key == KeyEvent.VK_UP) {
            player2.setDirection(Direction.UP);
        } else if (key == KeyEvent.VK_DOWN) {
            player2.setDirection(Direction.DOWN);
        } else if (key == KeyEvent.VK_LEFT) {
            player2.setDirection(Direction.LEFT);
        } else if (key == KeyEvent.VK_RIGHT) {
            player2.setDirection(Direction.RIGHT);
        }
    }
    
    @Override
    public void keyReleased(KeyEvent e) {
    }
    
    @Override
    public void keyTyped(KeyEvent e) {
    }
}