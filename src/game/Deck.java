package game;

import cards.Card;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Deck {
    private final List<Card> cards;

    public Deck(List<Card> initialCards) {
        // Түншлэлийг хадгалж, шинэ жагсаалт руу хуулж авна (Encapsulation)
        this.cards = new ArrayList<>(initialCards);
    }

    public void shuffle() {
        Collections.shuffle(this.cards);
    }

    public Card draw() {
        if (isEmpty()) {
            return null; // Эсвэл fatigue damage логик суулгаж болно
        }
        return cards.remove(cards.size() - 1);
    }

    public int size() { return cards.size(); }
    public boolean isEmpty() { return cards.isEmpty(); }
}