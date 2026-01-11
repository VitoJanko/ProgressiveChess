package si.jsi.vito.ai;

import android.content.Context;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;

import si.jsi.vito.rules.Chessboard;
import si.jsi.vito.rules.Move;

public class OpeningBook {

	static HashMap<String,ArrayList<Opening>> openings;

	
	public static void load(String filename, Context context){
		openings = new HashMap<>();
		try{
			BufferedReader reader = new BufferedReader(
						new InputStreamReader(context.getAssets().open(filename)));
			String line = reader.readLine();
			while(line!=null){
				String[] tokens = line.split(" ");
				String key = tokens[0]+" "+tokens[1]+" "+tokens[2];
				ArrayList<Move> moves = new ArrayList<Move>();
				double probability = Double.valueOf(tokens[tokens.length-1]);
				for(int i=3; i<tokens.length-1; i++){
					String[] sub = tokens[i].split("-");
					int from_x = Integer.valueOf(sub[0].substring(1,2))-1;
					int from_y = Chessboard.transformLetter(sub[0].charAt(0));
					int to_x = Integer.valueOf(sub[1].substring(1,2))-1;
					int to_y = Chessboard.transformLetter(sub[1].charAt(0));
					Move m = new Move(from_x,from_y,to_x,to_y,0,0);
					moves.add(m);
				}
				if(!openings.containsKey(key))
					openings.put(key, new ArrayList<Opening>());
				openings.get(key).add(new Opening(moves,probability));
				line = reader.readLine();
			}
			reader.close();
		}catch(Exception e){e.printStackTrace();}
	}
	
	ArrayList<Move> getMoves(Chessboard board){
		ArrayList<Opening> open = openings.get(board.getFullFEN());
		if(open==null){
			if(board.getMovesLeft()==2)
				open = openings.get("- b 2");
		}
		double sum = 0;
		double r = Math.random();
		for(Opening o : open){
			sum+=o.probability;
			if(sum>r)
				return o.moves;
		}
		return null;
	}
	
}

class Opening{
	double probability;
	ArrayList<Move> moves;

	Opening(ArrayList<Move> moves, double probability) {
		this.moves = moves;
		this.probability = probability;
	}
}