package players;

import cards.Card;
import java.util.ArrayList;
import java.util.List;

public abstract class Player {
    private String name;
    private int hp = 30;
    private int mana = 1;
    private int maxMana = 1;
    private List<Card> hand = new ArrayList<>();

    public Player(String name) {
        this.name = name;
    }

    public String getName() { return name; }
    public int getHp() { return hp; }
    public int getMana() { return mana; }
    public int getMaxMana() { return maxMana; }
    public List<Card> getHand() { return hand; }

    public void takeDamage(int damage) {
        this.hp = Math.max(0, this.hp - damage);
    }

    public void heal(int amount) {
        this.hp = Math.min(30, this.hp + amount);
    }

    public void useMana(int amount) {
        this.mana -= amount;
    }

    public void addManaBonus(int amount) {
        this.mana = Math.min(10, this.mana + amount);
    }

    public void startTurn() {
        this.maxMana = Math.min(10, this.maxMana + 1);
        this.mana = this.maxMana;
    }
}