
package src.main.algorithms;

import java.util.ArrayList;
import java.util.Queue;
import java.util.LinkedList;
import src.main.classes.Process;

public class RoundRobin {

    public void executeRR(ArrayList<Process> processes, int TimeQuantum) {

        Queue<Process> readyQueue = new LinkedList<>();
        int currentTime = 0;
        int completed = 0;

        ArrayList<Process> addedProcesses = new ArrayList<>();

        while (completed < processes.size()) {

           
            for (Process p : processes) {
                if (p.getArrivalTime() <= currentTime
                        && !addedProcesses.contains(p)) {

                    addedProcesses.add(p);
                    readyQueue.add(p);
                }
            }

          
            if (readyQueue.isEmpty()) {
                currentTime++;
                continue;
            }

            
            Process currentprocess = readyQueue.poll();

           
            int runtime = Math.min(
                    TimeQuantum,
                    currentprocess.getRemainingTime()
            );

            
            currentTime += runtime;

           
            int updateRemainingTime =
                    currentprocess.getRemainingTime() - runtime;

            currentprocess.setRemainingTime(updateRemainingTime);

          
            for (Process p : processes) {
                if (p.getArrivalTime() <= currentTime
                        && !addedProcesses.contains(p)) {

                    addedProcesses.add(p);
                    readyQueue.add(p);
                }
            }

            if (currentprocess.getRemainingTime() == 0) {
                completed++;
            } else {
                readyQueue.add(currentprocess);
            }
        }
    }
    public int runSlice(Process p, int currentTime, int timeQuantum) {

    if (p.getFirstStartTime() == -1) {
        p.setFirstStartTime(currentTime);
    }

    int runtime = Math.min(timeQuantum, p.getRemainingTime());
    p.setRemainingTime(p.getRemainingTime() - runtime);

    return currentTime + runtime;
}
}
