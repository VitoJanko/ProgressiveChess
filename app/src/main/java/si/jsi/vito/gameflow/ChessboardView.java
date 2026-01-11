package si.jsi.vito.gameflow;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;

import si.jsi.vito.progressivechess.R;
import si.jsi.vito.rules.Chessboard;
import si.jsi.vito.rules.Move;


public class ChessboardView extends View{
    private Chessboard board;
    private GameController controller;

    private Paint paint;

    private int padding = 10;
    private int fieldSize;

    private int[] selected = null;
    private boolean boardFlipped = false;

    private ArrayList<int[]> legalMoves;

    private Drawable pawn_b;
    private Drawable bishop_b;
    private Drawable knight_b;
    private Drawable rook_b;
    private Drawable queen_b;
    private Drawable king_b;
    private Drawable pawn_w;
    private Drawable bishop_w;
    private Drawable knight_w;
    private Drawable rook_w;
    private Drawable queen_w;
    private Drawable king_w;

    private boolean isPlayerWhite;
    private boolean isPlayerBlack;

    Activity context;

    ArrayList<Move> arrows = new ArrayList<>();

    public ChessboardView(Context context) {
        super(context);
    }
    public ChessboardView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }
    public ChessboardView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
    }

    void setBoardFlipped(boolean flipped){
        this.boardFlipped = flipped;
    }

    void setArrows(ArrayList<Move> arrows){
        this.arrows = arrows;
    }

    void setWhiteTurn(){
        isPlayerWhite = true;
        isPlayerBlack = false;
    }

    void setBlackTurn(){
        isPlayerWhite = false;
        isPlayerBlack = true;
    }

    void setPlayerNone(){
        isPlayerWhite = false;
        isPlayerBlack = false;
    }

    void newGame(Chessboard board){
        this.board = board;
        legalMoves = new ArrayList<>();
        selected = null;
        legalMoves.clear();
        arrows.clear();
        invalidate();
    }

    void init(Context context, GameController controller){
        this.controller = controller;
        this.setBackgroundColor(Color.WHITE);
        paint = new Paint();

        pawn_b = context.getResources().getDrawable(R.drawable.pawn_b);
        bishop_b = context.getResources().getDrawable(R.drawable.bishop_b);
        knight_b = context.getResources().getDrawable(R.drawable.knight_b);
        rook_b = context.getResources().getDrawable(R.drawable.rook_b);
        queen_b = context.getResources().getDrawable(R.drawable.queen_b);
        king_b = context.getResources().getDrawable(R.drawable.king_b);
        pawn_w = context.getResources().getDrawable(R.drawable.pawn_w);
        bishop_w = context.getResources().getDrawable(R.drawable.bishop_w);
        knight_w = context.getResources().getDrawable(R.drawable.knight_w);
        rook_w = context.getResources().getDrawable(R.drawable.rook_w);
        queen_w = context.getResources().getDrawable(R.drawable.queen_w);
        king_w = context.getResources().getDrawable(R.drawable.king_w);
    }



    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();
        int positionX = (int) ((x-padding)/fieldSize);
        int positionY = (int) (8-(y-padding)/fieldSize);
        if(boardFlipped){
            positionX = 7-positionX;
            positionY = 7-positionY;
        }
        boolean legit = positionX>=0 && positionX<8 && positionY>=0 && positionY<8;

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:

                if((isPlayerWhite || isPlayerBlack) && legit) {
                    ArrayList<Move> moves = board.getMoves();
                    if ((board.getBoard()[positionY][positionX] > 0 && isPlayerWhite)
                            || (board.getBoard()[positionY][positionX] < 0 && isPlayerBlack)) {
                        selected = new int[]{positionY, positionX};
                        legalMoves = new ArrayList<>();
                        for (Move potential : moves) {
                            if (potential.from_x == selected[0] && potential.from_y == selected[1]) {
                                legalMoves.add(new int[]{potential.to_x, potential.to_y});
                            }
                        }
                    }
                    else if(selected!=null){
                        //Move move = null;
                        ArrayList<Move> matching = new ArrayList<>();
                        for (Move potential : moves) {
                            //Log.d("chesstest",potential+" "+potential.promotion);
                            if (potential.from_x == selected[0] && potential.from_y == selected[1] &&
                                    potential.to_x == positionY && potential.to_y == positionX)
                                matching.add(potential);
                        }
                        if (matching.size()>0) {
                            Move move = matching.get(0);
                            if(move.promotion==0)
                                makeMove(move);
                            else {
                                SelectPieceDialog dialog = new SelectPieceDialog();
                                dialog.chessboardView = this;
                                dialog.controller = controller;
                                dialog.moves = matching;
                                dialog.activity = context;
                                dialog.show(context.getFragmentManager(), "New Game");
                            }
                        }
                    }
                }
                invalidate();
                return true;
            default:
                return false;
        }
    }


    public void makeMove(Move move){
        selected = null;
        controller.makeMove(move);
        legalMoves.clear();
        arrows.clear();
        invalidate();
        postInvalidate();
    }

    @Override
    protected void onMeasure(int size, int heightMeasureSpec) {
        setMeasuredDimension(size,size);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth();
        padding = width/20;
        fieldSize = (width-2*padding)/8;

        if(paint!=null) {
            drawChessboard(canvas);
            drawArrows(canvas);
            drawSelected(canvas);
            drawBoard(canvas);
            drawLegal(canvas);
        }
    }

    private void drawChessboard(Canvas canvas){
        paint.setStyle(Paint.Style.FILL);
        for(int i=0; i<8; i++){
            for(int j=0; j<8; j++){
                if((i+j)%2==0)
                    paint.setColor(Color.LTGRAY);
                else
                    paint.setColor(Color.argb(255,100,100,100));
                canvas.drawRect(padding+i*fieldSize,padding+j*fieldSize,
                        (padding+(i+1)*fieldSize),(padding+(j+1)*fieldSize), paint);
            }
        }
        paint.setColor(Color.BLACK);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(5);
        canvas.drawRect(padding,padding,(fieldSize*8)+padding,(fieldSize*8)+padding,paint);
        paint.setStrokeWidth(1);
    }


    private void drawSelected(Canvas canvas){
        if(selected!=null){
            paint.setColor(Color.GREEN);
            paint.setStrokeWidth(2);
            if(!boardFlipped)
                canvas.drawRect((padding+selected[1]*fieldSize),(padding+(7-selected[0])*fieldSize),padding+selected[1]*fieldSize+fieldSize,
                        (padding+(7-selected[0])*fieldSize)+fieldSize,paint);
            else
                canvas.drawRect((padding+(7-selected[1])*fieldSize),(padding+selected[0]*fieldSize),(padding+(7-selected[1])*fieldSize)+fieldSize,
                        (padding+selected[0]*fieldSize)+fieldSize,paint);
        }
    }

    private void drawLegal(Canvas canvas){

        paint.setColor(Color.GREEN);
        paint.setStrokeWidth(2);
        paint.setStyle(Paint.Style.FILL);
        for(int[] move : legalMoves) {
            if (!boardFlipped)
                canvas.drawCircle((int) (padding + (move[1]+0.5) * fieldSize), (int) (padding + (7 - move[0]+0.5) * fieldSize), (int)(fieldSize*0.1), paint);
            else
                canvas.drawCircle((int) (padding + (7-move[1]+0.5) * fieldSize), (int) (padding + (move[0]+0.5) * fieldSize), (int)(fieldSize*0.1), paint);
        }
    }

    private void drawArrows(Canvas canvas){
        if(arrows!=null){
            for (int i=0; i<arrows.size(); i++){
                Move move = arrows.get(i);
                paint.setColor(Color.RED);
                paint.setStrokeWidth(4);
                if(!boardFlipped){
                    canvas.drawLine((int)(padding+(move.from_y+0.5)*fieldSize),(int)(padding+(7-move.from_x+0.5)*fieldSize),
                            (int)(padding+(move.to_y+0.5)*fieldSize),(int)(padding+(7-move.to_x+0.5)*fieldSize),paint);
                    paint.setStyle(Paint.Style.FILL);
                    canvas.drawCircle((int)(padding+(move.from_y+0.5)*fieldSize),(int)(padding+(7-(move.from_x-0.5))*fieldSize),
                            fieldSize/14, paint);
                    paint.setStyle(Paint.Style.STROKE);
                    //paint.setStrokeWidth(2);
                    canvas.drawRect((padding+move.from_y*fieldSize),(padding+(7-move.from_x)*fieldSize),
                             padding+(move.from_y+1)*fieldSize,padding+(1+7-move.from_x)*fieldSize,paint);
                    canvas.drawRect((padding+move.to_y*fieldSize),(padding+(7-move.to_x)*fieldSize),
                             padding+(move.to_y+1)*fieldSize,(padding+(1+7-move.to_x)*fieldSize),paint);
                }
                else{
                    canvas.drawLine((int)(padding+(7-move.from_y+0.5)*fieldSize),(int)(padding+(move.from_x+0.5)*fieldSize),
                            (int)(padding+(7-move.to_y+0.5)*fieldSize),(int)(padding+(move.to_x+0.5)*fieldSize),paint);
                    paint.setStyle(Paint.Style.FILL);
                    canvas.drawCircle((int)(padding+(7-move.from_y+0.5)*fieldSize),(int)(padding+(move.from_x+0.5)*fieldSize),
                            fieldSize/14,paint);
                    paint.setStyle(Paint.Style.STROKE);
                    //paint.setStrokeWidth(2);
                    canvas.drawRect((padding+(7-move.from_y)*fieldSize),(padding+move.from_x*fieldSize),
                            (padding+(1+7-move.from_y)*fieldSize),(padding+(move.from_x+1)*fieldSize),paint);
                    canvas.drawRect((padding+(7-move.to_y)*fieldSize),(padding+move.to_x*fieldSize),
                            (padding+(1+7-move.to_y)*fieldSize),(padding+(move.to_x+1)*fieldSize),paint);
                }
            }
        }
    }

    private void drawBoard(Canvas canvas){

        for(int i=0; i<8; i++){
            for(int j=0; j<8; j++){
                Drawable current = null;
                switch (board.getBoard()[7-j][i]) {
                    case Chessboard.PAWN:  current = pawn_w; break;
                    case Chessboard.BISHOP:  current = bishop_w; break;
                    case Chessboard.KNIGHT: current = knight_w; break;
                    case Chessboard.ROOK:  current = rook_w; break;
                    case Chessboard.KING:  current = king_w; break;
                    case Chessboard.QUEEN:  current = queen_w; break;
                    case Chessboard.PAWN_B:  current = pawn_b; break;
                    case Chessboard.KNIGHT_B: current = knight_b; break;
                    case Chessboard.BISHOP_B:  current = bishop_b; break;
                    case Chessboard.ROOK_B:  current = rook_b; break;
                    case Chessboard.QUEEN_B:  current = queen_b; break;
                    case Chessboard.KING_B:  current = king_b; break;
                }
                if(current!=null){
                    if(!boardFlipped) {
                        Rect imageBounds = new Rect(padding+i*fieldSize, padding+j*fieldSize, padding+(i+1)*fieldSize, padding+(j+1)*fieldSize);
                        current.setBounds(imageBounds);
                        current.draw(canvas);
                    }
                    else{
                        Rect imageBounds = new Rect(padding+(7-i)*fieldSize, padding+(7-j)*fieldSize, padding+((7-i)+1)*fieldSize, padding+((7-j)+1)*fieldSize);
                        current.setBounds(imageBounds);
                        current.draw(canvas);
                    }

                }
            }
        }

    }


}
