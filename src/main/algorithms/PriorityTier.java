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

    
}
