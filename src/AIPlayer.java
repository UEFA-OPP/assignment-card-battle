public class AIPlayer extends Player {
    public AIPlayer(String name) { super(name); }
    @Override
    public int chooseCard(Player opponent) {
        if (hand.isEmpty()) return -1;
        for (int i = 0; i < hand.size(); i++) {
            if (hand.get(i).getManaCost() <= this.mana) return i;
        }
        return -1;
    }
}