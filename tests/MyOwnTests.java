import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class MyOwnTests {

    @Test
    @DisplayName("AttackCard damage correctly applied")
    void testAttackCardDamage() {
        HumanPlayer attacker = new HumanPlayer("Hero");
        AIPlayer target = new AIPlayer("Enemy");
        AttackCard sword = new AttackCard("Sword", 2, 5, "5 damage", Rarity.COMMON);
        attacker.startTurn(5);
        sword.play(attacker, target);
        assertEquals(25, target.getHp());
    }

    @Test
    @DisplayName("HealCard restores HP correctly")
    void testHealCard() {
        HumanPlayer player = new HumanPlayer("Hero");
        AIPlayer dummy = new AIPlayer("Dummy");
        player.takeDamage(10);
        HealCard potion = new HealCard("Potion", 1, 8, "Heal 8", Rarity.COMMON);
        potion.play(player, dummy);
        assertEquals(28, player.getHp());
    }

    @Test
    @DisplayName("HP does not go below zero")
    void testHpFloor() {
        HumanPlayer player = new HumanPlayer("Hero");
        player.takeDamage(999);
        assertEquals(0, player.getHp());
    }

    @Test
    @DisplayName("HP does not exceed maxHp after heal")
    void testHpCeiling() {
        HumanPlayer player = new HumanPlayer("Hero");
        player.heal(999);
        assertEquals(30, player.getHp());
    }

    @Test
    @DisplayName("BuffCard increases next attack damage")
    void testBuffCard() {
        HumanPlayer player = new HumanPlayer("Hero");
        AIPlayer enemy = new AIPlayer("Enemy");
        BuffCard buff = new BuffCard("Buff", 1, 3, "+3 damage", Rarity.COMMON);
        buff.play(player, enemy);
        assertEquals(3, player.getNextAttackBonus());
    }

    @Test
    @DisplayName("spendMana returns false when not enough mana")
    void testSpendManaFail() {
        HumanPlayer player = new HumanPlayer("Hero");
        player.startTurn(2);
        assertFalse(player.spendMana(5));
    }

    @Test
    @DisplayName("spendMana returns true and deducts mana")
    void testSpendManaSuccess() {
        HumanPlayer player = new HumanPlayer("Hero");
        player.startTurn(5);
        assertTrue(player.spendMana(3));
        assertEquals(2, player.getMana());
    }

    @Test
    @DisplayName("Deck draw returns null when empty")
    void testEmptyDeck() {
        Deck deck = new Deck();
        assertNull(deck.draw());
    }

    @Test
    @DisplayName("CreatureCard attack reduces opponent HP")
    void testCreatureAttack() {
        HumanPlayer player = new HumanPlayer("Hero");
        AIPlayer enemy = new AIPlayer("Enemy");
        CreatureCard wolf = new CreatureCard("Wolf", 2, 3, 2, "Fast wolf", Rarity.COMMON);
        wolf.attackTarget(enemy);
        assertEquals(27, enemy.getHp());
    }

    @Test
    @DisplayName("Rarity enum has correct values")
    void testRarityEnum() {
        assertEquals(3, Rarity.values().length);
        assertEquals(Rarity.COMMON, Rarity.valueOf("COMMON"));
        assertEquals(Rarity.RARE, Rarity.valueOf("RARE"));
        assertEquals(Rarity.LEGENDARY, Rarity.valueOf("LEGENDARY"));
    }
}