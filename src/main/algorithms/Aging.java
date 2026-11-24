package src.main.algorithms;

import src.main.classes.Process;

public class Aging {

    private static final int AGING_INTERVAL = 4;

    public int getEffectivePriority(Process p, int currentTime) {

        int waitingTime = currentTime - p.getTier2EnterTime();

        int improvement = waitingTime / AGING_INTERVAL;

        return p.getPriority() - improvement;
    }
}