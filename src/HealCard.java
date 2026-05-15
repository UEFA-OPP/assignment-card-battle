public class HealCard extends Card {
    private int healAmount;

    public HealCard(String name, int manaCost, String desc, Rarity rarity, int attack, int hp) {
        super(name, manaCost, desc, rarity, attack, hp);
        this.healAmount = hp;
    }

    @Override
    public void applyEffect(Player user, Player opponent) {
        user.hp += this.healAmount;
        System.out.println(this.name + " ашиглалаа! " + healAmount + " HP нөхлөө.");
    }

    @Override
    public void play() {
        System.out.println("[Heal] " + name + " — " + healAmount + " HP нөхнө.");
    }
}