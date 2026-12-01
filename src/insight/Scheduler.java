package insight;

// Anything that can choose the next category (used to compare stride and lottery scheduling)
public interface Scheduler {

    void setTickets(String category, long tickets);

    String next();
}