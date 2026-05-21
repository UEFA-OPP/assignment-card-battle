package io;

import game.Game;
import players.Player;

public class ConsoleRenderer {

    public void render(Game game, Player active, Player opponent) {
        // 1. Дайсны мэдээлэл хэвлэх
        System.out.println("[Дайсан] " + opponent.getName());
        System.out.printf("HP:   [%-10s] %d/%d\n", getHpBar(opponent.getHp()), opponent.getHp(), 30);
        System.out.printf("Мана: [%-10s] %d/%d\n", getManaBar(opponent.getMana(), opponent.getMaxMana()), opponent.getMana(), opponent.getMaxMana());
        
        // Дайсны амьтад
        System.out.print("Дайсны амьтад: ");
        if (opponent.getBattlefield().isEmpty()) {
            System.out.println("[Хоосон]");
        } else {
            for (cards.CreatureCard c : opponent.getBattlefield()) {
                System.out.print("[" + c.getName() + " ⚔️" + c.getAttack() + "/❤️" + c.getHealth() + "] ");
            }
            System.out.println();
        }

        System.out.println("\n                 --- ТУЛААНЫ ТАЛБАР ---                 \n");

        // Чиний амьтад
        System.out.print("Чиний амьтад: ");
        if (active.getBattlefield().isEmpty()) {
            System.out.println("[Хоосон]");
        } else {
            for (cards.CreatureCard c : active.getBattlefield()) {
                System.out.print("[" + c.getName() + " ⚔️" + c.getAttack() + "/❤️" + c.getHealth() + "] ");
            }
            System.out.println();
        }

        // 2. Идэвхтэй тоглогчийн мэдээлэл хэвлэх
        System.out.println("\n[Чи (Идэвхтэй)] " + active.getName());
        System.out.printf("HP:   [%-10s] %d/%d\n", getHpBar(active.getHp()), active.getHp(), 30);
        System.out.printf("Мана: [%-10s] %d/%d\n", getManaBar(active.getMana(), active.getMaxMana()), active.getMana(), active.getMaxMana());

        // 3. Гар дээрх картуудыг жагсааж хэвлэх
        System.out.println("\nГар дээрх картууд:");
        for (int i = 0; i < active.getHand().size(); i++) {
            cards.Card card = active.getHand().get(i);
            System.out.printf("  [%d] %s (%d Мана) — %s [%s]\n", 
                i, card.getName(), card.getManaCost(), card.getDescription(), card.getRarity());
        }
        System.out.println("----------------------------------------------------------------------");
    }

    private String getHpBar(int hp) {
        int bars = Math.max(0, (hp + 2) / 3); 
        return "██████████".substring(0, Math.min(10, bars)) + "░░░░░░░░░░".substring(0, 10 - Math.min(10, bars));
    }

    private String getManaBar(int mana, int maxMana) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < mana; i++) sb.append("◆");
        for (int i = mana; i < maxMana; i++) sb.append("◇");
        return sb.toString();
    }
public void showAnnouncement(String message) {
        System.out.println("\n✨ " + message);
    }

    public void showError(String error) {
        System.out.println("\n❌ Алдаа: " + error);
    }
}