package core;

public class SleepEvent extends Event {

    public SleepEvent(EventCore eventCore) {
        super(eventCore);
    }

    @Override
    protected void execute() throws InterruptedException {
        Thread.sleep(this.eventCore.getSleepTime());

        if (this.eventCore.getIsWatching()) {
            SleepEvent sleepEvent = new SleepEvent(this.eventCore);
            sleepEvent.setTime(this.eventCore.getCurrentTime() + this.eventCore.getSleepInterval());

            this.eventCore.planEvent(sleepEvent);
        }
    }

    public String toString() {
        return "USPATIE";
    }
}
