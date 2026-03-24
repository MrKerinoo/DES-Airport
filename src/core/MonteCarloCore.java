package core;

public abstract class MonteCarloCore {
    protected boolean run;
    protected int totalReplications;
    protected int currentReplication;

    protected abstract void beforeSimulation();
    protected abstract void afterSimulation();
    protected abstract void beforeReplication();
    protected abstract void afterReplication();
    protected abstract void doReplication();

    public void setRun(boolean run) {
        this.run = run;
    }

    public void runSimulation(int replicationsCount) {
        this.currentReplication = 1;
        this.totalReplications = replicationsCount;
        this.run = true;

        this.beforeSimulation();

        while (this.currentReplication <= replicationsCount && this.run) {
            this.beforeReplication();

            this.doReplication();

            this.afterReplication();

            this.currentReplication++;
        }

        this.afterSimulation();
    }
}