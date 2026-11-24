
package src.main.algorithms;

import java.util.Queue;
import java.util.LinkedList;
import java.util.ArrayList;
import src.main.classes.Process;

public class ACS {

    public void executeACS(ArrayList<Process> processes, int quantum, int CS) {

        RoundRobin rr = new RoundRobin();

        Queue<Process> tier1 = new LinkedList<>();
        PriorityTier tier2 = new PriorityTier();

        int currentTime = 0;
        int completed = 0;
        Process lastProcess = null;

        ArrayList<Process> enteredProcess = new ArrayList<>();

        while (completed < processes.size()) {

            
            for (Process p : processes) {

                if (p.getArrivalTime() <= currentTime
                        && !enteredProcess.contains(p)) {

                    enteredProcess.add(p);
                    tier1.add(p);
                }
            }

            
            if (tier1.isEmpty() && tier2.isEmpty()) {

                currentTime++;
                lastProcess = null;
                continue;
            }

            
            if (!tier1.isEmpty()) {

                Process p = tier1.poll();

                
                if (lastProcess != null && lastProcess != p) {
                    currentTime += CS;
                }

                currentTime = rr.runSlice(p, currentTime, quantum);

                lastProcess = p;

               
                for (Process newProcess : processes) {

                    if (newProcess.getArrivalTime() <= currentTime
                            && !enteredProcess.contains(newProcess)) {

                        enteredProcess.add(newProcess);
                        tier1.add(newProcess);
                    }
                }

                if (p.getRemainingTime() == 0) {

                    p.setCompletionTime(currentTime);
                    completed++;

                } else {

                    tier2.addProcess(p, currentTime);
                }

            }

            
            else if (!tier2.isEmpty()) {

               Process p = tier2.SelectNextProcess(currentTime);

               
                if (lastProcess != null && lastProcess != p) {
                    currentTime += CS;
                }

                if (p.getFirstStartTime() == -1) {
                    p.setFirstStartTime(currentTime);
                }

                currentTime += p.getRemainingTime();

                p.setRemainingTime(0);
                p.setCompletionTime(currentTime);

                completed++;

                lastProcess = p;
            }
        }
    }
}
