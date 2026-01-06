/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.trongame;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author 12251
 */
public class Player {
    
    private int x;
    private int y;
    public Color color;
    public String name;
    private Direction direction;
    private List<Point> trace;
    private static final int SPEED = 5;
    private static final int SIZE = 10;
    private static final int TRACE_WIDTH = 3;
    
    public Player(int x, int y, Color color, String name) {
        this.x = x;
        this.y = y;
        this.color = color;
        this.name = name;
        this.direction = null;
        this.trace = new ArrayList<>();
        trace.add(new Point(x, y));
    }
    
    public void setDirection(Direction newDirection) {
        if (direction == Direction.UP && newDirection == Direction.DOWN) return;
        if (direction == Direction.DOWN && newDirection == Direction.UP) return;
        if (direction == Direction.LEFT && newDirection == Direction.RIGHT) return;
        if (direction == Direction.RIGHT && newDirection == Direction.LEFT) return;
        
        this.direction = newDirection;
    }
    
    public void move() {
        trace.add(new Point(x, y));
        
        switch (direction) {
            case UP:
                y -= SPEED;
                break;
            case DOWN:
                y += SPEED;
                break;
            case LEFT:
                x -= SPEED;
                break;
            case RIGHT:
                x += SPEED;
                break;
        }
    }
    
    public void drawTrace(Graphics g) {
        if (trace.size() < 2) return; 
        
        Graphics2D g2d = (Graphics2D) g;
        g2d.setStroke(new BasicStroke(TRACE_WIDTH));
        g2d.setColor(color);
        
        for (int i = 0; i < trace.size() - 1; i++) {
            Point p1 = trace.get(i);
            Point p2 = trace.get(i + 1);
            g2d.drawLine(p1.x, p1.y, p2.x, p2.y);
        }
        
        g2d.setStroke(new BasicStroke(1));
    }
    
    public void draw(Graphics g) {
        g.setColor(color);
        g.fillRect(x - SIZE/2, y - SIZE/2, SIZE, SIZE);
    }
    
    public int getX() {
        return x;
    }
    
    public int getY() {
        return y;
    }
    
    public String getName() {
        return name;
    }

    public List<Point> getTrace() {
        return trace;
    }
}