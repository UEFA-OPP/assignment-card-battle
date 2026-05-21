package players;

import game.Deck;
import io.InputReader; // Энд зөв import хийнэ

public class HumanPlayer extends Player {
    private final InputReader inputReader = new InputReader();

    // game.Deck биш зүгээр л Deck deck болгоно
    public HumanPlayer(String name, Deck deck) {
        super(name, deck);
    }

    @Override
    public int chooseCard(Player opponent) {
        String prompt = "Карт сонгох (0-" + (hand.size() - 1) + ") | Чадвар (-3) | Ээлж дуусгах (-1) | Хадгалах (-2): ";
        return inputReader.readInt(prompt, -3, hand.size() - 1);
    }

    @Override
    public void useUniqueSkill(Player opponent) {
        this.heal(4);
        this.drawCard();
        System.out.println("🧠 [SKILL] Гүн ухаантан 'Төгс Эргэцүүлэл' ашиглалаа! (+4 HP нөхөж, 1 карт татлаа)");
    }
}