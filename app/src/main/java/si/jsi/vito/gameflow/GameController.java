package si.jsi.vito.gameflow;

import android.app.Activity;
import android.content.Context;
import android.os.SystemClock;
import android.util.Log;
import android.widget.ScrollView;

import java.util.ArrayList;

import si.jsi.vito.ai.AStar;
import si.jsi.vito.ai.BitHeuristic;
import si.jsi.vito.ai.Settings;
import si.jsi.vito.ai.Statistics;
import si.jsi.vito.notes.GameHistory;
import si.jsi.vito.notes.GameStatus;
import si.jsi.vito.rules.BitMove;
import si.jsi.vito.rules.Bitboard;
import si.jsi.vito.rules.Chessboard;
import si.jsi.vito.rules.Move;
import si.jsi.vito.notes.Notebook;
import si.jsi.vito.ai.OpeningBook;


public class GameController {

    static final int EASY = 0;
    static final int MEDIUM = 1;
    static final int HARD = 2;

    private Chessboard board;
    private Bitboard bitboard;

    private Notebook notebook;
    private GameHistory gameHistory;
    private GameStatus gameStatus;

    private int difficulty = MEDIUM;
    private int time = 2000;
    boolean playerWhite = true;
    boolean playerBlack = false;

    private Thread opponentThread;
    private AIRunnable opponent;

    ScrollView notationView;
    ChessboardView boardView;

    private boolean PvP(){
        return playerWhite && playerBlack;
    }

    public boolean isPlayerWhite(){
        return playerWhite;
    }
    public boolean isPlayerBlack(){
        return playerBlack;
    }
    private boolean boardFlipped() {
        return playerBlack && !playerWhite;
    }

    int getColor(){
        return board.getColor();
    }

    private void setPlayers() {
        boardView.setPlayerNone();
        if(board.getColor()==1 && playerWhite)
            boardView.setWhiteTurn();
        if(board.getColor()==-1 && playerBlack)
            boardView.setBlackTurn();
    }

    private void setBoard(Chessboard board){
        this.board = board;
        boardView.newGame(board);
        gameHistory.setBoard(board,bitboard);
        bitboard = new Bitboard(board);
    }



    void init(Context context) {
        OpeningBook.load("openings", context);
        gameStatus = new GameStatus((Activity)context);
        notebook = new Notebook(context,this);
        boardView.init(context,this);
        gameHistory = new GameHistory(notationView, context);
    }


    void newGame(){
        gameStatus.newGame(isPlayerWhite(),isPlayerBlack());
        boardView.setBoardFlipped(boardFlipped());
        setBoard(Chessboard.getInitialBoard());
        //setBoard(Chessboard.getChessboardFromFEN("1R1R4/7N/3R4/1k6/p7/P7/P1P4P/4K3 b 3"));
        //rnbk2nr/p4ppp/8/2b1p3/8/8/1PP1PPPP/RNB1KBNR
        //setBoard(Chessboard.getChessboardFromFEN("rnbk2nr/p4ppp/8/1pb1p3/8/8/PPP1PPPP/RNB1KBNR w 5"));
        //setBoard(Chessboard.getChessboardFromFEN("rn1q1bnr/ppp1k1Bp/3p1p2/3Pp3/4P3/8/PPP1BPPP/RN2K1NR b 6"));

        terminateAI();
        gameHistory.newGame(board,bitboard);
        startTurn();
    }

    void setDifficulty(int difficulty){
        this.difficulty = difficulty;
        switch(difficulty){
            case EASY:
                time = 500; break;
            case MEDIUM:
                time = 2000; break;
            case HARD:
                time = 30000; break;
        }
    }

//    int getDifficulty(){
//        return difficulty;
//    }

    void makeMove(Move move) {
        move.board = board;
        if(legal(move)) {
            gameHistory.pushMove(move);
            bitboard.makeMove(BitMove.getBitMove(move, board));
            board.makeMove(move, true);
            gameStatus.updateMove(board.getMovesLeft(), board.getMovesMax(), board.getColor());
            if (board.isTurnEnded())
                changeTurn();
        }
        else
            Log.d("chesstest","makeMove: Something went wrong");
    }

    private boolean legal(Move move){
        for (Move potential : board.getMoves()) {
            if (potential.from_x == move.from_x && potential.from_y == move.from_y &&
                    potential.to_x == move.to_x && potential.to_y == move.to_y)
                return true;
        }
        return false;
    }

    void undo(){
        Chessboard newBoard;
        if(userTurn()){
            if(board.getMovesLeft()!=board.getMovesMax())
                newBoard = gameHistory.undo(0);
            else if(PvP())
                newBoard = gameHistory.undo(1);
            else
                newBoard = gameHistory.undo(2);
        }
        else{
            terminateAI();
            newBoard = gameHistory.undo(1);
        }
        setBoard(newBoard);
        gameStatus.undoTurn();
        startTurn();
    }

    private boolean userTurn(){
        return (playerWhite && board.getColor() == 1 || playerBlack && board.getColor() == -1);
    }

    private void changeTurn(){
        board.nextTurn();
        bitboard.nextTurn();
        int score = checkResult();
        if(score!=Chessboard.GAME) {
            gameHistory.endGame(score);
            notebook.recordGame(gameHistory);
            return;
        }
        gameHistory.newTurn();
        startTurn();
    }

    private void startTurn(){
        setPlayers();
        gameStatus.startTurn(board.getMovesLeft(), board.getMovesMax(), board.getColor(), time);
        if(!userTurn()) {
            opponentTurn();
        }
    }


    private int checkResult(){
        int score = Chessboard.GAME;
        if(board.getGameStatus()==Chessboard.DRAW){
            gameStatus.endGame(board.getGameStatus());
            score = 0;
        }
        if(board.getGameStatus()==Chessboard.CHECKMATE){
            gameStatus.endGame(board.getGameStatus());
            score = 1;
        }
        if(board.getGameStatus()==-Chessboard.CHECKMATE){
            gameStatus.endGame(board.getGameStatus());
            score = -1;
        }
        return score;
    }

    private void opponentTurn(){
        opponent = new AIRunnable();
        opponentThread = new Thread(opponent);
        opponentThread.start();
    }

    private void terminateAI(){
        if(opponentThread!=null){
            //Log.d("chesstest",opponentThread.getId()+" "+opponentThread.interrupted());
            opponentThread.interrupt();

            //Log.d("chesstest",opponentThread.getId()+" "+opponentThread.interrupted());
        }
        if(opponent!=null){
            opponent.terminated = true;
        }
    }

    private void opponentTurnDone(Statistics stats){
        terminateAI();
        ArrayList<Move> arrows = new ArrayList<>();
        boardView.setArrows(arrows);
        if(stats!=null){
            for(Move move : stats.moves){
                //Log.d("chesstest",board.getMovesLeft()+" "+stats.moves.size());
                makeMove(move);
                arrows.add(move);
                boardView.postInvalidate();
                SystemClock.sleep(350);
            }
            boardView.postInvalidate();
        }
        else{
            Log.d("chesstest","OpponentTurnDone: something went wrong");
            gameStatus.error();
        }
    }

    private class AIRunnable implements Runnable {

        volatile boolean terminated;

        public void run() {
            int mater = BitHeuristic.MATE;
            int mode = 1;
            if(difficulty==EASY){
                mode = 0;
                mater = BitHeuristic.MATE_BASELINE;
            }
            int variation = 0;
            Settings settings = new Settings(mater,mode,variation);
            AStar star = new AStar();
            Statistics result = star.calculateMoves(new Bitboard(bitboard), time, notebook, settings);
            //Log.d("chesstest",Thread.currentThread().getId()+" "+Thread.interrupted());
            if(!terminated && !Thread.interrupted()){
                //Log.d("chesstest","I am here anyway");
                opponentTurnDone(result);
            }
            else{
                System.out.println("THREAD TAG INTERRUPTED: "+Thread.currentThread().getId());
            }
        }
    }
}
