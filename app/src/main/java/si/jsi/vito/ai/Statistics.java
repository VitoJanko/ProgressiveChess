package si.jsi.vito.ai;

import java.util.ArrayList;

import si.jsi.vito.rules.Move;

/**
 * Created by vito on 27. 10. 2017.
 */

public class Statistics{
    int matingMoves;
    int serchingMoves;
    int matesPrevented;
    int matingMovesFirst;
    public ArrayList<Move> moves;
    long time1;
    long time2;
    long time3;

    public Statistics(long time1, long time2, long time3,
                      int matingMovesFirst, int matingMoves, int serchingMoves, int matesPrevented,
                      ArrayList<Move> moves) {
        super();
        this.matingMoves = matingMoves;
        this.serchingMoves = serchingMoves;
        this.matesPrevented = matesPrevented;
        this.moves = moves;
        this.matingMovesFirst = matingMovesFirst;
        this.time1 = time1;
        this.time2 = time2;
        this.time3 = time3;
    }

    public Statistics(ArrayList<Move> moves) {
        this.moves = moves;
    }

}