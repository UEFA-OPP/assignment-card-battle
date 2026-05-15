public class Game {
    private Player p1, p2;
    private int turn = 1;

    public Game(Player p1, Player p2) {
        this.p1 = p1;
        this.p2 = p2;
    }

    public void start() {
        System.out.println("⚔️ ТОГЛООМ ЭХЭЛЛЭЭ! ⚔️");

        while (p1.isAlive() && p2.isAlive()) {
            if (p1.getHand().isEmpty() && p2.getHand().isEmpty()) break;

            System.out.println("\n--- ЭЭЛЖ " + turn + " ---");

            // ✅ chooseCard -1 буцаавал playCard дуудахгүй
            if (!p1.getHand().isEmpty()) {
                int idx = p1.chooseCard(p2);
                if (idx >= 0) p1.playCard(idx, p2);
            }

            if (!p2.isAlive()) break;

            if (!p2.getHand().isEmpty()) {
                int idx = p2.chooseCard(p1);
                if (idx >= 0) p2.playCard(idx, p1);
            }

            turn++;
        }

        // ✅ Тоглоом дуусах үр дүн
        if (!p1.isAlive() && !p2.isAlive()) {
            System.out.println("\n🤝 ТЭНЦЛЭЭ!");
        } else {
            String winner = p1.isAlive() ? p1.getName() : p2.getName();
            System.out.println("\n🎉 ТОГЛООМ ДУУСЛАА! " + winner + " ЯЛЛАА!");
        }
    }
}