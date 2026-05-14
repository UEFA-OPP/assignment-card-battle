import java.util.Scanner;

public class HumanPlayer extends Player {
    private Scanner scanner;

    public HumanPlayer(String name) {
        super(name);
        this.scanner = new Scanner(System.in);
    }

    public HumanPlayer(String name, Deck deck) {
        super(name, deck);
        this.scanner = new Scanner(System.in);
    }

    @Override
    public int chooseCard(Player opponent) {
        System.out.println("\nГарт байгаа картууд:");
        for (int i = 0; i < hand.size(); i++) {
            System.out.println("  [" + (i + 1) + "] " + hand.get(i));
        }
        System.out.println("  [0] 💾 Хадгалах  [-1] Ээлж дуусгах");

        while (true) {
            System.out.print("Карт сонго: ");
            try {
                int input = Integer.parseInt(scanner.nextLine().trim());
                if (input == -1) return -1;
                if (input == 0) return 0;
                if (input >= 1 && input <= hand.size()) return input - 1;
                System.out.println("1-" + hand.size() + " хооронд оруулна уу.");
            } catch (NumberFormatException e) {
                System.out.println("Тоо оруулна уу, дайчин!");
            }
        }
    }
}