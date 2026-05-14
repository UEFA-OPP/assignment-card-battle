package cards;

import players.Player;

public class BuffCard extends Card {
    private int manaBuff;

    public BuffCard(String name, int manaCost, Rarity rarity, String description, int manaBuff) {
        super(name, manaCost, rarity, description);
        this.manaBuff = manaBuff;
    }

    @Override
    public void play(Player user, Player target) {
        user.addManaBonus(this.manaBuff);
        System.out.println("✨ " + user.getName() + " [" + getName() + "] картыг ашиглаж, одоогийн манагаа " + manaBuff + "-аар нэмлээ!");
    }
}