package src.main.algorithms;

import java.util.ArrayList;
import src.main.classes.Process;

public class PriorityTier {
    private ArrayList<Process> list = new ArrayList<>();
    private Aging aging = new Aging();
    private int lastAgingTime = -1;

    public void addProcess(Process p, int currentTime) {
        p.setTier2EnterTime(currentTime);
        list.add(p);
    }

    public boolean isEmpty() {
        return list.isEmpty();
    }

    public Process peekNextProcess(int currentTime) {
        if (list.isEmpty()) return null;

        lastAgingTime = currentTime;
        Process selectedProcess = null;
        for (Process p : list) {
            if (selectedProcess == null ||
                    aging.getEffectivePriority(p, currentTime)
                            < aging.getEffectivePriority(selectedProcess, currentTime)) {
                selectedProcess = p;
            }
        }
        return selectedProcess;
    }

    public void removeProcess(Process p) {
        list.remove(p);
    }

    public Process SelectNextProcess(int currentTime) {
        Process selected = peekNextProcess(currentTime);
        list.remove(selected);
        return selected;
    }

    public String formatState() {
        if (list.isEmpty()) return "Tier 2: [Empty]";

        StringBuilder sb = new StringBuilder("Tier 2: [");
        for (int i = 0; i < list.size(); i++) {
            Process p = list.get(i);
            int displayPriority = (lastAgingTime == -1 || lastAgingTime < p.getTier2EnterTime())
                    ? p.getPriority()
                    : aging.getEffectivePriority(p, lastAgingTime);

            sb.append(p.getId())
                    .append(" (remaining: ").append(p.getRemainingTime())
                    .append(", Priority: ").append(displayPriority)
                    .append(")");
            if (i < list.size() - 1) sb.append(", ");
        }
        sb.append("]");
        return sb.toString();
    }
}