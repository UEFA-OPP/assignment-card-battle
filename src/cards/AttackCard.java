public class AttackCard extends Card {
    private int damage;

    public AttackCard(String name, int manaCost, int damage, String description, Rarity rarity) {
        super(name, manaCost, description, rarity);
        this.damage = damage;
    }

    public int getDamage() { return damage; }

    @Override
    public void play(Player self, Player opponent) {
        int total = damage + self.getNextAttackBonus();
        opponent.takeDamage(total);
        self.resetAttackBonus();
        System.out.println("🔥 " + self.getName() + " " + name + " ашиглав — " + total + " хохирол!");
    }
}