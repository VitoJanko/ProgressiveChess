package si.jsi.vito.rules;

import java.util.ArrayList;

public class BitMove implements Comparable<BitMove>{
	
	public int from;
	public int to;
	public int piece;
	public int color;
	public int captured;

	public int promote;
	public int check;
	public int castle;
	public boolean moveReversed;

	public double score;
	
	public BitMove(int score){
		this.score=score;
	}
	
	public BitMove(int from, int to, int piece, int color, int captured) {
		super();
		this.from = from;
		this.to = to;
		this.piece = piece;
		this.color = color;
		this.captured = captured;
		promote = 0;
		castle = 0;
		check = 0;
		moveReversed = false;
	}
	
	public BitMove(int from, int to, int piece, int color, int captured, int promote, int castle) {
		super();
		this.from = from;
		this.to = to;
		this.piece = piece;
		this.color = color;
		this.captured = captured;
		this.promote = promote;
		this.castle = castle;
		check = 0;
		moveReversed = false;
	}
	
	public static ArrayList<Move> getMoves(ArrayList<BitMove> bitMoves){
		ArrayList<Move> moves = new ArrayList<Move>();
		for(BitMove move : bitMoves){
			moves.add(new Move(move.from/8,move.from%8,move.to/8, move.to%8,move.check,bitToPiece(move.promote),move.castle,null));
		}
		return moves;
	}
	
	public static ArrayList<BitMove> getBitMoves(ArrayList<Move> bitMoves, Chessboard cb){
		ArrayList<BitMove> moves = new ArrayList<BitMove>();
		for(Move move : bitMoves){
			moves.add(getBitMove(move,cb));
			cb.makeMove(move,false);
		}
		
		return moves;
	}
	
	public static BitMove getBitMove(Move move, Chessboard cb){
		int piece = pieceToBit(cb.board[move.from_x][move.from_y]);
		int captured = pieceToBit(cb.board[move.to_x][move.to_y]);
		int color = colorToBit(cb.color);
		return new BitMove(move.from_x*8+move.from_y,move.to_x*8+move.to_y,piece,color,captured,pieceToBit(move.promotion),move.castle);
	}
	
	public static int colorToBit(int color){
		if(color==1) return 0;
		return 1;
	}
	
	public static int bitToPiece(int bit){
		bit = Math.abs(bit);
		if(bit==2) bit = 3;
		else if(bit == 3) bit = 2;
		return bit;
	}
	
	public static int pieceToBit(int bit){
		bit = Math.abs(bit);
		if(bit==2) bit = 3;
		else if(bit == 3) bit = 2;
		return bit;
	}
	
	@Override
	public String toString(){
//		String promotion="";
//		String check ="";
//		if(this.check==1) check="+";
//		if(this.check==2) check="#";
//		if(promote!=0) promotion="="+promote; 
//		return from+"-"+to+promotion+check+"  Color: "+color+"  Piece: "+piece+"  Captured: "+captured;
		String[] letters = {"a","b","c","d","e","f","g","h"};
		String note= letters[from%8]+(from/8+1);
		note+="-";
		note+=letters[to%8]+(to/8+1);
		return note;
	}
	
	@Override
	public int compareTo(BitMove c) {
		if(c.score-score==0) return 0;
		else if(c.score-score>0) return 1;
		else return -1;
	}
}
