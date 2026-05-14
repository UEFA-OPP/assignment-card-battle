
import players.Player;

public class HealCard extends Card {
    private int healAmount;

    public HealCard(String name, int manaCost, Rarity rarity, String description, int healAmount) {
        super(name, manaCost, rarity, description);
        this.healAmount = healAmount;
    }

    @Override
    public void play(Player user, Player target) {
        user.heal(this.healAmount);
        System.out.println("💚 " + user.getName() + " [" + getName() + "] картыг ашиглаж, өөрийгөө " + healAmount + " HP-ээр эмчиллээ!");
    }
}