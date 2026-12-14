

public class MovementManager {
    public static final MovementManager INSTANCE = new MovementManager();

    public  int pieceMoved = 0;
    public  int pieceMovedPos = 0;

    public  int SpieceMoved = 0;
    public  int SpieceMovedPos = 0;
    public  boolean isCapture = false;
    public  int pieceCapuredSquare = 0;
    public  int pieceCapured = 0;

    public  boolean WhiteKingHasBeenMoved = false;
    public  boolean blackKingHasBeenMoved = false;

    public  boolean WhiteKingHasBeenChecked = false;
    public  boolean blackKingHasBeenChecked = false;

    public  int whiteKingPos = 3;
    public  int blackKingPos = 59;

    public  boolean whiteIsInCheck = false ;
    public  boolean blackIsInCheck = false ;

    public  boolean turn = true ;

    public  boolean gameFinished = false ;

    public  boolean whitePromotionUI = false;
    public  boolean blackPromotionUI = false;

    public  int promotionPiece = 0;
    public  int promotionsquare = 0;

    public  boolean WhiteLeftRookHasBeenMoved = false;
    public  boolean WhiteRightRookHasBeenMoved = false;

    public  boolean BlackLeftRookHasBeenMoved = false;
    public  boolean BlackRightRookHasBeenMoved = false;

    public  boolean BlackAi = false ;
    public  boolean whiteAi = false ;

    public  int won =0;

    public  int count = 0;

    // keys of all the positions of the game, to find repetitions
    public  long[] history = new long[2048];
    public  int historyCount = 0;

    public  void showAtackSquare(int pieceType , int arayPos){
        if (gameFinished){
            return;
        }
        Board.atackSquares = 0;
        pieceMoved = pieceType;
        pieceMovedPos = arayPos;
        Board.captureSquares = 0;
        
        if (turn == true){
            switch (pieceType) {
                case 1 -> WPMouvement(arayPos);
                case 2 -> WBMouvement(arayPos);
                case 3 -> WRMouvement(arayPos);
                case 4 -> WQMouvement(arayPos);
                case 5 -> WKNMovement(arayPos);
                case 6 -> WKMovement(arayPos);
                default -> { }
            }
        } else {
            switch (pieceType) {
                case 7 -> BPMouvement(arayPos);
                case 8 -> BBMouvement(arayPos);
                case 9 -> BRMouvement(arayPos);
                case 10 -> BQMouvement(arayPos);
                case 11 -> BKNMovement(arayPos);
                case 12 -> BKMovement(arayPos);
                default -> { }
            }
        }

    }
    
    public  void movePiece(int arayPos ){
        Board.move = 0L;

        if (((Board.atackSquares >>> arayPos) & 1L) == 0){
            return;
        }
        isCapture = false;
        pieceCapured = 0;
        pieceCapuredSquare = -1;
        long curentBoard = 0 ;

        if (turn == true){
            switch (pieceMoved) {
                case 1 -> curentBoard = Board.whitePawns ;
                case 2 -> curentBoard = Board.whiteBishops ;
                case 3 -> {
                    if (pieceMovedPos == 0){
                        WhiteRightRookHasBeenMoved=true;
                    }
                    if (pieceMovedPos == 7){
                        WhiteLeftRookHasBeenMoved=true;
                    }
                    curentBoard = Board.whiteRoocks ;
                }
                case 4 -> curentBoard = Board.whiteQueen ;
                case 5 -> curentBoard = Board.whiteKnights ;
                case 6 -> {
                    // the king only moves 2 squares when castling
                    if (pieceMovedPos == 3 && arayPos == 1){
                        Board.whiteRoocks ^= (1L) ;

                        Board.whiteRoocks ^= (1L << 2) ;
                    }
                    if (pieceMovedPos == 3 && arayPos == 5){
                        Board.whiteRoocks ^= (1L << 7) ;

                        Board.whiteRoocks ^= (1L << 4) ;
                    }
                    whiteKingPos = arayPos;
                    WhiteKingHasBeenMoved = true;
                    curentBoard = Board.whiteKing ; 
                }
                default -> { }
            }
        }else{
            switch (pieceMoved) {
                case 7 -> curentBoard = Board.blackPawns ;
                case 8 -> curentBoard = Board.blackBishops ;
                case 9 -> {
                    if (pieceMovedPos == 56){
                        BlackRightRookHasBeenMoved=true;
                    }
                    if (pieceMovedPos == 63){
                        BlackLeftRookHasBeenMoved=true;
                    }
                    curentBoard = Board.blackRoocks ;
                }
                case 10 -> curentBoard = Board.blackQueen ;
                case 11 -> curentBoard = Board.blackKnights ;
                case 12 -> {
                    // the king only moves 2 squares when castling
                    if (pieceMovedPos == 59 && arayPos == 61){
                        Board.blackRoocks ^= (1L << 63) ;

                        Board.blackRoocks ^= (1L << 60) ;
                    }
                    if (pieceMovedPos == 59 && arayPos == 57){
                        Board.blackRoocks ^= (1L << 56) ;

                        Board.blackRoocks ^= (1L << 58) ;
                    }
                    blackKingHasBeenMoved = true;
                    blackKingPos = arayPos;
                    curentBoard = Board.blackKing ;
                }
                default -> { }
            }
        }

        if (pieceMoved == 1 ||pieceMoved ==7){
            count =0;
        }else{
            count++;
        }
        

        if (((Board.captureSquares >>> arayPos) & 1L) != 0) {
            pieceCapuredSquare =arayPos;
            isCapture = true;
            count =0;
            removePiece(arayPos);

            // a rook taken on its corner can't castle anymore
            if (arayPos == 0) WhiteRightRookHasBeenMoved = true;
            if (arayPos == 7) WhiteLeftRookHasBeenMoved = true;
            if (arayPos == 56) BlackRightRookHasBeenMoved = true;
            if (arayPos == 63) BlackLeftRookHasBeenMoved = true;
        }

        curentBoard ^= (1L << pieceMovedPos) ;

        curentBoard ^= (1L << arayPos) ;


        if (pieceMoved == 1 && arayPos >= 56 ){
            
            if (whiteAi || MovesGenerator.isSearching){
                curentBoard ^= (1L << arayPos);          // remove the pawn
                Board.whiteQueen |= (1L << arayPos);     // add a queen
            }else{
                whitePromotionUI = true;
                promotionsquare = arayPos;
                Board.whitePawns = curentBoard;
                return;
            }

            
        }
        if (pieceMoved == 7 && arayPos < 8 ){
            
            if (BlackAi || MovesGenerator.isSearching){
                curentBoard ^= (1L << arayPos);          // remove the pawn
                Board.blackQueen |= (1L << arayPos);     // add a queen
            }else{
                blackPromotionUI = true;
                promotionsquare = arayPos;
                Board.blackPawns = curentBoard;
                return;
            }
            
        }

        // Update the board with the moved piece
        switch (pieceMoved) {
            case 1 -> Board.whitePawns = curentBoard;
            case 2 -> Board.whiteBishops = curentBoard;
            case 3 -> Board.whiteRoocks = curentBoard;
            case 4 -> Board.whiteQueen = curentBoard;
            case 5 -> Board.whiteKnights = curentBoard;
            case 6 -> Board.whiteKing = curentBoard;
            case 7 -> Board.blackPawns = curentBoard;
            case 8 -> Board.blackBishops =curentBoard  ;
            case 9 -> Board.blackRoocks=curentBoard   ;
            case 10 -> Board.blackQueen  =curentBoard ;
            case 11 -> Board.blackKnights  =curentBoard ;
            case 12 -> Board.blackKing =curentBoard  ;
            default -> { }
        }
        Board.atackSquares = 0;
        Board.captureSquares = 0;

        Board.checkSquares = 0;
        Board.kingCheckSquares = 0;
        updateWhiteBoard();
        updateBlackBoard();
        updateBoard();

        // a legal move always gets out of check
        if (turn) whiteIsInCheck = false; else blackIsInCheck = false;

        if (turn == true){
            checkBlackCheck(blackKingPos);
            //System.out.println("black is in check");
            
            if (blackIsInCheck){
                //System.out.println(" BC true");
                blackKingHasBeenChecked = true;
            }
            WhiteAtackSquares();
            
        }else{
            checkWhiteCheck(whiteKingPos);
            //System.out.println("whte is in check");
            if (whiteIsInCheck){
                WhiteKingHasBeenChecked = true;
                //System.out.println(" WC true");
            }
            BlackAtackSquares();
            
        }

        if (!turn){
            if (checkWhiteMateCheck()){
                gameFinished = true;

                if (whiteIsInCheck){

                    won = 2;
                }else{
                    won =3;

                }
            }
        }else{
            if (checkBlackMateCheck()){
                gameFinished = true;

                if (blackIsInCheck){

                    won = 1;
                }else{
                    won =3;

                }
            }
        }

        

        if (count >= 100){
            gameFinished = true;
            won =3;

        }

        

        turn = !turn ;

        history[historyCount] = Zobrist.hash();
        historyCount++;
        
        SpieceMoved =pieceMoved;
        SpieceMovedPos=arayPos;

        
        updateBlackBoard();
        updateWhiteBoard();
        updateBoard();
        Board.move = (1L << arayPos) | (1L << pieceMovedPos);

        Board.atackSquares = 0;
        Board.captureSquares = 0;
        pieceMoved = 0;
        pieceMovedPos = 0;

        
    }
    
    //white pieces movement 

    public void WPMouvement(int arayPos) {
        long pawnBB = 1L << arayPos;
        long empty = ~Board.board;

        // 1. Captures
        long captures = Board.blackBoard & MagicBitBoards.PAWN_ATTACKS[0][arayPos];

        long singlePush = (pawnBB << 8) & empty;

        long doublePush = 0L;
        if (singlePush != 0L && (arayPos >= 8 && arayPos <= 15)) { // Rank 2 check
            doublePush = (pawnBB << 16) & empty;
        }

        long moves = singlePush | doublePush | captures;

        if ((Board.checkSquares & pawnBB) != 0) {   // pinned : stays on the line of the king
            moves &= MagicBitBoards.LINE[whiteKingPos][arayPos];
        }
        if (whiteIsInCheck) {
            moves &= Board.kingCheckSquares;
        }

        Board.atackSquares = moves;
        Board.captureSquares = moves & Board.blackBoard;
    }

    public void WBMouvement(int arayPos) {
        long moves = MagicBitBoards.getBishopAttacks(arayPos, Board.board) & ~Board.whiteBoard;

        if ((Board.checkSquares & (1L << arayPos)) != 0) {   // pinned : stays on the line of the king
            moves &= MagicBitBoards.LINE[whiteKingPos][arayPos];
        }
        if (whiteIsInCheck) {
            moves &= Board.kingCheckSquares;
        }

        Board.atackSquares = moves;
        Board.captureSquares = moves & Board.blackBoard;
    }

    public void WRMouvement(int arayPos) {
        long moves = MagicBitBoards.getRookAttacks(arayPos, Board.board) & ~Board.whiteBoard;

        if ((Board.checkSquares & (1L << arayPos)) != 0) {   // pinned : stays on the line of the king
            moves &= MagicBitBoards.LINE[whiteKingPos][arayPos];
        }
        if (whiteIsInCheck) {
            moves &= Board.kingCheckSquares;
        }

        Board.atackSquares = moves;
        Board.captureSquares = moves & Board.blackBoard;
    }

    public void WQMouvement(int arayPos) {
        long moves = MagicBitBoards.getQueenAttacks(arayPos, Board.board) & ~Board.whiteBoard;

        if ((Board.checkSquares & (1L << arayPos)) != 0) {   // pinned : stays on the line of the king
            moves &= MagicBitBoards.LINE[whiteKingPos][arayPos];
        }
        if (whiteIsInCheck) {
            moves &= Board.kingCheckSquares;
        }

        Board.atackSquares = moves;
        Board.captureSquares = moves & Board.blackBoard;
    }

    public void WKNMovement(int arayPos) {
        long moves = MagicBitBoards.KNIGHT_ATTACKS[arayPos] & ~Board.whiteBoard;

        if ((Board.checkSquares & (1L << arayPos)) != 0) {   // pinned : stays on the line of the king
            moves &= MagicBitBoards.LINE[whiteKingPos][arayPos];
        }
        if (whiteIsInCheck) {
            moves &= Board.kingCheckSquares;
        }

        Board.atackSquares = moves;
        Board.captureSquares = moves & Board.blackBoard;
    }

    public void WKMovement(int arayPos) {

        BlackAtackSquares();

        Board.atackSquares = MagicBitBoards.KING_ATTACKS[arayPos] & ~Board.whiteBoard & ~Board.BlackAtackSquares;
        Board.captureSquares = Board.atackSquares & Board.blackBoard;
        checkWhiteCastling();

    }

    //Black pieces movement

    public void BPMouvement(int arayPos) {
        long pawnBB = 1L << arayPos;
        long empty = ~Board.board;

        // 1. Captures
        long captures = Board.whiteBoard & MagicBitBoards.PAWN_ATTACKS[1][arayPos];

        long singlePush = (pawnBB >>> 8) & empty;

        long doublePush = 0L;
        if (singlePush != 0L && (arayPos >= 48 && arayPos <= 55)) { // Rank 7 check
            doublePush = (pawnBB >>> 16) & empty;
        }

        long moves = singlePush | doublePush | captures;

        if ((Board.checkSquares & pawnBB) != 0) {   // pinned : stays on the line of the king
            moves &= MagicBitBoards.LINE[blackKingPos][arayPos];
        }
        if (blackIsInCheck) {
            moves &= Board.kingCheckSquares;
        }

        Board.atackSquares = moves;
        Board.captureSquares = moves & Board.whiteBoard;
    }

    public void BBMouvement(int arayPos) {
        long moves = MagicBitBoards.getBishopAttacks(arayPos, Board.board) & ~Board.blackBoard;

        if ((Board.checkSquares & (1L << arayPos)) != 0) {   // pinned : stays on the line of the king
            moves &= MagicBitBoards.LINE[blackKingPos][arayPos];
        }
        if (blackIsInCheck) {
            moves &= Board.kingCheckSquares;
        }

        Board.atackSquares = moves;
        Board.captureSquares = moves & Board.whiteBoard;
    }

    public void BRMouvement(int arayPos) {
        long moves = MagicBitBoards.getRookAttacks(arayPos, Board.board) & ~Board.blackBoard;

        if ((Board.checkSquares & (1L << arayPos)) != 0) {   // pinned : stays on the line of the king
            moves &= MagicBitBoards.LINE[blackKingPos][arayPos];
        }
        if (blackIsInCheck) {
            moves &= Board.kingCheckSquares;
        }

        Board.atackSquares = moves;
        Board.captureSquares = moves & Board.whiteBoard;
    }

    public void BQMouvement(int arayPos) {
        long moves = MagicBitBoards.getQueenAttacks(arayPos, Board.board) & ~Board.blackBoard;

        if ((Board.checkSquares & (1L << arayPos)) != 0) {   // pinned : stays on the line of the king
            moves &= MagicBitBoards.LINE[blackKingPos][arayPos];
        }
        if (blackIsInCheck) {
            moves &= Board.kingCheckSquares;
        }

        Board.atackSquares = moves;
        Board.captureSquares = moves & Board.whiteBoard;
    }

    public void BKNMovement(int arayPos) {
        long moves = MagicBitBoards.KNIGHT_ATTACKS[arayPos] & ~Board.blackBoard;

        if ((Board.checkSquares & (1L << arayPos)) != 0) {   // pinned : stays on the line of the king
            moves &= MagicBitBoards.LINE[blackKingPos][arayPos];
        }
        if (blackIsInCheck) {
            moves &= Board.kingCheckSquares;
        }

        Board.atackSquares = moves;
        Board.captureSquares = moves & Board.whiteBoard;
    }

    public  void BKMovement(int arayPos){
        WhiteAtackSquares();
        Board.atackSquares = MagicBitBoards.KING_ATTACKS[arayPos] & ~ Board.blackBoard & ~ Board.whiteAtackSquares ;
        Board.captureSquares = Board.atackSquares & Board.whiteBoard;
        checkBlackCastling();
        
    }

    //helpers ustensils

    public  int returnPiece(int i ){

        long mask = 1L << i;

        if ((Board.whitePawns & mask) != 0L) return 1;
        if ((Board.whiteBishops & mask) != 0L) return 2;
        if ((Board.whiteKnights & mask) != 0L) return 5;
        if ((Board.whiteRoocks & mask) != 0L) return 3;
        if ((Board.whiteQueen & mask) != 0L) return 4;
        if ((Board.whiteKing & mask) != 0L) return 6;

        if ((Board.blackPawns & mask) != 0L) return 7;
        if ((Board.blackBishops & mask) != 0L) return 8;
        if ((Board.blackKnights & mask) != 0L) return 11;
        if ((Board.blackRoocks & mask) != 0L) return 9;
        if ((Board.blackQueen & mask) != 0L) return 10;
        if ((Board.blackKing & mask) != 0L) return 12;
        
        return 0;
    }

    public  boolean checkIfSquareisUsedByEnemey(int i){
        return returnPiece(i) > 6;
    }

    public  boolean checkIfSquareisUsedByEnemeyBlack(int i){
        
        return returnPiece(i) < 7;
    }

    public  boolean checkIfSquareisUsed(int i){
        return returnPiece(i) !=0;
    }

    public  void removePiece(int i){
        if (((Board.whitePawns >>> i) & 1L) != 0) {
            pieceCapured = 1;
            Board.whitePawns ^= (1L << i) ;
        }
        if (((Board.whiteBishops >>> i) & 1L) != 0) {
            pieceCapured = 2;
            Board.whiteBishops ^= (1L << i) ;
        }
        if (((Board.whiteRoocks >>> i) & 1L) != 0) {
            pieceCapured = 3;
            Board.whiteRoocks ^= (1L << i) ;
        }
        if (((Board.whiteKnights >>> i) & 1L) != 0) {
            pieceCapured = 5;
            Board.whiteKnights ^= (1L << i) ;
        }
        if (((Board.whiteQueen >>> i) & 1L) != 0) {
            pieceCapured = 4;
            Board.whiteQueen ^= (1L << i) ;
        }
    

        if (((Board.blackPawns >>> i) & 1L) != 0) {
            pieceCapured = 7;
            Board.blackPawns ^= (1L << i) ;
        }
        if (((Board.blackBishops >>> i) & 1L) != 0) {
            Board.blackBishops ^= (1L << i) ;
            pieceCapured = 8;
        }
        if (((Board.blackRoocks >>> i) & 1L) != 0) {
            pieceCapured = 9;
            Board.blackRoocks ^= (1L << i) ;
        }
        if (((Board.blackKnights >>> i) & 1L) != 0) {
            pieceCapured = 11;
            Board.blackKnights ^= (1L << i) ;
        }
        if (((Board.blackQueen >>> i) & 1L) != 0) {
            pieceCapured = 10;
            Board.blackQueen ^= (1L << i) ;
        }
        
    }

    // Check handlers 

    public  void checkWhiteCheck(int arayPos){
        updateWhiteBoard();
        updateBlackBoard();
        updateBoard();
        whiteIsInCheck = false;
        Board.checkSquares = 0;
        Board.kingCheckSquares = 0;
        int checkers = 0;

        // bishops and queen on the diagonals of the king
        long BB = (Board.blackBishops | Board.blackQueen) & MagicBitBoards.getBishopAttacks(arayPos, Board.blackBoard);
        while (BB != 0L){
            int point = Long.numberOfTrailingZeros(BB);
            // squares between the king and the attacker
            long CC = MagicBitBoards.getBishopAttacks(arayPos, 1L << point) & MagicBitBoards.getBishopAttacks(point, 1L << arayPos);
            long blockers = CC & Board.whiteBoard;
            if (blockers == 0L){                      // nothing between : check
                Board.kingCheckSquares |= CC | (1L << point);
                whiteIsInCheck = true;
                checkers++;
            }else if (Long.bitCount(blockers) == 1){  // only one white piece between : it is pinned
                Board.checkSquares |= CC;
            }
            BB &= BB - 1;
        }

        // rooks and queen on the rank and file of the king
        long RR = (Board.blackRoocks | Board.blackQueen) & MagicBitBoards.getRookAttacks(arayPos, Board.blackBoard);
        while (RR != 0L){
            int point = Long.numberOfTrailingZeros(RR);
            long CC = MagicBitBoards.getRookAttacks(arayPos, 1L << point) & MagicBitBoards.getRookAttacks(point, 1L << arayPos);
            long blockers = CC & Board.whiteBoard;
            if (blockers == 0L){
                Board.kingCheckSquares |= CC | (1L << point);
                whiteIsInCheck = true;
                checkers++;
            }else if (Long.bitCount(blockers) == 1){
                Board.checkSquares |= CC;
            }
            RR &= RR - 1;
        }

        long KK = Board.blackKnights & MagicBitBoards.KNIGHT_ATTACKS[arayPos];
        if (KK != 0L){
            Board.kingCheckSquares |=KK;
            whiteIsInCheck = true;
            checkers++;
        }

        long pp = Board.blackPawns & MagicBitBoards.PAWN_ATTACKS[0][arayPos];
        if (pp != 0L){
            Board.kingCheckSquares |= pp;
            whiteIsInCheck = true;
            checkers++;
        }

        // double check : only the king can move
        if (checkers > 1){
            Board.kingCheckSquares = 0;
        }
    }

    public  void checkBlackCheck(int arayPos){
        updateWhiteBoard();
        updateBlackBoard();
        updateBoard();
        blackIsInCheck = false;
        Board.checkSquares = 0;
        Board.kingCheckSquares = 0;
        int checkers = 0;

        // bishops and queen on the diagonals of the king
        long BB = (Board.whiteBishops | Board.whiteQueen) & MagicBitBoards.getBishopAttacks(arayPos, Board.whiteBoard);
        while (BB != 0L){
            int point = Long.numberOfTrailingZeros(BB);
            // squares between the king and the attacker
            long CC = MagicBitBoards.getBishopAttacks(arayPos, 1L << point) & MagicBitBoards.getBishopAttacks(point, 1L << arayPos);
            long blockers = CC & Board.blackBoard;
            if (blockers == 0L){                      // nothing between : check
                Board.kingCheckSquares |= CC | (1L << point);
                blackIsInCheck = true;
                checkers++;
            }else if (Long.bitCount(blockers) == 1){  // only one black piece between : it is pinned
                Board.checkSquares |= CC;
            }
            BB &= BB - 1;
        }

        // rooks and queen on the rank and file of the king
        long RR = (Board.whiteRoocks | Board.whiteQueen) & MagicBitBoards.getRookAttacks(arayPos, Board.whiteBoard);
        while (RR != 0L){
            int point = Long.numberOfTrailingZeros(RR);
            long CC = MagicBitBoards.getRookAttacks(arayPos, 1L << point) & MagicBitBoards.getRookAttacks(point, 1L << arayPos);
            long blockers = CC & Board.blackBoard;
            if (blockers == 0L){
                Board.kingCheckSquares |= CC | (1L << point);
                blackIsInCheck = true;
                checkers++;
            }else if (Long.bitCount(blockers) == 1){
                Board.checkSquares |= CC;
            }
            RR &= RR - 1;
        }

        long KK = Board.whiteKnights & MagicBitBoards.KNIGHT_ATTACKS[arayPos];
        if (KK != 0L){
            Board.kingCheckSquares |=KK;
            blackIsInCheck = true;
            checkers++;
        }

        long pp = Board.whitePawns & MagicBitBoards.PAWN_ATTACKS[1][arayPos];
        if (pp != 0L){
            Board.kingCheckSquares |= pp;
            blackIsInCheck = true;
            checkers++;
        }

        // double check : only the king can move
        if (checkers > 1){
            Board.kingCheckSquares = 0;
        }
    }

    public  boolean checkWhiteMateCheck(){
        updateBlackBoard();

        for (int i = 0 ; i<64 ; i++){
            Board.atackSquares =0;
            if (((Board.whiteBoard >>> i)& 1L) ==1){
                int piece = returnPiece(i);
                if (piece == 1){
                    WPMouvement(i);
                }if (piece == 2){
                    WBMouvement(i);
                }if (piece == 3){
                    WRMouvement(i);
                }if (piece == 4){
                    WQMouvement(i);
                }if (piece == 5){
                    WKNMovement(i);
                }if (piece == 6){
                    WKMovement(i);
                }
                
                if (Board.atackSquares != 0) {
                    return false;

                }
            }
        }
        return true;
    }

    public  boolean checkBlackMateCheck(){
        updateWhiteBoard();
        
        for (int i =0 ;i<64;i++){
            if (((Board.blackBoard >>> i) & 1L) != 0){

                
                Board.atackSquares = 0;
                Board.captureSquares = 0;
                int pieceType = returnPiece(i);
                switch (pieceType) {
                    case 7 -> BPMouvement(i);
                    case 8 -> BBMouvement(i);
                    case 9 -> BRMouvement(i);
                    case 10 -> BQMouvement(i);
                    case 11 -> BKNMovement(i);
                    case 12 -> BKMovement(i);

                }

                if (Board.atackSquares !=0){
                    return false;
                }

            }
        }
        return true;
    }

    public  void WhiteAtackSquares(){
        Board.whiteAtackSquares = 0L;
        long B = Board.board & ~ Board.blackKing;
        for (int i = 0 ; i<64 ; i++){
            int piece ;
            if ((((Board.whiteBoard )>>> i)& 1L) ==1){
                piece = returnPiece(i);

                if (piece == 1){
                    Board.whiteAtackSquares |=  MagicBitBoards.PAWN_ATTACKS[0][i];
                }if (piece == 2){
                    Board.whiteAtackSquares |= MagicBitBoards.getBishopAttacks(i, B);
                }if (piece == 3){
                    Board.whiteAtackSquares |= MagicBitBoards.getRookAttacks(i, B);
                }if (piece == 4){
                    Board.whiteAtackSquares |= MagicBitBoards.getQueenAttacks(i, B);
                }if (piece == 5){
                    Board.whiteAtackSquares |= MagicBitBoards.KNIGHT_ATTACKS[i];
                }if (piece == 6){
                    Board.whiteAtackSquares |= MagicBitBoards.KING_ATTACKS[i];
                }
            }
        }
    }

    public  void BlackAtackSquares(){
        Board.BlackAtackSquares =0L;
        long B = Board.board & ~ Board.whiteKing;
        for (int i = 0 ; i<64 ; i++){
            int piece ;
            if (((Board.blackBoard >>> i)& 1L) ==1){
                piece = returnPiece(i);

                if (piece == 7){
                    Board.BlackAtackSquares |=  MagicBitBoards.PAWN_ATTACKS[1][i];
                }if (piece == 8){
                    Board.BlackAtackSquares |= MagicBitBoards.getBishopAttacks(i, B);
                }if (piece == 9){
                    Board.BlackAtackSquares |= MagicBitBoards.getRookAttacks(i, B);
                }if (piece == 10){
                    Board.BlackAtackSquares |= MagicBitBoards.getQueenAttacks(i, B);
                }if (piece == 11){
                    Board.BlackAtackSquares |= MagicBitBoards.KNIGHT_ATTACKS[i];
                }if (piece == 12){
                    Board.BlackAtackSquares |= MagicBitBoards.KING_ATTACKS[i];
                }
            }
        }
    }

    // board updaters

    public  void updateWhiteBoard(){
        Board.whiteBoard = 0;
        Board.whiteBoard = Board.whiteBishops | Board.whiteKing | Board.whiteKnights | Board.whitePawns | Board.whiteQueen | Board.whiteRoocks;
        
    }

    public  void updateBlackBoard(){
        Board.blackBoard = 0;
        Board.blackBoard = Board.blackBishops | Board.blackKing | Board.blackKnights | Board.blackPawns | Board.blackQueen | Board.blackRoocks;
    }

    public  void updateBoard(){
        Board.board = 0L;
        Board.board = Board.blackBishops | Board.blackKing | Board.blackKnights | Board.blackPawns | Board.blackQueen | Board.blackRoocks | 
                      Board.whiteBishops | Board.whiteKing | Board.whiteKnights | Board.whitePawns | Board.whiteQueen | Board.whiteRoocks;
    }

    // human promotion helper + Castling

    public  void blackPromotion(int arayPos) {
        Board.blackPawns ^= (1L << arayPos);

        switch (promotionPiece) {
            case 1 -> Board.blackKnights ^= (1L << arayPos);
            case 2 -> Board.blackRoocks ^= (1L << arayPos);
            case 3 -> Board.blackQueen ^= (1L << arayPos);
            case 4 -> Board.blackBishops ^= (1L << arayPos);
            default -> Board.blackBishops ^= (1L << arayPos);
        }
        blackPromotionUI = false;

        promotionPiece = 0;

        Board.atackSquares = 0;
        Board.captureSquares = 0;

        Board.checkSquares = 0;
        updateWhiteBoard();
        updateBlackBoard();

        // a legal move always gets out of check
        if (turn) whiteIsInCheck = false; else blackIsInCheck = false;

        if (turn == true){
            checkBlackCheck(blackKingPos);
            
            if (blackIsInCheck){

                blackKingHasBeenChecked = true;
            }
            WhiteAtackSquares();
            
        }else{
            checkWhiteCheck(whiteKingPos);
            if (whiteIsInCheck){
                WhiteKingHasBeenChecked = true;
            }
            BlackAtackSquares();
            
        }


        if (count >= 100){
            gameFinished = true;
        }

        if (whiteIsInCheck && checkWhiteMateCheck()){
            gameFinished = true;
        }
        if (blackIsInCheck && checkBlackMateCheck()){
            gameFinished = true;
        }

        turn = !turn ;

        
        
        Board.atackSquares = 0;
        Board.captureSquares = 0;
        pieceMoved = 0;
        pieceMovedPos = 0;

        
    }

    public  void whitePromotion(int arayPos) {
        Board.whitePawns ^= (1L << arayPos);

        switch (promotionPiece) {
            case 1 -> Board.whiteKnights ^= (1L << arayPos);
            case 2 -> Board.whiteRoocks ^= (1L << arayPos);
            case 3 -> Board.whiteQueen ^= (1L << arayPos);
            case 4 -> Board.whiteBishops ^= (1L << arayPos);
            default -> Board.whiteBishops ^= (1L << arayPos);
        }

        promotionPiece = 0;
        whitePromotionUI = false;

        Board.atackSquares = 0;
        Board.captureSquares = 0;

        Board.checkSquares = 0;
        updateWhiteBoard();
        updateBlackBoard();

        // a legal move always gets out of check
        if (turn) whiteIsInCheck = false; else blackIsInCheck = false;

        if (turn == true){
            checkBlackCheck(blackKingPos);
            
            if (blackIsInCheck){
                blackKingHasBeenChecked = true;
            }
            WhiteAtackSquares();
            
        }else{
            checkWhiteCheck(whiteKingPos);
            if (whiteIsInCheck){
                WhiteKingHasBeenChecked = true;
            }
            BlackAtackSquares();
            
        }


        if (count >= 100){
            gameFinished = true;
        }

        if (whiteIsInCheck && checkWhiteMateCheck()){
            gameFinished = true;
        }
        if (blackIsInCheck && checkBlackMateCheck()){
            gameFinished = true;
        }

        turn = !turn ;

        
        
        Board.atackSquares = 0;
        Board.captureSquares = 0;
        pieceMoved = 0;
        pieceMovedPos = 0;

        
    }


    public  void checkWhiteCastling(){
        // king already moved or in check : no castling
        if (WhiteKingHasBeenMoved || (Board.BlackAtackSquares & Board.whiteKing) != 0){
            return;
        }
        long right = 6L;   // squares 1 and 2 : empty and not attacked
        if ((Board.whiteRoocks & 1L ) != 0 && !checkIfSquareisUsed(1) && !checkIfSquareisUsed(2) && !WhiteRightRookHasBeenMoved && (right & Board.BlackAtackSquares)==0L) {
            Board.atackSquares |= (1L << 1);
        }
        long left = 48L;   // squares 4 and 5 : the king goes through them (6 only has to be empty)
        if (((Board.whiteRoocks >>> 7) & 1L) != 0 && !checkIfSquareisUsed(6) && !checkIfSquareisUsed(5) && !checkIfSquareisUsed(4) && !WhiteLeftRookHasBeenMoved && (left & Board.BlackAtackSquares)==0L) {
            Board.atackSquares |= (1L << 5);
        }
    }
     
    public  void checkBlackCastling(){
        if (blackKingHasBeenMoved || (Board.whiteAtackSquares & Board.blackKing) != 0){
            return;
        }
        long right = (1L << 58) | (1L << 57);
        if (((Board.blackRoocks >>> 56) & 1L) != 0 && !checkIfSquareisUsed(57) && !checkIfSquareisUsed(58)&& !BlackRightRookHasBeenMoved && (right & Board.whiteAtackSquares)==0L ) {
            Board.atackSquares |= (1L << 57);
        }
        long left = (1L << 61) | (1L << 60);
        if (((Board.blackRoocks >>> 63) & 1L) != 0 && !checkIfSquareisUsed(62) && !checkIfSquareisUsed(61) && !checkIfSquareisUsed(60) && !BlackLeftRookHasBeenMoved && (left & Board.whiteAtackSquares)==0L) {
            Board.atackSquares |= (1L << 61);
        }
    }

    // state handlers

    public record State(
            int historyCount,
            int pieceMoved,
            int pieceMovedPos,
            int SpieceMoved,
            int SpieceMovedPos,
            boolean isCapture,
            int pieceCapuredSquare,
            int pieceCapured,
            boolean WhiteKingHasBeenMoved,
            boolean blackKingHasBeenMoved,
            boolean WhiteKingHasBeenChecked,
            boolean blackKingHasBeenChecked,
            int whiteKingPos,
            int blackKingPos,
            boolean whiteIsInCheck,
            boolean blackIsInCheck,
            boolean turn,
            boolean gameFinished,
            boolean whitePromotionUI,
            boolean blackPromotionUI,
            int promotionPiece,
            int promotionsquare,
            boolean WhiteLeftRookHasBeenMoved,
            boolean WhiteRightRookHasBeenMoved,
            boolean BlackLeftRookHasBeenMoved,
            boolean BlackRightRookHasBeenMoved,
            boolean BlackAi,
            int won,
            int count
    ) {
    }

    private  State savedState;

    public State captureState() {
        return new State(
                historyCount,
                pieceMoved,
                pieceMovedPos,
                SpieceMoved,
                SpieceMovedPos,
                isCapture,
                pieceCapuredSquare,
                pieceCapured,
                WhiteKingHasBeenMoved,
                blackKingHasBeenMoved,
                WhiteKingHasBeenChecked,
                blackKingHasBeenChecked,
                whiteKingPos,
                blackKingPos,
                whiteIsInCheck,
                blackIsInCheck,
                turn,
                gameFinished,
                whitePromotionUI,
                blackPromotionUI,
                promotionPiece,
                promotionsquare,
                WhiteLeftRookHasBeenMoved,
                WhiteRightRookHasBeenMoved,
                BlackLeftRookHasBeenMoved,
                BlackRightRookHasBeenMoved,
                BlackAi,
                won,
                count
        );
    }

    public  void saveState() {
        savedState = captureState();
    }

    public  void resetState(State state) {
        if (state == null) {
            return;
        }

        historyCount = state.historyCount();
        pieceMoved = state.pieceMoved();
        pieceMovedPos = state.pieceMovedPos();
        SpieceMoved = state.SpieceMoved();
        SpieceMovedPos = state.SpieceMovedPos();
        isCapture = state.isCapture();
        pieceCapuredSquare = state.pieceCapuredSquare();
        pieceCapured = state.pieceCapured();

        WhiteKingHasBeenMoved = state.WhiteKingHasBeenMoved();
        blackKingHasBeenMoved = state.blackKingHasBeenMoved();

        WhiteKingHasBeenChecked = state.WhiteKingHasBeenChecked();
        blackKingHasBeenChecked = state.blackKingHasBeenChecked();

        whiteKingPos = state.whiteKingPos();
        blackKingPos = state.blackKingPos();

        whiteIsInCheck = state.whiteIsInCheck();
        blackIsInCheck = state.blackIsInCheck();

        turn = state.turn();
        gameFinished = state.gameFinished();

        whitePromotionUI = state.whitePromotionUI();
        blackPromotionUI = state.blackPromotionUI();

        promotionPiece = state.promotionPiece();
        promotionsquare = state.promotionsquare();

        WhiteLeftRookHasBeenMoved = state.WhiteLeftRookHasBeenMoved();
        WhiteRightRookHasBeenMoved = state.WhiteRightRookHasBeenMoved();
        BlackLeftRookHasBeenMoved = state.BlackLeftRookHasBeenMoved();
        BlackRightRookHasBeenMoved = state.BlackRightRookHasBeenMoved();

        BlackAi = state.BlackAi();
        won = state.won();
        count = state.count();
    }

    public  void resetState() {
        resetState(savedState);
    }

    public  boolean isRepetition(){
        if (historyCount < 5) return false;
        long key = history[historyCount - 1];
        int start = Math.max(0, historyCount - 1 - count);
        for (int i = historyCount - 3; i >= start; i -= 2){
            if (history[i] == key) return true;
        }
        return false;
    }

}