package core;

public abstract class Event implements Comparable<Event> {

    protected double time;
    protected EventCore eventCore;

    public Event(EventCore eventCore) {
        this.eventCore = eventCore;
    }

    public void setTime(double time) {
        this.time = time;
    }

    public double getTime() {
        return this.time;
    }

    protected abstract void execute() throws InterruptedException;

    @Override
    public int compareTo(Event other) {
        return Double.compare(this.time, other.getTime());
    }
}
