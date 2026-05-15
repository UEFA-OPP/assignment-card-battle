public class AttackCard extends Card {

    public AttackCard(String name, int manaCost, String description, Rarity rarity, int attack, int hp) {
        super(name, manaCost, description, rarity, attack, hp);
    }

    @Override
    public void applyEffect(Player owner, Player opponent) {
        opponent.hp -= this.attack;
        System.out.println(this.name + " ашиглалаа! Дайсанд " + this.attack + " хохирол учрууллаа.");
    }

    @Override
    public void play() {
        System.out.println("[Attack] " + name + " — " + attack + " хохирол учруулна.");
    }
}