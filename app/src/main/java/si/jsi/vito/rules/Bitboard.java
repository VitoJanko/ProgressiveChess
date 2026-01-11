package si.jsi.vito.rules;

import java.util.ArrayList;

import si.jsi.vito.ai.BitHeuristic;

public class Bitboard implements Comparable<Bitboard>{

	private final long notAFile = 0xfefefefefefefefeL;
	private final long notHFile = 0x7f7f7f7f7f7f7f7fL;
	
	private final long  k1 = 0x5555555555555555L; /*  -1/3   */
	private final long  k2 = 0x3333333333333333L; /*  -1/5   */
	private final long  k4 = 0x0f0f0f0f0f0f0f0fL; /*  -1/17  */
	private final long  kf = 0x0101010101010101L; /*  -1/255 */
	
	private final int[] index64 = {
		    0, 47,  1, 56, 48, 27,  2, 60,
		   57, 49, 41, 37, 28, 16,  3, 61,
		   54, 58, 35, 52, 50, 42, 21, 44,
		   38, 32, 29, 23, 17, 11,  4, 62,
		   46, 55, 26, 59, 40, 36, 15, 53,
		   34, 51, 20, 43, 31, 22, 10, 45,
		   25, 39, 14, 33, 19, 30,  9, 24,
		   13, 18,  8, 12,  7,  6,  5, 63
		};
	
	
	public long empty;
	public long full;
	public long white;
	public long black;
	public long bishop, rook, knight, king, queen, pawn;
	public long bishopB, rookB, knightB, kingB, queenB, pawnB;
	public long[][] pieces;
	public long[] color;
	public int[] values = {0,1,3,3,5,9,0};
	
	public int movesLeft = 1;
	public int movesTotal = 8;
	public int side = 0;
	public int check;
	
	ZobristHashing zh;
	long hash;
	
	private ArrayList<BitMove> gameHistory = new ArrayList<BitMove>();
	public double score;
	
	boolean a1 = false;
	boolean a8 = false;
	boolean h1 = false;
	boolean h8 = false;
	boolean e1 = false;
	boolean e8 = false;

    public long getHash(){
        return hash;
    }

	public static void main(String[] args){
		Bitboard b = new Bitboard();
		b.display(0x000000000000000EL);
		b.display(0x0000000000000001L);
		b.pieces[0][3]= 0x1000000000000000L;
		b.display(b.bishopReaches(0));
		b.pieces[0][3]= 0x2000000000000000L;
		b.display(b.pieces[0][3]);
		b.display(b.bishopReaches(0));
		
		
		Bitboard bb = new Bitboard(Chessboard.getInitialBoard());
		BitHeuristic bh = new BitHeuristic(BitHeuristic.GREED_END,bb);
		bh.evaluate(bb, 0, null);
		
//		b.pieces[1][1] = 0x0000000010800000L;
//		b.pieces[0][1] = 0;
//		b.update();
//		System.out.println(b);
//		System.out.println(b.pawnPathsLengthBlack());
//		long covered = b.allCovered(0);
//		b.display(covered);
//		b.captureMove(new BitMove(1,63,2,0,4));
//		b.eastFill(0x0000000800000000L);
		
//		b.pieces[0][3]   = 0x0000002000000081L;
//		b.pieces[0][4]   = 0x0400002000000081L;
//		b.pieces[1][1]  =  0x0000000000f00000L;
//		b.pieces[1][6]  =  0x0000002000000000L;
//		b.display(b.pieces[1][6]);
//		b.update();
//		b.display(b.kingReaches(1, covered));
//		b.display(b.kingLands(1, covered,1 ));
//		b.display(b.pieces[0][6]);
//		b.display(b.pieces[1][1]);
//		b.display(b.bishopAttacks(b.pieces[1][3]));
//		long t1 = System.currentTimeMillis();
//		for(int i=0; i<100000; i++){
//			b.makeMove(new BitMove(1,63,2,0,4));}
//		System.out.println(System.currentTimeMillis()-t1);
//		ArrayList<BitMove> moves = b.getMoves(0);
//		for(BitMove move:moves) System.out.println(move);
	}

	public ArrayList<BitMove> lastTurn(){
		ArrayList<BitMove> last = new ArrayList<>();
		for(int i=gameHistory.size()-movesTotal+movesLeft; i<gameHistory.size(); i++)
			last.add(gameHistory.get(i));
		return  last;
	}

	public Bitboard(){
		zh = new ZobristHashing();
		hash = zh.initial;
		movesLeft = 1;
		movesTotal = 1;
		side = 0;
		a1 = false;
		a8 = false;
		h1 = false;
		h8 = false;
		e1 = false;
		e8 = false;
		bishopB  = 0x2400000000000000L;
		knightB  = 0x4200000000000000L;
		rookB    = 0x8100000000000000L;
		queenB   = 0x0800000000000000L;
		kingB    = 0x1000000000000000L;
		pawnB    = 0x00ff000000000000L;
		bishop = 0x0000000000000024L;
		knight = 0x0000000000000042L;
		rook   = 0x0000000000000081L;
		queen  = 0x0000000000000008L;
		king   = 0x0000000000000010L;
		pawn   = 0x000000000000ff00L;
		white = bishop | rook | knight | king | queen | pawn; 
		black = bishopB | rookB | knightB | kingB | queenB | pawnB;
		full = white | black;
		empty = ~full;
		color = new long[] {white,black};
		pieces = new long[][]{{0,pawn,knight,bishop,rook,queen,king},{0,pawnB,knightB,bishopB,rookB,queenB,kingB}};
	}
	
	public Bitboard(Bitboard bb){
		zh 		    = bb.zh;
		hash 	    = bb.hash;
		movesLeft   = bb.movesLeft;
		movesTotal  = bb.movesTotal;
		side	    = bb.side;
		gameHistory = new ArrayList<BitMove>(bb.gameHistory);
		bishopB     = bb.pieces[1][3];
		knightB     = bb.pieces[1][2];
		rookB       = bb.pieces[1][4];
		queenB      = bb.pieces[1][5];
		kingB       = bb.pieces[1][6];
		pawnB       = bb.pieces[1][1];
		bishop      = bb.pieces[0][3];
		knight      = bb.pieces[0][2];
		rook        = bb.pieces[0][4];
		queen       = bb.pieces[0][5];
		king        = bb.pieces[0][6];
		pawn        = bb.pieces[0][1];
		a1 = bb.a1;
		a8 = bb.a8;
		h1 = bb.h1;
		h8 = bb.h8;
		e1 = bb.e1;
		e8 = bb.e8;
		white = bishop | rook | knight | king | queen | pawn; 
		black = bishopB | rookB | knightB | kingB | queenB | pawnB;
		full = white | black;
		empty = ~full;
		color = new long[] {white,black};
		pieces = new long[][]{{0,pawn,knight,bishop,rook,queen,king},{0,pawnB,knightB,bishopB,rookB,queenB,kingB}};
	}
	
	public Bitboard(Chessboard bb){
		zh 		    = new ZobristHashing();
		hash 	    = zh.initial;
		movesLeft   = bb.getMovesLeft();
		movesTotal  = bb.getMovesMax();
		side	    = 0;
		if(bb.getColor()==-1) side = 1;
		gameHistory = new ArrayList<BitMove>();
		bishop = rook = knight = king = queen = pawn = 0; 
		bishopB = rookB = knightB = kingB = queenB = pawnB = 0;
		int[][] board = bb.getBoard();
		for(int i=0; i<8; i++){
			for(int j=0; j<8; j++){
				if(board[i][j]==Chessboard.PAWN) pawn |= 1L<<(8*i+j);
				if(board[i][j]==Chessboard.KING) king |= 1L<<(8*i+j);
				if(board[i][j]==Chessboard.BISHOP) bishop |= 1L<<(8*i+j);
				if(board[i][j]==Chessboard.KNIGHT) knight |= 1L<<(8*i+j);
				if(board[i][j]==Chessboard.QUEEN) queen |= 1L<<(8*i+j);
				if(board[i][j]==Chessboard.ROOK) rook |= 1L<<(8*i+j);
				if(board[i][j]==Chessboard.PAWN_B) pawnB |= 1L<<(8*i+j);
				if(board[i][j]==Chessboard.KING_B) kingB |= 1L<<(8*i+j);
				if(board[i][j]==Chessboard.BISHOP_B) bishopB |= 1L<<(8*i+j);
				if(board[i][j]==Chessboard.KNIGHT_B) knightB |= 1L<<(8*i+j);
				if(board[i][j]==Chessboard.ROOK_B) rookB |= 1L<<(8*i+j);
				if(board[i][j]==Chessboard.QUEEN_B) queenB |= 1L<<(8*i+j);
			}
		}
		a1 = bb.a1;
		a8 = bb.a8;
		h1 = bb.h1;
		h8 = bb.h8;
		e1 = bb.e1;
		e8 = bb.e8;
		white = bishop | rook | knight | king | queen | pawn; 
		black = bishopB | rookB | knightB | kingB | queenB | pawnB;
		full = white | black;
		empty = ~full;
		color = new long[] {white,black};
		pieces = new long[][]{{0,pawn,knight,bishop,rook,queen,king},{0,pawnB,knightB,bishopB,rookB,queenB,kingB}};
	}

	public Chessboard chessboard(){
		Chessboard cb = Chessboard.getInitialBoard();
		cb.movesMax = movesTotal;
		cb.movesLeft = movesLeft;
		cb.color = 1; 
		if(side==1) cb.color = -1;
		cb.board = new int[8][8];
		int[][] piece = {{0,1,3,2,4,5,6},{0,-1,-3,-2,-4,-5,-6}};
		for(int i=0; i<2; i++)
			for(int j=0; j<7; j++){
				long x = pieces[i][j];
				while(x!=0){
					int idx = bitScanForward(x);
					cb.board[idx/8][idx%8] = piece[i][j];
					x &= x-1;
				}
			}
		cb.a1 = a1;
		cb.a8 = a8;
		cb.h1 = h1;
		cb.h8 = h8;
		cb.e1 = e1;
		cb.e8 = e8;
		return cb;
	}
	
	public void newGame(){
		hash 	    = zh.initial;
		movesTotal  = 1;
		movesLeft   = 1;
		side 		= 0;
	}
	
	public void nextTurn(){
		movesTotal+=1;
		movesLeft = movesTotal;
		side = (side+1)%2;
		hash ^= zh.getMovesValue(0);
		hash ^= zh.getMovesValue(movesLeft);
	}

    public void undoTurn(){
        movesTotal-=1;
        movesLeft = 0;
        side = (side+1)%2;
    }

	public String toString(){
		return chessboard().toString();
	}
	
	public void update(){
		white = pieces[0][1] | pieces[0][2] | pieces[0][3] |  pieces[0][4] | pieces[0][5] |  pieces[0][6]; 
		black =  pieces[1][1] | pieces[1][2] | pieces[1][3] |  pieces[1][4] | pieces[1][5] |  pieces[1][6]; 
		full = white | black;
		empty = ~full;
		color = new long[] {white,black};
	}
	
	public boolean isOver(){
		return !(movesLeft>0);
	}
	
	
	public int promotionSquares(int color){
		if(color==0)
			return popCount(pawnPathsWhite()>>>56);
		else
			return popCount(pawnPathsBlack()<<56);
	}
	
	public int pawnPathsLengthWhite(int movesLeft){
		long x = pieces[0][1];
		long no_king = ~(soWeOne(pieces[1][6]) | soEaOne(pieces[1][6]));
		x &= no_king;
		int i;
		for(i=0; i<=Math.min(6,movesLeft); i++){
			long attack = noEaOne(x) | noWeOne(x);
			long move = nortOne(x);
			x = (x | (move & empty) | (attack & color[1])) & no_king;
			if((x & 0xff00000000000000L)!=0) return (i+1);
		}
		return 7;
	}
	
	public long pawnPathsWhite(){
		long x = pieces[0][1];
		long no_king = ~(soWeOne(pieces[1][6]) | soEaOne(pieces[1][6]));
		x &= no_king;
		for(int i=0; i<6; i++){
			long attack = noEaOne(x) | noWeOne(x);
			long move = nortOne(x);
			x = (x | (move & empty) | (attack & color[1])) & no_king;
		}
		return x;
	}
	
	public int pawnPathsLengthBlack(int movesLeft){
		long x = pieces[1][1];
		long no_king = ~(noWeOne(pieces[0][6]) | noEaOne(pieces[0][6]));
		x &= no_king;
		int i=0;
		for(i=0; i<=Math.min(6,movesLeft); i++){
			long attack = soEaOne(x) | soWeOne(x);
			long move = soutOne(x);
			x = (x | (move & empty) | (attack & color[0])) & no_king;
			if((x & 0x00000000000000ffL)!=0) return (i+1);
		}
		return 7;
	}
	
	public long pawnPathsBlack(){
		long x = pieces[1][1];
		long no_king = ~(noWeOne(pieces[0][6]) | noEaOne(pieces[0][6]));
		x &= no_king;
		for(int i=0; i<6; i++){
			long attack = soEaOne(x) | soWeOne(x);
			long move = soutOne(x);
			x = (x | (move & empty) | (attack & color[0])) & no_king;
		}
		return x;
	}
	
	public void makeMove(BitMove move){
		if(move.from == 0 && !a1) {a1 = true; move.moveReversed = true;}
		if(move.from == 7 && !h1) {h1 = true; move.moveReversed = true;}
		if(move.from == 56 && !a8) {a8 = true; move.moveReversed = true;}
		if(move.from == 63 && !h8) {h8 = true; move.moveReversed = true;}
		if(move.from == 4 && !e1) {e1 = true; move.moveReversed = true;}
		if(move.from == 60 && !e8) {e8 = true; move.moveReversed = true;}
		if(move.captured==0) quietMove(move);
		else captureMove(move);		
		if(move.castle == Chessboard.CASTLE_LONG){
			if(move.from==4) {a1 = true; quietMove(new BitMove(0,3,4,0,0));}
			if(move.from==60) {a8 = true; quietMove(new BitMove(56,59,4,1,0));}
		}
		if(move.castle == Chessboard.CASTLE_SHORT){
			if(move.from==4) {h1 = true; quietMove(new BitMove(7,5,4,0,0));}
			if(move.from==60) {h8 = true; quietMove(new BitMove(63,61,4,1,0));}
		}
		hash ^= zh.getMovesValue(movesLeft);
		movesLeft--;
		hash ^= zh.getMovesValue(movesLeft);
		check = move.check;
		if(move.color==1) check = -move.check;
		gameHistory.add(move);
	}
	
	public void unmakeMove(BitMove move){
		if(move.from == 0 &&  move.moveReversed) {a1 = false;}
		if(move.from == 7 &&  move.moveReversed) {h1 = false;}
		if(move.from == 56 &&  move.moveReversed) {a8 = false;}
		if(move.from == 63 &&  move.moveReversed) {h8 = false;}
		if(move.from == 4 &&  move.moveReversed) {e1 = false;}
		if(move.from == 60 &&  move.moveReversed) {e8 = true;}
		if(move.captured==0) quietMove(move);
		else captureMove(move);
		if(move.castle == Chessboard.CASTLE_LONG){
			if(move.from==4) {a1 = false; quietMove(new BitMove(3,0,4,0,0));}
			if(move.from==60) {a8 = false; quietMove(new BitMove(59,56,4,1,0));}
		}
		if(move.castle == Chessboard.CASTLE_SHORT){
			if(move.from==4) {h1 = false; quietMove(new BitMove(5,7,4,0,0));}
			if(move.from==60) {h8 = false; quietMove(new BitMove(61,63,4,1,0));}
		}
		hash ^= zh.getMovesValue(movesLeft);
		movesLeft++;
		hash ^= zh.getMovesValue(movesLeft);
		check = 0;
		gameHistory.remove(gameHistory.size()-1);
	}
	
	private void quietMove(BitMove move){
		long fromBB = 1L << move.from;
		long toBB = 1L << move.to;
		long fromToBB = fromBB ^ toBB;
		pieces[move.color][move.piece] 	^= fromToBB;
		color[move.color] 				^= fromToBB;
		full 							^= fromToBB;
		empty 							^= fromToBB;
		hash ^= zh.getValue(move.from, move.piece, move.color);
		hash ^= zh.getValue(move.to, move.piece, move.color);
		if(move.promote!=0){
			pieces[move.color][move.piece] ^= toBB;
			pieces[move.color][move.promote] ^= toBB;
			hash ^= zh.getValue(move.to, move.piece, move.color);
			hash ^= zh.getValue(move.to, move.promote, move.color);
		}
	}
	
	private void captureMove(BitMove move){
		int colorB = (move.color+1)%2;
		long fromBB = 1L << move.from;
		long toBB   = 1L << move.to;
		long fromToBB = fromBB ^ toBB; 
		pieces[move.color][move.piece]          ^=  fromToBB;   
		color[move.color]                       ^=  fromToBB;   
		pieces[colorB][move.captured] ^=  toBB;      
		color[colorB]                 ^=  toBB;      
		full                                    ^=  fromBB;    
		empty                                   ^=  fromBB;   
		hash ^= zh.getValue(move.from, move.piece, move.color);
		hash ^= zh.getValue(move.to, move.piece, move.color);
		hash ^= zh.getValue(move.to, move.captured, colorB);
		if(move.promote!=0){
			pieces[move.color][move.piece] ^= toBB;
			pieces[move.color][move.promote] ^= toBB;
			hash ^= zh.getValue(move.to, move.piece, move.color);
			hash ^= zh.getValue(move.to, move.promote, move.color);
		}
	}
	
	
	
	public int material(int color){
		int count = 0;
		for (int i=1; i<pieces[color].length; i++){
			count+=popCount(pieces[color][i])*values[i];
		}
		return count;
	}
	
	public int popCount (long x) {
		int count = 0;
		while (x!=0) {
			count++;
			x &= x - 1; 
		}
		return count;
	}
	
	private int popCountSWAR (long x) {
	    x =  x       - ((x >>> 1)  & k1); 
	    x = (x & k2) + ((x >>> 2)  & k2); 
	    x = (x       +  (x >>> 4)) & k4 ; 
	    x = (x * kf) >>> 56; 
	    return (int) x;
	}
	
	public boolean bishopDefence(int side){
		if(side==0)
			return ((0x00000000000000ffL & pieces[side][6] & soutOne(pieces[side][3]))!=0);
		else
			return ((0xff00000000000000L & pieces[side][6] & soutOne(pieces[side][3]))!=0);
	}
	
	public long bishopReaches(int side){
		long prev = 0;
		long bishop = pieces[side][3];
		while(prev!=bishop){
			prev = bishop;
			bishop |= bishopAttacksEmpty(bishop);
		}
		return bishop;
	}
	
	public long bishopAttacksEmpty(long source){
		return noEaFill(source) | noWeFill(source) | soWeFill(source) | soEaFill(source);
	}
	
	public long kingReaches(int side, long covered){
		long prev = 0;
		long king = pieces[side][6];
		while(prev!=king){
			prev = king;
			king |= kingAttacks(king) & ~covered & ~color[side];
		}
		return king;
	}
	
	public long kingLands(int side, long covered, int movesLeft){
		long king = pieces[side][6];
		for(int i=0; i<movesLeft; i++){
			king = kingAttacks(king) & ~covered & (~color[side] | pieces[side][6]);
		}
		return king;
	}
	
	public int kingToBorder(int side, long path){
		int distance = 3;
//		long outer = 0xFF818181818181FFL;
		long second = 0x007e424242427e00L;
		long third = 0x00003c24243c0000L;
		long center = 0x0000001818000000L;
		if((path & center)==0){
			distance--;
			if((path & third)==0){
				distance--;
				if((path & second)==0){
					distance--;
				}
			}
		}
		return distance;
	}
	
	public int kingToHBorder(int side, long path){
		int distance = 3;
		//		long outer = 0xFF818181818181FFL;
		long second = 0x4242424242424242L;
		long third = 0x2424242424242424L;
		long center = 0x1818181818181818L;
		if((path & center)==0){
			distance--;
			if((path & third)==0){
				distance--;
				if((path & second)==0){
					distance--;
				}
			}
		}
		return distance;
	}
	
	public int kingToVBorder(int side, long path){
		int distance = 3;
		//		long outer = 0xFF818181818181FFL;
		long second = 0x00FF00000000FF00L;
		long third = 0x0000FF0000FF0000L;
		long center = 0x000000FFFF000000L;
		if((path & center)==0){
			distance--;
			if((path & third)==0){
				distance--;
				if((path & second)==0){
					distance--;
				}
			}
		}
		return distance;
	}
	
	public int kingAtBorder(long piece){
		long outer = 0xFF818181818181FFL;
		long second = 0x007e424242427e00L;
		long third = 0x00003c24243c0000L;
		long center = 0x0000001818000000L;
		if((piece & center)!=0) return 3;
		if((piece & third)!=0) return 2;
		if((piece & second)!=0) return 1;
		if((piece & outer)!=0) return 0; 
		return 0;
	}
	
	public int bitScanForward(long bb) {
		   long debruijn64 = 0x03f79d71b4cb0a89L;
		   return index64[(int)(((bb ^ (bb-1)) * debruijn64) >>> 58)];
		}
	
	public void display(long l){
		long mask = 0x8000000000000000L;
		for(int i=0; i<8; i++){
			String line = "";
			for(int j=0; j<8; j++){
				String s = ((mask & l))+"";
				if(!s.equals("0")) s = "1";
				line+=(s+" ");
				mask = mask >>> 1;
//				System.out.println(mask & l);
//				System.out.println(mask+"\n");
			}
			System.out.println(new StringBuilder(line).reverse().toString());
		}
		System.out.println();
	}
	

	
	private long  wFrontFill(long wpawns) {return nortFill(wpawns);}
	private long  wRearFill (long wpawns) {return soutFill(wpawns);}
	 
	private long  bFrontFill(long bpawns) {return soutFill(bpawns);}
	private long  bRearFill (long bpawns) {return nortFill(bpawns);}
	
	long wFrontSpans(long wpawns) {return nortOne (nortFill(wpawns));}
	long bRearSpans (long bpawns) {return nortOne (nortFill(bpawns));}
	long bFrontSpans(long bpawns) {return soutOne (soutFill(bpawns));}
	long wRearSpans (long wpawns) {return soutOne (soutFill(wpawns));}
	
	private long flipVertical(long x) {
		   long k2 = 0x0000FFFF0000FFFFL;
		   x = ((x >>>  8) & k1) | ((x & k1) <<  8);
		   x = ((x >>> 16) & k2) | ((x & k2) << 16);
		   x = ( x >>> 32)       | ( x       << 32);
		   return x;
		}
	
	private long mirrorHorizontal (long x) {
		   long k1 = 0x5555555555555555L;
		   long k2 = 0x3333333333333333L;
		   long k4 = 0x0f0f0f0f0f0f0f0fL;
		   x = ((x >>> 1) & k1) +  2*(x & k1);
		   x = ((x >>> 2) & k2) +  4*(x & k2);
		   x = ((x >>> 4) & k4) + 16*(x & k4);
		   return x;
		}
	
	private long flipDiagA1H8(long x) {
		   long t;
		   long k1 = 0x5500550055005500L;
		   long k2 = 0x3333000033330000L;
		   long k4 = 0x0f0f0f0f00000000L;
		   t  = k4 & (x ^ (x << 28));
		   x ^=       t ^ (t >>> 28) ;
		   t  = k2 & (x ^ (x << 14));
		   x ^=       t ^ (t >>> 14) ;
		   t  = k1 & (x ^ (x <<  7));
		   x ^=       t ^ (t >>>  7) ;
		   return x;
		}
	
	private long flipDiagA8H1(long x) {
		   long t;
		   long k1 = 0xaa00aa00aa00aa00L;
		   long k2 = 0xcccc0000cccc0000L;
		   long k4 = 0xf0f0f0f00f0f0f0fL;
		   t  =       x ^ (x << 36) ;
		   x ^= k4 & (t ^ (x >>> 36));
		   t  = k2 & (x ^ (x << 18));
		   x ^=       t ^ (t >>> 18) ;
		   t  = k1 & (x ^ (x <<  9));
		   x ^=       t ^ (t >>>  9) ;
		   return x;
		}
	
	private long upperBits(long square){
		return ~1 << square;
	}
	
	private long lowerBits(long square){
		return (1 << square)-1;
	}
	
	private long lsb(long x){
		return x & (-x);
	}
	
	private long resetLSB(long x){
		return x & (x-1);
	}
	
	private long aboveLSB(long x){
		return x^(-x);
	}
	
	private long belowLSB_including(long x){
		return x ^ (x-1);
	}
	
	private long belowLSB(long x){
		return ~x & (x-1);
	}
	
	private long swapNBits(long b, int i, int j, int n) {
		long m = ( 1 << n) - 1;
		long x = ((b >>> i) ^ (b >>> j)) & m;
		return  b ^  (x << i) ^ (x << j);
	}
	
	public long eastOne(long l){
		return (l << 1) & notAFile;
	}
	public long noEaOne(long l){
		return (l << 9) & notAFile;
	}
	public long soEaOne(long l){
		return (l >>> 7) & notAFile;
	}
	public long westOne(long l){
		return (l>>>1) & notHFile;
	}
	public long soWeOne(long l){
		return (l >>> 9) & notHFile;
	}
	public long noWeOne(long l){
		return (l << 7) & notHFile;
	}
	public long nortOne(long l){
		return (l << 8);
	}
	public long soutOne(long l){
		return (l >>> 8);
	}
	
	public long genShift(long l, int s) {
		   return (s > 0) ? (l << s) : (l >>> -s);
		}
	
	
	public long rookPinned(long gen, long no_king, long pro) {
		long north = nortOccl(gen,pro) & ~nortOccl(gen,no_king) & (no_king & nortOne(no_king));
		long south = soutOccl(gen,pro) & ~soutOccl(gen,no_king) & (no_king & soutOne(no_king));
		long east = eastOccl(gen,pro) &  ~eastOccl(gen,no_king) & (no_king & eastOne(no_king));
		long west = westOccl(gen,pro) &  ~westOccl(gen,no_king) & (no_king & westOne(no_king));
		return north | south | east | west;
	}
	
	public long bishopPinned(long gen, long no_king, long pro) {
		long noEa = noEaOccl(gen,pro) & ~noEaOccl(gen,no_king) & (no_king & noEaOne(no_king));
		long soEa = soEaOccl(gen,pro) & ~soEaOccl(gen,no_king) & (no_king & soEaOne(no_king));
		long noWe = noWeOccl(gen,pro) &  ~noWeOccl(gen,no_king) & (no_king & noWeOne(no_king));
		long soWe = soWeOccl(gen,pro) &  ~soWeOccl(gen,no_king) & (no_king & soWeOne(no_king));
		return noEa | soEa | noWe | soWe;
	}

	public long soutFill(long gen) {
		gen |= (gen >>>  8);
		gen |= (gen >>> 16);
		gen |= (gen >>> 32);
		return gen;
	}

    public long nortFill(long gen) {
		gen |= (gen <<  8);
		gen |= (gen << 16);
		gen |= (gen << 32);
		return gen;
	}

    public long eastFill(long gen) {
		long pr0 = notAFile;
		long pr1 = pr0 & (pr0 << 1);
		long pr2 = pr1 & (pr1 << 2);
		gen |= pr0 & (gen  << 1);
		gen |= pr1 & (gen  << 2);
		gen |= pr2 & (gen  << 4);
		return gen;
	}

    public long noEaFill(long gen) {
		long pr0 = notAFile;
		long pr1 = pr0 & (pr0 <<  9);
		long pr2 = pr1 & (pr1 << 18);
		gen |= pr0 & (gen <<  9);
		gen |= pr1 & (gen << 18);
		gen |= pr2 & (gen << 36);
		return gen;
	}

    public long soEaFill(long gen) {
		long pr0 = notAFile;
		long pr1 = pr0 & (pr0 >>>  7);
		long pr2 = pr1 & (pr1 >>> 14);
		gen |= pr0 & (gen >>>  7);
		gen |= pr1 & (gen >>> 14);
		gen |= pr2 & (gen >>> 28);
		return gen;
	}

    public long westFill(long gen) {
		long pr0 = notHFile;
		long pr1 = pr0 & (pr0 >>> 1);
		long pr2 = pr1 & (pr1 >>> 2);
		gen |= pr0 & (gen >>> 1);
		gen |= pr1 & (gen >>> 2);
		gen |= pr2 & (gen >>> 4);
		return gen;
	}

    public long soWeFill(long gen) {
		long pr0 = notHFile;
		long pr1 = pr0 & (pr0 >>>  9);
		long pr2 = pr1 & (pr1 >>> 18);
		gen |= pr0 & (gen >>>  9);
		gen |= pr1 & (gen >>> 18);
		gen |= pr2 & (gen >>> 36);
		return gen;
	}

    public long noWeFill(long gen) {
		long pr0 = notHFile;
		long pr1 = pr0 & (pr0 <<  7);
		long pr2 = pr1 & (pr1 << 14);
		gen |= pr0 & (gen <<  7);
		gen |= pr1 & (gen << 14);
		gen |= pr2 & (gen << 28);
		return gen;
	}

	private long soutOccl(long gen, long pro) {
		gen |= pro & (gen>>> 8);
		pro &=       (pro>>> 8);
		gen |= pro & (gen>>>16);
		pro &=       (pro>>>16);
		gen |= pro & (gen>>>32);
		return gen;
	}


	private long nortOccl(long gen, long pro) {
		gen |= pro & (gen <<  8);
		pro &=       (pro <<  8);
		gen |= pro & (gen << 16);
		pro &=       (pro << 16);
		gen |= pro & (gen << 32);
		return gen;
	}

	private long eastOccl(long gen, long pro) {
		pro &= notAFile;
		gen |= pro & (gen << 1);
		pro &=       (pro << 1);
		gen |= pro & (gen << 2);
		pro &=       (pro << 2);
		gen |= pro & (gen << 4);
		return gen;
	}

	private long noEaOccl(long gen, long pro) {
		pro &= notAFile;
		gen |= pro & (gen <<  9);
		pro &=       (pro <<  9);
		gen |= pro & (gen << 18);
		pro &=       (pro << 18);
		gen |= pro & (gen << 36);
		return gen;
	}

	private long soEaOccl(long gen, long pro) {
		pro &= notAFile;
		gen |= pro & (gen>>> 7);
		pro &=       (pro>>> 7);
		gen |= pro & (gen>>>14);
		pro &=       (pro>>>14);
		gen |= pro & (gen>>>28);
		return gen;
	}

	private long westOccl(long gen, long pro) {
		pro &= notHFile;
		gen |= pro & (gen>>>1);
		pro &=       (pro>>>1);
		gen |= pro & (gen>>>2);
		pro &=       (pro>>>2);
		gen |= pro & (gen>>>4);
		return gen;
	}

	private long soWeOccl(long gen, long pro) {
		pro &= notHFile;
		gen |= pro & (gen>>> 9);
		pro &=       (pro>>> 9);
		gen |= pro & (gen>>>18);
		pro &=       (pro>>>18);
		gen |= pro & (gen>>>36);
		return gen;
	}

	private long noWeOccl(long gen, long pro) {
		pro &= notHFile;
		gen |= pro & (gen <<  7);
		pro &=       (pro <<  7);
		gen |= pro & (gen << 14);
		pro &=       (pro << 14);
		gen |= pro & (gen << 28);
		return gen;
	}

	private long soutAttacks (long rooks,   long empty) {return soutOne(soutOccl(rooks,   empty));}
	private long nortAttacks (long rooks,   long empty) {return nortOne(nortOccl(rooks,   empty));}
	private long eastAttacks (long rooks,   long empty) {return eastOne(eastOccl(rooks,   empty));}
	private long noEaAttacks (long bishops, long empty) {return noEaOne(noEaOccl(bishops, empty));}
	private long soEaAttacks (long bishops, long empty) {return soEaOne(soEaOccl(bishops, empty));}
	private long westAttacks (long rooks,   long empty) {return westOne(westOccl(rooks,   empty));}
	private long soWeAttacks (long bishops, long empty) {return soWeOne(soWeOccl(bishops, empty));}
	private long noWeAttacks (long bishops, long empty) {return noWeOne(noWeOccl(bishops, empty));}
	
	public long rookAttacks(long rooks){
		return soutAttacks (rooks, empty) | eastAttacks (rooks, empty) |
				nortAttacks (rooks, empty) | westAttacks (rooks, empty);
	}
	
	public long bishopAttacks(long rooks){
		return soEaAttacks (rooks, empty) | soWeAttacks (rooks, empty) |
				noWeAttacks (rooks, empty) | noEaAttacks (rooks, empty);
	}
	
	public long queenAttacks(long queen){
		return rookAttacks(queen) | bishopAttacks(queen);
	}

	long[] pawnAttacks(long pawn,int color){
		if(color==0){
			long move = nortOne(pawn);
			move |= ((pawn << 16) & 0x00000000ff000000L & nortOne(empty)); 
			long attack = noEaOne(pawn) | noWeOne(pawn);
			return new long[]{move,attack}; 
		}
		else{
			long move = soutOne(pawn);
			move |= ((pawn >>> 16) & 0x000000ff00000000L & soutOne(empty)); 
			long attack = soEaOne(pawn) | soWeOne(pawn);
			return new long[]{move,attack}; 
		}
	}
	
	long knightAttacks(long bb) {
		   long l1 = (bb >>> 1) & 0x7f7f7f7f7f7f7f7fL;
		   long l2 = (bb >>> 2) & 0x3f3f3f3f3f3f3f3fL;
		   long r1 = (bb << 1) & 0xfefefefefefefefeL;
		   long r2 = (bb << 2) & 0xfcfcfcfcfcfcfcfcL;
		   long h1 = l1 | r1;
		   long h2 = l2 | r2;
		   return (h1<<16) | (h1>>>16) | (h2<<8) | (h2>>>8);
	}

	
	int calcKnightDistance(long b1, long b2) {
		int d = 0;
		while ((b1 & b2) == 0) {
			b1 = knightAttacks(b1); 
			d++; 
		}
		return d;
	}

	int knightDistance(int a, int b) {
		return calcKnightDistance(1 << a, 1 << b);
	}
	
	public long kingAttacks(long kingSet) {
		long attacks = eastOne(kingSet) | westOne(kingSet);
		kingSet    |= attacks;
		attacks    |= nortOne(kingSet) | soutOne(kingSet);
		return attacks;
	}
	
	public boolean isCovered(long piece, int color){
		if((kingAttacks(piece) & pieces[color][6])!=0) return true;
		if((knightAttacks(piece) & pieces[color][2])!=0) return true;
		if((pawnAttacks(piece,(color+1)%2)[1] & pieces[color][1])!=0) return true;
		long rookAttacks = rookAttacks(piece);
		long bishopAttacks = bishopAttacks(piece);
		if((rookAttacks & pieces[color][4]) !=0) return true;
		if((bishopAttacks & pieces[color][3]) !=0) return true;
		if(((rookAttacks|bishopAttacks) & pieces[color][5]) !=0) return true;
		return false;
	}
	
	public int coveredNum(long piece, int color){
		int number = 0;
		number+=popCount(kingAttacks(piece) & pieces[color][6]);
		number+=popCount(knightAttacks(piece) & pieces[color][2]);
		number+=popCount(pawnAttacks(piece,(color+1)%2)[1] & pieces[color][1]);
		long rookAttacks = rookAttacks(piece);
		long bishopAttacks = bishopAttacks(piece);
		number+=popCount(rookAttacks & pieces[color][4]);
		number+=popCount(bishopAttacks & pieces[color][3]);
		number+=popCount((rookAttacks|bishopAttacks) & pieces[color][5]);
		return number;
	}
	
	public ArrayList<BitMove> getMoves(int color){
		ArrayList<BitMove> moves = new ArrayList<BitMove>();
		//King moves
		long x = pieces[color][6];
		while(x!=0){
			int idx = bitScanForward(x);
			long attacks = kingAttacks(x&(1L<<idx));
			getIntersectMoves(idx,6,color,attacks, empty, 0,false, moves);
			getCaptureMoves(idx,6,color,attacks,false,moves);
			getCastles(idx,moves);
			x &= x-1;
		}
		//Knight moves
		x = pieces[color][2];
		while(x!=0){
			int idx = bitScanForward(x);
			long attacks = knightAttacks(x&(1L<<idx));
			getIntersectMoves(idx,2,color,attacks, empty, 0, false,moves);
			getCaptureMoves(idx,2,color,attacks,false,moves);
			x &= x-1;
		}
		//Rook moves
		x = pieces[color][4];
		while(x!=0){
			int idx = bitScanForward(x);
			long attacks = rookAttacks(x&(1L<<idx));
			getIntersectMoves(idx,4,color,attacks, empty, 0,false, moves);
			getCaptureMoves(idx,4,color,attacks,false,moves);
			x &= x-1;
		}
		//Bishop moves
		x = pieces[color][3];
		while(x!=0){
			int idx = bitScanForward(x);
			long attacks = bishopAttacks(x&(1L<<idx));
			getIntersectMoves(idx,3,color,attacks, empty, 0,false, moves);
			getCaptureMoves(idx,3,color,attacks,false,moves);
			x &= x-1;
		}
		//Queen moves
		x = pieces[color][5];
		while(x!=0){
			int idx = bitScanForward(x);
			long attacks = queenAttacks(x&(1L<<idx));
			getIntersectMoves(idx,5,color,attacks, empty, 0,false,moves);
			getCaptureMoves(idx,5,color,attacks,false, moves);
			x &= x-1;
		}
		//Pawn moves
		x = pieces[color][1];
		while(x!=0){
			int idx = bitScanForward(x);
			long[] attacks = pawnAttacks(x&(1L<<idx),color);
			boolean promote = false;
			if(color== 0 && idx>=48 && idx<=55) promote = true;
			if(color== 1 && idx>=8 && idx<=15) promote = true;
			getIntersectMoves(idx,1,color,attacks[0], empty, 0, promote, moves);
			getCaptureMoves(idx,1,color,attacks[1], promote, moves);
			x &= x-1;
		}
		int colorB = (color+1)%2;
		for(int i=0; i<moves.size() && i>=0; i++){
			BitMove m = moves.get(i);
			makeMove(m);
			if(isCovered(pieces[color][6],colorB)){
				moves.remove(m);
				i--;
			}
			else if(isCovered(pieces[colorB][6],color)){
				if(movesLeft!=0){
					moves.remove(m);
					i--;
				}
				else{
					m.check = 1;
					if(getMoves(colorB).size()==0)
						m.check = 2;
				}
			}
			unmakeMove(m);
		}
		return moves;
	}
	
	public void getIntersectMoves(int from, int piece, int color, long attacks, long mask, int captured, 
			boolean promotion, ArrayList<BitMove> list){
		long x = attacks & mask;
		while(x!=0){
			int idx = bitScanForward(x);
			if(!promotion)
				list.add(new BitMove(from,idx,piece,color,captured));
			else
				for(int i=2; i<=5; i++)
					list.add(new BitMove(from,idx,piece,color,captured,i,0));
			x &= x-1;
		}
	}
	
	public void getCaptureMoves(int from, int piece, int color, long attacks, boolean promotion, ArrayList<BitMove> list){
		int colorB = (color+1)%2; 
		for(int i=1; i<6; i++)
			if((attacks & pieces[colorB][i])!=0)
				getIntersectMoves(from,piece,color,attacks,pieces[colorB][i],i,promotion,list);
	}
	
	public void getCastles(int idx, ArrayList<BitMove> list){
		if(idx==4){
			if(!e1 && !h1 && (0x0000000000000080L & pieces[0][4])!=0){
				if((full & 0x0000000000000060L)==0 && !isCovered(0x0000000000000070L,1))
					list.add(new BitMove(4,6,6,0,0,0,Chessboard.CASTLE_SHORT));
			}
			if(!e1 && !a1 && (0x0000000000000001L & pieces[0][4])!=0){
				if((full & 0x000000000000000EL)==0 && !isCovered(0x000000000000001CL,1))
					list.add(new BitMove(4,2,6,0,0,0,Chessboard.CASTLE_LONG));
			}
		}
		if(idx==60){
			if(!e8 && !h8 && (0x8000000000000000L & pieces[1][4])!=0){
				if((full & 0x6000000000000000L)==0 && !isCovered(0x7000000000000000L,0))
					list.add(new BitMove(60,62,6,1,0,0,Chessboard.CASTLE_SHORT));
			}
			if(!e8 && !a8 && (0x0100000000000000L & pieces[1][4])!=0){
				if((full & 0x0E00000000000000L)==0 && !isCovered(0x1C00000000000000L,0))
					list.add(new BitMove(60,58,6,1,0,0,Chessboard.CASTLE_LONG));
			}
		}
	}
	
	
	public int getSquareDistance(int color, long x){
		if(x==0) return 0;
		int distance = 15;
		//Queen moves
		long target = pieces[color][5];
		long from = queenAttacks(x);
		int steps = 0;
		while((from & target) == 0 && steps<distance){
			from = queenAttacks(from);
			steps++;
		}
		distance= Math.min(distance, steps);
		
		//Rook moves
		target = pieces[color][4];
		from = rookAttacks(x);
		steps = 0;
		while((from & target) == 0 && steps<distance){
			from = rookAttacks(from);
			steps++;
		}
		distance= Math.min(distance, steps);
		
		//Bishop moves
		target = pieces[color][3];
		from = bishopAttacks(x);
		steps = 0;
		while((from & target) == 0 && steps<distance){
			from = bishopAttacks(from);
			steps++;
		}
		distance= Math.min(distance, steps);
		
		//King moves
		target = pieces[color][6];
		from = kingAttacks(x);
		steps = 0;
		while((from & target) == 0 && steps<distance){
			from = kingAttacks(from);
			steps++;
		}
		distance= Math.min(distance, steps);
		
		//Knight moves
		target = pieces[color][2];
		from = knightAttacks(x);
		steps = 0;
		while((from & target) == 0 && steps<distance){
			from = knightAttacks(from);
			steps++;
		}
		distance= Math.min(distance, steps);
		
		//pawn moves
		target = pieces[color][1];
		long[] pfrom = pawnAttacks(x,(color+1)%2);
		from = pfrom[0] | pfrom[1];
		steps = 0;
		while((from & target) == 0 && steps<distance){
			pfrom = pawnAttacks(from,(color+1)%2);
			from = pfrom[0] | pfrom[1];
			steps++;
		}
		distance= Math.min(distance, steps);
		return distance;
	}
	
	public int getGhostDistance(int color, long target){
		int distance = 0;
		long x = 0;
		//King moves
		x = pieces[color][6];
		while(x!=0){
			int idx = bitScanForward(x);
			long from = kingAttacks(1L << idx);
			int steps = 0;
			while((from & target) == 0){
				from = kingAttacks(from);
				steps++;
			}
			distance+=steps;
			x &= x-1;
		}
		//Knight moves
		x = pieces[color][2];
		while(x!=0){
			int idx = bitScanForward(x);
			long from = knightAttacks(1L << idx);
			int steps = 0;
			while((from & target) == 0){
				from = knightAttacks(from);
				steps++;
			}
			distance+=steps;
			x &= x-1;
		}
		//Rook moves
		x = pieces[color][4];
		while(x!=0){
			int idx = bitScanForward(x);
			long from = rookAttacks(1L << idx);
			int steps = 0;
			while((from & target) == 0){
				from = rookAttacks(from);
				steps++;
			}
			distance+=steps;
			x &= x-1;
		}
		//Bishop moves
		x = pieces[color][3];
		while(x!=0){
			int idx = bitScanForward(x);
			long from = bishopAttacks(1L << idx);
			int steps = 0;
			while((from & target) == 0){
				from = bishopAttacks(from);
				steps++;
			}
			distance+=steps;
			x &= x-1;
		}
		//Queen moves
		x = pieces[color][5];
		while(x!=0){
			int idx = bitScanForward(x);
			long from = queenAttacks(1L << idx);
			int steps = 0;
			while((from & target) == 0){
				from = queenAttacks(from);
				steps++;
			}
			distance+=steps;
			x &= x-1;
		}
		return distance;
	}
	
	public long allCovered(int color){
		long covered = 0;
		long x = 0;
		empty ^= pieces[(color+1)%2][6];
		//King moves
		x = pieces[color][6];
		while(x!=0){
			int idx = bitScanForward(x);
			long from = kingAttacks(1L << idx);
			covered |= from;
			x &= x-1;
		}
		//Knight moves
		x = pieces[color][2];
		while(x!=0){
			int idx = bitScanForward(x);
			long from = knightAttacks(1L << idx);
			covered |= from;
			x &= x-1;
		}
		//Rook moves
		x = pieces[color][4];
		while(x!=0){
			int idx = bitScanForward(x);
			long from = rookAttacks(1L << idx);
			covered |= from;
			x &= x-1;
		}
		//Bishop moves
		x = pieces[color][3];
		while(x!=0){
			int idx = bitScanForward(x);
			long from = bishopAttacks(1L << idx);
			covered |= from;
			x &= x-1;
		}
		//Queen moves
		x = pieces[color][5];
		while(x!=0){
			int idx = bitScanForward(x);
			long from = queenAttacks(1L << idx);
			covered |= from;
			x &= x-1;
		}
		//Pawn moves
		x = pieces[color][1];
		while(x!=0){
			int idx = bitScanForward(x);
			long[] attacks = pawnAttacks(x&(1L<<idx),color);
			covered |= attacks[1];
			x &= x-1;
		}
		empty ^= pieces[(color+1)%2][6];
		return covered;
	}
	
	@Override
	public int compareTo(Bitboard c) {
		if(c.score-score==0) return 0;
		else if(c.score-score>0) return 1;
		else return -1;
	}
	
}

