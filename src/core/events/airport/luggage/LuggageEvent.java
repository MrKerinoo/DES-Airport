package core.events.airport.luggage;

import core.AirportCore;
import core.Event;
import core.EventCore;
import data.Luggage;

public abstract class LuggageEvent extends Event {
    protected Luggage luggage;

    public LuggageEvent(EventCore eventCore) {
        super(eventCore);
    }

    public Luggage getLuggage() {
        return this.luggage;
    }

    public void setLuggage(Luggage luggage) {
        this.luggage = luggage;
    }

    protected AirportCore getEventCore() {
        return (AirportCore) this.eventCore;
    }

    @Override
    protected abstract void execute();
}
