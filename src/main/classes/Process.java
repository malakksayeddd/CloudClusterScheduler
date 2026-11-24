package src.main.classes;
public class Process {
    private String id;
    private int ArrivalTime;
    private int BurstTime;
    private int RemainingTime;
    private int Priority;
    private int CompletionTime;
    private int FirstStartTime;
    private int Tier2EnterTime;

    public Process(String id, int ArrivalTime, int BurstTime, int Priority) {
        this.id = id;
        this.ArrivalTime = ArrivalTime;
        this.BurstTime = BurstTime;
        this.Priority = Priority;
        this.RemainingTime = BurstTime;
        this.FirstStartTime = -1;
    }

    public String getId() {
        return id;
    }

    public int getBurstTime() {
        return BurstTime;
    }

    public int getArrivalTime() {
        return ArrivalTime;
    }

    public int getPriority() {
        return Priority;
    }

    public int getRemainingTime() {
        return RemainingTime;
    }

    public int getCompletionTime() {
        return CompletionTime;

    }

    public int getFirstStartTime() {
        return FirstStartTime;
    }

    public void setCompletionTime(int CompletionTime) {
        this.CompletionTime = CompletionTime;
    }

    public void setFirstStartTime(int FirstStartTime) {
        this.FirstStartTime = FirstStartTime;
    }

    public void setRemainingTime(int RemainingTime) {
        this.RemainingTime = RemainingTime;
    }

    public int getTurnaroundTime() {
        return CompletionTime - ArrivalTime;
    }

    public int getWaitingTime() {
        return getTurnaroundTime() - BurstTime;
    }
public int getTier2EnterTime() {
    return Tier2EnterTime;
}
public void setTier2EnterTime(int time) {
    this.Tier2EnterTime = time;
}
}