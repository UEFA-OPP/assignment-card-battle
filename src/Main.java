import cards.*;
import game.*;
import java.util.ArrayList;
import java.util.List;
import players.*;

public class Main {
    public static void main(String[] args) {
        // 1. Тест картнуудын сан үүсгэх
        List<Card> cardPool1 = new ArrayList<>();
        List<Card> cardPool2 = new ArrayList<>();

        // Хүн тоглогчийн (Гүн ухаантан) картнууд (Нийт 25 карт)
        for (int i = 0; i < 5; i++) {
            cardPool1.add(new AttackCard("🔥 Blazing Fireball", 3, "Дайсан руу галт бөмбөг илгээнэ — 5 хохирол", Rarity.COMMON, 5));
            cardPool1.add(new AttackCard("⚡ Lightning Spark", 2, "Оюун санааны гялбаа — 3 хохирол", Rarity.COMMON, 3));
            cardPool1.add(new HealCard("🍀 Morning Dew", 2, "Өглөөний шүүдэр — сэтгэлийг тайтгаруулж, 5 HP нөхнө", Rarity.RARE, 5));
            cardPool1.add(new BuffCard("⚔️ Sharpened Blade", 1, "Хурц илд — дараагийн довтолгоо +3", Rarity.COMMON, 3));
            
            if (i < 3) {
                cardPool1.add(new CreatureCard("🐺 Goblin Wolf", 3, "Талбарт үлдэж ээлж бүр 2 хохирол өгнө", Rarity.COMMON, 2, 2));
            } else {
                cardPool1.add(new CreatureCard("🧠 Absolute Reason", 5, "Төгс Оюун Ухаан — Бүхнийг няцааж ээлж бүр 5 довтолно", Rarity.LEGENDARY, 5, 5));
            }
        }
        
        // AI тоглогчийн (Сүүдэрт дайчин) картнууд (Нийт 25 карт)
        for (int i = 0; i < 5; i++) {
            cardPool2.add(new AttackCard("🔥 Blazing Fireball", 3, "Дайсан руу галт бөмбөг илгээнэ — 5 хохирол", Rarity.COMMON, 5));
            cardPool2.add(new AttackCard("⚡ Lightning Spark", 2, "Оюун санааны гялбаа — 3 хохирол", Rarity.COMMON, 3));
            cardPool2.add(new HealCard("🍀 Morning Dew", 2, "Өглөөний шүүдэр — сэтгэлийг тайтгаруулж, 5 HP нөхнө", Rarity.RARE, 5));
            cardPool2.add(new BuffCard("⚔️ Sharpened Blade", 1, "Хурц илд — дараагийн довтолгоо +3", Rarity.COMMON, 3));
            cardPool2.add(new CreatureCard("🐲 Ancient Dragon", 5, "Домогт луу — ээлж бүр 4 довтолгоо", Rarity.LEGENDARY, 5, 4));
        }

        // 2. Дек үүсгэж холих
        Deck humanDeck = new Deck(cardPool1);
        Deck aiDeck = new Deck(cardPool2);
        humanDeck.shuffle();
        aiDeck.shuffle();

        // 3. Тоглогчдыг үүсгэх
        Player human = new HumanPlayer("Гүн ухаантан", humanDeck);
        Player ai = new AIPlayer("Сүүдэрт дайчин", aiDeck);

        // 4. Тоглогчийг эхлүүлэх
        Game cardGame = new Game(human, ai);
        cardGame.start();
    }
}