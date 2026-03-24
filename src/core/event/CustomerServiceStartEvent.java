package core.event;

import core.Event;
import core.EventCore;
import core.PostCore;

public class CustomerServiceStartEvent extends CustomerEvent {

    public CustomerServiceStartEvent(EventCore eventCore) {
        super(eventCore);
    }

    @Override
    protected void execute() {
        PostCore core = (PostCore) this.eventCore;

        CustomerServiceEndEvent endEvent = new CustomerServiceEndEvent(core);
        endEvent.setTime(core.getCurrentTime() + core.getNextServiceTime());
        endEvent.setCustomer(this.customer);

        core.planEvent(endEvent);
    }

    public String toString() {
        return this.eventCore.getCurrentTime() + " - Začiatok obsluhy zákazníka #" + this.customer.getId();
    }
}
