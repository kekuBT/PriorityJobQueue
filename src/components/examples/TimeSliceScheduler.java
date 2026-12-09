package components.examples;

import components.priorityjobqueue.Job;
import components.priorityjobqueue.JobEntry;
import components.priorityjobqueue.PriorityJobQueue;
import components.priorityjobqueue.PriorityJobQueue1L;
import components.simplewriter.SimpleWriter;
import components.simplewriter.SimpleWriter1L;

/**
 * Demonstrates a scheduler that runs each ready process for one time slice.
 */
public final class TimeSliceScheduler {
    private record Process(String name, int remainingSlices) implements Job {
        @Override
        public String description() {
            return this.name();
        }
    }

    /** Processes eligible to run in the current round. */
    private final PriorityJobQueue<Process> ready;

    /** Processes waiting for another round of CPU time. */
    private final PriorityJobQueue<Process> nextRound;

    /** Number of time slices executed. */
    private int ticks;

    /** Creates an empty scheduler. */
    public TimeSliceScheduler() {
        this.ready = new PriorityJobQueue1L<>();
        this.nextRound = new PriorityJobQueue1L<>();
        this.ticks = 0;
    }

    /** Adds a new process to the current ready queue. */
    private void submit(String name, int slices, int priority) {
        assert slices > 0 : "Violation of: slices > 0";
        this.ready.enqueue(new Process(name, slices), priority);
    }

    /** Reports whether any process still needs CPU time. */
    private boolean hasWork() {
        return !this.ready.isEmpty() || !this.nextRound.isEmpty();
    }

    /** Runs the next eligible process for one time slice. */
    private String runOneSlice() {
        assert this.hasWork() : "Violation of: hasWork()";
        if (this.ready.isEmpty()) {
            this.ready.transferFrom(this.nextRound);
        }

        JobEntry<Process> dispatched = this.ready.dequeue();
        Process process = dispatched.job();
        this.ticks++;
        if (process.remainingSlices() > 1) {
            Process remaining = new Process(process.name(),
                    process.remainingSlices() - 1);
            this.nextRound.enqueue(remaining, dispatched.priority());
        }
        return "Tick " + this.ticks + ": " + process.name() + " (priority "
                + dispatched.priority() + ")";
    }

    /**
     * Demonstrates rescheduling and an urgent process arriving mid-run.
     *
     * @param args
     *            unused command-line arguments
     */
    public static void main(String[] args) {
        TimeSliceScheduler scheduler = new TimeSliceScheduler();
        scheduler.submit("Editor", 3, 2);
        scheduler.submit("Compiler", 2, 2);
        scheduler.submit("Backup", 2, 1);
        SimpleWriter out = new SimpleWriter1L();
        while (scheduler.hasWork()) {
            if (scheduler.ticks == 2) {
                out.println("Urgent interrupt arrived");
                scheduler.submit("Interrupt handler", 1, 5);
            }
            out.println(scheduler.runOneSlice());
        }
        out.println("All processes completed after " + scheduler.ticks
                + " time slices.");
        out.close();
    }
}