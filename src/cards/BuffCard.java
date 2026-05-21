package cards;

import players.Player;

public class BuffCard extends Card {
    private final int buffAmount;

    public BuffCard(String name, int manaCost, String description, Rarity rarity, int buffAmount) {
        super(name, manaCost, description, rarity);
        this.buffAmount = buffAmount;
    }

    @Override
    public void play(Player self, Player opponent) {
        // Талбарт амьтан байгаа эсэхийг шалгах
        if (self.getBattlefield() != null && !self.getBattlefield().isEmpty()) {
            // Талбарын хамгийн эхний (эсвэл хамгийн сүүлд гарсан) амьтанд buff өгөх
            CreatureCard creature = self.getBattlefield().get(0);
            creature.setAttack(creature.getAttack() + buffAmount);
            System.out.println("✨ [BUFF] " + creature.getName() + "-ын довтолгоо +" + buffAmount + "-аар нэмэгдлээ! (Одоо: ⚔️" + creature.getAttack() + ")");
        } else {
            // Хэрэв талбарт амьтан байхгүй бол тоглогчид өөрт нь buff өгөх (эсвэл мана дэмий үрэгдсэн тухай мэдэгдэх)
            self.addAttackBuff(buffAmount);
            System.out.println("👋 Талбарт амьтан байхгүй тул илдний ирлэгээ тоглогчид өөрт нь үйлчиллээ.");
        }
    }
}