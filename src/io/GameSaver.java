package io;

import game.Game;
import game.Turn;
import players.Player;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.util.List;

public class GameSaver {
    private static final String SAVE_FILE = "gamesave.txt";

    public void saveGame(Game game, Player p1, Player p2, List<Turn> turnHistory) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(SAVE_FILE))) {
            // 1. Тоглогчдын үндсэн мэдээллийг хадгалах
            writer.println("=== PLAYER 1 ===");
            writer.println(p1.getName() + "," + p1.getHp() + "," + p1.getMana() + "," + p1.getMaxMana());
            
            writer.println("=== PLAYER 2 ===");
            writer.println(p2.getName() + "," + p2.getHp() + "," + p2.getMana() + "," + p2.getMaxMana());
            
            // 2. Ээлжийн түүхийг хадгалах
            writer.println("=== TURN HISTORY ===");
            for (Turn turn : turnHistory) {
                writer.println(turn.getTurnNumber() + ";" + 
                               turn.getPlayerName() + ";" + 
                               turn.getActionTaken() + ";" + 
                               turn.getPlayerHp() + ";" + 
                               turn.getOpponentHp());
            }
            
            System.out.println("💾 Тоглоомын төлөв амжилттай хадгалагдлаа: " + SAVE_FILE);
            
        } catch (IOException e) {
            System.err.println("❌ Тоглоомыг хадгалахад алдаа гарлаа: " + e.getMessage());
        }
    }
}