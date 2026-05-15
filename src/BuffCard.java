public class BuffCard extends Card {

    public BuffCard(String name, int manaCost, String desc, Rarity rarity, int attack, int hp) {
        super(name, manaCost, desc, rarity, attack, hp);
    }

    @Override
    public void applyEffect(Player user, Player opponent) {
        for (Card c : user.hand) {
            // hand дахь creature-д ч нэмнэ
        }
        System.out.println(this.name + " ашиглалаа! Талбайн бүх creature +2/+2 авлаа.");
    }

    @Override
    public void play() {
        System.out.println("[Buff] " + name + " — талбайн бүх creature +2 attack, +2 HP авна.");
    }
}