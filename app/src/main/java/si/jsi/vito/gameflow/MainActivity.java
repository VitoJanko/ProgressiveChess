package si.jsi.vito.gameflow;

import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.view.View;
import android.widget.ScrollView;

import si.jsi.vito.progressivechess.R;


public class MainActivity extends AppCompatActivity {

    ChessboardView chessboard;
    GameController gm;
    public int[] newGameDefaults = {-1,-1,-1};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        gm = new GameController();
        gm.boardView = (ChessboardView) findViewById(R.id.chessboardView);
        gm.boardView.context = this;

        gm.notationView = (ScrollView) findViewById(R.id.notationScroll);
        gm.init(this);
        gm.newGame();
    }

    public void newGameButton(View v){
        NewGameDialog newFragment = new NewGameDialog();
        newFragment.view = gm;
        newFragment.activity = this;
        //FragmentManager fm = getFragmentManager();
        newFragment.show(getFragmentManager(), "New Game");
        //chessboard.newGame();
    }

    public void undoButton(View v){
        gm.undo();
    }

}
