import java.util.List;

public class ConsoleRenderer {

    public void render(Game game, Player current, Player opponent) {
        System.out.println();
        renderPlayer(opponent);
        System.out.println("  ─────────────────────────");
        renderPlayer(current);
        System.out.println();
        renderHand(current.getHand());
    }

    public void renderPlayer(Player p) {
        String hpBar = buildBar(p.getHp(), p.getMaxHp(), '█', '░', 10);
        String manaBar = buildBar(p.getMana(), p.getMaxMana(), '◆', '◇', 10);
        System.out.println("  " + p.getName()
                + "  HP: " + hpBar + " " + p.getHp() + "/" + p.getMaxHp()
                + "  💎 " + manaBar + " " + p.getMana() + "/" + p.getMaxMana());
    }

    public void renderHand(List<Card> hand) {
        System.out.println("  Гарт байгаа картууд:");
        for (int i = 0; i < hand.size(); i++) {
            Card c = hand.get(i);
            System.out.println("  ┌──────────────────────┐");
            System.out.printf("  │ %-20s │%n", c.getName());
            System.out.printf("  │ 💎 Мана: %-12d │%n", c.getManaCost());
            System.out.printf("  │ %-20s │%n", c.getDescription());
            System.out.printf("  │ [%-18s] │%n", c.getRarity());
            System.out.println("  └──────────────────────┘");
        }
    }

    public void showError(String message) {
        System.out.println("  ⚠️  " + message);
    }

    public void showAnnouncement(String message) {
        System.out.println("  *** " + message + " ***");
    }

    private String buildBar(int current, int max, char full, char empty, int width) {
        int filled = (max == 0) ? 0 : (int) Math.round((double) current / max * width);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < width; i++) sb.append(i < filled ? full : empty);
        return sb.toString();
    }
}