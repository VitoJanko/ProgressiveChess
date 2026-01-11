package si.jsi.vito.rules;

public class Move implements Comparable<Move>{
	
	public static boolean algebraic = true;
	
	public Chessboard board;
	
	public int from_x;
	public int from_y;
	public int to_x;
	public int to_y;
	public int checkmate;
	public int promotion;
	public double score;
	public boolean reverseMoved;
	public int castle = 0;
	
	public Move(int from_x, int from_y, int to_x, int to_y, int checkmate, int promotion) {
		super();
		this.from_x = from_x;
		this.from_y = from_y;
		this.to_x = to_x;
		this.to_y = to_y;
		this.checkmate = checkmate;
		this.promotion = promotion;
		this.board = Chessboard.getInitialBoard();
	}
	
	public Move(int from_x, int from_y, int to_x, int to_y, int checkmate, int promotion, Chessboard board) {
		super();
		this.from_x = from_x;
		this.from_y = from_y;
		this.to_x = to_x;
		this.to_y = to_y;
		this.checkmate = checkmate;
		this.promotion = promotion;
		this.board = board;
		if(board == null)
			this.board = Chessboard.getInitialBoard();
	}
	
	public Move(int from_x, int from_y, int to_x, int to_y, int checkmate, int promotion, int castle, Chessboard board) {
		this(from_x,from_y,to_x,to_y,checkmate,promotion,board);
		this.castle = castle;
	}


	public String toString(){
		String note = "";
		if(algebraic){
			switch (board.board[from_x][from_y]) {
	        case Chessboard.PAWN:  note+=""; break;
	        case Chessboard.BISHOP:   note+="B"; break;
	        case Chessboard.KNIGHT:   note+="N"; break;
	        case Chessboard.ROOK:   note+="R"; break;
	        case Chessboard.KING:   note+="K"; break;
	        case Chessboard.QUEEN:   note+="Q"; break;
	        case Chessboard.PAWN_B:   note+=""; break;
	        case Chessboard.KNIGHT_B:  note+="N"; break;
	        case Chessboard.BISHOP_B:  note+="B"; break;
	        case Chessboard.ROOK_B:   note+="R"; break;
	        case Chessboard.QUEEN_B:   note+="Q"; break;
	        case Chessboard.KING_B:   note+="K"; break;
			}
			String[] letters = {"a","b","c","d","e","f","g","h"};
			if(board.board[to_x][to_y]!=Chessboard.EMPTY){
				if(board.board[from_x][from_y]==Chessboard.PAWN || board.board[from_x][from_y]==Chessboard.PAWN_B)
					note+=letters[from_y];
				note+="x";
			} 
			note+=letters[to_y]+(to_x+1);
			if(promotion==Chessboard.QUEEN) note+="Q";
			if(promotion==Chessboard.ROOK) note+="R";
			if(promotion==Chessboard.BISHOP) note+="B";
			if(promotion==Chessboard.KNIGHT) note+="N";
			if(castle==Chessboard.CASTLE_SHORT) note = "O-O";
			if(castle==Chessboard.CASTLE_LONG) note = "O-O-O";
			if(checkmate==Chessboard.CHECK) note+="+";
			if(checkmate==Chessboard.CHECKMATE) note+="#";
		}
		else{
			String[] letters = {"a","b","c","d","e","f","g","h"};
			note+= letters[from_y]+(from_x+1);
			note+="-";
			note+=letters[to_y]+(to_x+1);
		}
		return note;
	}
	
	@Override
	public int compareTo(Move c) {
		if(c.score-score==0) return 0;
		else if(c.score-score>0) return 1;
		else return -1;
	}
	
}
