package core.events.airport.passenger;

import core.AirportCore;
import core.EventCore;
import core.events.airport.luggage.check.LuggageCheckStartEvent;
import data.Luggage;

public class PassengerTakeoverEvent extends PassengerEvent{

    public PassengerTakeoverEvent(EventCore eventCore) {
        super(eventCore);
    }

    @Override
    protected void execute() {
        AirportCore core = this.getEventCore();
        int selectedLane = this.passenger.getSelectedLane();
        int luggageCount = this.passenger.getLuggageCount();

        int luggageToTake = Math.min(core.getOutfeedTrayList(selectedLane).size(), luggageCount - this.passenger.getLuggageTakeoverCount());

        boolean wasFull = core.getOutfeedTrayList(selectedLane).size() == core.getOutfeedCapacity();

        for (int i = 0; i < luggageToTake; i++) {
            if (core.getOutfeedTrayList(selectedLane).getFirst().getPassenger().getId() != this.passenger.getId()) {
                throw new RuntimeException("PREBRAL CUDZIU");
            }
            core.getOutfeedTrayList(selectedLane).removeFirst();
            this.passenger.setLuggageTakeoverCount(this.passenger.getLuggageTakeoverCount() + 1);
        }

        if (wasFull) {
            if (core.getInfeedTrayList(selectedLane).isEmpty()) {
                core.setTrayAvailability(selectedLane, true);
            } else {
                Luggage luggage = core.getInfeedTrayList(selectedLane).removeFirst();

                LuggageCheckStartEvent luggageCheckStartEvent = new LuggageCheckStartEvent(core);
                luggageCheckStartEvent.setLuggage(luggage);
                luggageCheckStartEvent.setTime(core.getCurrentTime());

                core.planEvent(luggageCheckStartEvent);
            }
        }

        if (luggageCount == this.passenger.getLuggageTakeoverCount()) {
            // VÝSTUP ZO SYSTÉMU
            core.getUnloadingQueue(selectedLane).removeFirst();

            if (this.passenger.getLuggageTakeoverCount() > this.passenger.getLuggageCount()) {
                throw new RuntimeException("ZOBRAL VIAC AKO MAL");
            }

            core.getMeanPassengerCountInUnloadingQue().add(
                    core.getUnloadingQueue(0).size() + core.getUnloadingQueue(1).size()
            );

            core.getTotalTimeInSystem().add(core.getCurrentTime() - this.passenger.getArrivalTime());
            core.incTotalCapacity();
        }
    }


    public String toString() {
        return "LINKA: " + (this.passenger.getSelectedLane() + 1) + " - Prevzatie prepraviek : " + this.getPassenger().toString();
    }
}
