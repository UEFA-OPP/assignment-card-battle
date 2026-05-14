import java.io.*;

public class GameSaver {

    public void save(Game game, String filepath) throws IOException {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(filepath))) {
            w.write("# Card Battle Save v1");
            w.newLine();
            w.write("TURN=" + game.getTurnNumber());
            w.newLine();
            writePlayer(w, "P1", game.getPlayer1());
            writePlayer(w, "P2", game.getPlayer2());
        }
    }

    public static void save(Player p1, Player p2, int turn) throws IOException {
        try (BufferedWriter w = new BufferedWriter(new FileWriter("save.txt"))) {
            w.write("# Card Battle Save v1");
            w.newLine();
            w.write("TURN=" + turn);
            w.newLine();
            w.write("P1=" + p1.getName() + ",hp=" + p1.getHp() + ",mana=" + p1.getMana());
            w.newLine();
            w.write("P2=" + p2.getName() + ",hp=" + p2.getHp() + ",mana=" + p2.getMana());
            w.newLine();
        }
    }

    public static int[] load() throws IOException {
        try (BufferedReader r = new BufferedReader(new FileReader("save.txt"))) {
            String line;
            int turn = 0;
            int p1hp = 30, p2hp = 30;
            while ((line = r.readLine()) != null) {
                if (line.startsWith("TURN=")) {
                    turn = Integer.parseInt(line.split("=")[1]);
                } else if (line.startsWith("P1=")) {
                    String[] parts = line.split(",");
                    p1hp = Integer.parseInt(parts[1].split("=")[1]);
                } else if (line.startsWith("P2=")) {
                    String[] parts = line.split(",");
                    p2hp = Integer.parseInt(parts[1].split("=")[1]);
                }
            }
            return new int[]{turn, p1hp, p2hp};
        }
    }

    private void writePlayer(BufferedWriter w, String tag, Player p) throws IOException {
        w.write(tag + "=" + p.getName() + ",hp=" + p.getHp() + ",mana=" + p.getMana());
        w.newLine();
    }
}