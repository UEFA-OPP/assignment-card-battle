package cards;

import players.Player;

public class AttackCard extends Card {
    private final int damage;

    public AttackCard(String name, int manaCost, String description, Rarity rarity, int damage) {
        super(name, manaCost, description, rarity);
        this.damage = damage;
    }

    @Override
    public void play(Player self, Player opponent) {
        // Тоглогч дээрх нэмэлт attack бонус байна уу шалгаад нэмэх
        int finalDamage = this.damage + self.getNextAttackBonus();
        opponent.takeDamage(finalDamage);
        
        // Бонус ашиглагдсан тул буцаагаад 0 болгоно
        self.clearAttackBonus();
    }
}