package players;

import cards.Card;
import cards.CreatureCard;
import game.Deck;
import java.util.ArrayList;
import java.util.List;

public abstract class Player {
    protected String name;
    protected int hp = 30;
    protected int maxHp = 30;
    protected int mana = 3;
    protected int maxMana = 3;
    protected Deck deck;
    protected List<Card> hand = new ArrayList<>();
    protected List<CreatureCard> battlefield = new ArrayList<>(); 
    protected int nextAttackBonus = 0;
    
    // ШИНЭ: Чадвар ашигласан эсэхийг хянах флэг (Класс дотор зөв байрлалд)
    protected boolean hasUsedSkill = false; 

    public Player(String name, Deck deck) {
        this.name = name;
        this.deck = deck;
        // Анхны 5 картыг татна
        for (int i = 0; i < 5; i++) {
            drawCard();
        }
    }

    public void drawCard() {
        if (hand.size() < 7 && !deck.isEmpty()) {
            Card drawnCard = deck.draw();
            if (drawnCard != null) {
                hand.add(drawnCard);
            }
        }
    }

    public void playCard(int handIndex, Player opponent) {
        if (handIndex < 0 || handIndex >= hand.size()) {
            throw new IllegalArgumentException("Буруу картын индекс.");
        }
        
        Card card = hand.get(handIndex);
        if (this.mana < card.getManaCost()) {
            throw new InsufficientManaException("Танд энэ картыг ашиглах мана хүрэлцэхгүй байна.");
        }

        this.mana -= card.getManaCost();
        card.play(this, opponent);
        hand.remove(handIndex);
    }

    public void takeDamage(int amount) {
        if (amount < 0) throw new IllegalArgumentException("Хохирол сөрөг утга байж болохгүй.");
        this.hp = Math.max(0, this.hp - amount);
    }

    public void heal(int amount) {
        if (amount < 0) throw new IllegalArgumentException("Эдгээх утга сөрөг байж болохгүй.");
        this.hp = Math.min(this.maxHp, this.hp + amount);
    }

    // ЗАСВАР: Ээлж эхлэхэд чадвар ашиглах эрхийг сэргээнэ
    public void startTurn() {
        if (this.maxMana < 10) {
            this.maxMana += 1;
        }
        this.mana = this.maxMana;
        this.hasUsedSkill = false; // Энд зөв орсон байна
        drawCard();
    }

    public void endTurn(Player opponent) {
        List<CreatureCard> deadCreatures = new ArrayList<>();
        for (CreatureCard creature : battlefield) {
            if (creature.getHealth() > 0) {
                creature.attack(opponent);
            } else {
                deadCreatures.add(creature);
            }
        }
        battlefield.removeAll(deadCreatures);
    }

    // ШИНЭ: Мана хасах функц (Game.java-д чадвар ашиглахад хэрэг болно)
    public void reduceMana(int amount) {
        this.mana -= amount;
    }

    public void addAttackBuff(int amount) { this.nextAttackBonus += amount; }
    public int getNextAttackBonus() { return nextAttackBonus; }
    public void clearAttackBonus() { this.nextAttackBonus = 0; }
    
    public boolean isAlive() { return this.hp > 0; }
    public String getName() { return name; }
    public int getHp() { return hp; }
    public int getMana() { return mana; }
    public int getMaxMana() { return maxMana; }
    public List<Card> getHand() { return hand; }
    public List<CreatureCard> getBattlefield() { return battlefield; }

    public abstract int chooseCard(Player opponent);
    public abstract void useUniqueSkill(Player opponent);
    public boolean hasUsedSkill() { return hasUsedSkill; }
    public void setUsedSkill(boolean used) { this.hasUsedSkill = used; }
}