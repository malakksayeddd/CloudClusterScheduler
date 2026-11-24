package src.main.rules;

import java.util.ArrayList;
import src.main.classes.Process;

public class AvrCalc {

    public static double getAverageTurnaroundTime(ArrayList<Process> processes) {
        double total = 0;
        for (Process p : processes) {
            total += p.getTurnaroundTime();
        }
        return total / processes.size();
    }

    public static double getAverageWaitingTime(ArrayList<Process> processes) {
        double total = 0;
        for (Process p : processes) {
            total += p.getWaitingTime();
        }
        return total / processes.size();
    }

    public static double getAverageResponseTime(ArrayList<Process> processes) {
        double total = 0;
        for (Process p : processes) {
            total += (p.getFirstStartTime() - p.getArrivalTime());
        }
        return total / processes.size();
    }

    public static void printResultsTable(ArrayList<Process> processes) {
        System.out.printf("%-8s | %-7s | %-6s | %-10s | %-7s | %-8s%n",
                "Process", "Arrival", "Finish", "Turnaround", "Waiting", "Response");
        System.out.println("------------------------------------------------------------");

        for (Process p : processes) {
            int rt = p.getFirstStartTime() - p.getArrivalTime();
            System.out.printf("%-8s | %-7d | %-6d | %-10d | %-7d | %-8d%n",
                    p.getId(), p.getArrivalTime(), p.getCompletionTime(),
                    p.getTurnaroundTime(), p.getWaitingTime(), rt);
        }

        System.out.printf("Average Turnaround Time : %.2f%n", getAverageTurnaroundTime(processes));
        System.out.printf("Average Waiting Time    : %.2f%n", getAverageWaitingTime(processes));
        System.out.printf("Average Response Time   : %.2f%n", getAverageResponseTime(processes));
    }
}