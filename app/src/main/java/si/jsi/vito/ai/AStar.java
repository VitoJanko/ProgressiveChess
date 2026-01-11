package si.jsi.vito.ai;

import android.util.Log;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.PriorityQueue;

import si.jsi.vito.notes.Notebook;
import si.jsi.vito.rules.BitMove;
import si.jsi.vito.rules.Bitboard;
import si.jsi.vito.rules.Move;

public class AStar {

	//private ArrayList<Bitboard> candidates;
	//private ArrayList<Bitboard> potentials;
	public boolean terminated = false;
	
	public void addToQueue(PriorityQueue<Bitboard> q, Bitboard b){
		q.add(b);
		if(q.size()>10000)
			q.poll();
	}
	
	private void addToSortedList(ArrayList<Bitboard> l, Bitboard b, int limit){
		int index = Collections.binarySearch(l, b);
		if (index < 0) index = ~index;
		l.add(index,b);
		if(l.size()>limit)
			l.remove(l.size()-1);
	}



	private ArrayList<BitMove> bestFirstSearch(Bitboard state, int timeLimit, boolean write, BitHeuristic bh, Notebook notebook, ArrayList<Bitboard> candidates){
		final int potentialSize = 500;
		final int queueSize = 10000;
		PriorityQueue<BitRankedBoard> queue = new PriorityQueue<>();
		int maxPriority = Integer.MIN_VALUE;
		int minPriority = Integer.MAX_VALUE;
		HashSet<Long> explored = new HashSet<>();
		long endTime = System.currentTimeMillis()+timeLimit;
		ArrayList<BitMove> moves;
		int movesExpanded = 0;
		queue.add(new BitRankedBoard(new Bitboard(state),bh.evaluate(state,state.side,notebook)));
		BitRankedBoard best = new BitRankedBoard(null,new int[]{minPriority,0,0});
		BitRankedBoard unfinished = new BitRankedBoard(null,new int[]{minPriority,0,0});

		try {
			while (queue.size() > 0 && System.currentTimeMillis() < endTime && !Thread.interrupted() && !terminated) {
				BitRankedBoard rb = queue.poll();
				//			Log.d("Search logs", rb.board+" ..hello?");
				movesExpanded++;
				//if(movesExpanded%100==0)
				//	Log.d("chesstest",queue.size()+" "+explored.size()+" "+Runtime.getRuntime().freeMemory());
//					Log.d("chesstest",Runtime.getRuntime().freeMemory()+"");
				//				Log.d("Search logs",movesExpanded+" "+explored.size()+" "+potentials.size()+" "+queue.size());
				boolean finalBoard = true;
				if (rb.board.movesLeft > 0) {
					finalBoard = false;
					moves = rb.board.getMoves(rb.board.side);
					if (moves.size() == 0) {
						rb.rank = new int[]{0, 0, 0};
						finalBoard = true;
					}
					for (BitMove move : moves) {
						Bitboard newState = new Bitboard(rb.board);
						newState.makeMove(move);
						Long key = newState.getHash();
						if (!explored.contains(key)) {
							int[] rank = bh.evaluate(newState, newState.side, notebook);
							BitRankedBoard nrb = new BitRankedBoard(newState, rank);
							if (queue.size() < queueSize && nrb.rank[0] > maxPriority)
								maxPriority = nrb.rank[0];
							if (queue.size() < queueSize || nrb.rank[0] < maxPriority)
								queue.add(nrb);
							nrb.board.score = -rank[0];
							explored.add(key);
							if (nrb.rank[0] < unfinished.rank[0])
								unfinished = nrb;
						}
					}
				}
				if (finalBoard) {
					if (write)
						addToSortedList(candidates, rb.board, potentialSize);
					if (rb.rank[0] < best.rank[0]) {
						best = rb;
						if(write){
							Log.d("chesstest",-best.rank[0] +" "+best.board.lastTurn());
						}
					}
					if (best.rank[0] <= bh.treshold)
						return best.board.lastTurn();
				}
			}
		}catch(Exception e){
			e.printStackTrace();
		}catch (OutOfMemoryError E) {
			queue.clear();
			explored.clear();
			Log.d("chesstest","I see what is happening here");
		}
		queue.clear();
		if(!bh.shouldFinish)
			return null;
		if(best.board!=null)
			return best.board.lastTurn();
		else{
			if(unfinished.board==null)
				return null;
			while(!unfinished.board.isOver()){
				moves = unfinished.board.getMoves(unfinished.board.side);
				for(BitMove move: moves){
					unfinished.board.makeMove(move);
					move.score = -bh.evaluate(unfinished.board, unfinished.board.side, notebook)[0];
					unfinished.board.unmakeMove(move);
				}
				Collections.sort(moves);
				if(moves.size()>0)
					unfinished.board.makeMove(moves.get(0));
				else
					break;
			}
			if(write)
				addToSortedList(candidates,unfinished.board,10000);
			return unfinished.board.lastTurn();
		}
	}
	
	
	public Statistics calculateMoves(Bitboard state, int time, Notebook notebook, Settings sett){
		int timeMate = (int) (time*(2.0/8.0));
		int timeSearch = (int) (time*(5/8.0));
		int timePrevent = (int) (time*(1.0/8.0));

		long timeSearchLimit = System.currentTimeMillis()+timeMate+timeSearch;
		long timePreventLimit = timeSearchLimit+timePrevent;
//		if(Thread.interrupted() || terminated) {
//			terminated = true;
//			return null;
//		}
		Log.d("chesstest","Calculation started");

		BitHeuristic bh = new BitHeuristic(sett.matingHeuristic,state);
		ArrayList<BitMove> moves = bestFirstSearch(state,timeMate,false,bh,notebook, new ArrayList<Bitboard>());
		if(moves!=null)
			return new Statistics(BitMove.getMoves(moves));
		if(state.movesLeft<=2 && state.movesTotal==state.movesLeft) {
			OpeningBook o = new OpeningBook();
			return new Statistics(o.getMoves(state.chessboard()));
		}
		bh.setMode(BitHeuristic.GREED, state);
		bh.variation = sett.variation;
		ArrayList<Bitboard> candidates = new ArrayList<>();
		switch (sett.algorithm){
			case 0:
				moves = bestFirstSearch(state, timeSearch, true, bh,notebook, candidates);
				break;
			case 1:
				moves = bestFirstSearch(state, (int)(0.4*timeSearch), true, bh,notebook, candidates);
				Log.d("chesstest","Stage 1 resolved");
				candidates = anticipate(timeSearchLimit,bh,notebook,sett, candidates);
				Log.d("chesstest","Stage 2 resolved");
				break;
			case 2:
				int size1 = 50;
				int time1 = timeSearch/2;
				int time2 = time1/50;
				candidates = tieredSearch(state,1,new int[]{time2,time1},new int[]{size1},notebook,sett);
				if(candidates!=null && candidates.size()>0)
					moves = candidates.get(0).lastTurn();
				break;
			case 3:
				size1 = 40;
				int size2 = 15;
				time1 = timeSearch/6;
				int timeD = (int) ((timeSearch*0.83)/4.0);
				time2 = timeD/size1;
				int time3 =  (int) ((timeSearch*0.83*0.75)/(size1*size2));
//					System.out.println(time1+" "+time2+" "+time3);
				candidates = tieredSearch(state,2,new int[]{time3, time2,time1},new int[]{size2,size1},notebook,sett);
				if(candidates!=null && candidates.size()>0)
					moves = candidates.get(0).lastTurn();
				break;
		}
		moves = avoidMate(bh,timePreventLimit,sett, candidates);
		if(moves==null) {
			Log.d("ChessTest", "Something went wrong: No moves found");
			return null;
		}
		Log.d("chesstest","Returning");
		return new Statistics(BitMove.getMoves(moves));
	}

	
	private ArrayList<Bitboard> anticipate(long timeLimit, BitHeuristic h, Notebook notebook, Settings sett, ArrayList<Bitboard> candidates){
		Collections.sort(candidates);
		int size = 50;
		int matePrevented = 0;
		int i=0;
		long time = timeLimit- System.currentTimeMillis();
		ArrayList<Bitboard> reevaluated = new ArrayList<>();
		while(System.currentTimeMillis()<timeLimit && i<candidates.size()){
			Bitboard b = candidates.get(i);
			//Log.d("chesstest","Starting: "+(b.score)+" "+b.lastTurn());
			if(b.score>900) {
				b.score = 1000;
				reevaluated.add(b);
				break;
			}
			Bitboard n = new Bitboard(b);
			n.nextTurn();
			BitHeuristic bh = new BitHeuristic(sett.matingHeuristic,n);
			ArrayList<BitMove> mate = bestFirstSearch(n, (int)((time/size)*0.33), false, bh,notebook, null);
			if(mate==null){
				ArrayList<BitMove> moves = bestFirstSearch(n, (int)((time/size)*0.66), false, h,notebook, null);
				if(moves!=null){
					for(BitMove m: moves){
						n.makeMove(m);
					}
					//Log.d("chesstest","Response: "+(n.lastTurn()));
					b.score = h.evaluate(n, n.side, notebook)[0];
				}
				else
					b.score = 0;
			}
			else{
				matePrevented ++;
				b.score = -1000;
			}
			//Log.d("chesstest","Ending: "+(b.score));
			reevaluated.add(b);
			i++;
		}
		Log.d("chesstest","Anticipate mate prevented: "+matePrevented);
		return reevaluated;
	}
	
	public ArrayList<Bitboard> tieredSearch(Bitboard bb, int level, int[] times, int[] sizes, Notebook bitbook,
			Settings sett){
//		boolean write = false;
//		BitHeuristic bh = new BitHeuristic(sett.matingHeuristic,bb);
//		ArrayList<BitMove> mate = bestFirstSearch(bb, (int)(times[level]*0.3), false, bh,bitbook);
//		if(mate==null){
//			BitHeuristic h = new BitHeuristic(BitHeuristic.GREED,bb);
//			h.variation = sett.variation;
//			ArrayList<Bitboard> candidates = bestFirstSearchCandidates(bb,(int)(times[level]*0.7), false, h,bitbook);
//			if(candidates==null)
//				return null;
//			Collections.sort(candidates);
//			if(level==0){
//				Bitboard best = candidates.get(0);
//				if(write){
//					for(int j=0; j<3-level; j++) System.out.print("    ");
//					for(int j= best.gameHistory.size()-best.movesTotal; j< best.gameHistory.size(); j++)
//						System.out.print(best.gameHistory.get(j)+" ");
//					System.out.println();
//				}
//				return candidates;
//			}
//			int factor = 1;
//			int time = 0;
//			for(int i=level-1; i>=0; i--){
//				factor *= sizes[i];
//				time+=factor*times[i];
//			}
//			long start = System.currentTimeMillis();
//			int i=0;
//			ArrayList<Bitboard> checked = new ArrayList<Bitboard>();
//			while(System.currentTimeMillis()<start+time){
//				if(i>=candidates.size())
//					break;
//				Bitboard b = candidates.get(i);
//				if(write){
//					for(int j=0; j<3-level; j++) System.out.print("    ");
//					for(int j= b.gameHistory.size()-b.movesTotal; j< b.gameHistory.size(); j++)
//						System.out.print(b.gameHistory.get(j)+" ");
//					System.out.println();
//				}
//				if(b.score<-h.treshold){
//					Bitboard n = new Bitboard(b);
//					n.side = (n.side+1)%2;
//					n.movesTotal = b.movesTotal+1;
//					n.movesLeft = n.movesTotal;
//					ArrayList<Bitboard> result = tieredSearch(n,level-1,times,sizes,bitbook,sett);
//					if(result!=null && result.size()>0){
//						Bitboard best = result.get(0);
//						b.score = -best.score;
//						if(write){
//							for(int j=0; j<3-level; j++) System.out.print("    ");
//							System.out.println(best.score);
//							System.out.println();
//						}
//					}
//					else
//						b.score = 0;
//				}
//				else{
//					b.score = 1000;
//					ArrayList<Bitboard> result = new ArrayList<Bitboard>();
//					return result;
//				}
//				checked.add(b);
//				i++;
//			}
//			Collections.sort(checked);
//			return checked;
//		}
//		else{
//			Bitboard b = new Bitboard(bb);
//			for(BitMove m : mate)
//				b.makeMove(m);
//			if(write){
//				for(int j=0; j<3-level; j++) System.out.print("    ");
//				for(BitMove m: mate)
//					System.out.print(m+" ");
//				System.out.println();
//			}
//			b.score = 1000;
//			ArrayList<Bitboard> result = new ArrayList<Bitboard>();
//			result.add(b);
//			return result;
//		}
		return null;
	}
	
	
	private ArrayList<BitMove> avoidMate(BitHeuristic bh, long timeLimit, Settings sett, ArrayList<Bitboard> candidates){
		if(candidates!=null){
			Collections.sort(candidates);
			int count = 0;
			Bitboard first = candidates.get(0);
			while(System.currentTimeMillis()<timeLimit && candidates.size()>0){
				if(Thread.interrupted() || terminated) {
					terminated = true;
					return null;
				}
				Bitboard b = candidates.get(0);
				b.nextTurn();
				bh.setMode(sett.matingHeuristic, b);
				//Log.d("chesstest","Double checking: "+b);
				ArrayList<BitMove> matingMoves = bestFirstSearch(b,(int) (timeLimit-System.currentTimeMillis()),false,bh,null,null);
				if(matingMoves==null){
					b.undoTurn();
					break;
				}
				else{
					candidates.remove(0);
					count++;
				}
			}
			Log.d("chesstest","Mates prevented: "+count);
			if(candidates.size()>0)
				return candidates.get(0).lastTurn();
			else
				return first.lastTurn();
		}
		return null;
	}
	
}



class BitRankedBoard implements Comparable<BitRankedBoard>{
	Bitboard board; 
	int[] rank;
	
	public BitRankedBoard(Bitboard board, int[] rank) {
		this.board = board;
		this.rank = rank;
	}

	public String toString(){
		return rank[0]+" "+rank[1]+" "+rank[2]+"\n"+board.toString();
	}
	
	@Override
	public int compareTo(BitRankedBoard b) {
		if(rank[0]!=b.rank[0])
			return rank[0]-b.rank[0];
		else if(rank[1]!=b.rank[1])
			return rank[1]-b.rank[1];
		else
			return rank[2]-b.rank[2];
	}
	
}

class Result{
	ArrayList<Bitboard> candidates;
	ArrayList<Move> bestMoves;
}



