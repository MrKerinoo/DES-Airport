package core;

public abstract class MonteCarloCore {
    protected boolean isRunning;
    protected int totalReplications;
    protected int currentReplication;

    protected abstract void beforeSimulation();
    protected abstract void afterSimulation();
    protected abstract void beforeReplication();
    protected abstract void afterReplication();
    protected abstract void doReplication() throws InterruptedException;

    public void setIsRunning(boolean isRunning) {
        this.isRunning = isRunning;
    }

    public boolean getIsRunning() {
        return this.isRunning;
    }

    public int getCurrentReplication() {
        return this.currentReplication;
    }

    public int getTotalReplications() {
        return this.totalReplications;
    }

    public void runSimulation(int replicationsCount) throws InterruptedException {
        this.currentReplication = 1;
        this.totalReplications = replicationsCount;
        this.isRunning = true;

        this.beforeSimulation();

        while (this.currentReplication <= replicationsCount && this.isRunning) {
            this.beforeReplication();

            this.doReplication();

            this.afterReplication();

            this.currentReplication++;
        }

        this.isRunning = false;

        this.afterSimulation();
    }
}