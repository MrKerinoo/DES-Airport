package core.events.airport.luggage.check;

import core.AirportCore;
import core.EventCore;
import core.events.airport.luggage.LuggageEvent;
import core.events.airport.passenger.PassengerHandoverEvent;
import core.events.airport.passenger.PassengerTakeoverEvent;
import data.Luggage;
import data.Passenger;

public class LuggageCheckEndEvent extends LuggageEvent {

    public LuggageCheckEndEvent(EventCore eventCore) {
        super(eventCore);
    }

    @Override
    protected void execute() {
        AirportCore core = this.getEventCore();
        int selectedLane = this.luggage.getPassenger().getSelectedLane();

        core.getOutfeedTrayList(selectedLane).add(this.luggage);

        // AK JE NA VÝSTUPNOM PÁSE VOĽNÉ MIESTO
        if (core.getOutfeedTrayList(selectedLane).size() < core.getOutfeedCapacity()) {
            //AK NIE SÚ PREPRAVKY NA VSTUPNOM PÁSE
            if (core.getInfeedTrayList(selectedLane).isEmpty()) {
                //AK NIEKTO ČAKÁ V RADE
                core.setTrayAvailability(selectedLane, true);

                core.setLuggageInTrayDetector(selectedLane,null);
            } else {
                Luggage luggage = core.getInfeedTrayList(selectedLane).removeFirst();

                LuggageCheckStartEvent luggageCheckStartEvent = new LuggageCheckStartEvent(core);
                luggageCheckStartEvent.setLuggage(luggage);
                luggageCheckStartEvent.setTime(core.getCurrentTime());

                core.planEvent(luggageCheckStartEvent);
            }
        }

        // AK NIEKTO ČAKÁ V RADE
        if (!core.getUnloadingQueue(selectedLane).isEmpty()) {
            Passenger passenger = core.getUnloadingQueue(selectedLane).getFirst();

            PassengerTakeoverEvent passengerTakeoverEvent = new PassengerTakeoverEvent(core);
            passengerTakeoverEvent.setPassenger(passenger);
            passengerTakeoverEvent.setTime(core.getCurrentTime());

            core.planEvent(passengerTakeoverEvent);
        }
    }

    public String toString() {
        return "LINKA: " + (this.luggage.getPassenger().getSelectedLane() + 1) + " - Koniec kontroly prepravky : " + this.luggage.toString();
    }
}
