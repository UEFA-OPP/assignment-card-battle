public class AIPlayer extends Player {

    public AIPlayer(String name) {
        super(name);
    }

    public AIPlayer(String name, Deck deck) {
        super(name, deck);
    }

    @Override
    public int chooseCard(Player opponent) {
        if (hand.isEmpty()) return -1;

        if (hp <= 15) {
            for (int i = 0; i < hand.size(); i++) {
                if (hand.get(i) instanceof HealCard && mana >= hand.get(i).getManaCost()) {
                    return i;
                }
            }
        }

        int bestIdx = -1;
        int bestDmg = 0;
        for (int i = 0; i < hand.size(); i++) {
            Card c = hand.get(i);
            if (c instanceof AttackCard ac && mana >= c.getManaCost()) {
                if (ac.getDamage() > bestDmg) {
                    bestDmg = ac.getDamage();
                    bestIdx = i;
                }
            }
        }
        if (bestIdx != -1) return bestIdx;

        for (int i = 0; i < hand.size(); i++) {
            if (mana >= hand.get(i).getManaCost()) return i;
        }

        return -1;
    }
}