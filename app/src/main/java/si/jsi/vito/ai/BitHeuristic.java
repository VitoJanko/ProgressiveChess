package si.jsi.vito.ai;

import java.util.ArrayList;

import si.jsi.vito.notes.Notebook;
import si.jsi.vito.rules.Bitboard;

public class BitHeuristic {
	
	public static final int MATE = 0;
	public static final int GREED = 1;
	public static final int GREED_END = 9;
	public static final int QUEEN = 2;
	public static final int ROOK = 3;
	public static final int MATE_MANHATTAN = 4;
	public static final int MATE_SQUARES = 5;
	public static final int MATE_GHOST = 6;
	public static final int MATE_BASELINE = 7;
	public static final int MATE_SQUARE_COVERING = 8;
	public static final int GREED_LEARN = 10;
	
	int mode; 
	int variation;
	int treshold;
	boolean shouldFinish;

	double[] pieces;
	
	
	ArrayList<Integer> pinned = new ArrayList<Integer>();
	long queenSquare;
	long kingSquares;
	
	public BitHeuristic(int mode, int variation){
		this.mode = mode;
		this.variation = variation;
	}
	
	public BitHeuristic(int mode, Bitboard bb){
		setMode(mode,bb);
		variation = 0;
	}
	
	public void update(Bitboard bb){
		setMode(mode,bb);
	}
	
	public void setMode(int mode, Bitboard bb){
		this.mode = mode;
		if(mode==GREED_END | mode==GREED_LEARN){
			treshold = -900;
			shouldFinish = true;
		}
		if(mode==GREED){
			treshold = -900;
			shouldFinish = true;
			prepareQueenEnding(bb);
			prepareRookEnding(bb);
		}
		if(mode==MATE || mode==MATE_MANHATTAN || mode==MATE_GHOST || mode==MATE_SQUARES || mode==MATE_BASELINE){
			treshold = -1;
			shouldFinish = false;
			preparePinned(bb);
		}
	}
	
	public int[] evaluate(Bitboard bb, int side, Notebook notebook){
		if(mode == GREED) {
//			return new int[]{-(int)((heuristic(bb,side,bitbook)+(bb.movesLeft/(double)(bb.movesTotal))*15)*10),0,0};
			if(onlyPawns(bb))
				return new int[]{-(int)endHeuristic(bb,side)+bb.movesLeft,0,0};
			else
				return new int[]{-(int)((heuristic(bb,side,notebook)+bb.movesLeft)*10),0,0};
		}
		if(mode == GREED_END) {
//			return new int[]{-(int)((heuristic(bb,side,bitbook)+(bb.movesLeft/(double)(bb.movesTotal))*15)*10),0,0};
			return new int[]{-(int)endHeuristic(bb,side)+bb.movesLeft,0,0};
		}
		if(mode == MATE)
			return new int[]{heuristicCovering2(bb,side),0,0};
//			return new int[]{heuristicCovering(bb,side),0,0};
		if(mode == QUEEN)
			return queenHeuristic(bb);
		if(mode == ROOK)
			return rookHeuristic(bb);
		if(mode == MATE_BASELINE)
			return baseline(bb);
		if(mode == MATE_MANHATTAN)
			return manhattan(bb,side);
		if(mode == MATE_SQUARES)
			return square(bb,side);
		if(mode == MATE_GHOST)
			return ghost(bb,side);
		if(mode == MATE_SQUARE_COVERING)
			return squareCovering(bb,side);
		if(mode==GREED_LEARN){
			return greedLearn(bb,side);
		}
		else 
			return new int[] {0,0,0};
	}
	
	public boolean onlyPawns(Bitboard bb){
		if(bb.popCount(bb.color[0] & (~bb.pieces[0][1]))<=2)
			return true;
		if(bb.popCount(bb.color[1] & (~bb.pieces[1][1]))<=2)
			return true;
		return false;
	}
	
	public double endHeuristic(Bitboard bb, int color){
		int sideB = (color+1)%2;
		double coloredValue = 0;
		double value = 0;
		long covered = bb.allCovered(color);
		long kingTargets = bb.kingReaches(sideB, covered);
		long kingLands = bb.kingLands(sideB, covered, bb.movesTotal+1);
		if(bb.popCount(kingLands)==0){
			if(bb.getMoves(sideB).size()==0){
				return 0;
			}
		}
		value+=bb.material(color);
		value-=bb.material(sideB);
		if(variation==0 || variation==1){
			int pawnsWhite = bb.promotionSquares(0);
			int pawnsBlack = bb.promotionSquares(1);
			if(pawnsWhite==0) coloredValue-=6;
			if(pawnsBlack==0) coloredValue+=6;
		}
		if(color==1) coloredValue*=(-1);
		value+=coloredValue;
		value-=bb.popCount(bb.bishopReaches(sideB) & bb.color[color])*0.1;
		value*=13;
		if(bb.popCount(bb.color[color])==1)
			value+= bb.kingAtBorder(bb.pieces[color][6]);
		else{
			long target = bb.pieces[sideB][6];
			long around = target | bb.nortOne(target) | bb.soutOne(target) | bb.eastOne(target) | bb.westOne(target) | 
					bb.noWeOne(target) | bb.noEaOne(target) | bb.soWeOne(target) | bb.soEaOne(target);
			long coveredAround = covered & around;
			int distToBorder = bb.kingToBorder(sideB, kingLands);
			long undefended = bb.color[color] & (~covered);
			long undefendedReach = undefended & kingTargets;
//			if((kingLands &  0xFF818181818181FFL)!=0)
//				value+=(15-bb.popCount(kingLands))/2.0;
//			value+=(bb.popCount(coveredAround))/2.0;
			if(bb.popCount(kingLands)>0){
				value+=30-5*distToBorder;
//				value-=5*distToVBorder;
//				value-=5*distToVBorder;
			}
//			System.out.println(distToBorder+" "+distToHBorder+" "+distToVBorder);
			value-=20*bb.popCount(undefendedReach);
		}
		return value;
	}
	
	public int[] greedLearn(Bitboard bb, int side){
		int pawns = bb.popCount(bb.pieces[0][1])-bb.popCount(bb.pieces[1][1]);
		int knights = bb.popCount(bb.pieces[0][2])-bb.popCount(bb.pieces[1][2]);
		int bishops = bb.popCount(bb.pieces[0][3])-bb.popCount(bb.pieces[1][3]);
		int rooks = bb.popCount(bb.pieces[0][4])-bb.popCount(bb.pieces[1][4]);
		int queens = bb.popCount(bb.pieces[0][5])-bb.popCount(bb.pieces[1][5]);
		int pawnsWhite = bb.promotionSquares(0);
		int pawnsBlack = bb.promotionSquares(1);
		int canPromote = 0;
		double score=0;
		score+=pawns*pieces[0];
		score+=knights*pieces[1];
		score+=bishops*pieces[2];
		score+=rooks*pieces[3];
		score+=queens*pieces[4];
		score+=(pawnsWhite-pawnsBlack)*pieces[5];
		if(pawnsWhite==0) canPromote-=1;
		if(pawnsBlack==0) canPromote+=1;
		score+=canPromote*pieces[6];
		score+=Math.random()*0.2-0.1;
		if(side==1) score*=-1;
		return new int[]{-(int)(score*100),0,0};
	}
	
	public double heuristic(Bitboard bb, int color, Notebook notebook){
		double value = 0;
		int colorB = (color+1)%2;
		value+=bb.material(color);
		value-=bb.material(colorB);
		value*=1.2;
//		value+=bb.popCount(bb.bishopReaches(color) & bb.color[colorB])*6;
		value-=bb.popCount(bb.bishopReaches(colorB) & bb.color[color])*0.2;
		
		int pawnsWhite = bb.promotionSquares(0);
		int pawnsBlack = bb.promotionSquares(1);
		int pawnsPathLenW = bb.pawnPathsLengthWhite(bb.movesTotal+1);
		int pawnsPathLenB = bb.pawnPathsLengthBlack(bb.movesTotal+1);
		int kingRankWhite = bb.popCount(bb.pieces[0][6] & 0x000000000000ff00L);
		int kingRankBlack = bb.popCount(bb.pieces[1][6] & 0x00ff000000000000L);
		int kingSpaceWhite = bb.popCount(bb.kingAttacks(bb.pieces[0][6]) & bb.empty);
		int kingSpaceBlack = bb.popCount(bb.kingAttacks(bb.pieces[1][6]) & bb.empty);
		int mate = 0;
		if(bb.check==2) mate = 1000;
		if(bb.check==-2) mate = -1000;
		if(bb.check==1) mate = 1;
		if(bb.check==-1) mate = -1;
		double coloredValue = 0;
		if(variation == 0 || variation == 1){
			if(bb.movesTotal>=7) coloredValue = (pawnsWhite-pawnsBlack)*0.4;
			coloredValue += (pawnsPathLenB-pawnsPathLenW)*0.4;
			if(pawnsWhite==0) coloredValue-=6;
			if(pawnsBlack==0) coloredValue+=6;
		}
		if(variation == 0 || variation == 2){
			coloredValue += (kingRankWhite-kingRankBlack)*(0.8);
			coloredValue += (kingSpaceWhite-kingSpaceBlack)*(0.25);
			if(bb.bishopDefence(color)) value+=1.5;
			if(bb.bishopDefence(colorB)) value-=1.5;
		}
		coloredValue+=mate;
		if(notebook!=null){
			int games = notebook.getBitGameNumber(bb.getHash()+"");
			coloredValue += notebook.getBitEvaluation(bb.getHash()+"")*(games/5.0)*20*Math.random();
//			if(games!=0) 
//				System.out.println("notZero");
		}
		if(color==1) coloredValue*=(-1);
		value+=coloredValue;
		if(color==0){
			if((bb.color[1] & 0x000000000000ffffL) == 0) value+=3;
			if((bb.color[1] & 0x00000000ffff0000L) == 0) value+=2;
		}
		if(color==1){
			if((bb.color[0] & 0xffff000000000000L) == 0) value+=3;
			if((bb.color[0] & 0x0000ffff00000000L) == 0) value+=2;
		}
		return value;
	}
	
	public boolean isMate(Bitboard bb){
		return (bb.check == 2 || bb.check==-2);
	}
	
	public int pieceCount(Bitboard bb, int side){
		 int count = bb.popCount(bb.pieces[side][4] | bb.pieces[side][3] | bb.pieces[side][2]);
		 return count + 2*bb.popCount(bb.pieces[side][5]);
	}
	
	public int pawnDistance(Bitboard bb, int side){
		int pawnDistance = bb.pawnPathsLengthWhite(bb.movesLeft);
		if(side==1) pawnDistance = bb.pawnPathsLengthBlack(bb.movesLeft);
		return pawnDistance;
	}
	
	public int kingDistance(Bitboard bb, int side){
		int king = bb.bitScanForward(bb.pieces[side][6]);
		int king_distance = 10; 
		for(Integer s: pinned){
			int x_p = s/8, y_p = s%8;
			int king_x = king/8, king_y=king%8;
			king_distance = Math.min(Math.abs(x_p-king_x)+Math.abs(y_p-king_y), king_distance);
		}
		return king_distance;
	}
	
	public int coveredDuplicate(Bitboard bb, int side){
		int sideB = (side+1)%2;
		long target = bb.pieces[sideB][6];
		long[] squares = {target, bb.nortOne(target), bb.soutOne(target), bb.eastOne(target), bb.westOne(target), 
				bb.noWeOne(target), bb.noEaOne(target), bb.soWeOne(target), bb.soEaOne(target)};
		int covered = 0; 
		for(long square : squares)
			covered+=bb.coveredNum(square,side);
		return covered;
	}
	
	public int coveredSingle(Bitboard bb, int side){
		int sideB = (side+1)%2;
		long target = bb.pieces[sideB][6];
		long[] squares = {target, bb.nortOne(target), bb.soutOne(target), bb.eastOne(target), bb.westOne(target), 
				bb.noWeOne(target), bb.noEaOne(target), bb.soWeOne(target), bb.soEaOne(target)};
		int covered = 0; 
		for(long square : squares){
			if(bb.isCovered(square, side)){
				covered++;
			}
		}
		return covered;
	}

	public int rayCount(Bitboard bb, int side){
		long king = bb.pieces[(side+1)%2][6];
		long rook = bb.soutFill(king) | bb.nortFill(king) | bb.westFill(king) | bb.eastFill(king);
		long bishop = bb.soEaFill(king) | bb.noEaFill(king) | bb.soWeFill(king) | bb.soEaFill(king);
		int count = bb.popCount(rook & bb.pieces[side][4]);
		count += bb.popCount(bishop & bb.pieces[side][3]);
		count += bb.popCount((rook | bishop) & bb.pieces[side][5]);
		return count;
	}
	
	public int squareDistance(Bitboard bb, int side){
		int sideB = (side+1)%2;
		long target = bb.pieces[sideB][6];
		long[] squares = {target, bb.nortOne(target), bb.soutOne(target), bb.eastOne(target), bb.westOne(target), 
				bb.noWeOne(target), bb.noEaOne(target), bb.soWeOne(target), bb.soEaOne(target)};
		int distance = 0;
		for(long square : squares){
			distance+=bb.getSquareDistance(side, square);
		}
		return distance;
	}
	
	public int ghostDistance(Bitboard bb, int side){
		int sideB = (side+1)%2;
		long target = bb.pieces[sideB][6];
		long around = target | bb.nortOne(target) | bb.soutOne(target) | bb.eastOne(target) | bb.westOne(target) | 
				bb.noWeOne(target) | bb.noEaOne(target) | bb.soWeOne(target) | bb.soEaOne(target);
		int distance = bb.getGhostDistance(side, around);
		return distance;
	}
	
	public int manhattanDistance(Bitboard bb, int side){
		int king = bb.bitScanForward(bb.pieces[(side+1)%2][6]);
		int king_x = king/8, king_y=king%8;
		int distance = 0;
		long x = bb.color[side];
		while(x!=0){
			int idx = bb.bitScanForward(x);
			int x_p = idx/8, y_p = idx%8;
			distance+= Math.abs(x_p-king_x)+Math.abs(y_p-king_y);
			x &= x-1;
		}
		return distance;
	}
	
	public int heuristicCovering2(Bitboard bb, int side){
		if(isMate(bb))
			return -1;
		if(variation==0 && bb.movesTotal<14)
			return (int)((140-(coveredDuplicate(bb,side)*2)+kingDistance(bb,side)+pawnDistance(bb,side)-pieceCount(bb,side)*4
					- (bb.movesLeft/(double)(bb.movesTotal))*14)*10);
		if(variation==1 || bb.movesTotal>=14)
			return (int)((140-(coveredDuplicate(bb,side)*2)+kingDistance(bb,side)+pawnDistance(bb,side)-pieceCount(bb,side)*4)*10);
		if(variation==2)
			return (int)((140-(coveredDuplicate(bb,side)*2)+pawnDistance(bb,side)-pieceCount(bb,side)*4
					- (bb.movesLeft/(double)(bb.movesTotal))*14)*10);
		if(variation==3)
			return (int)((140-(coveredDuplicate(bb,side)*2)- (bb.movesLeft/(double)(bb.movesTotal))*14)*10);
		else
			return 0;
	}
	
	public int heuristicCovering(Bitboard bb, int side){
		if(bb.check == 2 || bb.check==-2)
			return -1; 
		int sideB = (side+1)%2;
		int king = bb.bitScanForward(bb.pieces[side][6]);
		int queens = bb.popCount(bb.pieces[side][5]);
		int pawnDistance = bb.pawnPathsLengthWhite(bb.movesLeft);
		if(side==1) pawnDistance = bb.pawnPathsLengthBlack(bb.movesLeft);
		int king_distance = 10; 
		for(Integer s: pinned){
			int x_p = s/8, y_p = s%8;
			int king_x = king/8, king_y=king%8;
			king_distance = Math.min(Math.abs(x_p-king_x)+Math.abs(y_p-king_y), king_distance);
		}
		long target = bb.pieces[sideB][6];
		long[] squares = {target, bb.nortOne(target), bb.soutOne(target), bb.eastOne(target), bb.westOne(target), 
				bb.noWeOne(target), bb.noEaOne(target), bb.soWeOne(target), bb.soEaOne(target)};
		double covered = 0; 
//		for(long square : squares){
//			if(bb.isCovered(square, side)){
////				if((square & bb.color[side]) !=0 ) covered+=0.5;
//				covered++;
//			}
//		}
		for(long square : squares)
			covered+=bb.coveredNum(square,side);
		
		return (int)((70-(covered*2)+king_distance+pawnDistance-queens*4-bb.movesLeft * (1.0/(bb.movesTotal))*8)*10);
	}
	
	public int[] manhattan(Bitboard bb, int side){
		if(bb.check == 2 || bb.check==-2)
			return new int[] {-1,0,0};
		int distance = manhattanDistance(bb, side);
		if(variation==0)
			return new int[] {(int)((20+2*distance +kingDistance(bb,side)+pawnDistance(bb,side)
					-pieceCount(bb,side)-((bb.movesLeft*16)/(double)(bb.movesTotal)))*10),0,0};
		return new int[] {(int)((20+2*distance +kingDistance(bb,side)+pawnDistance(bb,side)-pieceCount(bb,side))*10),0,0};
	}
	
	public int[] ghost(Bitboard bb, int side){
		if(bb.check == 2 || bb.check==-2)
			return new int[] {-1,0,0};
		int distance = ghostDistance(bb, side);
		if(variation==0)
			return new int[] {(int)((20+2*distance +kingDistance(bb,side)+pawnDistance(bb,side)
				-pieceCount(bb,side)-((bb.movesLeft*5)/(double)(bb.movesTotal)))*10),0,0};
		
		return new int[] {(int)((20+2*distance +kingDistance(bb,side)+pawnDistance(bb,side)-pieceCount(bb,side))*10),0,0};
	}
	
	public int[] square(Bitboard bb,int side){
		if(bb.check == 2 || bb.check==-2)
			return new int[] {-1,0,0};
		int distance = squareDistance(bb, side);
		if(variation==0)
			return new int[] {(int)((20+2*distance +kingDistance(bb,side)+pawnDistance(bb,side)
					-pieceCount(bb,side)*4-((bb.movesLeft*10)/(double)(bb.movesTotal)))*10),0,0};
		return new int[] {(int)((20+2*distance +kingDistance(bb,side)+pawnDistance(bb,side)-pieceCount(bb,side))*10),0,0};
	}
	
	public int[] squareCovering(Bitboard bb,int side){
		if(bb.check == 2 || bb.check==-2)
			return new int[] {-1,0,0};
		int distance = squareDistance(bb, side);
		return new int[] {(int)((150+distance-coveredDuplicate(bb,side) +kingDistance(bb,side)+pawnDistance(bb,side)
				-pieceCount(bb,side)*4-((bb.movesLeft*16)/(double)(bb.movesTotal)))*10),0,0};
	}
	
	public int[] baseline(Bitboard bb){
//		Log.d("chesstest","baseline");
		if(bb.check == 2 || bb.check==-2)
			return new int[] {-1,0,0};
		else
			return new int[] {bb.movesLeft,0,0};
	}
	
	public void prepareQueenEnding(Bitboard bb){
		boolean queen = bb.pieces[bb.side][5]!=0;
		int count = bb.popCount(bb.full);
		if(count==3 && queen){
			mode = QUEEN;
			treshold = -95;
			int king = bb.bitScanForward(bb.pieces[(bb.side+1)%2][6]);
			int king_x = king/8;
			int king_y = king%8;
			int dir_x =  (king_x<=3) ? 1 : -1;
			int dir_y =  (king_y<=3) ? 1 : -1;
			if(king_x==0 || king_x==7) dir_y = 0;
			if(king_y==0 || king_y==7) dir_x = 0;
			int queenIndex = (king_x+dir_x)*8+(king_y+dir_y)%8;
			queenSquare =  1L << queenIndex;
			kingSquares = 0x0000000000070507L;
			kingSquares = bb.genShift(kingSquares,queenIndex-9);
		}
	}
	
	public void prepareRookEnding(Bitboard bb){
		int sideB = (bb.side+1)%2;
		boolean rook = bb.pieces[bb.side][4]!=0;
		int pieces = bb.popCount(bb.color[bb.side])-bb.popCount(bb.pieces[bb.side][1]);
		int piecesB = bb.popCount(bb.color[sideB]);
		if(pieces>2 && piecesB==1 && rook){
			mode = ROOK; 
			treshold = -105;
			long king = bb.pieces[(bb.side+1)%2][6];
			int king_idx = bb.bitScanForward(king);
			int dir_x = -1;
			if(king_idx/8<=3) dir_x = 1;
			queenSquare = king;
			if(dir_x==1) kingSquares = king<<16;
			if(dir_x==-1) kingSquares = king>>16;
		}
	}
	
	public int[] rookHeuristic(Bitboard bb){
		int score = 0;
		int rook_idx = bb.bitScanForward(bb.pieces[bb.side][4]);
		int rook_x = rook_idx/8;
		int kingB_x = bb.bitScanForward(bb.pieces[(bb.side+1)%2][6])/8;
		long rook = 1L<<rook_idx;
		int king = bb.bitScanForward(bb.pieces[bb.side][6]);
		int king_square = bb.bitScanForward(kingSquares);
		long white = bb.color[bb.side] & (~rook);
		long fill = 0xffffffffffffffffl; ;
		long mask = fill << (rook_x-1)*8;
		if(rook_x<4) mask = fill >>> (8-rook_x+1)*8;
		if((mask & white)==0) score+=10;
//		bb.display(mask);
		if(rook_x == kingB_x)
			score+=30;
		if(bb.isCovered(rook, bb.side)){
			score+=20;
		}
		int dx = king/8-king_square/8;
		int dy = king%8-king_square%8;
		int min = (int)Math.ceil(Math.sqrt(dx*dx+dy*dy));
		score+=(9-min)*5;
		return new int[] {-score,0,0};
	}
	
	public int[] queenHeuristic(Bitboard bb){
		int score = 0;
		long king = bb.pieces[bb.side][6];
		int steps  = 0;
		while((king & kingSquares)==0){
			king |= bb.nortOne(king) | bb.soutOne(king) | bb.eastOne(king) | bb.westOne(king)| 
					bb.noWeOne(king) | bb.noEaOne(king) | bb.soWeOne(king) | bb.soEaOne(king);
			steps++;
		}
		if((queenSquare & bb.pieces[bb.side][5]) !=0) score+=50;
		score+=(9-steps)*5;
		return new int[] {-score,0,0};
	}
	
	public void preparePinned(Bitboard bb){
		int side = (bb.side+1)%2;
		long king = bb.pieces[side][6];
		long rook = bb.rookPinned(bb.pieces[side][4] | bb.pieces[side][5],~king,bb.empty | king);
		long bishop = bb.bishopPinned(bb.pieces[side][3] | bb.pieces[side][5],~king,bb.empty | king);
		long x = rook | bishop;
		pinned = new ArrayList<Integer>(); 
		while(x!=0){
			int idx = bb.bitScanForward(x);
			pinned.add(idx);
			x &= x-1;
		}
	}
	
}
