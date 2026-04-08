package core;

public class WarmupEvent extends Event {

    public WarmupEvent(EventCore eventCore) {
        super(eventCore);
    }

    @Override
    protected void execute() throws InterruptedException {
        AirportCore core = (AirportCore) this.eventCore;

        core.resetStatistics();
    }
}
