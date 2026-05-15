import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        // 1. Тоглогчдоо үүсгэх
        HumanPlayer human = new HumanPlayer("Чи (Баатар)");
        AIPlayer ai = new AIPlayer("Компьютер (Монстр)");

        // 2. Хэдэн карт үүсгэх
        // АНХААР: Одоо AttackCard 6 утга авна: (Нэр, Мана, Тайлбар, Ховор чанар, Attack, HP)
        // Fireball: 10 damage/attack, 1 hp
        AttackCard fireball = new AttackCard("Fireball", 3, "Шатдаг бөмбөг", Rarity.COMMON, 10, 1);
        // Sword: 5 attack, 5 hp
        AttackCard sword = new AttackCard("Sword Attack", 2, "Сэлмээр цохих", Rarity.COMMON, 5, 5);

        // HealCard-ийн хувьд ч гэсэн Card-аас удамшсан тул 6 утга дамжуулна
        // Potion: 0 attack, 2 hp (Жишээ нь)
        HealCard potion = new HealCard("Health Potion", 2, "Амины ус", Rarity.RARE, 0, 2);

        // 3. Тоглогчдын гарт карт нэмэх
        human.hand.add(fireball);
        human.hand.add(sword);
        human.hand.add(potion);

        ai.hand.add(fireball);
        ai.hand.add(sword);

        // 4. Тоглоомыг эхлүүлэх
        Game game = new Game(human, ai);
        game.start();
    }
}