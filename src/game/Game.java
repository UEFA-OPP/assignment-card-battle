package game;

import cards.CreatureCard;
import io.ConsoleRenderer;
import io.GameSaver;
import java.util.ArrayList;
import java.util.List;
import players.InsufficientManaException;
import players.Player;

public class Game {
    private final Player player1;
    private final Player player2;
    private int turnNumber = 1;
    private final ConsoleRenderer renderer = new ConsoleRenderer();
    
    private final List<Turn> turnHistory = new ArrayList<>();
    private final GameSaver gameSaver = new GameSaver();

    public Game(Player p1, Player p2) {
        this.player1 = p1;
        this.player2 = p2;
    }

    public void start() {
        Player activePlayer = player1;
        Player opponent = player2;

        renderer.showAnnouncement("❖ ТУЛААН ЭХЭЛЛЭЭ ❖\nОршихуйн тэмцэлд тавтай морил.");

        while (player1.isAlive() && player2.isAlive()) {
            activePlayer.startTurn();
            // ЗАСВАР: Player.startTurn() дотор drawCard() байгаа тул энд дахин дуудах шаардлагагүй
            
            while (true) {
                if (!player1.isAlive() || !player2.isAlive()) {
                    break;
                }

                renderer.render(this, activePlayer, opponent);
                int choice = activePlayer.chooseCard(opponent);

                // --- 1. ТУСГАЙ ЧАДВАР АШИГЛАХ ҮЙЛДЭЛ (-3) ---
                if (choice == -3) {
                    if (activePlayer.hasUsedSkill()) {
                        renderer.showError("Та энэ ээлжинд тусгай чадвараа аль хэдийн ашигласан байна!");
                        if (activePlayer != player1) break; // AI манагүй эсвэл буруу сонголт хийвэл гацахаас сэргийлнэ
                        continue;
                    }
                    if (activePlayer.getMana() < 3) {
                        renderer.showError("Тусгай чадвар ашиглахад мана хүрэлцэхгүй байна! (3 Мана шаардлагатай)");
                        if (activePlayer != player1) break;
                        continue;
                    }

                    // Мана хасаж, чадварыг идэвхжүүлнэ
                    activePlayer.reduceMana(3);
                    activePlayer.useUniqueSkill(opponent);
                    activePlayer.setUsedSkill(true);
                    
                    // Түүхэнд хадгалах
                    String logMsg = String.format("Тусгай чадвар ашигласан (%s HP: %d | %s HP: %d)", 
                            player1.getName(), player1.getHp(), player2.getName(), player2.getHp());
                    turnHistory.add(new Turn(turnNumber, activePlayer.getName(), logMsg, player1.getHp(), player2.getHp()));
                    continue;
                }

                // --- 2. ЭЭЛЖ ДУУСГАХ ҮЙЛДЭЛ (-1) ---
                if (choice == -1) {
                    String logMsg = String.format("Ээлж шилжүүлэв (%s HP: %d | %s HP: %d)", 
                            player1.getName(), player1.getHp(), player2.getName(), player2.getHp());
                    turnHistory.add(new Turn(turnNumber, activePlayer.getName(), logMsg, player1.getHp(), player2.getHp()));
                    
                    renderer.showAnnouncement(activePlayer.getName() + " ээлжээ шилжүүллээ.");
                    break; 
                }
                
                // --- 3. ХАДГАЛАХ ҮЙЛДЭЛ (-2) ---
                if (choice == -2) {
                    gameSaver.saveGame(this, player1, player2, turnHistory);
                    continue;
                }

                // --- 4. КАРТ ТОГЛОХ ҮЙЛДЭЛ (0 болон түүнээс дээш индекс) ---
                try {
                    String cardName = activePlayer.getHand().get(choice).getName();
                    activePlayer.playCard(choice, opponent);
                    
                    String logMsg = String.format("%s картыг тоглосон (%s HP: %d | %s HP: %d)", 
                            cardName, player1.getName(), player1.getHp(), player2.getName(), player2.getHp());
                    turnHistory.add(new Turn(turnNumber, activePlayer.getName(), logMsg, player1.getHp(), player2.getHp()));
                    
                    renderer.showAnnouncement(activePlayer.getName() + " [" + cardName + "] картыг тоглолоо.");
                } catch (InsufficientManaException e) {
                    renderer.showError("Мана хүрэлцэхгүй байна.");
                    if (activePlayer != player1) {
                        break;
                    }
                } catch (Exception e) {
                    renderer.showError("Алдаа үүслээ.");
                    if (activePlayer != player1) {
                        break;
                    }
                }
            }

            // --- ТАЛБАРЫН АМЬТДЫН ДОВТОЛГОО ---
            List<CreatureCard> battlefieldCreatures = activePlayer.getBattlefield();
            if (battlefieldCreatures != null && !battlefieldCreatures.isEmpty()) {
                renderer.showAnnouncement("⚔️ Талбарын амьтад ээлжийн төгсгөлд довтолж байна!");
                
                List<CreatureCard> deadCreatures = new ArrayList<>();
                for (CreatureCard creature : battlefieldCreatures) {
                    if (creature.getHealth() > 0) {
                        System.out.println("⚔️ " + creature.getName() + " дайсан руу " + creature.getAttack() + " хохирол учрууллаа.");
                        creature.attack(opponent);
                    } else {
                        deadCreatures.add(creature);
                    }
                }
                
                if (!deadCreatures.isEmpty()) {
                    battlefieldCreatures.removeAll(deadCreatures);
                    for (CreatureCard dead : deadCreatures) {
                        System.out.println("🪦 " + dead.getName() + " устгагдлаа.");
                    }
                }
            }

            activePlayer.endTurn(opponent);

            // Тоглогчдын ээлжийг солих логик
            Player temp = activePlayer;
            activePlayer = opponent;
            opponent = temp;
            
            turnNumber++;
        }

        declareWinner();
    }

    private void declareWinner() {
        renderer.showAnnouncement("❖ ТОГЛООМЫН ТҮҮХ ❖");
        for (Turn t : turnHistory) {
            System.out.println(t.toString());
        }
        
        System.out.println("\n======================================================================");
        if (!player1.isAlive() && !player2.isAlive()) {
            renderer.showAnnouncement("🤝 ТУЛААН ТЭНЦЛЭЭ! Хоёр тоглогч хоёулаа нэгэн зэрэг уналаа.");
        } else if (player1.isAlive()) {
            renderer.showAnnouncement("🏆 БАЯР ХҮРГЭЕ! " + player1.getName() + " ЭНЭХҮҮ ТУЛААНД ЯЛЛАА!");
        } else {
            renderer.showAnnouncement("💀 ХОЖИГДОЛ! " + player2.getName() + " чамайг ялан дийлж, оршихуйг чинь үгүй хийлээ.");
        }
        System.out.println("======================================================================\n");
    }

    public int getTurnNumber() { return turnNumber; }
}