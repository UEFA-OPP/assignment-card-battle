package cards;

import players.Player;

public class CreatureCard extends Card {
    private int attack;
    private int health;

    public CreatureCard(String name, int manaCost, String description, Rarity rarity, int attack, int health) {
        super(name, manaCost, description, rarity);
        this.attack = attack;
        this.health = health;
    }

    @Override
    public void play(Player owner, Player opponent) {
        // ХАМГИЙН ЧУХАЛ: Карт тоглогдох үед тоглогчийн талбар руу өөрийгөө (this) нэмнэ
        owner.getBattlefield().add(this);
        System.out.println("🃏 [DEBUG] " + getName() + " тулааны талбарт гарлаа!");
    }

    public void attack(Player opponent) {
        opponent.takeDamage(this.attack);
    }

    // ШИНЭ: BuffCard ажиллахад хэрэгтэй setter функц
    public void setAttack(int attack) {
        if (attack < 0) this.attack = 0;
        else this.attack = attack;
    }

    public int getAttack() {
        return attack;
    }

    public int getHealth() {
        return health;
    }
}