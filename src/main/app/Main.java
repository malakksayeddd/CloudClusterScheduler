package src.main.app;
import java.util.ArrayList;

import src.main.algorithms.PreemptiveSJF;
import src.main.classes.Process;

public class Main {

    // كل run لازم يبدأ بـ objects جديدة (لأن الـ Process بتتعدل أثناء التشغيل)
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

    // بتحوّل الـ timeline لـ Gantt بدمج الـ entries المتتالية المتشابهة
    static void printGantt(ArrayList<String> timeline) {
        if (timeline.isEmpty()) return;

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
        // آخر block
        sb.append(current).append(" [").append(start).append("-").append(timeline.size()).append("]");

        System.out.println("Gantt: " + sb);
    }

    static void runSJF(String title, ArrayList<Process> processes, int CS) {
        System.out.println("===== " + title + " | CS = " + CS + " =====");

        PreemptiveSJF sjf = new PreemptiveSJF();
        sjf.executeSJF(processes, CS);

        System.out.println("Timeline: " + sjf.getTimeline());
        printGantt(sjf.getTimeline());
        sjf.printResults(processes);
        System.out.println();
    }

    public static void main(String[] args) {
        runSJF("Test Case 1 (SJF)", testCase1(), 0);
        runSJF("Test Case 2 (SJF)", testCase2(), 1);
    }
}