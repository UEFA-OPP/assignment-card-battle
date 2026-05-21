package players;

import cards.Card;
import cards.HealCard;

public class AIPlayer extends Player {

    public AIPlayer(String name, game.Deck deck) {
        super(name, deck);
    }

    @Override
    public int chooseCard(Player opponent) {
        if (this.hp <= 20 && !this.hasUsedSkill() && this.mana >= 3) {
            return -3; 
        }
        if (hand.isEmpty()) return -1;

        if (this.hp < 10) {
            for (int i = 0; i < hand.size(); i++) {
                if (hand.get(i) instanceof HealCard && this.mana >= hand.get(i).getManaCost()) {
                    return i;
                }
            }
        }

        for (int i = 0; i < hand.size(); i++) {
            Card c = hand.get(i);
            if (this.mana >= c.getManaCost()) {
                return i; 
            }
        }

        return -1; 
    }


    @Override
    public void useUniqueSkill(Player opponent) {
        opponent.takeDamage(3);
        this.heal(3);
        System.out.println("🌌 [SKILL] Сүүдэрт дайчин 'Сүүдрийн Залгиур' ашиглалаа! (Чамаас 3 HP сорж, өөрийгөө 3-аар эдгээв)");
    }
}