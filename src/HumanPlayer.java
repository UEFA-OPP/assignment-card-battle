public class HumanPlayer extends Player {
    public HumanPlayer(String name) { super(name); }
    @Override
    public int chooseCard(Player opponent) { return 0; }
}