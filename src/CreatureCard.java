public class CreatureCard extends Card {
    public CreatureCard(String name, int manaCost, String description, Rarity rarity, int attack, int hp) {
        super(name, manaCost, description, rarity, attack, hp);
    }

    @Override
    public void applyEffect(Player owner, Player opponent) {
        // Creature картууд талбар дээр тоглодог тул эффект нь энд хоосон байж болно
    }

    @Override
    public void play() {
        System.out.println("[Creature] " + name + " — " + attack + " attack, " + hp + " HP.");
    }
}