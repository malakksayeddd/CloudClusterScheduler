package src.main.app;

import java.util.ArrayList;
import src.main.algorithms.ACS;
import src.main.algorithms.PreemptiveSJF;
import src.main.classes.Process;
import src.main.rules.AvrCalc;

public class Main {

    // ================== 1. Test Cases ==================

  
    static ArrayList<Process> testCase1() {
        ArrayList<Process> list = new ArrayList<>();
        list.add(new Process("P1", 0, 4, 2));
        list.add(new Process("P2", 1, 7, 3));
        list.add(new Process("P3", 3, 2, 1));
        return list;
    }

  
    static ArrayList<Process> testCase2() {
        ArrayList<Process> list = new ArrayList<>();
        list.add(new Process("P1", 0, 5, 4));
        list.add(new Process("P2", 1, 6, 2));
        list.add(new Process("P3", 4, 4, 3));
        return list;
    }

   
    static ArrayList<Process> testCase3_Interactive() {
        ArrayList<Process> list = new ArrayList<>();
        list.add(new Process("P1", 0, 12, 5));
        list.add(new Process("P2", 2, 2, 1));
        list.add(new Process("P3", 3, 3, 2));
        list.add(new Process("P4", 5, 1, 1));
        list.add(new Process("P5", 6, 4, 3));
        return list;
    }

    static ArrayList<Process> testCase4_Starvation() {
        ArrayList<Process> list = new ArrayList<>();
        list.add(new Process("P1", 0, 10, 8));
        list.add(new Process("P2", 1, 4, 1));
        list.add(new Process("P3", 2, 5, 2));
        list.add(new Process("P4", 3, 3, 1));
        list.add(new Process("P5", 4, 6, 2));
        return list;
    }

    static ArrayList<Process> testCase5_IdleGaps() {
        ArrayList<Process> list = new ArrayList<>();
        list.add(new Process("P1", 0, 3, 2));
        list.add(new Process("P2", 10, 2, 1));
        list.add(new Process("P3", 11, 7, 3));
        list.add(new Process("P4", 12, 1, 1));
        return list;
    }

    static ArrayList<Process> testCase6_SimultaneousArrivals() {
        ArrayList<Process> list = new ArrayList<>();
        list.add(new Process("P1", 0, 6, 3));
        list.add(new Process("P2", 0, 6, 2));
        list.add(new Process("P3", 0, 6, 1));
        list.add(new Process("P4", 0, 2, 4));
        return list;
    }

    static ArrayList<Process> cloneList(ArrayList<Process> original) {
        ArrayList<Process> copy = new ArrayList<>();
        for (Process p : original) {
            copy.add(new Process(p.getId(), p.getArrivalTime(), p.getBurstTime(), p.getPriority()));
        }
        return copy;
    }

    static void printGantt(ArrayList<String> timeline) {
        if (timeline.isEmpty())
            return;

        StringBuilder sb = new StringBuilder();
        int start = 0;
        String current = timeline.get(0);

        for (int i = 1; i < timeline.size(); i++) {
            if (!timeline.get(i).equals(current)) {
                sb.append(current).append(" [").append(start).append("-").append(i).append("]  ");
                current = timeline.get(i);
                start = i;
            }
        }
        sb.append(current).append(" [").append(start).append("-").append(timeline.size()).append("]");
        System.out.println("Gantt: " + sb);
    }

  

    static void runComparison(String title, ArrayList<Process> baseProcesses, int Q, int CS, boolean showMatrix) {
        System.out.println("==================================================================");
        System.out.println(title + "  (Q = " + Q + ", CS = " + CS + ")");
        System.out.println("==================================================================");

     
        ArrayList<Process> sjfProcs = cloneList(baseProcesses);
        PreemptiveSJF sjf = new PreemptiveSJF();
        sjf.executeSJF(sjfProcs, CS);

        System.out.println("\n[1] Preemptive SJF:");
        printGantt(sjf.getTimeline());
        AvrCalc.printResultsTable(sjfProcs);

       
        ArrayList<Process> acsProcs = cloneList(baseProcesses);
        ACS acs = new ACS();
        acs.executeACS(acsProcs, Q, CS);

        System.out.println("\n[2] Adaptive Container Scheduler (ACS):");
        printGantt(acs.getTimeline());
        if (showMatrix) {
            acs.printDemotionMatrix();
        }
        AvrCalc.printResultsTable(acsProcs);
        System.out.println();
    }

    
    static void runParameterStudy(String title, ArrayList<Process> baseProcesses) {
        int[] quantums = { 2, 3, 4, 6 };
        int[] csValues = { 0, 1, 2 };

        System.out.println("==================================================================");
        System.out.println("REPORT PARAMETER STUDY: " + title);
        System.out.println("==================================================================");
        System.out.printf("%-4s | %-4s | %-12s | %-12s | %-12s | %-12s%n",
                "Q", "CS", "ACS Avg WT", "ACS Avg TAT", "SJF Avg WT", "SJF Avg TAT");
        System.out.println("------------------------------------------------------------------");

        for (int cs : csValues) {
            ArrayList<Process> sjfProcs = cloneList(baseProcesses);
            new PreemptiveSJF().executeSJF(sjfProcs, cs);
            double sjfWT = AvrCalc.getAverageWaitingTime(sjfProcs);
            double sjfTAT = AvrCalc.getAverageTurnaroundTime(sjfProcs);

            for (int q : quantums) {
                ArrayList<Process> acsProcs = cloneList(baseProcesses);
                new ACS().executeACS(acsProcs, q, cs);
                double acsWT = AvrCalc.getAverageWaitingTime(acsProcs);
                double acsTAT = AvrCalc.getAverageTurnaroundTime(acsProcs);

                System.out.printf("%-4d | %-4d | %-12.2f | %-12.2f | %-12.2f | %-12.2f%n",
                        q, cs, acsWT, acsTAT, sjfWT, sjfTAT);
            }
        }
        System.out.println();
    }

   

    public static void main(String[] args) {

    
        runComparison("Test Case 1 (PDF)", testCase1(), 3, 0, true);
        runComparison("Test Case 2 (PDF)", testCase2(), 3, 1, true);

        runComparison("Test Case 3 (Interactive + Long Batch)", testCase3_Interactive(), 4, 1, true);
        runComparison("Test Case 4 (Starvation & Aging)", testCase4_Starvation(), 2, 1, true);
        runComparison("Test Case 5 (Idle Gaps)", testCase5_IdleGaps(), 3, 2, true);
        runComparison("Test Case 6 (Simultaneous Arrivals & Ties)", testCase6_SimultaneousArrivals(), 3, 1, true);

        runParameterStudy("Test Case 2 (PDF)", testCase2());
        runParameterStudy("Test Case 3 (Interactive + Long Batch)", testCase3_Interactive());
        runParameterStudy("Test Case 4 (Starvation & Aging)", testCase4_Starvation());
    }
}