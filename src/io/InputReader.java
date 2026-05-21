package io;

import java.util.Scanner;

public class InputReader {
    private final Scanner scanner = new Scanner(System.in);

    public int readInt(String prompt, int min, int max) {
        Scanner customScanner = new Scanner(System.in);
        while (true) {
            System.out.print(prompt);
            String raw = customScanner.nextLine().trim();
            try {
                int value = Integer.parseInt(raw);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("⚠️ " + min + "-ээс " + max + " хооронд тоо оруулна уу.");
            } catch (NumberFormatException e) {
                System.out.println("⚠️ Уучлаарай, зөвхөн тоон утга оруулах боломжтой.");
            }
        }
    }
}