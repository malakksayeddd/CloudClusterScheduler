package src.main.app;

import java.util.ArrayList;
import src.main.algorithms.ACS;
import src.main.algorithms.PreemptiveSJF;
import src.main.classes.Process;
import src.main.rules.AvrCalc;

public class Main {

    // ================== 1. Test Cases ==================

    // PDF Test Case 1 (Q = 3, CS = 0)
    static ArrayList<Process> testCase1() {
        ArrayList<Process> list = new ArrayList<>();
        list.add(new Process("P1", 0, 4, 2));
        list.add(new Process("P2", 1, 7, 3));
        list.add(new Process("P3", 3, 2, 1));
        return list;
    }

    // PDF Test Case 2 (Q = 3, CS = 1)
    static ArrayList<Process> testCase2() {
        ArrayList<Process> list = new ArrayList<>();
        list.add(new Process("P1", 0, 5, 4));
        list.add(new Process("P2", 1, 6, 2));
        list.add(new Process("P3", 4, 4, 3));
        return list;
    }

    // Test Case 3: Mixed Workload (Batch تقيل + Web قصير)
    static ArrayList<Process> testCase3_Mixed() {
        ArrayList<Process> list = new ArrayList<>();
        list.add(new Process("Batch1", 0, 10, 3));
        list.add(new Process("Web1", 1, 2, 1));
        list.add(new Process("Batch2", 2, 8, 2));
        list.add(new Process("Web2", 4, 1, 1));
        list.add(new Process("Web3", 6, 2, 1));
        return list;
    }

    // Test Case 4: Starvation & Aging (اختبار Tier 3)
    static ArrayList<Process> testCase4_Aging() {
        ArrayList<Process> list = new ArrayList<>();
        list.add(new Process("LowP", 0, 8, 6));
        list.add(new Process("High1", 1, 7, 1));
        list.add(new Process("High2", 2, 6, 2));
        list.add(new Process("High3", 3, 5, 1));
        return list;
    }

    // Test Case 5: CPU Idle + وصول عمليتين في نفس اللحظة
    static ArrayList<Process> testCase5_IdleAndTies() {
        ArrayList<Process> list = new ArrayList<>();
        list.add(new Process("P1", 0, 2, 2));
        list.add(new Process("P2", 5, 6, 3));
        list.add(new Process("P3", 5, 4, 1));
        list.add(new Process("P4", 7, 3, 2));
        return list;
    }

    // ================== 2. Helpers ==================

    // نسخ الـ Processes عشان SJF و ACS كل واحدة تبدأ ببيانات نظيفة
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

    // ================== 3. Runners ==================

    static void runComparison(String title, ArrayList<Process> baseProcesses, int Q, int CS, boolean showMatrix) {
        System.out.println("==================================================================");
        System.out.println(title + "  (Q = " + Q + ", CS = " + CS + ")");
        System.out.println("==================================================================");

        // Preemptive SJF
        ArrayList<Process> sjfProcs = cloneList(baseProcesses);
        PreemptiveSJF sjf = new PreemptiveSJF();
        sjf.executeSJF(sjfProcs, CS);

        System.out.println("\n[1] Preemptive SJF:");
        printGantt(sjf.getTimeline());
        AvrCalc.printResultsTable(sjfProcs);

        // Adaptive Container Scheduler (ACS)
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

    // جدول جاهز لقيم Q و CS مختلفة عشان ترسم منه Graphs التقرير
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

    // ================== 4. Main ==================

    public static void main(String[] args) {
        // Test Cases بتاعة الـ Assignment للمطابقة
        runComparison("Test Case 1 (PDF)", testCase1(), 3, 0, true);
        runComparison("Test Case 2 (PDF)", testCase2(), 3, 1, true);

        // Test Cases إضافية
        runComparison("Test Case 3 (Mixed Workload)", testCase3_Mixed(), 3, 1, true);
        runComparison("Test Case 4 (Starvation & Aging)", testCase4_Aging(), 3, 1, true);
        runComparison("Test Case 5 (Idle Gaps & Ties)", testCase5_IdleAndTies(), 3, 1, true);

        // جداول التقرير لتغيير Q و CS
        runParameterStudy("Test Case 2 (PDF)", testCase2());
        runParameterStudy("Test Case 3 (Mixed Workload)", testCase3_Mixed());
        runParameterStudy("Test Case 4 (Starvation & Aging)", testCase4_Aging());
    }
}