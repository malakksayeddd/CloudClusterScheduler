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

    // أهي الميثود هنا — بترجع true لو فيه عملية جديدة وصلت في الثانية دي
    private boolean addArrivals(ArrayList<Process> processes, ArrayList<Process> entered,
                                Queue<Process> tier1, int currentTime) {
        boolean arrived = false;
        for (Process p : processes) {
            if (p.getArrivalTime() <= currentTime && !entered.contains(p)) {
                entered.add(p);
                tier1.add(p);
                arrived = true;
            }
        }
        return arrived;
    }

    private String formatTier1(Queue<Process> tier1) {
        if (tier1.isEmpty()) return "Tier 1: [Empty]";

        StringBuilder sb = new StringBuilder("Tier 1: [");
        int i = 0;
        for (Process p : tier1) {
            sb.append(p.getId())
                    .append(" (remaining: ").append(p.getRemainingTime())
                    .append(", Priority: ").append(p.getPriority()).append(")");
            if (++i < tier1.size()) sb.append(", ");
        }
        sb.append("]");
        return sb.toString();
    }

    private void logStep(int time, String activity, Queue<Process> tier1,
                         PriorityTier tier2, boolean showQueues) {
        if (showQueues) {
            demotionMatrix.add(String.format("T=%-2d | %-18s | %s | %s",
                    time, activity, formatTier1(tier1), tier2.formatState()));
        } else {
            demotionMatrix.add(String.format("T=%-2d | %-18s |", time, activity));
        }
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
                logStep(currentTime, "Idle", tier1, tier2, true);
                timeline.add("Idle");
                currentTime++;
                lastProcess = null;
                continue;
            }

            if (!tier1.isEmpty()) {
                Process p = tier1.peek();
                boolean didCS = false;

                if (lastProcess != null && lastProcess != p && CS > 0) {
                    didCS = true;
                    for (int i = 0; i < CS; i++) {
                        addArrivals(processes, enteredProcess, tier1, currentTime);
                        logStep(currentTime, "CS -> " + p.getId(), tier1, tier2, true);
                        timeline.add("CS");
                        currentTime++;
                    }
                    tier1.poll();
                }

                int runtime = Math.min(quantum, p.getRemainingTime());
                for (int i = 0; i < runtime; i++) {
                    boolean arrived = addArrivals(processes, enteredProcess, tier1, currentTime);
                    logStep(currentTime, p.getId() + " (Tier 1)", tier1, tier2, (i == 0 || arrived));
                    if (i == 0 && !didCS) {
                        tier1.poll();
                    }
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
                Process p = tier2.peekNextProcess(currentTime);
                boolean didCS = false;

                if (lastProcess != null && lastProcess != p && CS > 0) {
                    didCS = true;
                    for (int i = 0; i < CS; i++) {
                        addArrivals(processes, enteredProcess, tier1, currentTime);
                        logStep(currentTime, "CS -> " + p.getId(), tier1, tier2, true);
                        timeline.add("CS");
                        currentTime++;
                    }
                    tier2.removeProcess(p);
                }

                if (p.getFirstStartTime() == -1) {
                    p.setFirstStartTime(currentTime);
                }

                int runtime = p.getRemainingTime();
                for (int i = 0; i < runtime; i++) {
                    boolean arrived = addArrivals(processes, enteredProcess, tier1, currentTime);
                    logStep(currentTime, p.getId() + " (Tier 2)", tier1, tier2, (i == 0 || arrived));
                    if (i == 0 && !didCS) {
                        tier2.removeProcess(p);
                    }
                    timeline.add(p.getId());
                    p.setRemainingTime(p.getRemainingTime() - 1);
                    currentTime++;
                }

                p.setCompletionTime(currentTime);
                completed++;
                lastProcess = p;
            }
        }

        logStep(currentTime, "Done", tier1, tier2, true);
    }
}