package src.main.algorithms;

import java.util.ArrayList;
import src.main.classes.Process;

public class PriorityTier {
    private ArrayList<Process> list = new ArrayList<>();
    private Aging aging = new Aging();


    public void addProcess(Process p , int currentTime) {
    p.setTier2EnterTime(currentTime);
list.add(p);
    } 
    public boolean isEmpty() {
        return list.isEmpty();
    }
    public Process SelectNextProcess(int currentTime) { 
        Process selectedProcess = null;
       if (list.isEmpty()) {
    return null;
}
        for ( Process p : list) { 
           if (selectedProcess == null ||
    aging.getEffectivePriority(p, currentTime)
    < aging.getEffectivePriority(selectedProcess, currentTime))  {
            selectedProcess= p;
            }
        }
     list.remove(selectedProcess);
    return selectedProcess;
    }
public String formatState(int currentTime) {
    if (list.isEmpty()) return "Tier 2: [Empty]";

    StringBuilder sb = new StringBuilder("Tier 2: [");
    for (int i = 0; i < list.size(); i++) {
        Process p = list.get(i);
        sb.append(p.getId())
          .append(" (rem: ").append(p.getRemainingTime())
          .append(", P: ").append(aging.getEffectivePriority(p, currentTime))
          .append(")");
        if (i < list.size() - 1) sb.append(", ");
    }
    sb.append("]");
    return sb.toString();
}
    
}
