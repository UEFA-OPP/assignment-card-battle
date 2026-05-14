public class CreatureCard extends Card {
    private int health;
    private int attackPower;

    public CreatureCard(String name, int manaCost, int attackPower, int health, String description, Rarity rarity) {
        super(name, manaCost, description, rarity);
        this.health = health;
        this.attackPower = attackPower;
    }

    public int getHealth() { return health; }
    public int getAttackPower() { return attackPower; }

    @Override
    public void play(Player self, Player opponent) {
        self.getBattlefield().add(this);
        System.out.println("🐉 " + name + " талбарт гарлаа! [" + attackPower + " дайралт / " + health + " HP]");
    }

    public void attackTarget(Player opponent) {
        opponent.takeDamage(attackPower);
        System.out.println("🐉 " + name + " дайрлаа — " + attackPower + " хохирол!");
    }

    public void takeDamage(int amount) {
        health -= amount;
    }

    public boolean isDead() { return health <= 0; }
}