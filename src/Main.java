import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("╔════════════════════════════╗");
        System.out.println("║   ⚔️  CARD BATTLE  ⚔️       ║");
        System.out.println("╚════════════════════════════╝");

        Scanner sc = new Scanner(System.in);
        System.out.print("Таны нэрийг оруулна уу: ");
        String playerName = sc.nextLine().trim();

        List<Card> cards1 = buildDeck();
        List<Card> cards2 = buildDeck();

        Deck deck1 = new Deck(cards1);
        Deck deck2 = new Deck(cards2);
        deck1.shuffle();
        deck2.shuffle();

        HumanPlayer human = new HumanPlayer(playerName, deck1);
        AIPlayer ai = new AIPlayer("🤖 AI Дайсан", deck2);

        Game game = new Game(human, ai);
        game.start();
    }

    private static List<Card> buildDeck() {
        List<Card> deck = new ArrayList<>();
        deck.add(new AttackCard("Blazing Fireball", 3, 6, "Galiin bombog - 6 hokhorol", Rarity.RARE));
        deck.add(new AttackCard("Lightning Bolt", 2, 4, "Ayanga tsohilt - 4 hokhorol", Rarity.COMMON));
        deck.add(new AttackCard("Death Strike", 7, 10, "Ukhliin tsohilt - 10 hokhorol", Rarity.LEGENDARY));
        deck.add(new AttackCard("Quick Slash", 1, 2, "Hurdan zugselt - 2 hokhorol", Rarity.COMMON));
        deck.add(new AttackCard("Tidal Wave", 4, 7, "Dalaiin davalga - 7 hokhorol", Rarity.RARE));
        deck.add(new HealCard("Morning Dew", 2, 5, "Oglooni shuuder - 5 HP", Rarity.COMMON));
        deck.add(new HealCard("Nature's Embrace", 4, 10, "Baigaliin teverelt - 10 HP", Rarity.RARE));
        deck.add(new HealCard("Divine Light", 6, 15, "Ariun gerel - 15 HP", Rarity.LEGENDARY));
        deck.add(new BuffCard("Sharpened Blade", 1, 2, "+2 damage next attack", Rarity.COMMON));
        deck.add(new BuffCard("Power Surge", 3, 5, "+5 damage next attack", Rarity.RARE));
        deck.add(new CreatureCard("Goblin Wolf", 2, 2, 2, "Hurdan chono", Rarity.COMMON));
        deck.add(new CreatureCard("Ancient Dragon", 8, 8, 8, "Domogт luu", Rarity.LEGENDARY));
        deck.add(new AttackCard("Frost Arrow", 2, 3, "Mosnii sum - 3 hokhorol", Rarity.COMMON));
        deck.add(new AttackCard("Meteor", 5, 8, "Solir - 8 hokhorol", Rarity.RARE));
        deck.add(new HealCard("Lucky Clover", 1, 3, "Aziin servee - 3 HP", Rarity.COMMON));
        deck.add(new BuffCard("Lion's Roar", 2, 3, "+3 damage next attack", Rarity.COMMON));
        deck.add(new AttackCard("Tornado", 4, 6, "Har salhi - 6 hokhorol", Rarity.RARE));
        deck.add(new CreatureCard("Storm Eagle", 3, 4, 3, "Ayangiin burgud", Rarity.RARE));
        deck.add(new AttackCard("Trident Strike", 3, 5, "Gurvaljin tsohilt - 5 hokhorol", Rarity.COMMON));
        deck.add(new HealCard("Crystal Mend", 3, 7, "Boloriin zasal - 7 HP", Rarity.RARE));
        return deck;
    }
}