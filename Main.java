import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.*;

public class Main extends JPanel implements ActionListener  { 

    private static Main instance;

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

    public static void main(String[] args) {
        JFrame frame = new JFrame("Chess");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // Create an instance of your custom class
        Main gamePanel = new Main();
        
        gamePanel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {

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
                    System.out.println(MovementManager.INSTANCE.promotionPiece );
                    if (MovementManager.INSTANCE.blackPromotionUI){
                        
                    }

                }else if (!MovementManager.INSTANCE.blackPromotionUI && !MovementManager.INSTANCE.whitePromotionUI ){

                    int row = (int) Math.floor(-newY/100);

                    int column = (int) Math.floor(-newX/100);

                    int posInAray = row * 8 + column;
                    

                    if ((((Board.atackSquares >>> posInAray) & 1L) != 0)) {
                        MovementManager.INSTANCE.movePiece(posInAray);
                    }else{MovementManager.INSTANCE.showAtackSquare(gamePanel.returnPiece(posInAray), posInAray);}

                    
                    
                    // First show attack squares for the clicked piece

                    //System.out.println(posInAray);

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

        timer = new Timer(10, this); 
        //test();
        timer.start();
    }

    public void handleSpacePressed() {
        if (!MovementManager.INSTANCE.turn){
            MovesGenerator.generateBlackMoves();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        // Timer tick: update game state if needed and repaint
        repaint();

        // Inside actionPerformed or a secondary timer task:
            int currentEval = EvaluationFuncion.Evaluate();
            JFrame topFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
            if (topFrame != null) {
                String turnIndicator = MovementManager.INSTANCE.turn ? "White to Move" : "Black to Move";
                topFrame.setTitle("Chess Engine | Eval: " + currentEval + " | " + turnIndicator + " | Depth: " + MovesGenerator.lastCompletedDepth);
            }

        if (MovementManager.INSTANCE.gameFinished){
            return;
        }
            
        if (MovementManager.INSTANCE.turn && MovementManager.INSTANCE.whiteAi){
            MovesGenerator.play();

        }else if (!MovementManager.INSTANCE.turn && MovementManager.INSTANCE.BlackAi){
            MovesGenerator.play();

        }
        
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // Clears the screen
        for (int c = 0; c < 8; c++) {
            for (int r = 0; r < 8; r++) {

                int araypos = 63-(c*8 + r);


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

                if (((Board.checkSquares >>>  araypos) & 1L) != 0){g.setColor(new Color(255,255,0));}
                if (((Board.kingCheckSquares >>>  araypos) & 1L) != 0){g.setColor(new Color(0,255,0));}
                if (((Board.move>>> araypos)& 1L ) == 1){g.setColor(new Color(122,122,0));}
                //if (Math.floor(araypos %8) != 0){g.setColor(new Color(255,0,0));}
                g.fillRect(r*100 +100, c *100 +100, 100, 100);
                
               g.setColor(new Color(0,0,0 , 25));

                if (((Board.atackSquares >>>  araypos) & 1L) != 0){g.fillOval(r*100 + 125, c*100 + 125, 50, 50);}
                if (((Board.captureSquares>>>  araypos) & 1L) != 0){g.fillOval(r*100 + 110, c*100 + 110, 80, 80);
                    g.setColor(new Color(0,0,0 , 10));
                    g.fillOval(r*100 + 125, c*100 + 125, 50, 50);
                }

                g.setColor(new Color(0,0,0));

                g.drawString(String.valueOf(araypos), (r ) *100 +100, (c ) * 100 + 200);
            }
        }

        if (MovementManager.INSTANCE.blackPromotionUI){
            g.drawImage(blackKnight, 300, 0, 100, 100, this);
            g.drawImage(blackRook, 400, 0, 100, 100, this);
            g.drawImage(blackQueen, 500, 0, 100, 100, this);
            g.drawImage(blackBishop, 600, 0, 100, 100, this);
        }
        
        if (MovementManager.INSTANCE.whitePromotionUI){
            g.drawImage(whiteKnight, 300, 900, 100, 100, this);
            g.drawImage(whiteRook, 400, 900, 100, 100, this);
            g.drawImage(whiteQueen, 500, 900, 100, 100, this);
            g.drawImage(whiteBishop, 600, 900, 100, 100, this);
        }

        int count = 0;

        int x = 800;
        int y = 800;

        for (int i = 0; i < 64; i++) {

            drawWhitePieces(x, y, i , g);
            
            drawBlackPieces(x, y, i , g);

            
            x = x - 100;
            if (count == 7){
                y = y - 100;
                x = 800;
                count = 0;
            }else{count++;}
            
        }
        
        
    }

    

    public void drawWhitePieces(int x,int y,  int i , Graphics g ){

        if (((Board.whitePawns >>> i) & 1L) != 0) {
            g.drawImage(whitePawn, x, y, 100, 100, this);
        }
        if (((Board.whiteBishops >>> i) & 1L) != 0) {
            g.drawImage(whiteBishop, x, y, 100, 100, this);
        }
        if (((Board.whiteRoocks >>> i) & 1L) != 0) {
            g.drawImage(whiteRook, x, y, 100, 100, this);
        }
        if (((Board.whiteKnights >>> i) & 1L) != 0) {
            g.drawImage(whiteKnight, x, y, 100, 100, this);
        }
        if (((Board.whiteQueen >>> i) & 1L) != 0) {
            g.drawImage(whiteQueen, x, y, 100, 100, this);
        }
        if (((Board.whiteKing >>> i) & 1L) != 0) {
            g.drawImage(whiteKing, x, y, 100, 100, this);
        }
    }

    public void drawBlackPieces(int x,int y,  int i , Graphics g ){

        if (((Board.blackPawns >>> i) & 1L) != 0) {
            g.drawImage(blackPawn, x, y, 100, 100, this);
        }
        if (((Board.blackBishops >>> i) & 1L) != 0) {
            g.drawImage(blackBishop, x, y, 100, 100, this);
        }
        if (((Board.blackRoocks >>> i) & 1L) != 0) {
            g.drawImage(blackRook, x, y, 100, 100, this);
        }
        if (((Board.blackKnights >>> i) & 1L) != 0) {
            g.drawImage(blackKnight, x, y, 100, 100, this);
        }
        if (((Board.blackQueen >>> i) & 1L) != 0) {
            g.drawImage(blackQueen, x, y, 100, 100, this);
        }
        if (((Board.blackKing >>> i) & 1L) != 0) {
            g.drawImage(blackKing, x, y, 100, 100, this);
        }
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
