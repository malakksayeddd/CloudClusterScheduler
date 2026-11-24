package src.main.algorithms;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;
import src.main.classes.Process;

public class ACS {

    private ArrayList<String> timeline = new ArrayList<>();
    private ArrayList<String> demotionMatrix = new ArrayList<>();

    public ArrayList<String> getTimeline() {
        return timeline;
    }

    public ArrayList<String> getDemotionMatrix() {
        return demotionMatrix;
    }

    public void printDemotionMatrix() {
        System.out.println("--- Heuristic Demotion Matrix (Per Time Step) ---");
        for (String row : demotionMatrix) {
            System.out.println(row);
        }
    }

    private void addArrivals(ArrayList<Process> processes, ArrayList<Process> entered,
                             Queue<Process> tier1, int currentTime) {
        for (Process p : processes) {
            if (p.getArrivalTime() <= currentTime && !entered.contains(p)) {
                entered.add(p);
                tier1.add(p);
            }
        }
    }

    private String formatTier1(Queue<Process> tier1) {
        if (tier1.isEmpty()) return "Tier 1: [Empty]";

        StringBuilder sb = new StringBuilder("Tier 1: [");
        int i = 0;
        for (Process p : tier1) {
            sb.append(p.getId())
              .append(" (rem: ").append(p.getRemainingTime())
              .append(", P: ").append(p.getPriority()).append(")");
            if (++i < tier1.size()) sb.append(", ");
        }
        sb.append("]");
        return sb.toString();
    }

    private void logStep(int time, String activity, Queue<Process> tier1, PriorityTier tier2) {
        demotionMatrix.add(String.format("T=%-2d | %-18s | %s | %s",
                time, activity, formatTier1(tier1), tier2.formatState(time)));
    }

    public void executeACS(ArrayList<Process> processes, int quantum, int CS) {
        RoundRobin rr = new RoundRobin();
        Queue<Process> tier1 = new LinkedList<>();
        PriorityTier tier2 = new PriorityTier();

        timeline.clear();
        demotionMatrix.clear();

        int currentTime = 0;
        int completed = 0;
        Process lastProcess = null;
        ArrayList<Process> enteredProcess = new ArrayList<>();

        while (completed < processes.size()) {
            addArrivals(processes, enteredProcess, tier1, currentTime);

            if (tier1.isEmpty() && tier2.isEmpty()) {
                logStep(currentTime, "Idle", tier1, tier2);
                timeline.add("Idle");
                currentTime++;
                lastProcess = null;
                continue;
            }

            if (!tier1.isEmpty()) {
                Process p = tier1.poll();

                if (lastProcess != null && lastProcess != p) {
                    for (int i = 0; i < CS; i++) {
                        addArrivals(processes, enteredProcess, tier1, currentTime);
                        logStep(currentTime, "CS -> " + p.getId(), tier1, tier2);
                        timeline.add("CS");
                        currentTime++;
                    }
                }

                int runtime = Math.min(quantum, p.getRemainingTime());
                for (int i = 0; i < runtime; i++) {
                    addArrivals(processes, enteredProcess, tier1, currentTime);
                    logStep(currentTime, p.getId() + " (Tier 1)", tier1, tier2);
                    timeline.add(p.getId());
                    currentTime = rr.runSlice(p, currentTime, 1);
                }

                lastProcess = p;
                addArrivals(processes, enteredProcess, tier1, currentTime);

                if (p.getRemainingTime() == 0) {
                    p.setCompletionTime(currentTime);
                    completed++;
                } else {
                    tier2.addProcess(p, currentTime);
                }

            } else if (!tier2.isEmpty()) {
                Process p = tier2.SelectNextProcess(currentTime);

                if (lastProcess != null && lastProcess != p) {
                    for (int i = 0; i < CS; i++) {
                        addArrivals(processes, enteredProcess, tier1, currentTime);
                        logStep(currentTime, "CS -> " + p.getId(), tier1, tier2);
                        timeline.add("CS");
                        currentTime++;
                    }
                }

                if (p.getFirstStartTime() == -1) {
                    p.setFirstStartTime(currentTime);
                }

                int runtime = p.getRemainingTime();
                for (int i = 0; i < runtime; i++) {
                    addArrivals(processes, enteredProcess, tier1, currentTime);
                    logStep(currentTime, p.getId() + " (Tier 2)", tier1, tier2);
                    timeline.add(p.getId());
                    p.setRemainingTime(p.getRemainingTime() - 1);
                    currentTime++;
                }

                p.setCompletionTime(currentTime);
                completed++;
                lastProcess = p;
            }
        }

        logStep(currentTime, "Done", tier1, tier2);
    }
}