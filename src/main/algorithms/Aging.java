package src.main.algorithms;

import src.main.classes.Process;
import java.lang.Math;

public class Aging {

    private static final int AGING_INTERVAL = 4;

    public int getEffectivePriority(Process p, int currentTime) {

        int waitingTime = currentTime - p.getTier2EnterTime();

        int improvement = waitingTime / AGING_INTERVAL;

        return  Math.max(1, p.getPriority() - improvement);
    }
}