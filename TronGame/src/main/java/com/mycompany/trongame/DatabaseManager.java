/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.trongame;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author 12251
 */

public class DatabaseManager {

    private static final String URL = "jdbc:postgresql://localhost:5432/postgres";
    private static final String USER = "postgres";
    private static final String PASSWORD = "123456";

    public DatabaseManager() {
        initDatabase();
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private void initDatabase() {
        String sql = """
            CREATE TABLE IF NOT EXISTS players (
                name VARCHAR(100) PRIMARY KEY,
                wins INTEGER DEFAULT 0
            )
            """;
        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.out.println("Init DB failed: " + e.getMessage());
        }
    }

    public void addWin(String name) {
        String sql = """
            INSERT INTO players (name, wins)
            VALUES (?, 1)
            ON CONFLICT (name)
            DO UPDATE SET wins = players.wins + 1
            """;
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Add win failed: " + e.getMessage());
        }
    }

    public List<PlayerScore> getTop10Players() {
        List<PlayerScore> list = new ArrayList<>();
        String sql = """
            SELECT name, wins
            FROM players
            ORDER BY wins DESC
            LIMIT 10
            """;
        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new PlayerScore(
                        rs.getString("name"),
                        rs.getInt("wins")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Load scores failed: " + e.getMessage());
        }
        return list;
    }
}