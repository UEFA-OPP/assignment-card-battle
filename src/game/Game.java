import java.io.IOException;

public class Game {
    private Player player1;
    private Player player2;
    private int turnNumber;
    private ConsoleRenderer renderer;
    private GameSaver saver;

    public Game(Player p1, Player p2) {
        this.player1 = p1;
        this.player2 = p2;
        this.turnNumber = 1;
        this.renderer = new ConsoleRenderer();
        this.saver = new GameSaver();
    }

    public void start() {
        Player current = player1;
        Player opponent = player2;

        while (player1.isAlive() && player2.isAlive()) {
            System.out.println("\n═══ Ээлж #" + turnNumber + " — " + current.getName() + " ═══");
            current.startTurn();
            renderer.render(this, current, opponent);

            boolean turnActive = true;
            while (turnActive && current.isAlive() && opponent.isAlive()) {
                int choice = current.chooseCard(opponent);
                if (choice == -1) {
                    turnActive = false;
                } else if (choice == 0) {
                    try {
                        saver.save(this, "save.txt");
                        System.out.println("💾 Тоглоом хадгалагдлаа!");
                    } catch (IOException e) {
                        System.out.println("Хадгалахад алдаа гарлаа.");
                    }
                } else {
                    try {
                        current.playCard(choice, opponent);
                    } catch (InsufficientManaException e) {
                        renderer.showError("Мана хүрэлцэхгүй — өөр карт сонгоно уу.");
                    }
                }

                if (current instanceof AIPlayer) {
                    try { Thread.sleep(800); } catch (InterruptedException ignored) {}
                    turnActive = false;
                }
            }

            current.endTurn();
            turnNumber++;

            Player temp = current;
            current = opponent;
            opponent = temp;
        }

        declareWinner();
    }

    private void declareWinner() {
        System.out.println("\n╔════════════════════════════╗");
        if (!player1.isAlive() && !player2.isAlive()) {
            System.out.println("║       ⚔️  DRAW!  ⚔️          ║");
        } else if (player1.isAlive()) {
            System.out.println("║  ⚔️  " + player1.getName() + " ЯЛЛАА!  ⚔️   ║");
        } else {
            System.out.println("║  ⚔️  " + player2.getName() + " ЯЛЛАА!  ⚔️   ║");
        }
        System.out.println("╚════════════════════════════╝");
        try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
    }

    public Player getPlayer1() { return player1; }
    public Player getPlayer2() { return player2; }
    public int getTurnNumber() { return turnNumber; }
    public void setTurnNumber(int t) { turnNumber = t; }
}