package components.examples;

import components.priorityjobqueue.Job;
import components.priorityjobqueue.JobEntry;
import components.priorityjobqueue.PriorityJobQueue;
import components.priorityjobqueue.PriorityJobQueue1L;
import components.simplewriter.SimpleWriter;
import components.simplewriter.SimpleWriter1L;

/**
 * Demonstrates a dispatcher that keeps separate incident queues for two teams.
 */
public final class DataCenterIncident {

    private enum Team {
        NETWORK, HARDWARE
    }

    private record Ticket(String id, String description) implements Job {
    }

    /** The network team's pending incidents. */
    private final PriorityJobQueue<Ticket> networkTickets;

    /** The hardware team's pending incidents. */
    private final PriorityJobQueue<Ticket> hardwareTickets;

    /** Creates an incident dispatcher with no pending tickets. */
    public DataCenterIncident() {
        this.networkTickets = new PriorityJobQueue1L<>();
        this.hardwareTickets = new PriorityJobQueue1L<>();
    }

    /** Selects the queue associated with a team. */
    private PriorityJobQueue<Ticket> ticketsFor(Team team) {
        if (team == Team.NETWORK) {
            return this.networkTickets;
        }
        return this.hardwareTickets;
    }

    /** Adds an incident to the appropriate team's queue. */
    private void report(Team team, String id, String description,
            int priority) {
        this.ticketsFor(team).enqueue(new Ticket(id, description), priority);
    }

    /** Returns the number of tickets awaiting the given team. */
    private int waiting(Team team) {
        return this.ticketsFor(team).length();
    }

    /** Dispatches the most urgent incident waiting for the given team. */
    private JobEntry<Ticket> dispatch(Team team) {
        assert this.waiting(team) > 0 : "Violation of: waiting(team) > 0";
        return this.ticketsFor(team).dequeue();
    }

    /** Displays a team's tickets in the order they should be handled. */
    private void printDispatches(Team team, SimpleWriter out) {
        out.println(team + " queue (" + this.waiting(team) + " tickets):");
        while (this.waiting(team) > 0) {
            JobEntry<Ticket> ticket = this.dispatch(team);
            out.println("  " + ticket.job().id() + " - "
                    + ticket.job().description() + " (priority "
                    + ticket.priority() + ")");
        }
    }

    /**
     * Demonstrates the two independent incident queues.
     *
     * @param args
     *            unused command-line arguments
     */
    public static void main(String[] args) {
        DataCenterIncident dispatcher = new DataCenterIncident();
        dispatcher.report(Team.HARDWARE, "DC101", "DIMM not detected", 1);
        dispatcher.report(Team.NETWORK, "DC102", "Host unavailable", 5);
        dispatcher.report(Team.HARDWARE, "DC103", "Drive replacement", 3);
        dispatcher.report(Team.NETWORK, "DC104", "Network link down", 5);
        dispatcher.report(Team.HARDWARE, "DC105", "Cable not plugged in", 1);

        SimpleWriter out = new SimpleWriter1L();
        dispatcher.printDispatches(Team.NETWORK, out);
        dispatcher.printDispatches(Team.HARDWARE, out);
        out.close();
    }
}