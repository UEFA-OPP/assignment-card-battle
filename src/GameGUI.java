import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;
import java.util.Stack;

public class GameGUI extends JFrame {
    private HumanPlayer human;
    private AIPlayer ai;
    private JPanel cardPanel, fieldPanel, aiFieldPanel, aiHandPanel;
    private JLabel logLabel, manaLabel, enemyActionLabel;
    private JButton passTurnBtn, muteBtn;
    private JLabel manaWarningLabel;
    private JLabel aiCardVisualLabel;

    // ─── HP / Mana Bar ────────────────────────────────────
    private HPBar playerHPBar, aiHPBar;
    private ManaBar playerManaBar;

    // ─── Tooltip ──────────────────────────────────────────
    private JPanel tooltipPanel;
    private Card   tooltipCard = null;
    private Image playerProfileImg, aiProfileImg;

    // ─── Damage flash effect ──────────────────────────────
    private float playerFlashAlpha = 0f;  // 0..1 улаан flash
    private float aiFlashAlpha     = 0f;
    private int   playerShakeX=0, playerShakeY=0, playerShakeFrames=0;
    private int   aiShakeX=0,     aiShakeY=0,     aiShakeFrames=0;

    // ─── Animation ─────────────────────────────────────────
    private enum AnimType { NONE, SWORD, FIREBALL, AXE, HEAL }
    private AnimType currentAnim = AnimType.NONE;
    private enum AnimPhase { FLY, IMPACT, FADE }
    private AnimPhase animPhase = AnimPhase.FLY;
    private Timer animTimer;
    private float animX, animY, startX, startY, targetX, targetY;
    private float animProgress=0f, animAlpha=1f;
    private float impactRadius=0f, impactAlpha=0f;
    private int screenShakeX=0, screenShakeY=0, shakeFrames=0;
    private ArrayList<float[]> sparks = new ArrayList<>();
    private Random rng = new Random();
    private double axeAngle = 0;

    private int currentRound = 1;
    private boolean isAITurnProcessing = false;
    private boolean gameOver = false;

    private Stack<Card> humanDeck = new Stack<>();
    private Stack<Card> aiDeck    = new Stack<>();
    private ArrayList<Card> cardsOnField = new ArrayList<>();
    private ArrayList<Card> aiFieldCards = new ArrayList<>();
    private SoundManager soundManager = new SoundManager();

    // Drag
    private Card draggingCard = null;
    private Point currentMousePos = new Point();
    private Point dragStartPos    = new Point();
    private boolean isDragging    = false;
    private ArrayList<Point> dragTrail = new ArrayList<>();
    private static final int TRAIL_LENGTH = 12;

    // Pulse
    private Timer pulseTimer;
    private float pulsePhase = 0f;

    private final int CARD_W=130,CARD_H=195,HOVER_W=155,HOVER_H=233;
    private final int FIELD_CARD_W=110,FIELD_CARD_H=150;
    private final int AI_HAND_W=150,AI_HAND_H=210;

    // ════════════════════════════════════════════════════════
    //  HP BAR
    // ════════════════════════════════════════════════════════
    class HPBar extends JPanel {
        private int current, max;
        private Color barColor;
        private String label;

        HPBar(String label, int max, Color barColor) {
            this.label=label; this.max=max; this.current=max; this.barColor=barColor;
            setOpaque(false);
        }

        void setValue(int val) { this.current=Math.max(0,val); repaint(); }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2=(Graphics2D)g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth(), h=getHeight();

            // Арын хар дэвсгэр
            g2.setColor(new Color(0,0,0,180));
            g2.fillRoundRect(0,0,w,h,12,12);

            // HP бар
            float ratio=(float)current/max;
            int barW=(int)((w-4)*ratio);
            if(barW>0){
                // Gradient
                Color dark=barColor.darker();
                GradientPaint gp=new GradientPaint(2,2,barColor,2,h-2,dark);
                g2.setPaint(gp);
                g2.fillRoundRect(2,2,barW,h-4,8,8);
                // Гялалзах
                g2.setColor(new Color(255,255,255,55));
                g2.fillRoundRect(2,2,barW,(h-4)/2,8,8);
            }

            // Хүрээ
            g2.setColor(new Color(255,255,255,70));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(0,0,w-1,h-1,12,12);

            // Текст
            g2.setFont(new Font("Verdana",Font.BOLD,13));
            String txt=label+": "+current+" / "+max;
            FontMetrics fm=g2.getFontMetrics();
            int tx=(w-fm.stringWidth(txt))/2;
            int ty=(h+fm.getAscent()-fm.getDescent())/2;
            g2.setColor(new Color(0,0,0,150));
            g2.drawString(txt,tx+1,ty+1);
            g2.setColor(Color.WHITE);
            g2.drawString(txt,tx,ty);
        }
    }

    // ════════════════════════════════════════════════════════
    //  MANA BAR
    // ════════════════════════════════════════════════════════
    class ManaBar extends JPanel {
        private int current, max;
        ManaBar(int max){ this.max=max; this.current=1; setOpaque(false); }
        void setValue(int cur,int mx){ this.current=cur; this.max=mx; repaint(); }
        @Override protected void paintComponent(Graphics g){
            super.paintComponent(g);
            Graphics2D g2=(Graphics2D)g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth(),h=getHeight();
            g2.setColor(new Color(0,0,0,180)); g2.fillRoundRect(0,0,w,h,12,12);
            float ratio=max>0?(float)current/max:0f;
            int barW=(int)((w-4)*ratio);
            if(barW>0){
                GradientPaint gp=new GradientPaint(2,2,new Color(60,160,255),2,h-2,new Color(20,80,180));
                g2.setPaint(gp); g2.fillRoundRect(2,2,barW,h-4,8,8);
                g2.setColor(new Color(180,220,255,60)); g2.fillRoundRect(2,2,barW,(h-4)/2,8,8);
            }
            g2.setColor(new Color(100,180,255,90)); g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(0,0,w-1,h-1,12,12);
            g2.setFont(new Font("Verdana",Font.BOLD,13));
            String txt="💧 "+current+" / "+max;
            FontMetrics fm=g2.getFontMetrics();
            int tx=(w-fm.stringWidth(txt))/2, ty=(h+fm.getAscent()-fm.getDescent())/2;
            g2.setColor(new Color(0,0,0,150)); g2.drawString(txt,tx+1,ty+1);
            g2.setColor(new Color(180,230,255)); g2.drawString(txt,tx,ty);
        }
    }

    // ════════════════════════════════════════════════════════
    //  CONSTRUCTOR
    // ════════════════════════════════════════════════════════
    public GameGUI() {
        initGame();
        soundManager.playBackgroundMusic("sounds/bg_music.wav");

        // ── Profile зургийг ачааллах ──
        ImageIcon pi=getImageIcon("images/player.png");
        ImageIcon ai2=getImageIcon("images/enemy.png");
        playerProfileImg = (pi!=null)  ? pi.getImage()  : null;
        aiProfileImg     = (ai2!=null) ? ai2.getImage() : null;
        setTitle("Card Battle Game");
        setUndecorated(true);
        GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().setFullScreenWindow(this);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        pulseTimer=new Timer(16,e->{ pulsePhase+=0.04f; if(pulsePhase>2*Math.PI)pulsePhase-=(float)(2*Math.PI); repaint(); });
        pulseTimer.start();

        JPanel mainPanel=new JPanel(){
            @Override protected void paintComponent(Graphics g){
                super.paintComponent(g);
                Graphics2D g2=(Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                if(shakeFrames>0){
                    g2.translate(screenShakeX,screenShakeY); shakeFrames--;
                    screenShakeX=(shakeFrames>0)?(rng.nextInt(11)-5):0;
                    screenShakeY=(shakeFrames>0)?(rng.nextInt(11)-5):0;
                }
                ImageIcon bg=getImageIcon("images/background.jpg");
                if(bg!=null) g2.drawImage(bg.getImage(),0,0,getWidth(),getHeight(),this);

                // ── Profile зургууд ──
                // Player: зүүн доод
                drawProfile(g2, playerProfileImg, 20, getHeight()-160, false);
                // AI: баруун дээд
                drawProfile(g2, aiProfileImg, getWidth()-90, 20, true);

                if(isDragging&&draggingCard!=null) drawDragEffect(g2);
                drawCurrentAnimation(g2);
            }
        };
        mainPanel.setLayout(null);
        setContentPane(mainPanel);

        manaWarningLabel=new JLabel("МАНА ХҮРЭЛЦЭХГҮЙ БАЙНА!",SwingConstants.CENTER);
        manaWarningLabel.setFont(new Font("Tahoma",Font.BOLD,30));
        manaWarningLabel.setForeground(Color.RED);
        manaWarningLabel.setVisible(false);
        mainPanel.add(manaWarningLabel);

        aiCardVisualLabel=new JLabel(); aiCardVisualLabel.setVisible(false); mainPanel.add(aiCardVisualLabel);

        muteBtn=new JButton("Stop Music");
        muteBtn.setFont(new Font("Serif", Font.BOLD, 16));
        muteBtn.setBackground(new Color(210,165,40));
        muteBtn.setForeground(new Color(40,20,5));
        muteBtn.setBorderPainted(true);
        muteBtn.setFocusPainted(false);
        muteBtn.setOpaque(true);
        muteBtn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255,220,80),2),
                BorderFactory.createLineBorder(new Color(100,60,10),1)
        ));
        muteBtn.addActionListener(e->{
            soundManager.toggleMute();
            muteBtn.setText(soundManager.isMuted()?"Start Music":"Stop Music");
        });
        mainPanel.add(muteBtn);

        passTurnBtn=new JButton("ЭЭЛЖ ДУУСГАХ");
        passTurnBtn.setBackground(new Color(200,50,50));
        passTurnBtn.setForeground(Color.WHITE);
        passTurnBtn.setFont(new Font("Tahoma",Font.BOLD,16));
        passTurnBtn.addActionListener(e->{ if(!isAITurnProcessing&&!gameOver) startAITurn(); });
        mainPanel.add(passTurnBtn);

        // HP Bars + Mana Bar
        playerHPBar=new HPBar("HP",30,new Color(50,200,80));
        aiHPBar    =new HPBar("HP",30,new Color(220,60,60));
        playerManaBar=new ManaBar(10);
        mainPanel.add(playerHPBar);
        mainPanel.add(aiHPBar);
        mainPanel.add(playerManaBar);

        manaLabel=new JLabel("MANA: 1/1");
        manaLabel.setFont(new Font("Verdana",Font.BOLD,20));
        manaLabel.setForeground(new Color(100,180,255));
        mainPanel.add(manaLabel);

        logLabel=new JLabel("<html><center>Чиний ээлж...</center></html>",SwingConstants.CENTER);
        logLabel.setFont(new Font("Tahoma",Font.BOLD,22));
        logLabel.setForeground(Color.WHITE);
        mainPanel.add(logLabel);

        enemyActionLabel=new JLabel("",SwingConstants.CENTER);
        enemyActionLabel.setOpaque(true);
        enemyActionLabel.setBackground(new Color(0,0,0,180));
        enemyActionLabel.setForeground(Color.YELLOW);
        enemyActionLabel.setFont(new Font("Tahoma",Font.BOLD,20));
        enemyActionLabel.setVisible(false);
        mainPanel.add(enemyActionLabel);

        aiHandPanel  =new JPanel(null); aiHandPanel.setOpaque(false);  mainPanel.add(aiHandPanel);
        aiFieldPanel =new JPanel(null); aiFieldPanel.setOpaque(false); mainPanel.add(aiFieldPanel);
        fieldPanel   =new JPanel(null); fieldPanel.setOpaque(false);   mainPanel.add(fieldPanel);
        cardPanel    =new JPanel(null); cardPanel.setOpaque(false);    mainPanel.add(cardPanel);

        // ── Tooltip panel ──
        tooltipPanel = new JPanel(null){
            @Override protected void paintComponent(Graphics g){
                if(tooltipCard==null) return;
                Graphics2D g2=(Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                int w=getWidth(), h=getHeight();

                // Арын хар дэвсгэр
                g2.setColor(new Color(10,10,20,220));
                g2.fillRoundRect(0,0,w,h,16,16);

                // Rarity өнгийн хүрээ
                Color rc=getRarityColor(tooltipCard.getRarity());
                g2.setColor(rc);
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawRoundRect(1,1,w-2,h-2,16,16);

                // Rarity текст
                String rarityTxt=tooltipCard.getRarity().toString();
                g2.setFont(new Font("Verdana",Font.BOLD,11));
                g2.setColor(rc);
                FontMetrics fm=g2.getFontMetrics();
                g2.drawString(rarityTxt, (w-fm.stringWidth(rarityTxt))/2, 18);

                // Карт нэр
                g2.setFont(new Font("Verdana",Font.BOLD,15));
                g2.setColor(Color.WHITE);
                fm=g2.getFontMetrics();
                String name=tooltipCard.getName().toUpperCase();
                g2.drawString(name,(w-fm.stringWidth(name))/2,38);

                // Хуваагч зураас
                g2.setColor(new Color(rc.getRed(),rc.getGreen(),rc.getBlue(),120));
                g2.setStroke(new BasicStroke(1f));
                g2.drawLine(12,44,w-12,44);

                // ── Attack bar ──
                drawStatBar(g2, 12, 54, w-24, 22,
                        "⚔  ATK  "+tooltipCard.attack,
                        tooltipCard.attack, 15,
                        new Color(255,140,30), new Color(180,80,0));

                // ── HP bar ──
                drawStatBar(g2, 12, 82, w-24, 22,
                        "❤  HP  "+tooltipCard.hp,
                        tooltipCard.hp, 30,
                        new Color(50,220,80), new Color(20,130,40));

                // ── Mana bar ──
                drawStatBar(g2, 12, 110, w-24, 22,
                        "💧  MANA  "+tooltipCard.getManaCost(),
                        tooltipCard.getManaCost(), 10,
                        new Color(60,160,255), new Color(20,80,180));

                // Хуваагч
                g2.setColor(new Color(rc.getRed(),rc.getGreen(),rc.getBlue(),80));
                g2.drawLine(12,138,w-12,138);

                // Карт төрөл
                String type = (tooltipCard instanceof CreatureCard)?"🐉 Creature":
                        (tooltipCard instanceof AttackCard)  ?"⚔ Attack Spell":
                                (tooltipCard instanceof HealCard)    ?"💚 Heal Spell":"Card";
                g2.setFont(new Font("Verdana",Font.PLAIN,11));
                g2.setColor(new Color(180,180,220));
                fm=g2.getFontMetrics();
                g2.drawString(type,(w-fm.stringWidth(type))/2,154);
            }

            private void drawStatBar(Graphics2D g2,int x,int y,int w,int h,
                                     String label,int val,int maxVal,Color c1,Color c2){
                // Арын
                g2.setColor(new Color(0,0,0,140));
                g2.fillRoundRect(x,y,w,h,8,8);
                // Бар
                float ratio=Math.min(1f,(float)val/maxVal);
                int bw=(int)((w-4)*ratio);
                if(bw>0){
                    GradientPaint gp=new GradientPaint(x,y,c1,x,y+h,c2);
                    g2.setPaint(gp);
                    g2.fillRoundRect(x+2,y+2,bw,h-4,6,6);
                    // Гялалзах
                    g2.setColor(new Color(255,255,255,40));
                    g2.fillRoundRect(x+2,y+2,bw,(h-4)/2,6,6);
                }
                // Текст
                g2.setFont(new Font("Verdana",Font.BOLD,11));
                g2.setColor(Color.WHITE);
                FontMetrics fm=g2.getFontMetrics();
                g2.drawString(label,x+(w-fm.stringWidth(label))/2,y+h-5);
            }
        };
        tooltipPanel.setOpaque(false);
        tooltipPanel.setVisible(false);
        mainPanel.add(tooltipPanel);
        mainPanel.setComponentZOrder(tooltipPanel,0); // хамгийн дээр харагдана

        addComponentListener(new ComponentAdapter(){
            @Override public void componentResized(ComponentEvent e){ layoutAll(); }
        });

        // ESC — гарах
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE,0),"exit");
        getRootPane().getActionMap().put("exit",new AbstractAction(){ public void actionPerformed(ActionEvent e){ System.exit(0); } });
    }

    private void layoutAll(){
        int w=getWidth(), h=getHeight(), cx=w/2;
        int profileSize=70;

        // ── Дуу нээх/хаах товч — зүүн дээд ──
        muteBtn.setBounds(20,20,130,36);
        // ── Ээлж дуусгах товч — баруун тал ──
        passTurnBtn.setBounds(w-220,h/2-30,180,60);

        // ── AI: profile(x=w-90, y=20), HP bar нь профайлын ДООР
        int aiProfY = 20;
        aiHPBar.setBounds(w-240, aiProfY+profileSize+6, 220, 30);

        // ── Player: profile(x=20, y=h-160), HP/Mana нь профайлын ДООР
        int plProfY = h-160;
        playerHPBar.setBounds(20, plProfY+profileSize+6, 220, 30);
        playerManaBar.setBounds(20, plProfY+profileSize+42, 220, 30);

        manaLabel.setBounds(0,0,0,0);

        logLabel.setBounds(cx-300,h/2-120,600,100);
        enemyActionLabel.setBounds(cx-150,h/2-250,300,60);
        manaWarningLabel.setBounds(cx-300,h/2-50,600,50);
        aiCardVisualLabel.setBounds(cx-60,h/2-250,120,170);

        // AI гарын карт — дээд дунд
        aiHandPanel.setBounds(cx-350,20,700,AI_HAND_H+10);

        aiFieldPanel.setBounds(cx-450,h/2-250,900,180);
        fieldPanel.setBounds(cx-450,h/2-30,900,180);

        // ── Card panel: үргэлж дэлгэцийн голд, тогтмол өргөнтэй ──
        int cardPanelW = w - 300; // хоёр талдаа 150px зай үлдээнэ
        int cardPanelX = (w - cardPanelW) / 2;
        cardPanel.setBounds(cardPanelX, h-CARD_H-15, cardPanelW, CARD_H+15);

        refreshCards(); refreshField(); refreshAIHand();
    }

    // ════════════════════════════════════════════════════════
    //  AI HAND — нууц карт
    // ════════════════════════════════════════════════════════
    private void refreshAIHand(){
        aiHandPanel.removeAll();
        int count=Math.min(ai.hand.size(),4);
        int gap=12;
        int totalW=count*(AI_HAND_W+gap)-gap;
        int sx=(aiHandPanel.getWidth()-totalW)/2;

        ImageIcon backIcon=getImageIcon("images/card_back.png");

        for(int i=0;i<count;i++){
            JLabel lbl;
            if(backIcon!=null){
                // ── images/card_back.png байвал ашиглана ──
                lbl=new JLabel(new ImageIcon(
                        backIcon.getImage().getScaledInstance(AI_HAND_W,AI_HAND_H,Image.SCALE_SMOOTH)));
            } else {
                // ── Кодоор зурсан карт арын дизайн ──
                lbl=new JLabel(){
                    @Override protected void paintComponent(Graphics g){
                        super.paintComponent(g);
                        Graphics2D g2=(Graphics2D)g;
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                        int w=getWidth(), h=getHeight();

                        // 1. Арын хар-хөх gradient
                        GradientPaint bg=new GradientPaint(0,0,new Color(15,5,40),w,h,new Color(40,0,80));
                        g2.setPaint(bg);
                        g2.fillRoundRect(0,0,w,h,16,16);

                        // 2. Алтан гаднах хүрээ
                        for(int k=0;k<4;k++){
                            int al=220-k*35;
                            g2.setColor(new Color(200,150,30,al));
                            g2.setStroke(new BasicStroke(2f));
                            g2.drawRoundRect(5+k,5+k,w-10-k*2,h-10-k*2,14-k,14-k);
                        }

                        // 3. Ромб хээ
                        g2.setColor(new Color(140,60,220,40));
                        g2.setStroke(new BasicStroke(0.8f));
                        int s=20;
                        for(int xi=-s;xi<w+s;xi+=s)
                            for(int yi=-s;yi<h+s;yi+=s){
                                int[]px={xi,xi+s/2,xi+s,xi+s/2};
                                int[]py={yi+s/2,yi,yi+s/2,yi+s};
                                g2.drawPolygon(px,py,4);
                            }

                        // 4. Гол тойрог glow
                        int cx2=w/2, cy2=h/2, outerR=w/3;
                        for(int r=outerR;r>outerR-30;r-=4){
                            int al=(int)(18*(outerR-r+1));
                            g2.setColor(new Color(200,150,30,Math.min(al,100)));
                            g2.fillOval(cx2-r,cy2-r,r*2,r*2);
                        }
                        g2.setColor(new Color(255,200,50,200));
                        g2.setStroke(new BasicStroke(2.5f));
                        g2.drawOval(cx2-outerR,cy2-outerR,outerR*2,outerR*2);
                        g2.setColor(new Color(255,230,120,100));
                        g2.setStroke(new BasicStroke(1.5f));
                        int innerR=outerR-16;
                        g2.drawOval(cx2-innerR,cy2-innerR,innerR*2,innerR*2);

                        // 5. 8 цацрагт од
                        int[]starX=new int[16], starY=new int[16];
                        for(int k=0;k<16;k++){
                            double angle=Math.PI/8*k-Math.PI/2;
                            int r=(k%2==0)?outerR-10:outerR/2-4;
                            starX[k]=(int)(cx2+r*Math.cos(angle));
                            starY[k]=(int)(cy2+r*Math.sin(angle));
                        }
                        GradientPaint starGp=new GradientPaint(cx2-outerR,cy2,new Color(255,210,50,230),cx2+outerR,cy2,new Color(200,130,20,230));
                        g2.setPaint(starGp);
                        g2.fillPolygon(starX,starY,16);
                        g2.setColor(new Color(255,240,150,180));
                        g2.setStroke(new BasicStroke(1f));
                        g2.drawPolygon(starX,starY,16);

                        // 6. Дунд цэгэн цагаан
                        g2.setColor(new Color(255,250,220,240));
                        g2.fillOval(cx2-6,cy2-6,12,12);

                        // 7. Булангийн чимэглэл
                        int[][]corners={{14,14},{w-14,14},{14,h-14},{w-14,h-14}};
                        for(int[]c:corners){
                            g2.setColor(new Color(200,150,30,150));
                            g2.fillOval(c[0]-7,c[1]-7,14,14);
                            g2.setColor(new Color(255,200,50,200));
                            g2.setStroke(new BasicStroke(1.5f));
                            g2.drawOval(c[0]-7,c[1]-7,14,14);
                        }

                        // 8. Хар хүрээ
                        g2.setColor(new Color(0,0,0,180));
                        g2.setStroke(new BasicStroke(3f));
                        g2.drawRoundRect(1,1,w-2,h-2,16,16);
                    }
                };
            }
            lbl.setBounds(sx+i*(AI_HAND_W+gap),5,AI_HAND_W,AI_HAND_H);
            aiHandPanel.add(lbl);
        }
        aiHandPanel.revalidate(); aiHandPanel.repaint();
    }

    // ════════════════════════════════════════════════════════
    //  ANIMATION
    // ════════════════════════════════════════════════════════
    private void launchAnimation(AnimType type){
        if(animTimer!=null&&animTimer.isRunning())animTimer.stop();
        currentAnim=type; animPhase=AnimPhase.FLY; animProgress=0f; animAlpha=1f;
        impactRadius=0f; impactAlpha=0f; shakeFrames=0; sparks.clear();
        startX=getWidth()/2f; startY=getHeight()-200f;
        targetX=getWidth()/2f; targetY=getHeight()/2f-200f;
        animX=startX; animY=startY;
        if(type==AnimType.AXE){ startX=targetX+rng.nextInt(80)-40; startY=40; animX=startX; animY=startY; axeAngle=0; }
        if(type==AnimType.HEAL){ sparks.clear(); animProgress=0f; }
        animTimer=new Timer(12,e->tickAnimation()); animTimer.start();
    }

    private void tickAnimation(){
        switch(currentAnim){ case SWORD:tickSword();break; case FIREBALL:tickFireball();break; case AXE:tickAxe();break; case HEAL:tickHeal();break; default:animTimer.stop(); }
        repaint();
    }

    private void tickSword(){
        if(animPhase==AnimPhase.FLY){ animProgress+=0.045f; float t=easeInQuad(Math.min(animProgress,1f)); animX=startX+(targetX-startX)*t; animY=startY+(targetY-startY)*t; if(animProgress>=1f){animPhase=AnimPhase.IMPACT;impactRadius=0;impactAlpha=1f;} }
        else if(animPhase==AnimPhase.IMPACT){ impactRadius+=18f; impactAlpha-=0.06f; if(impactAlpha<=0){animPhase=AnimPhase.FADE;animAlpha=1f;} }
        else{ animAlpha-=0.07f; if(animAlpha<=0){currentAnim=AnimType.NONE;animTimer.stop();} }
    }

    private void tickFireball(){
        if(animPhase==AnimPhase.FLY){
            animProgress+=0.03f; float t=easeOutQuad(Math.min(animProgress,1f));
            float arc=(float)(-Math.sin(animProgress*Math.PI)*120);
            animX=startX+(targetX-startX)*t; animY=startY+(targetY-startY)*t+arc;
            if(animProgress>=1f){ animPhase=AnimPhase.IMPACT; impactRadius=0; impactAlpha=1f;
                for(int i=0;i<40;i++){ double a=rng.nextDouble()*2*Math.PI; float sp=4f+rng.nextFloat()*8f; sparks.add(new float[]{targetX,targetY,(float)(Math.cos(a)*sp),(float)(Math.sin(a)*sp),1f}); } }
        } else if(animPhase==AnimPhase.IMPACT){
            impactRadius+=12f; impactAlpha-=0.04f;
            for(float[]s:sparks){s[0]+=s[2];s[1]+=s[3];s[2]*=0.93f;s[3]=s[3]*0.93f+0.5f;s[4]-=0.03f;}
            sparks.removeIf(s->s[4]<=0); if(impactAlpha<=0&&sparks.isEmpty()){currentAnim=AnimType.NONE;animTimer.stop();}
        }
    }

    private void tickAxe(){
        if(animPhase==AnimPhase.FLY){
            animProgress+=0.04f; float t=easeInQuad(Math.min(animProgress,1f));
            animX=startX+(targetX-startX)*t; animY=startY+(targetY-startY)*t; axeAngle+=0.25;
            if(animProgress>=1f){ animPhase=AnimPhase.IMPACT; impactRadius=0; impactAlpha=1f; shakeFrames=18; screenShakeX=6; screenShakeY=6;
                for(int i=0;i<24;i++){ float ang=(float)(rng.nextDouble()*Math.PI); float sp=3f+rng.nextFloat()*6f; sparks.add(new float[]{targetX,targetY,(float)(Math.cos(ang)*sp),-(float)(Math.sin(ang)*sp),1f}); } }
        } else if(animPhase==AnimPhase.IMPACT){
            impactRadius+=20f; impactAlpha-=0.05f;
            for(float[]s:sparks){s[0]+=s[2];s[1]+=s[3];s[3]+=0.6f;s[4]-=0.05f;}
            sparks.removeIf(s->s[4]<=0); if(impactAlpha<=0&&sparks.isEmpty()){currentAnim=AnimType.NONE;animTimer.stop();}
        }
    }

    private void drawCurrentAnimation(Graphics2D g2){
        if(currentAnim==AnimType.NONE)return;
        switch(currentAnim){case SWORD:drawSword(g2);break;case FIREBALL:drawFireball(g2);break;case AXE:drawAxe(g2);break;case HEAL:drawHeal(g2);break;}
    }

    private void drawSword(Graphics2D g2){
        if(animPhase==AnimPhase.IMPACT||(animPhase==AnimPhase.FADE&&impactAlpha>0)){
            drawImpactRing(g2,targetX,targetY,impactRadius,impactAlpha,new Color(255,220,60),new Color(255,255,255));
            if(impactAlpha>0.4f)drawStarburst(g2,targetX,targetY,impactRadius,impactAlpha,8);
        }
        if(animPhase==AnimPhase.FLY||animPhase==AnimPhase.FADE){
            float alpha=animPhase==AnimPhase.FADE?animAlpha:1f;
            double angle=Math.atan2(targetY-startY,targetX-startX)+Math.PI/2;
            drawRotatedImage(g2,"images/sword.png",animX,animY,200,200,angle,alpha);
            if(animPhase==AnimPhase.FLY&&animProgress>0.05f)
                for(int gi=1;gi<=3;gi++){ float gt=easeInQuad(Math.max(0,animProgress-gi*0.06f)); drawRotatedImage(g2,"images/sword.png",startX+(targetX-startX)*gt,startY+(targetY-startY)*gt,200,200,angle,alpha*(0.25f/gi)); }
        }
    }

    private void drawFireball(Graphics2D g2){
        if(animPhase==AnimPhase.FLY){
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,0.35f)); g2.setColor(new Color(255,100,0)); g2.fillOval((int)animX-50,(int)animY-50,100,100);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,0.6f));  g2.setColor(new Color(255,160,30)); g2.fillOval((int)animX-32,(int)animY-32,64,64);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,0.95f)); g2.setColor(new Color(255,240,180)); g2.fillOval((int)animX-18,(int)animY-18,36,36);
            drawFireTrail(g2);
        }
        if(animPhase==AnimPhase.IMPACT){
            drawImpactRing(g2,targetX,targetY,impactRadius,impactAlpha,new Color(255,80,0),new Color(255,200,50));
            drawImpactRing(g2,targetX,targetY,impactRadius*0.6f,Math.min(1f,impactAlpha*1.5f),new Color(255,200,50),new Color(255,255,200));
            drawSparks(g2,new Color(255,120,0),new Color(255,230,50));
        }
    }

    private void drawFireTrail(Graphics2D g2){
        for(int i=1;i<=8;i++){
            float tp=Math.max(0,animProgress-i*0.025f), t=easeOutQuad(tp);
            float arc=(float)(-Math.sin(tp*Math.PI)*120);
            float r=Math.max(4f,28f-i*2);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,0.5f/i));
            g2.setColor(new Color(255,80+i*10,0));
            g2.fillOval((int)(startX+(targetX-startX)*t)-(int)r,(int)(startY+(targetY-startY)*t+arc)-(int)r,(int)r*2,(int)r*2);
        }
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,1f));
    }

    private void drawAxe(Graphics2D g2){
        if(animPhase==AnimPhase.FLY){
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,0.25f)); g2.setColor(new Color(200,230,255));
            for(int i=1;i<=5;i++){ float t=easeInQuad(Math.max(0,animProgress-i*0.04f)); int r=30-i*4; g2.fillOval((int)(startX+(targetX-startX)*t)-r,(int)(startY+(targetY-startY)*t)-r,r*2,r*2); }
            drawRotatedImage(g2,"images/axe.png",animX,animY,180,180,axeAngle,1f);
        }
        if(animPhase==AnimPhase.IMPACT){
            drawImpactRing(g2,targetX,targetY,impactRadius,impactAlpha,new Color(180,120,40),new Color(220,180,80));
            drawImpactRing(g2,targetX,targetY,impactRadius*0.5f,Math.min(1f,impactAlpha*1.4f),new Color(255,220,100),new Color(255,255,200));
            drawSparks(g2,new Color(180,140,80),new Color(240,210,130));
            drawRotatedImage(g2,"images/axe.png",targetX,targetY,180,180,Math.PI/6,impactAlpha);
        }
    }

    // ── HEAL ─────────────────────────────────────────────
    private void tickHeal(){
        animProgress+=0.018f;
        // Ногоон тоосонцор дээшээ дэгдэнэ
        if(rng.nextFloat()<0.6f){
            float px=getWidth()/2f + rng.nextInt(200)-100;
            float py=getHeight()-180f + rng.nextInt(60);
            float vx=rng.nextFloat()*2f-1f;
            float vy=-(3f+rng.nextFloat()*4f);
            sparks.add(new float[]{px,py,vx,vy,1f});
        }
        for(float[]s:sparks){ s[0]+=s[2]; s[1]+=s[3]; s[3]+=0.04f; s[2]*=0.98f; s[4]-=0.022f; }
        sparks.removeIf(s->s[4]<=0);
        if(animProgress>=1f){
            sparks.clear();
            currentAnim=AnimType.NONE;
            animTimer.stop();
        }
    }

    private void drawHeal(Graphics2D g2){
        int cx2=getWidth()/2, cy2=getHeight()-120;

        // 1. Дэлгэц бүхэлд ногоон overlay
        float pulse=(float)(Math.sin(animProgress*Math.PI));
        float overlayA=Math.max(0.001f, Math.min(0.25f, pulse*0.28f));
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, overlayA));
        g2.setColor(new Color(0,255,80));
        g2.fillRect(0,0,getWidth(),getHeight());

        // 2. Тойрог долгион — гурван давхар
        for(int k=0;k<3;k++){
            float phase=Math.min(1f,(animProgress*1.4f - k*0.15f));
            if(phase<=0) continue;
            float r=phase*260f;
            float alpha=Math.max(0.001f, Math.min(1f,(1f-phase)*0.55f));
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2.setColor(new Color(0,220,80));
            g2.setStroke(new BasicStroke(Math.max(1f,4f-k)));
            g2.drawOval((int)(cx2-r),(int)(cy2-r),(int)(r*2),(int)(r*2));
        }

        // 3. Гол гэрэл — RadialGradient бишгүй энгийн fillOval
        float coreA=Math.max(0.001f, Math.min(0.8f, pulse*0.8f));
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, coreA));
        g2.setColor(new Color(100,255,140));
        g2.fillOval(cx2-80,cy2-80,160,160);
        g2.setColor(new Color(200,255,210));
        g2.fillOval(cx2-45,cy2-45,90,90);
        g2.setColor(new Color(240,255,240));
        g2.fillOval(cx2-18,cy2-18,36,36);

        // 4. + тэмдэг
        float crossA=Math.max(0.001f, Math.min(1f, pulse*1.2f));
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, crossA));
        g2.setColor(new Color(100,255,140));
        g2.setStroke(new BasicStroke(10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(cx2,cy2-40,cx2,cy2+40);
        g2.drawLine(cx2-40,cy2,cx2+40,cy2);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(cx2,cy2-40,cx2,cy2+40);
        g2.drawLine(cx2-40,cy2,cx2+40,cy2);

        // 5. Тоосонцор
        for(float[]s:sparks){
            if(s[4]<=0) continue;
            float sa=Math.max(0.001f,Math.min(1f,s[4]));
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,sa));
            int sr=(int)(5*s[4])+2;
            g2.setColor(new Color(100,255,140,(int)(sa*120)));
            g2.fillOval((int)s[0]-sr-2,(int)s[1]-sr-2,(sr+2)*2,(sr+2)*2);
            g2.setColor(new Color(200,255,200,(int)(sa*230)));
            g2.fillOval((int)s[0]-sr,(int)s[1]-sr,sr*2,sr*2);
        }

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,1f));
        g2.setStroke(new BasicStroke(1f));
    }

    private void drawImpactRing(Graphics2D g2,float cx,float cy,float r,float alpha,Color o,Color i){
        if(alpha<=0||r<=0)return;
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,Math.min(1f,alpha)*0.8f));
        g2.setColor(o);g2.setStroke(new BasicStroke(6f));g2.drawOval((int)(cx-r),(int)(cy-r),(int)(r*2),(int)(r*2));
        g2.setColor(i);g2.setStroke(new BasicStroke(3f));float r2=r*0.6f;g2.drawOval((int)(cx-r2),(int)(cy-r2),(int)(r2*2),(int)(r2*2));
        g2.setStroke(new BasicStroke(1f));g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,1f));
    }

    private void drawStarburst(Graphics2D g2,float cx,float cy,float r,float alpha,int rays){
        if(alpha<=0.4f)return;
        float starAlpha=Math.min(1f,Math.max(0f,(alpha-0.4f)*2f));
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,starAlpha));
        g2.setColor(new Color(255,255,120));g2.setStroke(new BasicStroke(2.5f));
        for(int i=0;i<rays;i++){ double a=i*Math.PI*2/rays; g2.drawLine((int)(cx+Math.cos(a)*20),(int)(cy+Math.sin(a)*20),(int)(cx+Math.cos(a)*(20+r*0.8f)),(int)(cy+Math.sin(a)*(20+r*0.8f))); }
        g2.setStroke(new BasicStroke(1f));g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,1f));
    }

    private void drawSparks(Graphics2D g2,Color c1,Color c2){
        for(float[]s:sparks){ if(s[4]<=0)continue; g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,Math.min(1f,s[4]))); g2.setColor(s[4]>0.5f?c1:c2); int sr=(int)(4*s[4])+1; g2.fillOval((int)s[0]-sr,(int)s[1]-sr,sr*2,sr*2); }
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,1f));
    }

    private void drawRotatedImage(Graphics2D g2,String path,float cx,float cy,int w,int h,double angle,float alpha){
        ImageIcon icon=getImageIcon(path); Graphics2D g2r=(Graphics2D)g2.create();
        g2r.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,Math.max(0f,alpha))); g2r.rotate(angle,cx,cy);
        if(icon!=null) g2r.drawImage(icon.getImage(),(int)(cx-w/2f),(int)(cy-h/2f),w,h,null);
        else{ if(path.contains("sword"))drawFallbackSword(g2r,(int)cx,(int)cy); else if(path.contains("axe"))drawFallbackAxe(g2r,(int)cx,(int)cy); }
        g2r.dispose();
    }

    private void drawFallbackSword(Graphics2D g2,int cx,int cy){ g2.setColor(new Color(200,220,255)); int[]bx={cx-8,cx+8,cx+4,cx,cx-4},by={cy+60,cy+60,cy-20,cy-90,cy-20}; g2.fillPolygon(bx,by,5); g2.setColor(Color.WHITE);g2.setStroke(new BasicStroke(2f));g2.drawLine(cx,cy-90,cx-8,cy+60); g2.setColor(new Color(180,140,60));g2.fillRoundRect(cx-30,cy+50,60,14,6,6); g2.setColor(new Color(120,80,40));g2.fillRoundRect(cx-6,cy+64,12,35,4,4); }
    private void drawFallbackAxe(Graphics2D g2,int cx,int cy){ g2.setColor(new Color(160,160,160)); int[]ax={cx,cx+50,cx+50,cx,cx-10},ay={cy-60,cy-30,cy+10,cy+20,cy-20}; g2.fillPolygon(ax,ay,5); g2.setColor(new Color(100,70,30));g2.fillRoundRect(cx-5,cy+20,10,60,4,4); }

    private float easeInQuad(float t){ return t*t; }
    private float easeOutQuad(float t){ return 1-(1-t)*(1-t); }

    // ════════════════════════════════════════════════════════
    //  GAME LOGIC
    // ════════════════════════════════════════════════════════
    private void playTurn(int index){
        if(gameOver)return;
        Card pCard=human.hand.get(index);
        if(human.mana<pCard.getManaCost()){showManaWarning();return;}
        String name=pCard.getName().toLowerCase();
        if(pCard instanceof AttackCard){
            if(name.equals("sword"))launchAnimation(AnimType.SWORD);
            else if(name.equals("fireball"))launchAnimation(AnimType.FIREBALL);
            else if(name.equals("axe"))launchAnimation(AnimType.AXE);
        }
        if(pCard instanceof HealCard) launchAnimation(AnimType.HEAL);
        if(pCard instanceof CreatureCard){ if(cardsOnField.size()<5){human.mana-=pCard.getManaCost();cardsOnField.add(pCard);human.hand.remove(index);} }
        else{
            human.mana-=pCard.getManaCost();
            // ✅ BuffCard — талбайн бүх creature-д +2/+2
            if(pCard instanceof BuffCard){
                for(Card c : cardsOnField){
                    c.attack += 2;
                    c.hp     += 2;
                }
                logLabel.setText("<html><center>✨ Бүх creature +2/+2 авлаа!</center></html>");
                logLabel.setForeground(new Color(180,255,100));
                launchAnimation(AnimType.HEAL); // ногоон glow effect
            } else {
                pCard.applyEffect(human,ai);
            }
            human.hand.remove(index);
            if(pCard instanceof AttackCard) triggerAIDamage();
        }
        updateStatus(); checkGameOver();
    }

    private void startAITurn(){
        if(gameOver)return;
        isAITurnProcessing=true; passTurnBtn.setEnabled(false);
        logLabel.setText("<html><center>AI-ийн ээлж...</center></html>"); logLabel.setForeground(Color.RED);
        Timer t=new Timer(1500,e->{
            if(!ai.hand.isEmpty()){ Card aiC=ai.hand.get(0); if(ai.mana>=aiC.getManaCost()){ showAICardVisual(aiC.getName().toLowerCase()); showEnemyAction(aiC.getName()); if(aiC instanceof CreatureCard){if(aiFieldCards.size()<5)aiFieldCards.add(aiC);}else aiC.applyEffect(ai,human); ai.mana-=aiC.getManaCost(); ai.hand.remove(0); } }
            if(!aiFieldCards.isEmpty()){
                if(!cardsOnField.isEmpty()) processCombat(aiFieldCards.get(0),cardsOnField.get(0),false);
                else { human.hp-=aiFieldCards.get(0).attack; triggerPlayerDamage(); }
            }
            finalizeRound();
        });
        t.setRepeats(false); t.start();
    }

    private void finalizeRound(){
        if(checkGameOver())return;
        currentRound++; human.mana=Math.min(currentRound,10); ai.mana=Math.min(currentRound,10);
        drawCard(human,humanDeck); drawCard(ai,aiDeck);
        isAITurnProcessing=false; passTurnBtn.setEnabled(true);
        logLabel.setText("<html><center>Чиний ээлж...</center></html>"); logLabel.setForeground(Color.CYAN);
        updateStatus();
    }

    private boolean checkGameOver(){
        if(human.hp<=0||ai.hp<=0){ gameOver=true; passTurnBtn.setEnabled(false);
            String msg=(human.hp<=0&&ai.hp<=0)?"🤝 ТЭНЦЛЭЭ!":(human.hp<=0?"💀 ТА ЯЛАГДЛАА!":"🎉 ТА ЯЛЛАА!");
            logLabel.setText("<html><center>"+msg+"</center></html>"); logLabel.setForeground(Color.YELLOW); logLabel.setFont(new Font("Tahoma",Font.BOLD,36)); return true; }
        return false;
    }

    private void showManaWarning(){ manaWarningLabel.setVisible(true); new Timer(1200,e->manaWarningLabel.setVisible(false)).start(); }
    private void showAICardVisual(String name){ ImageIcon icon=getImageIcon("images/"+name+".png"); if(icon!=null){aiCardVisualLabel.setIcon(new ImageIcon(icon.getImage().getScaledInstance(120,170,Image.SCALE_SMOOTH)));aiCardVisualLabel.setVisible(true);new Timer(1500,e->aiCardVisualLabel.setVisible(false)).start();} }
    private void showEnemyAction(String n){ enemyActionLabel.setText("AI: "+n.toUpperCase()); enemyActionLabel.setVisible(true); new Timer(1500,e->enemyActionLabel.setVisible(false)).start(); }

    // ════════════════════════════════════════════════════════
    //  CARD DRAWING HELPERS
    // ════════════════════════════════════════════════════════
    private void drawDragEffect(Graphics2D g2){
        // Drag trail — чирэх ул мөр
        for(int i=0;i<dragTrail.size();i++){
            float alpha=(float)(i+1)/dragTrail.size();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,alpha*0.6f));
            g2.setColor(new Color(255,(int)(100*(1-alpha)),0));
            g2.fillOval((int)(dragTrail.get(i).x-3),(int)(dragTrail.get(i).y-3),6,6);
        }
        // Чирэгдэж буй карт — налсан байдалтай
        int dx=currentMousePos.x-dragStartPos.x;
        double tilt=Math.toRadians(Math.max(-15,Math.min(15,dx*0.1)));
        Graphics2D g2c=(Graphics2D)g2.create();
        g2c.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,0.85f));
        g2c.rotate(tilt,currentMousePos.x,currentMousePos.y);
        ImageIcon icon=getImageIcon("images/"+draggingCard.getName().toLowerCase()+".png");
        int gx=currentMousePos.x-55, gy=currentMousePos.y-75;
        if(icon!=null) g2c.drawImage(icon.getImage(),gx,gy,110,150,null);
        drawCardCornerStats(g2c,draggingCard,gx,gy,110,150);
        g2c.dispose();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,1f));
    }

    // ════════════════════════════════════════════════════════
    //  PROFILE ЗУРАГ + DAMAGE EFFECT
    // ════════════════════════════════════════════════════════

    /** Дугуй хэлбэртэй profile зураг + flash + shake */
    private void drawProfile(Graphics2D g2, Image img, int x, int y, boolean isAI){
        int size=70;

        // Shake offset
        int sx = isAI ? aiShakeX     : playerShakeX;
        int sy = isAI ? aiShakeY     : playerShakeY;
        x += sx; y += sy;

        Graphics2D g2c=(Graphics2D)g2.create();
        g2c.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);

        // Дугуй clip
        Ellipse2D circle=new Ellipse2D.Float(x,y,size,size);
        g2c.setClip(circle);

        // Зураг
        if(img!=null){
            g2c.drawImage(img,x,y,size,size,null);
        } else {
            // Fallback — өнгөт дугуй
            g2c.setColor(isAI ? new Color(180,40,40) : new Color(40,100,180));
            g2c.fillOval(x,y,size,size);
            g2c.setColor(Color.WHITE);
            g2c.setFont(new Font("Verdana",Font.BOLD,26));
            g2c.drawString(isAI?"👾":"😊", x+14, y+44);
        }

        // Улаан flash overlay
        float flash = isAI ? aiFlashAlpha : playerFlashAlpha;
        if(flash>0){
            g2c.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.min(1f,flash)));
            g2c.setColor(new Color(255,0,0));
            g2c.fillOval(x,y,size,size);
        }

        g2c.dispose();

        // Дугуй хүрээ
        g2.setColor(isAI ? new Color(220,60,60,200) : new Color(50,200,80,200));
        g2.setStroke(new BasicStroke(3f));
        g2.drawOval(x,y,size,size);
        g2.setStroke(new BasicStroke(1f));
    }

    /** Player damage авах үед дуудна */
    private void triggerPlayerDamage(){
        playerFlashAlpha=0.75f;
        playerShakeFrames=14;
        playerShakeX=6; playerShakeY=4;
        Timer t=new Timer(30, null);
        t.addActionListener(e->{
            playerFlashAlpha=Math.max(0f,playerFlashAlpha-0.08f);
            if(playerShakeFrames>0){
                playerShakeFrames--;
                playerShakeX=(playerShakeFrames>0)?(rng.nextInt(9)-4):0;
                playerShakeY=(playerShakeFrames>0)?(rng.nextInt(9)-4):0;
            }
            repaint();
            if(playerFlashAlpha<=0&&playerShakeFrames<=0) t.stop();
        });
        t.start();
    }

    /** AI damage авах үед дуудна */
    private void triggerAIDamage(){
        aiFlashAlpha=0.75f;
        aiShakeFrames=14;
        aiShakeX=6; aiShakeY=4;
        Timer t=new Timer(30, null);
        t.addActionListener(e->{
            aiFlashAlpha=Math.max(0f,aiFlashAlpha-0.08f);
            if(aiShakeFrames>0){
                aiShakeFrames--;
                aiShakeX=(aiShakeFrames>0)?(rng.nextInt(9)-4):0;
                aiShakeY=(aiShakeFrames>0)?(rng.nextInt(9)-4):0;
            }
            repaint();
            if(aiFlashAlpha<=0&&aiShakeFrames<=0) t.stop();
        });
        t.start();
    }

    private void showTooltip(Card card, int cardX, int cardPanelY){
        tooltipCard=card;
        int tw=180, th=165;
        int tx=cardX - tw - 8;
        if(tx < 5) tx=cardX + CARD_W + 8; // зүүн тал багтахгүй бол баруун тийш
        int ty=cardPanelY - th - 10;
        if(ty < 5) ty=5;
        tooltipPanel.setBounds(tx, ty, tw, th);
        tooltipPanel.setVisible(true);
        tooltipPanel.repaint();
    }

    private void hideTooltip(){
        tooltipCard=null;
        tooltipPanel.setVisible(false);
    }

    private Color getRarityColor(Rarity r){
        switch(r){ case COMMON:return new Color(190,190,190); case RARE:return new Color(40,120,255); case EPIC:return new Color(170,0,230); case LEGENDARY:return new Color(255,150,0); default:return Color.WHITE; }
    }

    private void drawCardCornerStats(Graphics2D g2,Card card,int x,int y,int w,int h){
        // Карт хэмжээнд тохируулсан badge хэмжээ
        int bw = Math.max(36, w/4);       // badge өргөн
        int bh = Math.max(22, h/10);      // badge өндөр
        int fs = Math.max(11, w/14);      // font хэмжээ
        int pad = 4;

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,1f));
        g2.setFont(new Font("Verdana",Font.BOLD,fs));

        // Attack badge (зүүн дээд) ⚔
        g2.setColor(new Color(0,0,0,180));
        g2.fillRoundRect(x+pad, y+pad, bw, bh, 8, 8);
        g2.setColor(new Color(255,160,30));
        g2.drawString("⚔"+card.attack, x+pad+4, y+pad+bh-5);

        // HP badge (баруун дээд) ❤
        g2.setColor(new Color(0,0,0,180));
        g2.fillRoundRect(x+w-bw-pad, y+pad, bw, bh, 8, 8);
        g2.setColor(new Color(255,80,80));
        g2.drawString("❤"+card.hp, x+w-bw-pad+4, y+pad+bh-5);

        // Mana badge (зүүн доод) 💧
        g2.setColor(new Color(0,0,0,180));
        g2.fillRoundRect(x+pad, y+h-bh-pad, bw, bh, 8, 8);
        g2.setColor(new Color(100,190,255));
        g2.drawString("💧"+card.getManaCost(), x+pad+4, y+h-pad-5);

        g2.setStroke(new BasicStroke(1f));
    }

    private JLabel createFieldLabel(Card card,int w,int h,boolean isAI){
        JLabel lbl=new JLabel(){ @Override protected void paintComponent(Graphics g){ super.paintComponent(g); Graphics2D g2=(Graphics2D)g; g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON); drawCardCornerStats(g2,card,0,0,getWidth(),getHeight()); } };
        lbl.setOpaque(true); lbl.setBackground(isAI?new Color(150,0,0,180):new Color(0,0,150,180));
        updateCardIcon(lbl,card.getName().toLowerCase(),w,h); return lbl;
    }

    private void refreshField(){
        fieldPanel.removeAll(); aiFieldPanel.removeAll(); int gap=25;
        for(int i=0;i<cardsOnField.size();i++){
            final Card card=cardsOnField.get(i); JLabel lbl=createFieldLabel(card,FIELD_CARD_W,FIELD_CARD_H,false);
            lbl.setBounds(i*(FIELD_CARD_W+gap),10,FIELD_CARD_W,FIELD_CARD_H);
            lbl.addMouseListener(new MouseAdapter(){
                public void mousePressed(MouseEvent e){ if(!isAITurnProcessing&&!gameOver){draggingCard=card;isDragging=true;dragTrail.clear();dragStartPos=SwingUtilities.convertPoint(lbl,e.getPoint(),getContentPane());currentMousePos=dragStartPos;} }
                public void mouseReleased(MouseEvent e){ if(isDragging){Point p=SwingUtilities.convertPoint(lbl,e.getPoint(),getContentPane());if(p.y<getHeight()/2&&!aiFieldCards.isEmpty())processCombat(draggingCard,aiFieldCards.get(0),true);else if(p.y<150){ai.hp-=draggingCard.attack; triggerAIDamage();}} isDragging=false;draggingCard=null;repaint();updateStatus();checkGameOver(); }
            });
            lbl.addMouseMotionListener(new MouseMotionAdapter(){ public void mouseDragged(MouseEvent e){ currentMousePos=SwingUtilities.convertPoint(lbl,e.getPoint(),getContentPane());dragTrail.add(new Point(currentMousePos));if(dragTrail.size()>TRAIL_LENGTH)dragTrail.remove(0);repaint(); } });
            fieldPanel.add(lbl);
        }
        for(int i=0;i<aiFieldCards.size();i++){ JLabel lbl=createFieldLabel(aiFieldCards.get(i),FIELD_CARD_W,FIELD_CARD_H,true); lbl.setBounds(i*(FIELD_CARD_W+gap),10,FIELD_CARD_W,FIELD_CARD_H); aiFieldPanel.add(lbl); }
        fieldPanel.revalidate();fieldPanel.repaint();aiFieldPanel.revalidate();aiFieldPanel.repaint();
    }

    private void refreshCards(){
        cardPanel.removeAll();
        int count=human.hand.size();
        if(count==0){ cardPanel.revalidate(); cardPanel.repaint(); return; }

        int panelW=cardPanel.getWidth();
        if(panelW<=0) panelW=getWidth()-300;

        int gap=14;
        int naturalW=count*CARD_W+(count-1)*gap;
        int step;
        if(naturalW<=panelW){
            step=CARD_W+gap;
        } else {
            step=Math.max(28,(panelW-CARD_W)/(count-1));
        }

        // ✅ Бүх картыг голд тэгш хуваарилна
        int totalSpan=(count-1)*step+CARD_W;
        int startX=(panelW-totalSpan)/2;

        for(int i=0;i<count;i++){
            final int index=i;
            Card card=human.hand.get(index);
            final int cx2=startX+i*step;
            JLabel lbl=new JLabel(){
                @Override protected void paintComponent(Graphics g){
                    super.paintComponent(g);
                    drawCardCornerStats((Graphics2D)g,card,0,0,getWidth(),getHeight());
                }
            };
            lbl.setBounds(cx2,5,CARD_W,CARD_H);
            updateCardIcon(lbl,card.getName().toLowerCase(),CARD_W,CARD_H);

            lbl.addMouseListener(new MouseAdapter(){
                public void mouseEntered(MouseEvent e){
                    if(!isAITurnProcessing&&!gameOver){
                        lbl.setBounds(cx2-10,0,HOVER_W,HOVER_H);
                        updateCardIcon(lbl,card.getName().toLowerCase(),HOVER_W,HOVER_H);
                        cardPanel.setComponentZOrder(lbl,0);
                        Point p=SwingUtilities.convertPoint(cardPanel,cx2,0,getContentPane());
                        showTooltip(card,p.x,p.y);
                    }
                }
                public void mouseExited(MouseEvent e){
                    lbl.setBounds(cx2,5,CARD_W,CARD_H);
                    updateCardIcon(lbl,card.getName().toLowerCase(),CARD_W,CARD_H);
                    cardPanel.setComponentZOrder(lbl,count-1-index);
                    hideTooltip();
                }
                public void mouseClicked(MouseEvent e){
                    if(!isAITurnProcessing&&!gameOver) playTurn(index);
                }
            });
            cardPanel.add(lbl);
            cardPanel.setComponentZOrder(lbl,0);
        }
        cardPanel.revalidate(); cardPanel.repaint();
    }

    // ════════════════════════════════════════════════════════
    //  DECK — Rarity жин систем
    // ════════════════════════════════════════════════════════
    private void initGame(){
        human=new HumanPlayer("Hero"); ai=new AIPlayer("Monster");
        createDeck(humanDeck); createDeck(aiDeck);
        // ✅ 4 карттай эхэлнэ
        for(int i=0;i<4;i++){ drawCard(human,humanDeck); drawCard(ai,aiDeck); }
    }

    private void createDeck(Stack<Card> deck){
        ArrayList<Card> pool=new ArrayList<>();

        // ── COMMON (жин 6) — хамгийн их гарна
        addWeighted(pool, new CreatureCard("Orc",   2,"D",Rarity.COMMON,   2,5),  6);
        addWeighted(pool, new AttackCard  ("sword", 2,"W",Rarity.COMMON,   5,0),  6);
        addWeighted(pool, new HealCard    ("apple", 1,"H",Rarity.COMMON,   0,5),  6);

        // ── RARE (жин 3)
        addWeighted(pool, new CreatureCard("Knight",3,"D",Rarity.RARE,     4,10), 3);
        addWeighted(pool, new AttackCard  ("axe",   4,"W",Rarity.RARE,     8,0),  2);
        addWeighted(pool, new HealCard    ("potion",2,"H",Rarity.RARE,     0,10), 2);
        addWeighted(pool, new AttackCard  ("fireball",3,"F",Rarity.RARE,   10,0), 2);
        addWeighted(pool, new BuffCard    ("buff",  3,"B",Rarity.RARE,     0,0),  2);

        // ── LEGENDARY (жин 1) — хамгийн ховор
        addWeighted(pool, new CreatureCard("Dragon",7,"D",Rarity.LEGENDARY,5,15), 1);

        Collections.shuffle(pool);
        deck.clear();
        for(Card c:pool) deck.push(c);
    }

    private void addWeighted(ArrayList<Card> pool,Card card,int count){
        for(int i=0;i<count;i++){
            if     (card instanceof CreatureCard) pool.add(new CreatureCard(card.getName(),card.getManaCost(),card.getDescription(),card.getRarity(),card.attack,card.hp));
            else if(card instanceof HealCard)     pool.add(new HealCard    (card.getName(),card.getManaCost(),card.getDescription(),card.getRarity(),card.attack,card.hp));
            else if(card instanceof AttackCard)   pool.add(new AttackCard  (card.getName(),card.getManaCost(),card.getDescription(),card.getRarity(),card.attack,card.hp));
            else if(card instanceof BuffCard)     pool.add(new BuffCard    (card.getName(),card.getManaCost(),card.getDescription(),card.getRarity(),card.attack,card.hp));
        }
    }

    private void drawCard(Player p,Stack<Card> deck){ if(p.hand.size()<5&&!deck.isEmpty())p.hand.add(deck.pop()); }

    private void processCombat(Card attacker,Card defender,boolean isAIDefender){
        defender.hp-=attacker.attack; attacker.hp-=defender.attack;
        // Damage effect
        if(isAIDefender) triggerAIDamage(); else triggerPlayerDamage();
        if(defender.hp<=0){if(isAIDefender)aiFieldCards.remove(defender);else cardsOnField.remove(defender);}
        if(attacker.hp<=0){if(isAIDefender)cardsOnField.remove(attacker);else aiFieldCards.remove(attacker);}
        updateStatus();
    }

    private void updateCardIcon(JLabel lbl,String name,int w,int h){ ImageIcon icon=getImageIcon("images/"+name+".png"); if(icon!=null)lbl.setIcon(new ImageIcon(icon.getImage().getScaledInstance(w,h,Image.SCALE_SMOOTH))); }
    private ImageIcon getImageIcon(String path){ java.net.URL u=getClass().getResource("/"+path); return (u!=null)?new ImageIcon(u):new ImageIcon(path); }

    private void updateStatus(){
        playerHPBar.setValue(human.hp);
        aiHPBar.setValue(ai.hp);
        playerManaBar.setValue(human.mana, Math.min(currentRound,10));
        manaLabel.setText("MANA: "+human.mana+"/"+Math.min(currentRound,10));
        refreshCards(); refreshField(); refreshAIHand();
    }

    public static void main(String[] args){ SwingUtilities.invokeLater(()->new GameGUI().setVisible(true)); }
}