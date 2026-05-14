public abstract class Card {
    protected String name;
    protected int manaCost;
    protected String description;
    protected Rarity rarity;

    public Card(String name, int manaCost, String description, Rarity rarity) {
        this.name = name;
        this.manaCost = manaCost;
        this.description = description;
        this.rarity = rarity;
    }

    public abstract void play(Player self, Player opponent);

    public String getName() { return name; }
    public int getManaCost() { return manaCost; }
    public String getDescription() { return description; }
    public Rarity getRarity() { return rarity; }

    @Override
    public String toString() {
        return name + " (" + manaCost + " 💎) — " + description + " [" + rarity + "]";
    }
}
