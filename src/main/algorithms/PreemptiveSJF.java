package src.main.algorithms;
import java.util.ArrayList;

import  src.main.classes.Process;

public class PreemptiveSJF {

    private ArrayList<String> timeline = new ArrayList<>();

    public ArrayList<String> getTimeline() {
        return timeline;
    }

    public Process selectShortestProcess(ArrayList<Process> processes, int currentTime, Process lastProcess) {

        Process shortest = null;

        for (Process p : processes) {

            if (p.getArrivalTime() > currentTime || p.getRemainingTime() <= 0) {
                continue;
            }

            if (shortest == null || p.getRemainingTime() < shortest.getRemainingTime()) {
                shortest = p;
            } else if (p.getRemainingTime() == shortest.getRemainingTime() && shortest != lastProcess) {
                if (p == lastProcess || p.getArrivalTime() < shortest.getArrivalTime()) {
                    shortest = p;
                }
            }
        }

        return shortest;
    }

    public void executeSJF(ArrayList<Process> processes, int CS) {

        int currentTime = 0;
        int completed = 0;
        Process lastProcess = null;
        timeline.clear();

        while (completed < processes.size()) {

            Process selected = selectShortestProcess(processes, currentTime, lastProcess);

            if (selected == null) {
                timeline.add("Idle");
                lastProcess = null;
                currentTime++;
                continue;
            }

            if (lastProcess != null && selected != lastProcess) {
                for (int i = 0; i < CS; i++) {
                    timeline.add("CS");
                    currentTime++;
                }
            }

            if (selected.getFirstStartTime() == -1) {
                selected.setFirstStartTime(currentTime);
            }

            selected.setRemainingTime(selected.getRemainingTime() - 1);
            timeline.add(selected.getId());
            currentTime++;
            lastProcess = selected;

            if (selected.getRemainingTime() == 0) {
                selected.setCompletionTime(currentTime);
                completed++;
            }
        }
    }

    public void printResults(ArrayList<Process> processes) {

        double totalWT = 0, totalTAT = 0;

        System.out.println("Process | Finish | Turnaround | Waiting | Response");

        for (Process p : processes) {
            int tat = p.getCompletionTime() - p.getArrivalTime();
            int wt = tat - p.getBurstTime();
            int rt = p.getFirstStartTime() - p.getArrivalTime();

            totalTAT += tat;
            totalWT += wt;

            System.out.println(p.getId() + " | " + p.getCompletionTime() + " | " + tat + " | " + wt + " | " + rt);
        }

        System.out.printf("Average Turnaround Time: %.2f%n", totalTAT / processes.size());
        System.out.printf("Average Waiting Time: %.2f%n", totalWT / processes.size());
    }
}