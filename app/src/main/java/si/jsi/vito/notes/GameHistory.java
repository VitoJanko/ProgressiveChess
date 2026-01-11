package si.jsi.vito.notes;

/**
 * Created by vito on 27. 10. 2017.
 */

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.HashMap;

import si.jsi.vito.rules.Bitboard;
import si.jsi.vito.rules.Chessboard;
import si.jsi.vito.rules.Move;


public class GameHistory {

    private ArrayList<ArrayList<Move>> moves;
    private ArrayList<String> movesString;
    private ArrayList<String> FENs;
    private ArrayList<TextView> views;
    private LinearLayout window;
    private Context c;
    private int turn = 0;
    private Chessboard board;
    private Bitboard bitboard;
    private int score = 0;
    private boolean ended;
    private HashMap<String, String> boardToHash;

    public GameHistory(ScrollView scroll, final Context c){
        this.window = (LinearLayout) scroll.getChildAt(0);
        setClipboardSaver();
        this.c = c;
    }

    private void setClipboardSaver(){
        window.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                Log.d("chesstest","clicked");
                CharSequence text = "Game saved to clipboard!";
                int duration = Toast.LENGTH_SHORT;
                Toast toast = Toast.makeText(c, text, duration);
                toast.show();
                String game = "";
                for(int i = 0; i<getMoves().size(); i++){
                    if(getMoves().get(i).length()>0) {
                        game+= getPositions().get(i) + "\n";
                        game+= getMoves().get(i) + "\n";
                    }
                }
                ClipboardManager clipboard = (ClipboardManager) c.getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData clip = ClipData.newPlainText("game", game);
                clipboard.setPrimaryClip(clip);
                return false;
            }
        });
    }

    public String hashPosition(String position){
        if(boardToHash.containsKey(position))
            return boardToHash.get(position);
        else {
            Log.d("chesstest", "hashPosition: hash not found");
            return null;
        }
    }

    private void updateFEN(Chessboard board){
        String FEN = board.getFullFEN();
        FENs.add(FEN);
        boardToHash.put(FEN,bitboard.getHash()+"");
    }

    public ArrayList<String>getPositions(){
        return FENs;
    }

    public ArrayList<String>getMoves(){
        return movesString;
    }

    public int getScore(){
        return  score;
    }

    public void newGame(Chessboard board, Bitboard bitboard){
        if(window!=null)
            window.removeAllViews();
        this.board = board;
        this.bitboard = bitboard;
        ended = false;
        turn = 0;
        moves = new ArrayList<>();
        movesString = new ArrayList<>();
        FENs = new ArrayList<>();
        views = new ArrayList<>();
        boardToHash = new HashMap<>();
        newTurn();
    }

    public void setBoard(Chessboard board, Bitboard bitboard){
        this.board = board;
        this.bitboard = bitboard;
    }

    public void newTurn(){
        //Log.d("chesstest",board.getFullFEN());
        updateFEN(board);
        turn++;
        //Log.d("ChessTest","New turn");
        moves.add(new ArrayList<Move>());
        movesString.add("");
        TextView current = new TextView(c);
        views.add(current);
        setText(turn);
        addText(current);
        //printFENStack();
    }

    private void addText(final TextView newLine){
        window.post(new Runnable() {
            public void run() {
                window.addView(newLine);
            }
        });
    }

    private void setText(final int turn){
        final TextView textView = views.get(turn-1);
        textView.post(new Runnable() {
            public void run() {
                String number = turn+". "+movesString.get(turn-1);
                textView.setText(number);
            }
        });
    }

    public void pushMove(final Move move){
        final String moveText = move.toString();
        moves.get(moves.size()-1).add(move);
        movesString.set(moves.size()-1,movesString.get(moves.size()-1)+" "+moveText);
        setText(turn);
    }

    public void endGame(int score){
        updateFEN(board);
        this.score = score;
        ended = true;
    }


    public Chessboard undo(int amount){
        for(int i = 0; i<amount; i++){
            if(FENs.size()>1) {
                FENs.remove(FENs.size() - 1);
                if(!ended || i<amount-1) {
                    turn -= 1;
                    moves.remove(moves.size() - 1);
                    movesString.remove(movesString.size() - 1);
                    views.remove(views.size() - 1);
                    window.removeViewAt(window.getChildCount() - 1);
                }
            }
        }
        ended = false;
        moves.get(moves.size() -1).clear();
        movesString.set(movesString.size() -1,"");
        setText(turn);
        //printFENStack();
        return Chessboard.getChessboardFromFEN(FENs.get(FENs.size()-1));
    }

    public void printFENStack(){
        for(String FEN : FENs){
            Log.d("chesstest",FEN);
        }
        Log.d("chesstest","------");
    }


}
