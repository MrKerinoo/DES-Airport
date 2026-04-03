package core;

import core.statistics.DiscreteStatistics;
import core.statistics.TimeStatistics;
import core.events.post.CustomerArrivalEvent;
import data.Customer;
import generator.ExponentialGenerator;
import generator.TriangularGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class PostCore extends EventCore {

    private static final double SLEEP_INTERVAL = 0.300;

    protected List<Customer> customerQue;
    protected boolean isAvailable;

    protected ExponentialGenerator exponentialGenerator;
    protected TriangularGenerator triangularGenerator;

    protected DiscreteStatistics meanCustomerWaitingTimeInQue;
    protected TimeStatistics meanCustomerCountInQue;

    public boolean getIsAvailable() {
        return this.isAvailable;
    }

    public void setAvailable(boolean value) {
        this.isAvailable = value;
    }

    public PostCore(Random rand, double maxTime) {
        super(maxTime, SLEEP_INTERVAL);
        this.customerQue = new ArrayList<>();

        this.exponentialGenerator = new ExponentialGenerator(rand, 120);
        this.triangularGenerator = new TriangularGenerator(rand, 10, 120, 35);

        this.meanCustomerWaitingTimeInQue = new DiscreteStatistics();
        this.meanCustomerCountInQue = new TimeStatistics(this);
    }

    @Override
    protected void beforeSimulation() {

    }

    @Override
    protected void afterSimulation() {

    }

    @Override
    protected void beforeReplication() {
        this.customerQue.clear();
        this.setAvailable(true);

        this.meanCustomerCountInQue.reset();
        this.meanCustomerWaitingTimeInQue.reset();

        CustomerArrivalEvent arrivalEvent = new CustomerArrivalEvent(this);
        arrivalEvent.setTime(0);
        arrivalEvent.setCustomer(new Customer(0));

        this.planEvent(arrivalEvent);
    }

    @Override
    protected void afterReplication() {
        this.printResults();
    }

    public void addCustomerIntoQue(Customer customer) {
        customer.setArrivalTime(this.currentTime);

        this.customerQue.add(customer);
    }

    public Customer deleteCustomerFromQue() {
        return this.customerQue.removeFirst();
    }

    public void addMeanCustomerCountInQue(double size) {
        this.meanCustomerCountInQue.add(size);
    }

    public void addMeanCustomerWaitingTimeInQue(double waitingTime) {
        this.meanCustomerWaitingTimeInQue.add(waitingTime);
    }

    public double getCustomerQueSize() {
        return this.customerQue.size();
    }

    public boolean isQueueEmpty() {
        return this.customerQue.isEmpty();
    }

    public double getNextArrivalTime() {
        return this.exponentialGenerator.randDouble();
    }

    public double getNextServiceTime() {
        return this.triangularGenerator.randDouble();
    }

    public void printResults() {
        System.out.println("\n========================================");
        System.out.println("   VÝSLEDKY REPLIKÁCIE Č. " + (this.currentReplication));
        System.out.println("========================================");
        System.out.printf("Simulačný čas: %.2f s%n", this.currentTime);
        System.out.println("----------------------------------------");

        printSingleStat("ČAS ČAKANIA V RADE (sekundy)", this.meanCustomerWaitingTimeInQue);

        printSingleStat("PRIEMERNÝ POČET ĽUDÍ V RADE", this.meanCustomerCountInQue);

        System.out.println("========================================\n");
    }

    private void printSingleStat(String label, core.statistics.Statistics stat) {
        java.util.List<Double> ci = stat.getConfidenceInterval95();
        System.out.println(label + ":");
        System.out.printf("  Priemer:  %10.4f%n", stat.getMean());
        System.out.printf("  95%% CI:   [%8.4f , %8.4f]%n", ci.get(0), ci.get(1));
        System.out.printf("  Vzoriek:  %10.0f%n", stat.getCount());
    }
}
