package game;

import cards.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Deck {
    private List<Card> cards = new ArrayList<>();

    public Deck() {
        // Багшийн шаардсан Core түвшний 3 төрлийн картуудыг тавцанд нэмэх
        cards.add(new AttackCard("Галт Бөмбөг", 3, Rarity.RARE, "Дайсанд 6 хохирол учруулна", 6));
        cards.add(new AttackCard("Илдний Зүсэлт", 1, Rarity.COMMON, "Дайсанд 2 хохирол учруулна", 2));
        cards.add(new AttackCard("Тэнгэрийн Ташуур", 5, Rarity.LEGENDARY, "Дайсанд 10 хохирол учруулна", 10));
        cards.add(new HealCard("Рашаан уух", 2, Rarity.COMMON, "Өөрийгөө 5 HP-ээр эмчилнэ", 5));
        cards.add(new HealCard("Ариун Гэрэл", 4, Rarity.RARE, "Өөрийгөө 9 HP-ээр эмчилнэ", 9));
        cards.add(new BuffCard("Кофены Хүч", 2, Rarity.RARE, "Манаг 3-аар нэмэгдүүлнэ", 3));
        cards.add(new AttackCard("Аянгын Цохилт", 2, Rarity.COMMON, "Дайсанд 4 хохирол учруулна", 4));
        cards.add(new HealCard("Нүүдэлчний Ерөөл", 1, Rarity.COMMON, "Өөрийгөө 3 HP-ээр эмчилнэ", 3));

        shuffle();
    }

    public void shuffle() {
        Collections.shuffle(cards);
    }

    public Card draw() {
        if (cards.isEmpty()) return null;
        return cards.remove(0);
    }
}