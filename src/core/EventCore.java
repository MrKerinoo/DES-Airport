package core;

import java.util.PriorityQueue;

public abstract class EventCore extends MonteCarloCore {

    protected PriorityQueue<Event> eventQue;
    protected double currentTime;
    protected double maxTime;

    public EventCore(double maxTime) {
        this.maxTime = maxTime;
        this.eventQue = new PriorityQueue<>();
    }

    public double getCurrentTime() {
        return this.currentTime;
    }

    protected abstract void beforeSimulation();
    protected abstract void afterSimulation();
    protected abstract void beforeReplication();
    protected abstract void afterReplication();

    @Override
    protected void doReplication() {
        while (this.run && !eventQue.isEmpty()) {
            Event event = eventQue.poll();
            this.currentTime = event.getTime();

            if (this.currentTime > this.maxTime) break;

            //System.out.println(event);
            event.execute();
        }
    }

    public void planEvent(Event event) {
        if (event.getTime() < this.currentTime) return;
        this.eventQue.add(event);
    }
}
