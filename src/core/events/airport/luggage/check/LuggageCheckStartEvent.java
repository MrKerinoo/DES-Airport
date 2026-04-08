package core.events.airport.luggage.check;

import core.AirportCore;
import core.EventCore;
import core.events.airport.luggage.LuggageEvent;
import core.events.airport.passenger.PassengerHandoverEvent;

public class LuggageCheckStartEvent extends LuggageEvent {

    public LuggageCheckStartEvent(EventCore eventCore) {
        super(eventCore);
    }

    @Override
    protected void execute() {
        AirportCore core = this.getEventCore();
        int selectedLane = this.luggage.getPassenger().getSelectedLane();

        core.setLuggageInTrayDetector(this.luggage.getPassenger().getSelectedLane(), this.luggage);

        LuggageCheckEndEvent luggageCheckEndEvent = new LuggageCheckEndEvent(core);
        luggageCheckEndEvent.setLuggage(this.luggage);
        luggageCheckEndEvent.setTime(core.getCurrentTime() + core.getTrayGenerator(selectedLane).randDouble());

        core.planEvent(luggageCheckEndEvent);

        // AK NIEKTO JE V RADE
        if (!core.getLoadingQueue(selectedLane).isEmpty()) {
            PassengerHandoverEvent passengerHandoverEvent = new PassengerHandoverEvent(core);
            passengerHandoverEvent.setPassenger(core.getLoadingQueue(selectedLane).getFirst());
            passengerHandoverEvent.setTime(core.getCurrentTime());

            core.planEvent(passengerHandoverEvent);
        }
    }

    public String toString() {
        return "LINKA: " + (this.luggage.getPassenger().getSelectedLane() + 1) + " - Začiatok kontroly prepravky : " + this.luggage.toString();
    }
}
