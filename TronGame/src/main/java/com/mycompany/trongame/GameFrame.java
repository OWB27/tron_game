/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package com.mycompany.trongame;
import javax.swing.*;
/**
 *
 * @author 12251
 */
public class GameFrame extends JFrame {
    
    private GamePanel gamePanel;
    
    public GameFrame() {
        setTitle("Tron");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        gamePanel = new GamePanel();
        add(gamePanel);
        createMenuBar();
        pack();
        setVisible(true);
    }
    
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu gameMenu = new JMenu("Menu");
        
        JMenuItem restartItem = new JMenuItem("Restart Game");
        restartItem.addActionListener(e -> gamePanel.restart());
        
        JMenuItem highScoreItem = new JMenuItem("High Scores");
        highScoreItem.addActionListener(e -> gamePanel.showHighScores());

        gameMenu.add(restartItem);
        gameMenu.add(highScoreItem);
        gameMenu.addSeparator();
        
        menuBar.add(gameMenu);
        setJMenuBar(menuBar);
    }
}
