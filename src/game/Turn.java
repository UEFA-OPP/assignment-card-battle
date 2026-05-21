package game;

public class Turn {
    private final int turnNumber;
    private final String playerName;
    private final String actionTaken;
    private final int playerHp;
    private final int opponentHp;

    public Turn(int turnNumber, String playerName, String actionTaken, int playerHp, int opponentHp) {
        this.turnNumber = turnNumber;
        this.playerName = playerName;
        this.actionTaken = actionTaken;
        this.playerHp = playerHp;
        this.opponentHp = opponentHp;
    }

    @Override
    public String toString() {
        return String.format("[Ээлж %d] %s: %s (Чиний HP: %d | Дайсны HP: %d)", 
                turnNumber, playerName, actionTaken, playerHp, opponentHp);
    }

    // Геттерүүд (Хадгалах системд ашиглагдана)
    public int getTurnNumber() { return turnNumber; }
    public String getPlayerName() { return playerName; }
    public String getActionTaken() { return actionTaken; }
    public int getPlayerHp() { return playerHp; }
    public int getOpponentHp() { return opponentHp; }
}