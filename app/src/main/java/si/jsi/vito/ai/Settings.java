package si.jsi.vito.ai;

/**
 * Created by vito on 27. 10. 2017.
 */

public class Settings{
    int matingHeuristic;
    int algorithm;
    int variation;

    public Settings(int matingHeuristic, int algorithm, int variation) {
        super();
        this.variation = variation;
        this.matingHeuristic = matingHeuristic;
        this.algorithm = algorithm;
    }


}