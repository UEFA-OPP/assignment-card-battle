import java.util.Collections;
import java.util.Stack;

public class Deck {
    private Stack<Card> cards = new Stack<>();

    public Deck() {
        for (int i = 0; i < 4; i++) cards.push(new CreatureCard("Orc",    2, "Common creature",    Rarity.COMMON,    2, 5));
        for (int i = 0; i < 3; i++) cards.push(new CreatureCard("Knight", 3, "Rare creature",      Rarity.RARE,      4, 10));
        for (int i = 0; i < 2; i++) cards.push(new CreatureCard("Dragon", 7, "Legendary creature", Rarity.LEGENDARY, 5, 15));

        for (int i = 0; i < 3; i++) cards.push(new AttackCard("sword",    2, "Weapon spell", Rarity.COMMON, 5,  0));
        for (int i = 0; i < 2; i++) cards.push(new AttackCard("fireball", 3, "Fire spell",   Rarity.RARE,   10, 0));
        for (int i = 0; i < 2; i++) cards.push(new AttackCard("axe",      4, "Weapon spell", Rarity.RARE,   8,  0));
        for (int i = 0; i < 3; i++) cards.push(new HealCard("apple",  1, "Heal spell", Rarity.COMMON, 0, 5));
        for (int i = 0; i < 2; i++) cards.push(new HealCard("potion", 2, "Heal spell", Rarity.RARE,   0, 10));

        Collections.shuffle(cards);
    }

    public Card draw() {
        return cards.isEmpty() ? null : cards.pop();
    }

    public boolean isEmpty() {
        return cards.isEmpty();
    }

    public void shuffle() {
        Collections.shuffle(cards);
    }

    public Stack<Card> getCards() {
        return cards;
    }
}