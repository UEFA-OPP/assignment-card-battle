public class HealCard extends Card {
    private int healAmount;

    public HealCard(String name, int manaCost, int healAmount, String description, Rarity rarity) {
        super(name, manaCost, description, rarity);
        this.healAmount = healAmount;
    }

    public int getHealAmount() { return healAmount; }

    @Override
    public void play(Player self, Player opponent) {
        self.heal(healAmount);
        System.out.println("💚 " + self.getName() + " " + name + " ашиглав — " + healAmount + " HP эдгэрлээ!");
    }
}