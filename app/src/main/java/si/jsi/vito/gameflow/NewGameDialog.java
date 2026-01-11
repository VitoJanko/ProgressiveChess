package si.jsi.vito.gameflow;

import android.app.AlertDialog;
import android.app.Dialog;
import android.app.DialogFragment;
import android.content.DialogInterface;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import si.jsi.vito.progressivechess.R;


/**
 * Created by vito on 2. 08. 2017.
 */
public class NewGameDialog extends DialogFragment {

    public GameController view;
    MainActivity activity;



    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        // Use the Builder class for convenient dialog construction
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        LayoutInflater inflater = activity.getLayoutInflater();
        final View dialogView = inflater.inflate(R.layout.new_game_dialog,null);
        builder.setView(dialogView);
        final RadioGroup difficultyGroup = (RadioGroup) dialogView.findViewById(R.id.radio_difficulty);
        final RadioGroup colorGroup = (RadioGroup) dialogView.findViewById(R.id.radio_color);
        final RadioGroup opponentGroup = (RadioGroup) dialogView.findViewById(R.id.radio_opponent);
        if(activity.newGameDefaults[0]==-1){
            activity.newGameDefaults = new int[]{difficultyGroup.getChildAt(1).getId(),
                    colorGroup.getChildAt(0).getId(),opponentGroup.getChildAt(0).getId()};
        }
        difficultyGroup.check(activity.newGameDefaults[0]);
        colorGroup.check(activity.newGameDefaults[1]);
        opponentGroup.check(activity.newGameDefaults[2]);
        builder
                .setPositiveButton("Start", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {

                        int difficulty = difficultyGroup.getCheckedRadioButtonId();
                        int color = colorGroup.getCheckedRadioButtonId();
                        int opponent = opponentGroup.getCheckedRadioButtonId();
                        RadioButton radioDifficulty = (RadioButton) dialogView.findViewById(difficulty);
                        RadioButton radioOpponent = (RadioButton) dialogView.findViewById(opponent);
                        RadioButton radioColor = (RadioButton) dialogView.findViewById(color);
                        Log.d("ChessTest","Diff set: "+radioDifficulty.getText());
                        if(radioDifficulty.getText().equals("Easy"))
                            view.setDifficulty(GameController.EASY);
                        if(radioDifficulty.getText().equals("Medium"))
                            view.setDifficulty(GameController.MEDIUM);
                        if(radioDifficulty.getText().equals("Hard"))
                            view.setDifficulty(GameController.HARD);
                        if(radioColor.getText().equals("White")) {
                            view.playerWhite = true;
                            view.playerBlack = false;
                        }
                        if(radioColor.getText().equals("Black")) {
                            view.playerWhite = false;
                            view.playerBlack = true;
                        }
                        if(radioOpponent.getText().equals("Human")) {
                            view.playerWhite = true;
                            view.playerBlack = true;
                        }
                        activity.newGameDefaults = new int[]{difficulty,color,opponent};
                        view.newGame();
                    }
                })
                .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        // User cancelled the dialog
                    }
                });
        // Create the AlertDialog object and return it
        return builder.create();
    }


}