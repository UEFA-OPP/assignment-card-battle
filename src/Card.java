public abstract class Card {
    protected String name;
    protected int manaCost;
    protected String description;
    protected Rarity rarity;
    protected int attack;
    protected int hp;

    public Card(String name, int manaCost, String description, Rarity rarity, int attack, int hp) {
        this.name = name;
        this.manaCost = manaCost;
        this.description = description;
        this.rarity = rarity;
        this.attack = attack;
        this.hp = hp;
    }

    public String getName() { return name; }
    public int getManaCost() { return manaCost; }
    public String getDescription() { return description; }
    public Rarity getRarity() { return rarity; }

    public abstract void applyEffect(Player owner, Player opponent);
    public abstract void play();  // ← ЭНЭ МӨРИЙГ НЭМЭХ
}