package game;

import cards.Card;
import players.*;
import java.util.Scanner;

public class Game {
    private HumanPlayer player;
    private AIPlayer ai;
    private Deck playerDeck;
    private Deck aiDeck;
    private Scanner scanner = new Scanner(System.in);

    public Game() {
        player = new HumanPlayer("Оюутан");
        ai = new AIPlayer("Систем (AI)");
        playerDeck = new Deck();
        aiDeck = new Deck();
    }

    public void start() {
        // Эхний 3 картыг гарт тараах
        for (int i = 0; i < 3; i++) {
            player.getHand().add(playerDeck.draw());
            ai.getHand().add(aiDeck.draw());
        }

        // Үндсэн Game Loop
        while (player.getHp() > 0 && ai.getHp() > 0) {
            playerTurn();
            if (ai.getHp() <= 0) break;
            aiTurn();
        }

        System.out.println("\n=========================================");
        if (player.getHp() > 0) {
            System.out.println("🏆 БАЯР ХҮРГЭЕ! ТА ЯЛЛАА! 🏆");
        } else {
            System.out.println("💀 ТУЛААНД ЯЛАГДЛАА. ДАХИН ТУРШИЖ ҮЗЭЭРЭЙ! 💀");
        }
        System.out.println("=========================================");
    }

    private void renderUI() {
        System.out.println("\n-----------------------------------------");
        System.out.println("🤖 " + ai.getName() + " HP: " + ai.getHp() + "/30");
        System.out.println("-----------------------------------------");
        System.out.println("❤️ Таны HP: " + player.getHp() + "/30 | 🔮 Мана: " + player.getMana() + "/" + player.getMaxMana());
        System.out.println("🃏 Таны гарт байгаа картууд:");
        for (int i = 0; i < player.getHand().size(); i++) {
            Card c = player.getHand().get(i);
            System.out.println("[" + i + "] " + c.getName() + " (Мана: " + c.getManaCost() + ") - " + c.getDescription());
        }
        System.out.println("[E] Ээлж дуусгах");
        System.out.println("-----------------------------------------");
    }

    private void playerTurn() {
        player.startTurn();
        Card drawn = playerDeck.draw();
        if (drawn != null && player.getHand().size() < 5) player.getHand().add(drawn);

        while (true) {
            renderUI();
            System.out.print("Карт сонгож тоглох дугаар оруулна уу: ");
            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("E")) {
                break;
            }

            try {
                int index = Integer.parseInt(input);
                if (index < 0 || index >= player.getHand().size()) {
                    System.out.println("❌ Буруу дугаар орууллаа!");
                    continue;
                }
                Card cardToPlay = player.getHand().get(index);

                // Мана хүрэлцэж буйг шалгах (Exception орлуулагч энгийн шалгалт)
                if (cardToPlay.getManaCost() > player.getMana()) {
                    System.out.println("🔮 Мана хүрэлцэхгүй байна!");
                    continue;
                }

                player.useMana(cardToPlay.getManaCost());
                player.getHand().remove(index);
                cardToPlay.play(player, ai);

                if (ai.getHp() <= 0) break;

            } catch (NumberFormatException e) {
                System.out.println("❌ Зөвхөн тоо оруулна уу!");
            }
        }
    }

    private void aiTurn() {
        System.out.println("\n🤖 СИСТЕМИЙН ЭЭЛЖ...");
        ai.startTurn();
        Card drawn = aiDeck.draw();
        if (drawn != null && ai.getHand().size() < 5) ai.getHand().add(drawn);

        // Санамсаргүй эсвэл хамгийн эхний таарсан картыг тоглох AI стратеги
        for (int i = 0; i < ai.getHand().size(); i++) {
            Card c = ai.getHand().get(i);
            if (c.getManaCost() <= ai.getMana()) {
                ai.useMana(c.getManaCost());
                ai.getHand().remove(i);
                c.play(ai, player);
                break;
            }
        }
        System.out.println("🤖 Систем ээлжээ дуусгалаа.");
    }
}