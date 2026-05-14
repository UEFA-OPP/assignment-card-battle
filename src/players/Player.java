import java.util.ArrayList;
import java.util.List;

public abstract class Player {
    protected String name;
    protected int hp;
    protected int maxHp;
    protected int mana;
    protected int maxMana;
    protected Deck deck;
    protected List<Card> hand;
    protected List<CreatureCard> battlefield;
    protected int nextAttackBonus;

    public Player(String name) {
        this.name = name;
        this.hp = 30;
        this.maxHp = 30;
        this.mana = 0;
        this.maxMana = 0;
        this.deck = new Deck();
        this.hand = new ArrayList<>();
        this.battlefield = new ArrayList<>();
        this.nextAttackBonus = 0;
    }

    public Player(String name, Deck deck) {
        this.name = name;
        this.hp = 30;
        this.maxHp = 30;
        this.mana = 3;
        this.maxMana = 3;
        this.deck = deck;
        this.hand = new ArrayList<>();
        this.battlefield = new ArrayList<>();
        this.nextAttackBonus = 0;
        for (int i = 0; i < 5; i++) drawCard();
    }

    public void drawCard() {
        if (hand.size() >= 7) return;
        Card c = deck.draw();
        if (c != null) hand.add(c);
    }

    public void addCardToHand(Card card) {
        hand.add(card);
    }

    public void playCard(int index, Player opponent) {
        Card card = hand.get(index);
        if (mana < card.getManaCost()) {
            throw new InsufficientManaException(
                    "Мана хүрэлцэхгүй — шаардлагатай: " + card.getManaCost() + "💎, байгаа: " + mana + "💎"
            );
        }
        mana -= card.getManaCost();
        card.play(this, opponent);
        hand.remove(index);
    }

    public void startTurn() {
        if (maxMana < 10) maxMana++;
        mana = maxMana;
        drawCard();
    }

    public void startTurn(int manaAmount) {
        this.mana = manaAmount;
        this.maxMana = manaAmount;
        drawCard();
    }

    public boolean spendMana(int amount) {
        if (mana < amount) return false;
        mana -= amount;
        return true;
    }

    public void takeDamage(int amount) {
        if (amount < 0) throw new IllegalArgumentException("Хохирол сөрөг байж болохгүй");
        hp = Math.max(0, hp - amount);
    }

    public void heal(int amount) {
        hp = Math.min(maxHp, hp + amount);
    }

    public void endTurn() {
        List<CreatureCard> dead = new ArrayList<>();
        for (CreatureCard c : battlefield) {
            c.attackTarget(this);
            if (c.isDead()) dead.add(c);
        }
        battlefield.removeAll(dead);
    }

    public void addAttackBuff(int amount) { nextAttackBonus += amount; }
    public void resetAttackBonus() { nextAttackBonus = 0; }
    public int getNextAttackBonus() { return nextAttackBonus; }

    public boolean isAlive() { return hp > 0; }
    public String getName() { return name; }
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public int getMana() { return mana; }
    public int getMaxMana() { return maxMana; }
    public List<Card> getHand() { return hand; }
    public List<CreatureCard> getBattlefield() { return battlefield; }

    public abstract int chooseCard(Player opponent);
}