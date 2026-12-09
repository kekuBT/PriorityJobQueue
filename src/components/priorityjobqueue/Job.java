package components.priorityjobqueue;

/**
 * A job that can be placed in a priority job queue.
 */
public interface Job {

    /**
     * Reports a description of this job.
     *
     * @return the job description
     */
    String description();
}