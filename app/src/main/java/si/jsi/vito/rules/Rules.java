package si.jsi.vito.rules;
import java.util.ArrayList;


public class Rules {

	public static ArrayList<Move> getPossibleMoves(Chessboard state){
		return getPossibleMoves(state,true);
	}
	
	public static ArrayList<Move> getPossibleMoves(Chessboard state, boolean onlyLegal){
		ArrayList<Move> moves = new ArrayList<Move>();
		int[][] board = state.getBoard();
		for(int i=0; i<8; i++){
			for(int j=0; j<8; j++){
				if(state.getColor()==1){
					switch (board[i][j]) {
		            case Chessboard.PAWN:  moves.addAll(getPawnMoves(board,i,j,1,state)); break;
		            case Chessboard.BISHOP:  moves.addAll(getBishopMoves(board,i,j,1,state)); break;
		            case Chessboard.KNIGHT:  moves.addAll(getKnightMoves(board,i,j,1,state)); break;
		            case Chessboard.ROOK:  moves.addAll(getRookMoves(board,i,j,1,state)); break;
		            case Chessboard.KING:  moves.addAll(getKingMoves(board,i,j,1,state)); break;
		            case Chessboard.QUEEN:  moves.addAll(getQueenMoves(board,i,j,1,state)); break;
					}
				}
				else{
					switch (board[i][j]) {
					case Chessboard.PAWN_B:  moves.addAll(getPawnMoves(board,i,j,-1,state)); break;
		            case Chessboard.KNIGHT_B:  moves.addAll(getKnightMoves(board,i,j,-1,state)); break;
		            case Chessboard.BISHOP_B:  moves.addAll(getBishopMoves(board,i,j,-1,state)); break;
		            case Chessboard.ROOK_B:  moves.addAll(getRookMoves(board,i,j,-1,state)); break;
		            case Chessboard.QUEEN_B:  moves.addAll(getQueenMoves(board,i,j,-1,state)); break;
		            case Chessboard.KING_B:  moves.addAll(getKingMoves(board,i,j,-1,state)); break;
					}
				}
			}
		}
		if(onlyLegal){
			for(int k=0; k<moves.size(); k++){
				if(k==-1)
					break;
				boolean removed = false;
				Move move = moves.get(k);
				int piece = state.getBoard()[move.to_x][move.to_y];
				state.makeMove(move,false);
				board = state.getBoard();
				for(int i=0; i<8; i++){
					for(int j=0; j<8; j++){
						if(!removed){
							if(board[i][j]*state.getColor()==Chessboard.KING)
								if(isCovered(board,i,j,-state.getColor())){
									moves.remove(k);
									removed = true;
									k-=1;
								}
							if(board[i][j]*state.getColor()==Chessboard.KING_B)
								if(isCovered(board,i,j,state.getColor())){
									if(state.getMovesLeft()!=0){
										moves.remove(k);
										removed = true;
										k-=1;
									}
									else{
										move.checkmate = Chessboard.CHECK;
										state.switchColors();
										if(getPossibleMoves(state).size()==0)
											move.checkmate = Chessboard.CHECKMATE;
										state.switchColors();
									}
								}
						}
					}
				}
				state.reverseMove(move, piece, false);
			}
		}
		return moves;
	}
	
	public static ArrayList<Move> getRookMoves(int[][] board,int i,int j, int color,Chessboard state){
		ArrayList<Move> moves = new ArrayList<Move>();
		int[][] directions = {{1,0},{0,1},{-1,0},{0,-1}};
		for(int[] direction : directions){
			int x = i; 
			int y = j;
			while (true){
				x+= direction[0];
				y+= direction[1];
				if(x<0 || y<0 || x>7 || y>7) 
					break;
				else if (board[x][y]*color>0)
					break;
				else if (board[x][y]==Chessboard.EMPTY) 
					moves.add(new Move(i,j,x,y,Chessboard.NONE,Chessboard.NONE,state));
				else if (board[x][y]*color < 0){
					moves.add(new Move(i,j,x,y,Chessboard.NONE,Chessboard.NONE,state));
					break;
				}
			}
		}
		return moves;
	}
	
	public static ArrayList<Move> getBishopMoves(int[][] board,int i,int j, int color, Chessboard state){
		ArrayList<Move> moves = new ArrayList<Move>();
		int[][] directions = {{1,1},{-1,1},{-1,-1},{1,-1}};
		for(int[] direction : directions){
			int x = i; 
			int y = j;
			while (true){
				x+= direction[0];
				y+= direction[1];
				if(x<0 || y<0 || x>7 || y>7) 
					break;
				else if (board[x][y]*color>0)
					break;
				else if (board[x][y]==Chessboard.EMPTY) 
					moves.add(new Move(i,j,x,y,Chessboard.NONE,Chessboard.NONE,state));
				else if (board[x][y]*color < 0){
					moves.add(new Move(i,j,x,y,Chessboard.NONE,Chessboard.NONE,state));
					break;
				}
			}
		}
		return moves;
	}
	
	public static ArrayList<Move> getQueenMoves(int[][] board,int i,int j, int color,Chessboard state){
		ArrayList<Move> moves = getRookMoves(board,i,j,color,state);
		moves.addAll(getBishopMoves(board,i,j,color,state));
		return moves;
	}
	
	public static ArrayList<Move> getKingMoves(int[][] board,int i,int j, int color, Chessboard state){
		ArrayList<Move> moves = new ArrayList<Move>();
		int[][] directions = {{1,1},{-1,1},{-1,-1},{1,-1},{1,0},{0,1},{-1,0},{0,-1}};
		for(int[] direction : directions){
			int x = i + direction[0];
			int y = j + direction[1];
			if(x>=0 && y>=0 && x<8 && y<8){
				if (board[x][y]==Chessboard.EMPTY || board[x][y]*color < 0) 
					moves.add(new Move(i,j,x,y,Chessboard.NONE,Chessboard.NONE,state));
			}
		}
		if(i==0 && j==4){
			if(!state.e1 && !state.a1){
				if(board[0][1] == 0 && board[0][2] == 0  && board[0][3] == 0 && board[0][0]!=0){
					if(!isCovered(board,0,4,color*(-1)) &&  !isCovered(board,0,3,color*(-1)))
						moves.add(new Move(i,j,i,j-2,Chessboard.NONE,Chessboard.NONE,Chessboard.CASTLE_LONG,state));
				}
			}
			if(!state.e1 && !state.h1){
				if(board[0][5] == 0 && board[0][6] == 0 && board[0][7]!=0){
					if(!isCovered(board,0,4,color*(-1)) &&  !isCovered(board,0,5,color*(-1)))
						moves.add(new Move(i,j,i,j+2,Chessboard.NONE,Chessboard.NONE,Chessboard.CASTLE_SHORT,state));
				}
			}
		}
		if(i==7 && j==4){
			if(!state.e8 && !state.a8){
				if(board[7][1] == 0 && board[7][2] == 0  && board[7][3] == 0 && board[7][0]!=0){
					if(!isCovered(board,7,4,color*(-1)) &&  !isCovered(board,7,3,color*(-1)))
						moves.add(new Move(i,j,i,j-2,Chessboard.NONE,Chessboard.NONE,Chessboard.CASTLE_LONG,state));
				}
			}
			if(!state.e8 && !state.h8){
				if(board[7][5] == 0 && board[7][6] == 0 && board[7][7]!=0){
					if(!isCovered(board,7,4,color*(-1)) &&  !isCovered(board,7,5,color*(-1)))
						moves.add(new Move(i,j,i,j+2,Chessboard.NONE,Chessboard.NONE,Chessboard.CASTLE_SHORT,state));
				}
			}
		}
		return moves;
	}
	
	public static ArrayList<Move> getKnightMoves(int[][] board,int i,int j, int color, Chessboard state){
		ArrayList<Move> moves = new ArrayList<Move>();
		int[][] directions = {{1,2},{2,1},{-1,2},{2,-1},{-1,-2},{-2,-1},{-2,1},{1,-2}};
		for(int[] direction : directions){
			int x = i + direction[0];
			int y = j + direction[1];
			if(x>=0 && y>=0 && x<8 && y<8){
				if (board[x][y]==Chessboard.EMPTY || board[x][y]*color < 0) 
					moves.add(new Move(i,j,x,y,Chessboard.NONE,Chessboard.NONE,state));
			}
		}
		return moves;
	}
	
	public static ArrayList<Move> getPawnMoves(int[][] board,int i,int j, int color, Chessboard state){
		ArrayList<Move> moves = new ArrayList<Move>();
		if(i+color>=0 && i+color<8)
			if(board[i+color*1][j]==Chessboard.EMPTY){
				if(i+color==0 && color==-1 || i+color==7  && color==1 ) {
					moves.add(new Move(i, j, i + color, j, Chessboard.NONE, Chessboard.QUEEN, state));
					moves.add(new Move(i, j, i + color, j,Chessboard.NONE,Chessboard.KNIGHT,state));
					moves.add(new Move(i, j, i + color, j,Chessboard.NONE,Chessboard.BISHOP,state));
					moves.add(new Move(i, j, i + color, j,Chessboard.NONE,Chessboard.ROOK,state));
				}
				else
					moves.add(new Move(i,j,i+color,j,Chessboard.NONE,Chessboard.NONE,state));
			}
		if( i==1 && color==1 || i==6 && color==-1){
			if(board[i+color][j]==Chessboard.EMPTY && board[i+color*2][j]==Chessboard.EMPTY)
				moves.add(new Move(i,j,i+2*color,j,Chessboard.NONE,Chessboard.NONE,state));
		}
		if(i+color>=0 && i+color<8){
			if(j!=7)
				if(board[i+color][j+1]*color < 0){ 
					if(i+color==0 && color==-1 || i+color==7  && color==1 ){
						moves.add(new Move(i,j,i+color,j+1,Chessboard.NONE,Chessboard.QUEEN,state));
						moves.add(new Move(i,j,i+color,j+1,Chessboard.NONE,Chessboard.KNIGHT,state));
						moves.add(new Move(i,j,i+color,j+1,Chessboard.NONE,Chessboard.BISHOP,state));
						moves.add(new Move(i,j,i+color,j+1,Chessboard.NONE,Chessboard.ROOK,state));
					}
					else
						moves.add(new Move(i,j,i+color,j+1,Chessboard.NONE,Chessboard.NONE,state));
				}
			if(j!=0)
				if(board[i+color][j-1]*color < 0){
					if(i+color==0 && color==-1 || i+color==7  && color==1 ){
						moves.add(new Move(i,j,i+color,j-1,Chessboard.NONE,Chessboard.QUEEN,state));
						moves.add(new Move(i,j,i+color,j-1,Chessboard.NONE,Chessboard.KNIGHT,state));
						moves.add(new Move(i,j,i+color,j-1,Chessboard.NONE,Chessboard.BISHOP,state));
						moves.add(new Move(i,j,i+color,j-1,Chessboard.NONE,Chessboard.ROOK,state));
					}
					else
						moves.add(new Move(i,j,i+color,j-1,Chessboard.NONE,Chessboard.NONE,state));
				}
		}
		return moves;
	}
	
	public static boolean isCovered(int[][] board, int i, int j, int color){
		boolean covered = false;
		//Covered by king
		int[][] directions = {{1,1},{-1,1},{-1,-1},{1,-1},{1,0},{0,1},{-1,0},{0,-1}};
		for(int[] direction : directions){
			int x = i + direction[0];
			int y = j + direction[1];
			if(x>=0 && y>=0 && x<8 && y<8){
				if (board[x][y]*color==Chessboard.KING){
					covered = true;
					break;
				}
			}
		}
		//Covered by knight
		int[][] directions2 = {{1,2},{2,1},{-1,2},{2,-1},{-1,-2},{-2,-1},{-2,1},{1,-2}};
		for(int[] direction : directions2){
			int x = i + direction[0];
			int y = j + direction[1];
			if(x>=0 && y>=0 && x<8 && y<8){
				if (board[x][y]*color==Chessboard.KNIGHT){
					covered = true;
					break;
				}
			}
		}
		//Covered by rook or queen
		int[][] directions3 = {{1,0},{0,1},{-1,0},{0,-1}};
		for(int[] direction : directions3){
			int x = i; 
			int y = j;
			while (true){
				x+= direction[0];
				y+= direction[1];
				if(x<0 || y<0 || x>7 || y>7) 
					break;
				else if (board[x][y]*color<0)
					break;
				else if (board[x][y]*color==Chessboard.ROOK || board[x][y]*color==Chessboard.QUEEN){
					covered = true;
					break;
				}
				else if (board[x][y]*color>0)
					break;
			}
		}
		//Covered by bishop or queen
		int[][] directions4 = {{1,1},{-1,1},{-1,-1},{1,-1}};
		for(int[] direction : directions4){
			int x = i; 
			int y = j;
			while (true){
				x+= direction[0];
				y+= direction[1];
				if(x<0 || y<0 || x>7 || y>7) 
					break;
				else if (board[x][y]*color<0)
					break;
				else if (board[x][y]*color==Chessboard.BISHOP|| board[x][y]*color==Chessboard.QUEEN){
					covered = true;
					break;
				}
				else if (board[x][y]*color>0)
					break;
			}
		}
		//Covered by pawn
		if(i-color >=0 && i-color <8){
			if(j!=0 && board[i-color][j-1]*color==Chessboard.PAWN) 
				covered = true;
			if(j!=7 && board[i-color][j+1]*color==Chessboard.PAWN)
				covered = true;
		}
		return covered;
	}
	

}



