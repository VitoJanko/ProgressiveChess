package si.jsi.vito.notes;

import android.app.Activity;
import android.util.Log;
import android.widget.TextView;

import java.util.Timer;
import java.util.TimerTask;

import si.jsi.vito.progressivechess.R;
import si.jsi.vito.rules.Chessboard;

/**
 * Created by Vito on 12.11.2017.
 */

public class GameStatus {

    private TextView gameStatus;
    private TextView gameResult;
    private boolean isPlayerWhite;
    private boolean isPlayerBlack;
    private Timer timer;
    private int timeLeft;

    public GameStatus(Activity a){
        gameResult = (TextView) a.findViewById(R.id.game_result);
        gameStatus = (TextView) a.findViewById(R.id.game_status);
    }

    public void newGame(boolean isPlayerWhite, boolean isPlayerBlack){
        stopTimer();
        this.isPlayerBlack = isPlayerBlack;
        this.isPlayerWhite = isPlayerWhite;
        changeText(gameStatus, "");
        changeText(gameResult, "");
    }

    public void error(){
        stopTimer();
        changeText(gameResult, "Something went wrong");
    }

    public void updateMove(int movesLeft, int movesMax, int color){
        stopTimer();
        if(isUserTurn(color))
            changeText(gameStatus, +(movesMax - movesLeft) + " / " + movesMax);
    }

    public void undoTurn(){
        stopTimer();
        changeText(gameResult,"");
    }

    public void endGame(int status){
        stopTimer();
        changeText(gameStatus,"");
        if(status==Chessboard.DRAW)
            changeText(gameResult,"Draw!");
        if(status==Chessboard.CHECKMATE)
            changeText(gameResult,"White won!");
        if(status==-Chessboard.CHECKMATE)
            changeText(gameResult,"Black won!");
    }

    public void startTurn(int movesLeft, int movesMax, int color, int time) {
        updateMove(movesLeft, movesMax, color);
        timeLeft = time / 1000;
        if (!isUserTurn(color)) {
            changeText(gameStatus, "Calculating...");
            if(timeLeft>3){
                timer = new Timer();
                timer.schedule(new TimerTask() {
                    @Override
                    public void run() {
                        changeText(gameStatus, "Calculating... ("+timeLeft+")");
                        timeLeft--;
                        if(timeLeft<0)
                            cancel();
                    }
                },0,1000);
            }
        }
    }

    private void stopTimer(){
        if(timer!=null)
            timer.cancel();
    }

    private void changeText(final TextView textView, final String text){
        if(textView!=null)
            textView.post(new Runnable() {
            public void run() {
                textView.setText(text);
            }
        });
        else{
            Log.e("Debug","");
        }
    }

    private boolean isUserTurn(int color){
        return (color == Chessboard.WHITE && isPlayerWhite
                || color==Chessboard.BLACK && isPlayerBlack);
    }

}
