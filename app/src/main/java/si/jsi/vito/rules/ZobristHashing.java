package si.jsi.vito.rules;

import java.util.Random;

public class ZobristHashing {
	long[][] keys;
	long[] movesLeft;
	long initial;
	
	ZobristHashing(){
		keys = new long[64][12];
		movesLeft = new long[100];
		Random r = new Random(1);
		for(int i=0; i<64; i++){
			for(int j=0; j<12; j++){
				keys[i][j] = (long)(r.nextDouble()*Long.MAX_VALUE);
			}
		}
		for(int i=0; i<100; i++)
			movesLeft[i]=(long)(r.nextDouble()*Long.MAX_VALUE);
		initial = (long)(r.nextDouble()*Long.MAX_VALUE);
	}
	
	public long getMovesValue(int left){
		return movesLeft[left+1];
	}
	
	public long getValue(int square, int piece, int color){
		int index = piece-1;
		if(color==1) index+=6;
		return keys[square][index];
	}
	
}
