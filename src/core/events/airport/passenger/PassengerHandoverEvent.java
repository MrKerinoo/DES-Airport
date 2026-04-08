package core.events.airport.passenger;

import core.AirportCore;
import core.EventCore;
import core.events.airport.luggage.check.LuggageCheckStartEvent;
import core.events.airport.passenger.detector.PassengerDetectorCheckStartEvent;
import data.Passenger;

import java.util.List;

// Odovzdanie prepraviek
public class PassengerHandoverEvent extends PassengerEvent{

    public PassengerHandoverEvent(EventCore eventCore) {
        super(eventCore);
    }

    @Override
    protected void execute() {
        AirportCore core = this.getEventCore();

        int luggageCount = this.passenger.getLuggageCount();
        int selectedLane = this.passenger.getSelectedLane();

        int infeedCapacityLeft = core.getInfeedCapacity() - core.getInfeedTrayList(selectedLane).size();
        int handoverTrayCount = Math.min(infeedCapacityLeft, luggageCount - this.passenger.getLuggageHandoverCount());

        // AK NEMÁ BATOŽINU
        if (luggageCount == 0) {
            //PRESUN KU DETEKTORU KOVOV
            this.moveToDetector(core, selectedLane);
        // AK MÁ BATOŽINU
        } else {
            for (int i = 0; i < handoverTrayCount; i++) {
                core.getInfeedTrayList(selectedLane).add(this.passenger.getLuggageList().get(this.passenger.getLuggageHandoverCount()));
                this.passenger.setLuggageHandoverCount(this.passenger.getLuggageHandoverCount() + 1);
            }

            //AK JE KONTROLA PREPRAVKY VOĽNÁ
            if (core.getTrayAvailability(selectedLane)) {
                core.setTrayAvailability(selectedLane, false);

                LuggageCheckStartEvent luggageCheckStartEvent = new LuggageCheckStartEvent(core);
                luggageCheckStartEvent.setLuggage(core.getInfeedTrayList(selectedLane).removeFirst());
                luggageCheckStartEvent.setTime(core.getCurrentTime());

                core.planEvent(luggageCheckStartEvent);
            }

            // AK ODOVDZAL VŠETKY BATOŽINY
            if (luggageCount == this.passenger.getLuggageHandoverCount()) {
                //PRESUN KU DETEKTORU KOVOV
                this.moveToDetector(core, selectedLane);
            }
        }
    }

    private void moveToDetector(AirportCore core, int selectedLane) {
        // AK JE DETEKTOR VOĽNÝ
        if (core.getDetectorAvailability(selectedLane)) {
            core.setDetectorAvailability(selectedLane, false);

            PassengerDetectorCheckStartEvent passengerCheckStartEvent = new PassengerDetectorCheckStartEvent(core);
            passengerCheckStartEvent.setPassenger(this.passenger);
            passengerCheckStartEvent.setTime(core.getCurrentTime());

            core.planEvent(passengerCheckStartEvent);
            // AK NIE JE DETEKTOR VOĽNÝ
        } else {
            core.getMetalDetectorQueue(selectedLane).add(this.passenger);
        }

        core.getLoadingQueue(selectedLane).removeFirst();

        if (!this.passenger.getWarmup()) {
            core.getMeanPassengerCountInLoadingQue().add(
                    core.getLoadingQueue(0).size() + core.getLoadingQueue(1).size()
            );
        }

        List<Passenger> loadingQueue = core.getLoadingQueue(selectedLane);

        if (!loadingQueue.isEmpty()) {
            if (core.getInfeedTrayList(selectedLane).size() < core.getInfeedCapacity() || loadingQueue.getFirst().getLuggageCount() == 0) {
                PassengerHandoverEvent passengerHandoverEvent = new PassengerHandoverEvent(core);
                passengerHandoverEvent.setPassenger(loadingQueue.getFirst());
                passengerHandoverEvent.setTime(core.getCurrentTime());

                core.planEvent(passengerHandoverEvent);
            }
        }
    }

    public String toString() {
        return "LINKA: " + (this.passenger.getSelectedLane() + 1) + " - Odovzdanie prepraviek : " + this.getPassenger().toString();
    }
}
