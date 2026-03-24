package core;

public interface ReplicationListener {
    void onReplication(int replication, double averageTime, String routeName);

    void afterSimulation(String route, String formattedTime);

    void afterLatestSimulation(String route, String reserveFormattedTime, String latestFormattedTime);
}
