import java.util.ArrayList;

public abstract class Player {
    protected String name;
    public int hp = 30;
    public int mana = 1;
    public int maxMana = 1;
    public ArrayList<Card> hand = new ArrayList<>();

    public Player(String name) { this.name = name; }
    public String getName() { return name; }
    public boolean isAlive() { return hp > 0; }
    public ArrayList<Card> getHand() { return hand; }

    public void playCard(int index, Player opponent) {
        if (index >= 0 && index < hand.size()) {
            Card card = hand.get(index);
            card.applyEffect(this, opponent);
            hand.remove(index);
        }
    }
    public abstract int chooseCard(Player opponent);
}