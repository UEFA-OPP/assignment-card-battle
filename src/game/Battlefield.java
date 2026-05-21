package cards;

import players.Player;
import java.util.ArrayList;
import java.util.List;

import cards.CreatureCard;

public class Battlefield {
    private final List<CreatureCard> activeCreatures = new ArrayList<>();

    // Амьтан талбарт дуудах
    public void add(CreatureCard creature) {
        activeCreatures.add(creature);
        System.out.println("🐾 " + creature.getName() + " талбарт гарч ирлээ.");
    }

    // Талбарт байгаа бүх амьтдаар дайсан руу довтлох
    public void attackOpponent(Player opponent) {
        List<CreatureCard> deadCreatures = new ArrayList<>();

        for (CreatureCard creature : activeCreatures) {
            if (creature.getHealth() > 0) {
System.out.println("⚔️ " + creature.getName() + " дайсан руу " + creature.getAttack() + " хохирол учрууллаа.");
                creature.attack(opponent);
            } else {
                deadCreatures.add(creature);
            }
        }
        
        // Үхсэн амьтдыг талбараас хасах
        if (!deadCreatures.isEmpty()) {
            activeCreatures.removeAll(deadCreatures);
            for (CreatureCard dead : deadCreatures) {
                System.out.println("🪦 " + dead.getName() + " устгагдлаа.");
            }
        }
    }

    public List<CreatureCard> getActiveCreatures() {
        return activeCreatures;
    }

    public void clear() {
        activeCreatures.clear();
    }
}