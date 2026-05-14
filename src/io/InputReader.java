package io;

import java.util.Scanner;

public class InputReader {
    private Scanner scanner = new Scanner(System.in);

    public int readInt() {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Буруу оролт — тоо оруулна уу, дайчин!");
            }
        }
    }

    public String readString() {
        return scanner.nextLine().trim();
    }
}