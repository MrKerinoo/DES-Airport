package core.event;

import core.Event;
import core.EventCore;
import core.PostCore;
import data.Customer;

public class CustomerServiceEndEvent extends CustomerEvent {

    public CustomerServiceEndEvent(EventCore eventCore) {
        super(eventCore);
    }

    @Override
    protected void execute() {
        PostCore core = (PostCore) this.eventCore;

        if (core.isQueueEmpty()) {
            core.setAvailable(true);
        } else {
            Customer nextCustomer = core.deleteCustomerFromQue();
            core.addMeanCustomerCountInQue(core.getCustomerQueSize());

            double waitingTime = core.getCurrentTime() - nextCustomer.getArrivalTime();
            core.addMeanCustomerWaitingTimeInQue(waitingTime);

            CustomerServiceStartEvent startEvent = new CustomerServiceStartEvent(core);
            startEvent.setTime(core.getCurrentTime());
            startEvent.setCustomer(nextCustomer);

            core.planEvent(startEvent);
        }
    }

    public String toString() {
        return this.eventCore.getCurrentTime() + " - Koniec obsluhy zákazníka #" + this.customer.getId();
    }
}
