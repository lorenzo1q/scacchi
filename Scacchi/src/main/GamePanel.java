package main;

import piece.*;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class GamePanel extends JPanel implements Runnable{
    public static final int WIDTH = 800;
    public static final int HEIGHT = 600;
    final int FPS = 60;
    Thread gameThread;
    Board board = new Board();
    Mouse mouse = new Mouse();

    public static ArrayList<Piece> pieces = new ArrayList<>();
    public static ArrayList<Piece> simPieces = new ArrayList<>();
    ArrayList<Piece> promoPieces = new ArrayList<>();
    public static Piece castlingP;
    Piece activeP, checkingP;


    public static final int WHITE = 0;
    public static final int BLACK = 1;
    int currentColor = WHITE;

    boolean canMove;
    boolean validSquare;
    boolean promotion;
    boolean gameOver;
    boolean stalemate;

    public GamePanel() {

        setPreferredSize(new Dimension(WIDTH,HEIGHT));
        setBackground(Color.black);
        addMouseMotionListener(mouse);
        addMouseListener(mouse);

        setPieces();
        copyPieces(pieces, simPieces);
    }

    public void lauchGame() {

        gameThread = new Thread(this);
        gameThread.start();

    }

    public void setPieces() {

        pieces.add(new  Pawn(0, 6, WHITE));
        pieces.add(new  Pawn(1, 6, WHITE));
        pieces.add(new  Pawn(2, 6, WHITE));
        pieces.add(new  Pawn(3, 6, WHITE));
        pieces.add(new  Pawn(4, 6, WHITE));
        pieces.add(new  Pawn(5, 6, WHITE));
        pieces.add(new  Pawn(6, 6, WHITE));
        pieces.add(new  Pawn(7, 6, WHITE));
        pieces.add(new  Rook(0,7, WHITE));
        pieces.add(new  Rook(7, 7,WHITE));
        pieces.add(new  Knight(1, 7,WHITE));
        pieces.add(new  Knight(6, 7,WHITE));
        pieces.add(new  Bishop(2, 7,WHITE));
        pieces.add(new  Bishop(5, 7,WHITE));
        pieces.add(new  Queen(3, 7,WHITE));
        pieces.add(new  King(4, 7,WHITE));

        pieces.add(new Pawn(0, 1,BLACK));
        pieces.add(new Pawn(1, 1,BLACK));
        pieces.add(new Pawn(2, 1,BLACK));
        pieces.add(new Pawn(3, 1,BLACK));
        pieces.add(new Pawn(4, 1,BLACK));
        pieces.add(new Pawn(5, 1,BLACK));
        pieces.add(new Pawn(6, 1,BLACK));
        pieces.add(new Pawn(7, 1,BLACK));
        pieces.add(new Rook(0, 0,BLACK));
        pieces.add(new Rook(7, 0,BLACK));
        pieces.add(new Knight(1, 0,BLACK));
        pieces.add(new Knight(6, 0,BLACK));
        pieces.add(new Bishop(2, 0,BLACK));
        pieces.add(new Bishop(5, 0,BLACK));
        pieces.add(new Queen(3, 0,BLACK));
        pieces.add(new King(4, 0,BLACK));
    }

    public void testPromotion() {
        pieces.add(new Pawn(0,4,WHITE));
        pieces.add(new Pawn(5,6,BLACK));
    }

    public void testIllegal(){
    	
        pieces.add(new Queen(2,2,WHITE));
        pieces.add(new King(3,4,WHITE));
        pieces.add(new King(0,3,BLACK));
        pieces.add(new Bishop(0,4,BLACK));
        pieces.add(new Queen(4,4,BLACK));

    }

    private void copyPieces(ArrayList<Piece> source, ArrayList<Piece> target){
        target.clear();
        
        
        for (int i = 0; i < source.size(); i++) {
            target.add(source.get(i));
        }
    }



    
    
    public void run() {

        double drawInterval = (double) 1000000000 /FPS;
        double delta = 0;
        
        
        long lastTime = System.nanoTime();
        long currentTime;
        

        while (gameThread != null){

            currentTime = System.nanoTime();

            delta += (currentTime - lastTime)/drawInterval;
            lastTime = currentTime;

            if (delta >= 1){
                update();
                repaint();
                delta--;
            }
        }
    }

    private void update(){

        if (promotion){
            promotion();
        }else if (!gameOver && !stalemate){
            if (mouse.pressed) {
                if (activeP == null) {
                    for (Piece piece : simPieces) {
                        if (piece.color == currentColor &&
                                piece.col == mouse.x / Board.SQUARE_SIZE &&
                                piece.row == mouse.y / Board.SQUARE_SIZE) {
                            activeP = piece;
                        }
                    }
                }else {
                    simulate();
                }

            }
            if (!mouse.pressed){

                if (activeP != null){

                    if (validSquare){

                        copyPieces(simPieces, pieces);
                        activeP.updatePosition();
                        if (castlingP != null){
                            castlingP.updatePosition();
                        }

                        if (isKingInCheck() && isCheckMate()){
                            gameOver = true;
                        }else if (isStalemate() && !isKingInCheck()){
                            stalemate = true;
                        }
                        else { 
                            if (canPromote()){
                                promotion = true;
                            }else {
                                changePlayer();
                            }
                        }


                    }else {
                        copyPieces(pieces, simPieces);
                        activeP.resetPosition();
                        activeP = null;
                    }
                }
            }
        }
    }


    private void promotion() {

        if (mouse.pressed){
            for(Piece piece : promoPieces){
                if (piece.col == mouse.x/Board.SQUARE_SIZE && piece.row == mouse.y/Board.SQUARE_SIZE){
                    switch (piece.type){
                        case ROOK: simPieces.add(new Rook(activeP.col, activeP.row, currentColor)); break;
                        case KNIGHT: simPieces.add(new Knight(activeP.col, activeP.row, currentColor)); break;
                        case BISHOP: simPieces.add(new Bishop(activeP.col, activeP.row, currentColor)); break;
                        case QUEEN: simPieces.add(new Queen(activeP.col, activeP.row, currentColor)); break;
                        default: break;
                    }
                    simPieces.remove(activeP.getIndex());
                    copyPieces(simPieces, pieces);
                    activeP = null;
                    promotion = false;
                    changePlayer();
                }
            }
        }

    }

    private void simulate() {

        canMove = false;
        validSquare = false;

        copyPieces(pieces, simPieces);

        if (castlingP != null){
            castlingP.col = castlingP.preCol;
            castlingP.x = castlingP.getX(castlingP.col);
            castlingP = null;
        }

        activeP.x = mouse.x - Board.HALF_SQUARE_SIZE;
        activeP.y = mouse.y - Board.HALF_SQUARE_SIZE;
        activeP.col = activeP.getCol(activeP.x);
        activeP.row = activeP.getRow(activeP.y);

        if (activeP.canMove(activeP.col, activeP.row)){

            canMove = true;

            if(activeP.hittingP != null){
                simPieces.remove(activeP.hittingP.getIndex());
            }

            checkCastling();

            if (!isIllegal(activeP) || !opponentCanCaptureKing()){
                validSquare = true;
            }
        }
    }

    public void paintComponent(Graphics g){
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        board.draw(g2);

        for(Piece p : simPieces){
            p.draw(g2);
        }

        if (activeP != null){
            if (canMove){
                if (isIllegal(activeP) || opponentCanCaptureKing()){
                    g2.setColor(Color.gray);
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OUT, 0.7f));
                    g2.fillRect(activeP.col*Board.SQUARE_SIZE, activeP.row*Board.SQUARE_SIZE,
                            Board.SQUARE_SIZE, Board.SQUARE_SIZE);
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
                }else {
                    g2.setColor(Color.white);
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OUT, 0.7f));
                    g2.fillRect(activeP.col*Board.SQUARE_SIZE, activeP.row*Board.SQUARE_SIZE,
                            Board.SQUARE_SIZE, Board.SQUARE_SIZE);
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
                }
            }
            activeP.draw(g2);
        }
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(new Font("Book Antiqua", Font.PLAIN, 25));
        g2.setColor(Color.white);

        if (promotion){
            g2.drawString("Promote to: " , 630, 150);
            for (Piece piece : promoPieces)
                g2.drawImage(piece.image, piece.getX(piece.col), piece.getY(piece.row),
                        Board.SQUARE_SIZE, Board.SQUARE_SIZE, null);
        }else {
            if (currentColor == WHITE){
                g2.drawString("White's turn", 630,490);
                if (checkingP != null && checkingP.color == BLACK){
                    g2.setColor(Color.red);
                    g2.drawString("The King", 630, 530);
                    g2.drawString("is in check!", 630, 560);
                    }
            }else {
                g2.drawString("Black's turn", 630,120);
                if (checkingP != null && checkingP.color == WHITE) {
                    g2.setColor(Color.red);
                    g2.drawString("The King", 630, 50);
                    g2.drawString("is in check!", 630, 80);
                }
            }
        }

        if (gameOver){

            String s = (currentColor == WHITE) ? "White Wins" : "Black Wins";

            g2.setColor(new Color(0, 0, 0, 128)); 
            g2.fillRect(0, 0, getWidth(), getHeight());

            g2.setFont(new Font("Arial", Font.BOLD, 90));
            g2.setColor(Color.green);
            g2.drawString(s, 200, 320);
        }

        if (stalemate){
            g2.setColor(new Color(0, 0, 0, 128)); 
            g2.fillRect(0, 0, getWidth(), getHeight());

            g2.setFont(new Font("Arial", Font.BOLD, 90));
            g2.setColor(Color.lightGray);
            g2.drawString("Stalemate", 200, 320);
        }
    }

    private void changePlayer(){

        if (currentColor == WHITE){
            currentColor = BLACK;
            for (Piece piece : pieces){
                if (piece.color == BLACK){
                    piece.twoStepped = false;
                }
            }
        }else {
            currentColor = WHITE;
            for (Piece piece : pieces){
                if (piece.color == WHITE){
                    piece.twoStepped = false;
                }
            }
        }
        activeP = null;
    }

    private void checkCastling(){

        if (castlingP != null){
            if (castlingP.col == 0) {
                castlingP.col += 3;
            }else if (castlingP.col == 7){
                castlingP.col -= 2;
            }
            castlingP.x = castlingP.getX(castlingP.col);
        }
    }

    private  boolean canPromote(){

        if (activeP.type == Type.PAWN){
            if (currentColor == WHITE && activeP.row == 0 || currentColor == BLACK && activeP.row == 7){
                promoPieces.clear();
                promoPieces.add(new Rook(9,2,currentColor));
                promoPieces.add(new Knight(9,3,currentColor));
                promoPieces.add(new Bishop(9,4,currentColor));
                promoPieces.add(new Queen(9,5,currentColor));
                return true;
            }
        }
        return false;
    }

    private boolean isKingInCheck() {

        Piece king = getKing(true);

        if (activeP.canMove(king.col, king.row)){
            checkingP = activeP;
            return true;
        }else {
            checkingP = null;
        }

        return false;
    }

    private Piece getKing(boolean opponent){

        Piece king = null;

        for (Piece piece : simPieces){
            if (opponent){
                if (piece.type == Type.KING && piece.color != currentColor){
                    king = piece;
                }
            }else {
                if (piece.type == Type.KING && piece.color == currentColor){
                    king = piece;
                }
            }
        }

        return king;
    }

    private boolean isIllegal(Piece king){

        if (king.type == Type.KING){
             for (Piece piece : simPieces){
                 if (piece != king && piece.color != king.color && piece.canMove(king.col, king.row)){
                     return true;
                 }
             }
        }
        return false;
    }

    private boolean opponentCanCaptureKing() {

        Piece king = getKing(false);

        for (Piece piece : simPieces){
            if (piece.color != king.color && piece.canMove(king.col, king.row)){
                return true;
            }
        }

        return false;
    }

    private boolean isCheckMate(){

        Piece king = getKing(true);

        if (kingCanMove(king)) {
            return false;
        } else {
      
            int colDiff = Math.abs(checkingP.col - king.col);
            int rowDiff = Math.abs(checkingP.row - king.row);

            if (colDiff == 0) {
                if (checkingP.row < king.row) {
                    for (int row = checkingP.row; row < king.row; row++) {
                        for (Piece piece : simPieces) {
                            if (piece != king && piece.color != currentColor &&
                                    piece.canMove(checkingP.col, row)) {
                                return false;
                            }
                        }
                    }
                }

                if (checkingP.row > king.row) {
                    for (int row = checkingP.row; row > king.row; row--) {
                        for (Piece piece : simPieces) {
                            if (piece != king && piece.color != currentColor &&
                                    piece.canMove(checkingP.col, row)) {
                                return false;
                            }
                        }
                    }
                }

            } else if (rowDiff == 0) {
                if (checkingP.col < king.col) {
                    for (int col = checkingP.col; col < king.row; col++) {
                        for (Piece piece : simPieces) {
                            if (piece != king && piece.color != currentColor &&
                                    piece.canMove(col, checkingP.row)) {
                                return false;
                            }
                        }
                    }
                }

                if (checkingP.col > king.col) {
                    for (int col = checkingP.col; col > king.row; col--) {
                        for (Piece piece : simPieces) {
                            if (piece != king && piece.color != currentColor &&
                                    piece.canMove(col, checkingP.row)) {
                                return false;
                            }
                        }
                    }
                }
            } else if (colDiff == rowDiff) {
                if (checkingP.row < king.row) {
                    if (checkingP.col < king.col) {
                        for (int col = checkingP.col, row = checkingP.row; col < king.col; col++, row++) {
                            for (Piece piece : simPieces) {
                                if (piece != king && piece.color != currentColor &&
                                        piece.canMove(col, row)) {
                                    return false;
                                }
                            }
                        }
                    }

                    if (checkingP.col > king.col) {
                        for (int col = checkingP.col, row = checkingP.row; col > king.col; col--, row++) {
                            for (Piece piece : simPieces) {
                                if (piece != king && piece.color != currentColor &&
                                        piece.canMove(col, row)) {
                                    return false;
                                }
                            }
                        }
                    }
                }

                if (checkingP.row > king.row) {
                    if (checkingP.col < king.col) {
                        for (int col = checkingP.col, row = checkingP.row; col < king.col; col++, row--) {
                            for (Piece piece : simPieces) {
                                if (piece != king && piece.color != currentColor &&
                                        piece.canMove(col, row)) {
                                    return false;
                                }
                            }
                        }
                    }

                    if (checkingP.col > king.col) {
                        for (int col = checkingP.col, row = checkingP.row; col > king.col; col--, row--) {
                            for (Piece piece : simPieces) {
                                if (piece != king && piece.color != currentColor &&
                                        piece.canMove(col, row)) {
                                    return false;
                                }
                            }
                        }
                    }
                }
            } else {
            }
        }

        return true;

    }

    private boolean kingCanMove(Piece king){

        if (isValidMove(king, -1, -1)) {return true;}
        if (isValidMove(king, 0, -1)) {return true;}
        if (isValidMove(king, 1, -1)) {return true;}
        if (isValidMove(king, -1, 0)) {return true;}
        if (isValidMove(king, 1, 0)) {return true;}
        if (isValidMove(king, -1, 1)) {return true;}
        if (isValidMove(king, 0, 1)) {return true;}
        if (isValidMove(king, 1, 1)) {return true;}

        return false;
    }

    private boolean isValidMove(Piece king, int colPlus, int rowPlus){

        boolean isValidMove = false;

        king.col += colPlus;
        king.row += rowPlus;

        if (king.canMove(king.col, king.row)) {
            if (king.hittingP != null) {
                simPieces.remove(king.hittingP.getIndex());
            }

            if (isIllegal(king) == false) {
                isValidMove = true;
            }
        }

        king.resetPosition();
        copyPieces(pieces, simPieces);

        return isValidMove;
    }

    private boolean isStalemate(){
        int count = 0;
        for (Piece piece : simPieces){
            if (piece.color != currentColor){
                count++;
            }
        }
        if (count == 1) return !kingCanMove(getKing(true));

        return false;
    }
}