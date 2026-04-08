package core.events.airport.passenger;

import core.AirportCore;
import core.Event;
import core.EventCore;
import core.events.airport.passenger.detector.PassengerDetectorCheckStartEvent;
import data.Passenger;

import java.util.List;

public abstract class PassengerEvent extends Event {

    protected Passenger passenger;

    public PassengerEvent(EventCore eventCore) {
        super(eventCore);
    }

    public void setPassenger(Passenger passenger) {
        this.passenger = passenger;
    }

    public Passenger getPassenger() {
        return this.passenger;
    }

    protected AirportCore getEventCore() {
        return (AirportCore) this.eventCore;
    }

    @Override
    protected abstract void execute();

    protected void planDetection() {
        AirportCore core = this.getEventCore();
        int selectedLane = this.passenger.getSelectedLane();

        if (core.getMetalDetectorQueue(selectedLane).isEmpty()) {
            core.setDetectorAvailability(selectedLane, true);

            core.setPassengerInMetalDetector(selectedLane, null);
        } else {
            Passenger passenger = core.getMetalDetectorQueue(selectedLane).removeFirst();

            PassengerDetectorCheckStartEvent passengerDetectorCheckStartEvent = new PassengerDetectorCheckStartEvent(core);
            passengerDetectorCheckStartEvent.setPassenger(passenger);
            passengerDetectorCheckStartEvent.setTime(core.getCurrentTime());

            core.planEvent(passengerDetectorCheckStartEvent);
        }
    }

    protected void planTakeOverLuggage() {
        AirportCore core = this.getEventCore();
        int selectedLane = this.passenger.getSelectedLane();
        List<Passenger> unloadingQueue = core.getUnloadingQueue(selectedLane);

        // AK MÁ CESTUJÚCI BATOŽINU
        if (this.passenger.getLuggageCount() > 0) {

            // AK NIKTO NIE JE V RADE A JE NEJAKÁ PREPRAVKA NA VÝSTUPNOM PÁSE
            if (unloadingQueue.isEmpty() && !core.getOutfeedTrayList(selectedLane).isEmpty()) {
                PassengerTakeoverEvent passengerTakeoverEvent = new PassengerTakeoverEvent(core);
                passengerTakeoverEvent.setPassenger(this.passenger);
                passengerTakeoverEvent.setTime(core.getCurrentTime());
                core.planEvent(passengerTakeoverEvent);
            }

            unloadingQueue.add(this.passenger);

            if (!this.passenger.getWarmup()) {
                core.getMeanPassengerCountInUnloadingQue().add(
                        core.getUnloadingQueue(0).size() + core.getUnloadingQueue(1).size()
                );
            }


        } else {
            // VÝSTUP
            if (!this.passenger.getWarmup()) {
                core.getTotalTimeInSystem().add(core.getCurrentTime() - this.passenger.getArrivalTime());
                core.incTotalCapacity();
            }

            core.decCurrentWipCount();
        }
    }
}
