package si.jsi.vito.rules;

import java.util.ArrayList;
import java.util.Arrays;


public class Chessboard{

	public final static int PAWN = 1;
    public final static int BISHOP = 2;
    public final static int KNIGHT = 3;
    public final static int ROOK = 4;
    public final static int QUEEN = 5;
    public final static int KING = 6;

    public final static int PAWN_B = -1;
    public final static int BISHOP_B = -2;
    public final static int KNIGHT_B = -3;
    public final static int ROOK_B = -4;
    public final static int QUEEN_B = -5;
    public final static int KING_B = -6;

    public final static int EMPTY = 0;

    public final static int WHITE = 1;
    public final static int BLACK = -1;
    public final static int NONE = 0;

    public final static int CHECK = 1;
    public final static int CHECKMATE = 2;
    public final static int DRAW = 3;
    public final static int GAME = 4;

    final static int CASTLE_SHORT = 1;
	final static int CASTLE_LONG = 2;

	int[][] board;
	int gameStatus;
	int color;
	int movesLeft;
	int movesMax;

	boolean a1 = false;
	boolean a8 = false;
	boolean h1 = false;
	boolean h8 = false;
	boolean e1 = false;
	boolean e8 = false;

    private Move lastMove;
    private ArrayList<Move> moves;

	public Chessboard(int[][] board, int gameStatus, int color, int movesLeft, int movesMax) {
		super();
		this.board = board;
		this.gameStatus = gameStatus;
		this.color = color;
		this.movesLeft = movesLeft;
        this.movesMax = movesMax;
        moves = Rules.getPossibleMoves(this);
	}

    public int getGameStatus() {return gameStatus;}
    public ArrayList<Move> getMoves(){
        return moves;
    }
    public int[][] getBoard(){
        return board;
    }
    public int getColor(){
        return color;
    }
    public int getMovesLeft(){
        return movesLeft;
    }
    public int getMovesMax(){
        return movesMax;
    }
    public void switchColors(){color*=-1;}
    public void setColor(int color){this.color=color;}

	public static Chessboard getInitialBoard() {
		int[][] initialBoard = {{4,3,2,5,6,2,3,4},{1,1,1,1,1,1,1,1},
				{0,0,0,0,0,0,0,0},{0,0,0,0,0,0,0,0},{0,0,0,0,0,0,0,0},{0,0,0,0,0,0,0,0},
				{-1,-1,-1,-1,-1,-1,-1,-1},{-4,-3,-2,-5,-6,-2,-3,-4}};
		return new Chessboard(initialBoard,NONE,WHITE,1,1);
	}

	public String toString(){
		String display = "";
		for(int i=7; i>=0; i--){
			display+=i+1+"| ";
			for(int j=0; j<8; j++){
				switch (board[i][j]) {
	            case PAWN:  display+=("P"); break;
	            case BISHOP:  display+=("B"); break;
	            case KNIGHT:  display+=("N"); break;
	            case ROOK:  display+=("R"); break;
	            case KING:  display+=("K"); break;
	            case QUEEN:  display+=("Q"); break;
	            case PAWN_B:  display+=("p"); break;
	            case KNIGHT_B:  display+=("n"); break;
	            case BISHOP_B:  display+=("b"); break;
	            case ROOK_B:  display+=("r"); break;
	            case QUEEN_B: display+=("q"); break;
	            case KING_B:  display+=("k"); break;
	            default: display+=("."); break;
	        }
				display+=(" ");
			}
			display+="\n";
		}
		display+=("   ---------------\n");
		display+=("   a b c d e f g h\n");
		display+=("\n");
		return display;
	}

	public static int transformLetter(char s){
		if(s=='a') return 0;
		if(s=='b') return 1;
		if(s=='c') return 2;
		if(s=='d') return 3;
		if(s=='e') return 4;
		if(s=='f') return 5;
		if(s=='g') return 6;
		return 7;
	}
	
	public void makeMove(Move move, boolean calculateMoves){
		if(move.from_y == 0 && move.from_x==0 && !a1) {a1 = true; move.reverseMoved = true;}
		if(move.from_y == 7 && move.from_x==0 && !h1) {h1 = true; move.reverseMoved = true;}
		if(move.from_y == 0 && move.from_x==7 && !a8) {a8 = true; move.reverseMoved = true;}
		if(move.from_y == 7 && move.from_x==7 && !h8) {h8 = true; move.reverseMoved = true;}
		if(move.from_y == 4 && move.from_x==0 && !e1) {e1 = true; move.reverseMoved = true;}
		if(move.from_y == 4 && move.from_x==7 && !e8) {e8 = true; move.reverseMoved = true;}
		if(move.castle == Chessboard.CASTLE_LONG){
			board[move.from_x][3] = board[move.from_x][0];
			board[move.from_x][0] = Chessboard.NONE;
			if(move.from_x==0) a1 = true;
			if(move.from_x==7) a8 = true;
		}
		if(move.castle == Chessboard.CASTLE_SHORT){
			board[move.from_x][5] = board[move.from_x][7];
			board[move.from_x][7] = Chessboard.NONE;
			if(move.from_x==0) h1 = true;
			if(move.from_x==7) h8 = true;
		}
		board[move.to_x][move.to_y] = board[move.from_x][move.from_y];
		board[move.from_x][move.from_y] = Chessboard.EMPTY;
		movesLeft-=1;
//        gameStatus = move.checkmate;
//		if(move.checkmate==CHECKMATE)
//			gameStatus = color;

		if(move.promotion!=Chessboard.NONE){
			board[move.to_x][move.to_y] = 
					move.promotion*(board[move.to_x][move.to_y]/Math.abs(board[move.to_x][move.to_y]));
		}
        if(calculateMoves)
            lastMove = move;
        if(movesLeft!=0 && calculateMoves){
            moves = Rules.getPossibleMoves(this);
	        checkGameStatus();
        }
    }
	
	public void reverseMove(Move move, int piece, boolean calculateMoves){
		
		if(move.castle == Chessboard.CASTLE_LONG){
			board[move.from_x][0] = board[move.from_x][3];
			board[move.from_x][3] = Chessboard.NONE;
			if(move.from_x==0) a1 = false;
			if(move.from_x==7) a8 = false;
		}
		if(move.castle == Chessboard.CASTLE_SHORT){
			board[move.from_x][7] = board[move.from_x][5];
			board[move.from_x][5] = Chessboard.NONE;
			if(move.from_x==0) h1 = false;
			if(move.from_x==7) h8 = false;
		}
		
		if(move.from_y == 0 && move.from_x==0 && move.reverseMoved) a1 = false;
		if(move.from_y == 7 && move.from_x==0 && move.reverseMoved) h1 = false;
		if(move.from_y == 0 && move.from_x==7 && move.reverseMoved) a8 = false;
		if(move.from_y == 7 && move.from_x==7 && move.reverseMoved) h8 = false;
		if(move.from_y == 4 && move.from_x==0 && move.reverseMoved) e1 = false;
		if(move.from_y == 4 && move.from_x==7 && move.reverseMoved) e8 = false;

		board[move.from_x][move.from_y] = board[move.to_x][move.to_y];
		board[move.to_x][move.to_y] = piece;
		if(move.promotion!=Chessboard.NONE){
			board[move.from_x][move.from_y] = 
					Chessboard.PAWN*(board[move.from_x][move.from_y]/Math.abs(board[move.from_x][move.from_y]));
		}
		movesLeft+=1;
		gameStatus = NONE;
        if(calculateMoves)
            moves = Rules.getPossibleMoves(this);
	}

    public boolean isTurnEnded(){
        return movesLeft<=0 ||isOver();
    }

	public boolean isOver(){
		return gameStatus!=NONE;
	}

    public void nextTurn(){
        if(!isOver()) {
            switchColors();
            movesMax += 1;
            movesLeft = movesMax;
            moves = Rules.getPossibleMoves(this);
        }
        checkGameStatus();
    }

    private void checkGameStatus(){
        int count = 0;
        int queen = 0;
        for(int i=0; i<8; i++)
            for(int j=0; j<8; j++)
                if(board[i][j]!=0){
                    count++;
                    if(board[i][j]==5 || board[i][j]==-5)
                        queen++;
                    if(board[i][j]==1 || board[i][j]==-1)
                        queen++;
                }
        if(count==2 || (queen==0 && count==3) || movesLeft>25)
            gameStatus = DRAW;
        else if (moves.size()==0){
            if(lastMove.checkmate==CHECKMATE){
                gameStatus = CHECKMATE*color*-1;
            }
            else
                gameStatus = DRAW;
        }
    }
	
	Chessboard copy(){
		int[][] nv = new int[board.length][board[0].length];
		for (int i = 0; i < nv.length; i++)
		     nv[i] = Arrays.copyOf(board[i], board[i].length);
		Chessboard b = new Chessboard(nv,gameStatus,color,movesLeft,movesMax);
		b.a1 = a1;
		b.a8 = a8;
		b.e1 = e1;
		b.e8 = e8;
		b.h1 = h1;
		b.h8 = h8;
        b.moves = moves;
		return b;
	}

    public String getFullFEN(){
        String FEN = getPartialFEN();
        if(getColor()==1)
            FEN += " w";
        else
            FEN += " b";
        FEN+= " "+getMovesMax();
        return FEN;
    }


    private String getPartialFEN(){
        String FEN = "";
        for(int i=7; i>=0; i--){
            for(int j=0; j<8; j++){
                if(board[i][j]==1)
                    FEN+="P";
                if(board[i][j]==3)
                    FEN+="N";
                if(board[i][j]==2)
                    FEN+="B";
                if(board[i][j]==4)
                    FEN+="R";
                if(board[i][j]==5)
                    FEN+="Q";
                if(board[i][j]==6)
                    FEN+="K";
                if(board[i][j]==-1)
                    FEN+="p";
                if(board[i][j]==-3)
                    FEN+="n";
                if(board[i][j]==-2)
                    FEN+="b";
                if(board[i][j]==-4)
                    FEN+="r";
                if(board[i][j]==-5)
                    FEN+="q";
                if(board[i][j]==-6)
                    FEN+="k";
                if(board[i][j]==0){
                    if(FEN.length()==0){
                        FEN+="1";
                    }
                    else{
                        char c = FEN.charAt(FEN.length()-1);
                        if(c=='1' || c=='2' || c=='3' || c=='4' || c=='5' || c=='6' || c=='7' || c=='8' ){
                            int count = Integer.valueOf(c+"")+1;
                            FEN = FEN.substring(0, FEN.length()-1)+count;
                        }
                        else{
                            FEN+="1";
                        }
                    }
                }
            }
            if(i!=0)
                FEN+="/";
        }
        return FEN;
    }

    public static Chessboard getChessboardFromFEN(String FEN){
		Chessboard board = Chessboard.getInitialBoard();
		String tokens[]  = FEN.split(" ");
		int[][] chessboard = getBoardFromFEN(tokens[0]);
		board.board = chessboard;
		board.color = 1;
		if(tokens[1].equals("b"))
			board.color = -1;
		board.movesLeft = Integer.valueOf(tokens[2]);
        board.movesMax = board.movesLeft;
        board.moves = Rules.getPossibleMoves(board);
		return board;
    }

    private static int[][] getBoardFromFEN(String FEN){
        int[][] chessboard = new int[8][8];
        int count = 0;
        for(int i=0; i<FEN.length(); i++){
            if(FEN.charAt(i)=='P')
                chessboard[7 - count / 8 ][count % 8]=1;
            else if(FEN.charAt(i)=='R')
                chessboard[7 - count / 8 ][count % 8]=4;
            else if(FEN.charAt(i)=='N')
                chessboard[7 - count / 8 ][count % 8]=3;
            else if(FEN.charAt(i)=='B')
                chessboard[7 - count / 8 ][count % 8]=2;
            else if(FEN.charAt(i)=='Q')
                chessboard[7 - count / 8 ][count % 8]=5;
            else if(FEN.charAt(i)=='K')
                chessboard[7 - count / 8 ][count % 8]=6;
            else if(FEN.charAt(i)=='p')
                chessboard[7 - count / 8 ][count % 8]=-1;
            else if(FEN.charAt(i)=='r')
                chessboard[7 - count / 8 ][count % 8]=-4;
            else if(FEN.charAt(i)=='n')
                chessboard[7 - count / 8 ][count % 8]=-3;
            else if(FEN.charAt(i)=='b')
                chessboard[7 - count / 8 ][count % 8]=-2;
            else if(FEN.charAt(i)=='q')
                chessboard[7 - count / 8 ][count % 8]=-5;
            else if(FEN.charAt(i)=='k')
                chessboard[7 - count / 8 ][count % 8]=-6;
            else if(FEN.charAt(i)=='/')
                count--;
            else{
                int spaces = Integer.valueOf(FEN.charAt(i)+"");
                for(int j=0; j<spaces; j++){
                    chessboard[7 - count / 8 ][count % 8]=0;
                    count++;
                }
                count--;
            }
            count++;
        }
        return chessboard;
    }

}
