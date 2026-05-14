package cards;

import players.Player;

public abstract class Card {
    private String name;
    private int manaCost;
    private Rarity rarity;
    private String description;

    public Card(String name, int manaCost, Rarity rarity, String description) {
        this.name = name;
        this.manaCost = manaCost;
        this.rarity = rarity;
        this.description = description;
    }

    public String getName() { return name; }
    public int getManaCost() { return manaCost; }
    public Rarity getRarity() { return rarity; }
    public String getDescription() { return description; }

    // Polymorphism-ийн гол суурь. Үүнийг доод классууд өөр өөрийнхөөрөө override хийнэ.
    public abstract void play(Player user, Player target);
}