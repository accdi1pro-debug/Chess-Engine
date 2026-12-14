import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.Random;
import javax.swing.*;

public class Main extends JPanel implements ActionListener  { 

    private static Main instance;

    private final MovementManager.State MSavedState;
    private final Board.State BSavedState;

    public Timer timer ;
    public Image whitePawn = new ImageIcon("src/Images/wp.png").getImage();
    public Image whiteBishop = new ImageIcon("src/Images/wb.png").getImage();
    public Image whiteKnight = new ImageIcon("src/Images/wkn.png").getImage();
    public Image whiteRook = new ImageIcon("src/Images/wr.png").getImage();
    public Image whiteQueen = new ImageIcon("src/Images/wq.png").getImage();
    public Image whiteKing = new ImageIcon("src/Images/wk.png").getImage();


    public Image blackPawn = new ImageIcon("src/Images/bp.png").getImage();
    public Image blackBishop = new ImageIcon("src/Images/bb.png").getImage();
    public Image blackKnight = new ImageIcon("src/Images/bkh.png").getImage();
    public Image blackRook = new ImageIcon("src/Images/br.png").getImage();
    public Image blackQueen = new ImageIcon("src/Images/bq.png").getImage();
    public Image blackKing = new ImageIcon("src/Images/bK.png").getImage();

    int angleDegrees = 0;
    int reverse = 0;
    int invert = 63;

    int Modes =0; // 0 = PVP 1 = WAI 2 = BAI 

    Random rand = new Random();

    // --- IA dans un thread séparé ---
    volatile boolean aiThinking = false;     // true pendant que l'IA réfléchit
    private volatile Board.State snapshot;   // échiquier affiché pendant la réflexion
    private int lastEval = 0;                // dernière évaluation, pour l'affichage

    public static void main(String[] args) {
        JFrame frame = new JFrame("Chess");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // Create an instance of your custom class
        Main gamePanel = new Main();
        
        gamePanel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {

                // L'IA réfléchit : on ignore les clics (ils modifieraient l'échiquier pendant le calcul)
                if (gamePanel.aiThinking) return;

                float x = e.getX();
                float y = e.getY();

                float newX = x -900;
                float newY = y -900;

                if ((x>900 || y>900 )||(x<100 ||y<100)){
                    if (MovementManager.INSTANCE.whitePromotionUI){
                        if (y>900){
                            if (x>300 && x<700){
                                if (x>600){
                                    MovementManager.INSTANCE.promotionPiece =4;
                                }else if (x>500){
                                    MovementManager.INSTANCE.promotionPiece =3;
                                }else if (x>400){
                                    MovementManager.INSTANCE.promotionPiece =2;
                                }else if (x>300){
                                    MovementManager.INSTANCE.promotionPiece =1;
                                }
                                MovementManager.INSTANCE.whitePromotion(MovementManager.INSTANCE.promotionsquare);
                            }
                        }
                    }
                    if (MovementManager.INSTANCE.blackPromotionUI){
                        if (y<100){
                            if (x>300 && x<700){
                                if (x>600){
                                    MovementManager.INSTANCE.promotionPiece =4;
                                }else if (x>500){
                                    MovementManager.INSTANCE.promotionPiece =3;
                                }else if (x>400){
                                    MovementManager.INSTANCE.promotionPiece =2;
                                }else if (x>300){
                                    MovementManager.INSTANCE.promotionPiece =1;
                                }
                                MovementManager.INSTANCE.blackPromotion(MovementManager.INSTANCE.promotionsquare);
                            }
                        }
                    }

                    //System.out.println("x = " + x + " y = " + y);
                    
                    if (x<70 &&y<40){
                        //System.out.println("f");
                        MovementManager.INSTANCE.resetState(gamePanel.MSavedState);
                        Board.resetState(gamePanel.BSavedState);

                        Board.move = 0L;
                        MovementManager.INSTANCE.BlackAi = false ;
                        MovementManager.INSTANCE.whiteAi = false ;

                    }else if (x<170 &&y<40 && x>130){
                        //System.out.println("ff");
                        gamePanel.Modes = 0;

                        MovementManager.INSTANCE.resetState(gamePanel.MSavedState);
                        Board.resetState(gamePanel.BSavedState);
                        Board.move = 0L;

                        MovementManager.INSTANCE.BlackAi = false ;
                        MovementManager.INSTANCE.whiteAi = false ;
                        gamePanel.Modes = 0;
                    }else if (x<230 &&y<40 && x>170){
                        //System.out.println("ft");
                        gamePanel.Modes = 2;
                        MovementManager.INSTANCE.resetState(gamePanel.MSavedState);
                        Board.resetState(gamePanel.BSavedState);
                        Board.move = 0L;

                        MovementManager.INSTANCE.BlackAi = false ;
                        MovementManager.INSTANCE.whiteAi = true ;
                    }else if (x<300 &&y<40 && x>230){
                        //System.out.println("Black AI");
                        gamePanel.Modes = 1;

                        MovementManager.INSTANCE.resetState(gamePanel.MSavedState);
                        Board.resetState(gamePanel.BSavedState);
                        Board.move = 0L;

                        MovementManager.INSTANCE.BlackAi = true ;
                        MovementManager.INSTANCE.whiteAi = false ;
                    }else if (x<330 &&y<40 && x>300){
                        System.out.println("???");
                        

                        MovementManager.INSTANCE.resetState(gamePanel.MSavedState);
                        Board.resetState(gamePanel.BSavedState);
                        Board.move = 0L;

                        if (gamePanel.rand.nextBoolean()){
                            MovementManager.INSTANCE.BlackAi = true ;
                            MovementManager.INSTANCE.whiteAi = false ;
                            gamePanel.Modes = 1;
                        }else{
                            MovementManager.INSTANCE.BlackAi = false ;
                            MovementManager.INSTANCE.whiteAi = true ;
                            gamePanel.Modes = 2;
                        }


                    }

                    



                }else {
                    if (!MovementManager.INSTANCE.blackPromotionUI && !MovementManager.INSTANCE.whitePromotionUI ){

                    int row = (int) Math.floor(-newY/100);

                    int column = (int) Math.floor(-newX/100);

                    int posInAray =  Math.abs(gamePanel.invert - (row * 8 + column));
                    

                    if ((((Board.atackSquares >>> posInAray) & 1L) != 0)) {
                        MovementManager.INSTANCE.movePiece(posInAray);
                    }else{MovementManager.INSTANCE.showAtackSquare(gamePanel.returnPiece(posInAray), posInAray);}


                    }

                    
                }
            }
        });

        frame.add(gamePanel);
        frame.pack(); // Shrinks the window perfectly around your 600x600 panel
        frame.setLocationRelativeTo(null); // Centers the window on your screen
        frame.setVisible(true);
        gamePanel.setBackground(Color.DARK_GRAY);

        
    }

    public static Main getInstance() {
        return instance;
    }

    public Main (){
        instance = this;
        this.setPreferredSize(new Dimension(1000, 1000));
        this.setFocusable(true);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                    handleSpacePressed();
                }
            }
        });

        MagicBitBoards.init();
        MovementManager.INSTANCE.updateWhiteBoard();
        MovementManager.INSTANCE.updateBlackBoard();
        MovementManager.INSTANCE.updateBoard();



        // Le timer ne sert plus qu'à rafraîchir l'affichage et à lancer l'IA (30 ms = ~33 images/s)
        timer = new Timer(30, this);

        MSavedState = MovementManager.INSTANCE.captureState();
        BSavedState = Board.captureState();


        timer.start();
    }

    public void handleSpacePressed() {
        if (!MovementManager.INSTANCE.turn){
            MovesGenerator.generateBlackMoves();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        // Pendant que l'IA réfléchit, l'état global (Board, MovementManager) change sans arrêt :
        // on ne lit rien, on se contente de redessiner la copie (snapshot).
        if (aiThinking) {
            repaint();
            return;
        }

        switch (Modes) {
            case 0:
                if (MovementManager.INSTANCE.turn) {
                    angleDegrees = 0;
                    reverse = 63;
                    invert = 0;
                } else {
                    angleDegrees = 0;
                    reverse = 0;
                    invert = 63;
                }
                break;
            case 1:
                angleDegrees = 0;
                reverse = 63;
                invert = 0;
                break;
            case 2:
                angleDegrees = 0;
                reverse = 0;
                invert = 63;
                break;
        }

        // Evaluate() modifie l'état global : on ne l'appelle que quand l'IA ne réfléchit pas
        lastEval = EvaluationFuncion.Evaluate();
        JFrame topFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
        if (topFrame != null) {
            String turnIndicator = MovementManager.INSTANCE.turn ? "White to Move" : "Black to Move";
            topFrame.setTitle("Chess Engine | Eval: " + lastEval + " | " + turnIndicator + " | Depth: " + MovesGenerator.lastCompletedDepth);
        }

        if (!MovementManager.INSTANCE.gameFinished && isAiTurn()) {
            startAi();
        }

        repaint();
    }

    /** True si c'est à l'IA de jouer. */
    private boolean isAiTurn() {
        MovementManager mm = MovementManager.INSTANCE;
        return (mm.turn && mm.whiteAi) || (!mm.turn && mm.BlackAi);
    }

    /** Lance la réflexion de l'IA sur un autre thread : la fenêtre reste réactive. */
    private void startAi() {
        aiThinking = true;
        snapshot = Board.captureState();   // photo de l'échiquier, affichée pendant la réflexion

        new SwingWorker<Move, Void>() {
            @Override
            protected Move doInBackground() {
                // tourne sur un AUTRE thread que celui de Swing
                return MovesGenerator.findBestMove(MovesGenerator.TIME_LIMIT_MS);
            }

            @Override
            protected void done() {
                // revient automatiquement sur le thread de Swing
                try {
                    Move m = get();
                    if (m != null) {
                        MovesGenerator.Move(m);   // on joue le coup trouvé
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
                snapshot = null;
                aiThinking = false;
                repaint();
            }
        }.execute();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // Clears the screen

        // Pendant la réflexion de l'IA, on dessine la photo prise avant le calcul,
        // jamais l'échiquier global que la recherche modifie en permanence.
        Board.State s = (snapshot != null) ? snapshot : Board.captureState();
        boolean thinking = aiThinking;
        for (int c = 0; c < 8; c++) {
            for (int r = 0; r < 8; r++) {

                int araypos = Math.abs(reverse - (c*8 + r));


                if (r %2 ==0){
                    g.setColor(new Color(119, 149, 86));
                    if (c %2 ==0){
                        g.setColor(new Color(235, 236, 208));
                    }
                }
                if (r %2 !=0){
                    g.setColor(new Color(235, 236, 208));
                    if (c %2 ==0){
                        g.setColor(new Color(119, 149, 86));
                    }
                }

                //if (((Board.checkSquares >>>  araypos) & 1L) != 0){g.setColor(new Color(255,255,0));}
                //if (((Board.kingCheckSquares >>>  araypos) & 1L) != 0){g.setColor(new Color(0,255,0));}
                if (((s.move()>>> araypos)& 1L ) == 1){g.setColor(new Color(255,255,0));}
                //if (Math.floor(araypos %8) != 0){g.setColor(new Color(255,0,0));}
                g.fillRect(r*100 +100, c *100 +100, 100, 100);
                
                g.setColor(new Color(0,0,0 , 25));

                if (((s.atackSquares() >>>  araypos) & 1L) != 0){g.fillOval(r*100 + 125, c*100 + 125, 50, 50);}//draw atack squares
                if (((s.captureSquares()>>>  araypos) & 1L) != 0){g.fillOval(r*100 + 110, c*100 + 110, 80, 80);//draw move squares

                    g.setColor(new Color(0,0,0 , 10));
                    g.fillOval(r*100 + 125, c*100 + 125, 50, 50);
                }

                

                g.setColor(new Color(0,0,0));

                

                g.drawString(String.valueOf(araypos), (r ) *100 +100, (c ) * 100 + 200);

                
            }
        }

        if (!thinking && MovementManager.INSTANCE.blackPromotionUI){
            g.drawImage(blackKnight, 300, 0, 100, 100, this);
            g.drawImage(blackRook, 400, 0, 100, 100, this);
            g.drawImage(blackQueen, 500, 0, 100, 100, this);
            g.drawImage(blackBishop, 600, 0, 100, 100, this);
        }
        
        if (!thinking && MovementManager.INSTANCE.whitePromotionUI){
            g.drawImage(whiteKnight, 300, 900, 100, 100, this);
            g.drawImage(whiteRook, 400, 900, 100, 100, this);
            g.drawImage(whiteQueen, 500, 900, 100, 100, this);
            g.drawImage(whiteBishop, 600, 900, 100, 100, this);
        }

        int count = 0;

        int x = 800;
        int y = 800;

        for (int i = 0; i < 64; i++) {

            drawWhitePieces(x, y, Math.abs(invert -i) , g, s);
            
            drawBlackPieces(x, y,  Math.abs(invert -i) , g, s);

            x = x - 100;
            if (count == 7){
                y = y - 100;
                x = 800;
                count = 0;
            }else{count++;}
            
        }

        if (MovementManager.INSTANCE.BlackAi || MovementManager.INSTANCE.whiteAi){
            String status = thinking ? "L'IA reflechit..."
                    : (MovementManager.INSTANCE.turn ? "White to Move" : "Black to Move");
            g.drawString("Chess Engine | Eval: " + lastEval + " | " + status
                    + " | Depth: " + MovesGenerator.lastCompletedDepth, 325 , 950);
        }

        
        g.setColor(new Color(255,255,255));

        g.fillRect(0 , 0, 330, 40);

        g.drawRect(0 , 0, 330, 40);

        g.setColor(new Color(0,0,0));

        //reset button 
        g.drawString("RESET", 15, 25);

        // modes
        g.drawString("MODES :", 80, 25);

        // PVP
        g.drawString("PVP ;", 140, 25); //140 a 180

        //White AI
        g.drawString("White AI ;", 180, 25);

        //BLack AI
        g.drawString("Black AI ;", 240, 25);


        g.drawString(" ??? ", 300, 25);
        
        
    }

    public void drawWhitePieces(int x,int y,  int i , Graphics g, Board.State s ){

        Graphics2D g2 = (Graphics2D) g.create();

        // 2. Rotate around the center of this 100x100 square (x + 50, y + 50)
        g2.rotate(Math.toRadians(angleDegrees), x + 50, y + 50);

        if (((s.whitePawns() >>> i) & 1L) != 0) {
            g2.drawImage(whitePawn, x, y, 100, 100, this);
        }
        if (((s.whiteBishops() >>> i) & 1L) != 0) {
            g2.drawImage(whiteBishop, x, y, 100, 100, this);
        }
        if (((s.whiteRoocks() >>> i) & 1L) != 0) {
            g2.drawImage(whiteRook, x, y, 100, 100, this);
        }
        if (((s.whiteKnights() >>> i) & 1L) != 0) {
            g2.drawImage(whiteKnight, x, y, 100, 100, this);
        }
        if (((s.whiteQueen() >>> i) & 1L) != 0) {
            g2.drawImage(whiteQueen, x, y, 100, 100, this);
        }
        if (((s.whiteKing() >>> i) & 1L) != 0) {
            g2.drawImage(whiteKing, x, y, 100, 100, this);
        }
        g2.dispose(); // libere la copie du contexte graphique
    }

    public void drawBlackPieces(int x,int y,  int i , Graphics g, Board.State s ){

        Graphics2D g2 = (Graphics2D) g.create();

        g2.rotate(Math.toRadians(angleDegrees), x + 50, y + 50);

        if (((s.blackPawns() >>> i) & 1L) != 0) {
            g2.drawImage(blackPawn, x, y, 100, 100, this);
        }
        if (((s.blackBishops() >>> i) & 1L) != 0) {
            g2.drawImage(blackBishop, x, y, 100, 100, this);
        }
        if (((s.blackRoocks() >>> i) & 1L) != 0) {
            g2.drawImage(blackRook, x, y, 100, 100, this);
        }
        if (((s.blackKnights() >>> i) & 1L) != 0) {
            g2.drawImage(blackKnight, x, y, 100, 100, this);
        }
        if (((s.blackQueen() >>> i) & 1L) != 0) {
            g2.drawImage(blackQueen, x, y, 100, 100, this);
        }
        if (((s.blackKing() >>> i) & 1L) != 0) {
            g2.drawImage(blackKing, x, y, 100, 100, this);
        }
        g2.dispose(); // libere la copie du contexte graphique
    }

    public int returnPiece(int i ){

        if (((Board.whitePawns >>> i) & 1L) != 0) {
            return 1;
        }
        if (((Board.whiteBishops >>> i) & 1L) != 0) {
            return 2;
        }
        if (((Board.whiteRoocks >>> i) & 1L) != 0) {
            return 3;
        }
        if (((Board.whiteKnights >>> i) & 1L) != 0) {
            return 5;
        }
        if (((Board.whiteQueen >>> i) & 1L) != 0) {
            return 4;
        }
        if (((Board.whiteKing >>> i) & 1L) != 0) {
            return 6;
        }
        
        if (((Board.blackPawns >>> i) & 1L) != 0) {
            return 7;
        }
        if (((Board.blackBishops >>> i) & 1L) != 0) {
            return 8;
        }
        if (((Board.blackRoocks >>> i) & 1L) != 0) {
            return 9;
        }
        if (((Board.blackKnights >>> i) & 1L) != 0) {
            return 11;
        }
        if (((Board.blackQueen >>> i) & 1L) != 0) {
            return 10;
        }
        if (((Board.blackKing >>> i) & 1L) != 0) {
            return 12;
        }
        
        return 0;
    }

}