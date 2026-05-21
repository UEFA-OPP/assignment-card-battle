package cards;

import players.Player;

public class HealCard extends Card {
    private final int healAmount;

    public HealCard(String name, int manaCost, String description, Rarity rarity, int healAmount) {
        super(name, manaCost, description, rarity);
        this.healAmount = healAmount;
    }

    @Override
    public void play(Player self, Player opponent) {
        self.heal(healAmount);
    }
}