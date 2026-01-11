package si.jsi.vito.gameflow;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.DialogFragment;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;

import java.util.ArrayList;

import si.jsi.vito.progressivechess.R;
import si.jsi.vito.rules.Chessboard;
import si.jsi.vito.rules.Move;


/**
 * Created by vito on 2. 08. 2017.
 */
public class SelectPieceDialog extends DialogFragment {

    public GameController controller;
    public ChessboardView chessboardView;
    Activity activity;
    ArrayList<Move> moves;
    private AlertDialog alert=null;

    public void activate(final ImageView view, final Move move){
        view.setVisibility(View.VISIBLE);
        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                chessboardView.makeMove(move);
                view.postInvalidate();
                if (SelectPieceDialog.this.alert!=null)
                    SelectPieceDialog.this.alert.dismiss();
            }
        });
    }

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        // Use the Builder class for convenient dialog construction
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        LayoutInflater inflater = activity.getLayoutInflater();
        final View dialogView = (controller.getColor()== Chessboard.WHITE) ?
                inflater.inflate(R.layout.select_promotion,null) : inflater.inflate(R.layout.select_promotion_black,null);
        ImageView rook = (ImageView) dialogView.findViewById(R.id.pieceRook);
        ImageView bishop = (ImageView) dialogView.findViewById(R.id.pieceBishop);
        ImageView knight = (ImageView) dialogView.findViewById(R.id.pieceKnight);
        ImageView queen = (ImageView) dialogView.findViewById(R.id.pieceQueen);
        rook.setVisibility(View.GONE);
        bishop.setVisibility(View.GONE);
        knight.setVisibility(View.GONE);
        queen.setVisibility(View.GONE);
        for(Move move: moves){
            if(move.promotion==Chessboard.QUEEN) activate(queen,move);
            if(move.promotion==Chessboard.BISHOP) activate(bishop,move);
            if(move.promotion==Chessboard.KNIGHT) activate(knight,move);
            if(move.promotion==Chessboard.ROOK) activate(rook,move);
        }
        builder.setView(dialogView);
        alert = builder.create();
        alert.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        return alert;
    }


}