public class BuffCard extends Card {
    private int buffAmount;

    public BuffCard(String name, int manaCost, int buffAmount, String description, Rarity rarity) {
        super(name, manaCost, description, rarity);
        this.buffAmount = buffAmount;
    }

    @Override
    public void play(Player self, Player opponent) {
        self.addAttackBuff(buffAmount);
        System.out.println("⚡ " + self.getName() + " " + name + " идэвхжлаа — дараагийн attack +" + buffAmount + " хүч авна!");
    }
}