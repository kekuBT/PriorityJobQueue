import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;

import org.junit.Test;

import components.priorityjobqueue.Job;
import components.priorityjobqueue.JobEntry;
import components.priorityjobqueue.PriorityJobQueue;
import components.priorityjobqueue.PriorityJobQueue1L;

/**
 * Tests the kernel and Standard methods of PriorityJobQueue.
 */
public class PriorityJobQueueKernelTest {

    private record TestJob(String description) implements Job {
    }

    private static JobEntry<TestJob> entry(String name, int priority) {
        return new JobEntry<>(new TestJob(name), priority);
    }

    /** Builds an expected or actual queue from entries in insertion order. */
    @SafeVarargs
    private static PriorityJobQueue<TestJob> createFromArgs(
            JobEntry<TestJob>... entries) {
        PriorityJobQueue<TestJob> result = new PriorityJobQueue1L<>();
        for (JobEntry<TestJob> entry : entries) {
            result.enqueue(entry.job(), entry.priority());
        }
        return result;
    }

    @Test
    public void testConstructor() {
        PriorityJobQueue<TestJob> actual = new PriorityJobQueue1L<>();
        PriorityJobQueue<TestJob> expected = createFromArgs();
        assertEquals(expected, actual);
    }

    @Test
    public void testEnqueueIntoEmpty() {
        PriorityJobQueue<TestJob> actual = createFromArgs();
        PriorityJobQueue<TestJob> expected = createFromArgs(entry("A", 4));
        actual.enqueue(new TestJob("A"), 4);
        assertEquals(expected, actual);
    }

    @Test
    public void testEnqueueHighestPriority() {
        PriorityJobQueue<TestJob> actual = createFromArgs(entry("B", 2),
                entry("C", 1));
        PriorityJobQueue<TestJob> expected = createFromArgs(entry("A", 5),
                entry("B", 2), entry("C", 1));
        actual.enqueue(new TestJob("A"), 5);
        assertEquals(expected, actual);
        assertEquals(entry("A", 5), actual.peek());
    }

    @Test
    public void testEnqueueLowestPriority() {
        PriorityJobQueue<TestJob> actual = createFromArgs(entry("A", 5),
                entry("B", 3));
        PriorityJobQueue<TestJob> expected = createFromArgs(entry("A", 5),
                entry("B", 3), entry("C", 1));
        actual.enqueue(new TestJob("C"), 1);
        assertEquals(expected, actual);
    }

    @Test
    public void testEnqueueBetweenPriorities() {
        PriorityJobQueue<TestJob> actual = createFromArgs(entry("A", 5),
                entry("C", 1));
        PriorityJobQueue<TestJob> expected = createFromArgs(entry("A", 5),
                entry("B", 3), entry("C", 1));
        actual.enqueue(new TestJob("B"), 3);
        assertEquals(expected, actual);
    }

    @Test
    public void testEnqueueEqualPriorityAtEndOfGroup() {
        PriorityJobQueue<TestJob> actual = createFromArgs(entry("A", 3),
                entry("B", 3), entry("D", 1));
        PriorityJobQueue<TestJob> expected = createFromArgs(entry("A", 3),
                entry("B", 3), entry("C", 3), entry("D", 1));
        actual.enqueue(new TestJob("C"), 3);
        assertEquals(expected, actual);
        assertEquals(entry("A", 3), actual.dequeue());
        assertEquals(entry("B", 3), actual.dequeue());
        assertEquals(entry("C", 3), actual.dequeue());
        assertEquals(entry("D", 1), actual.dequeue());
    }

    @Test
    public void testEnqueueSameJobTwice() {
        TestJob same = new TestJob("A");
        PriorityJobQueue<TestJob> actual = createFromArgs();
        PriorityJobQueue<TestJob> expected = createFromArgs(entry("A", 4),
                entry("A", 1));
        actual.enqueue(same, 4);
        actual.enqueue(same, 1);
        assertEquals(expected, actual);
        assertEquals(2, actual.length());
    }

    @Test
    public void testDequeueSingleJob() {
        PriorityJobQueue<TestJob> actual = createFromArgs(entry("A", 2));
        PriorityJobQueue<TestJob> expected = createFromArgs();
        JobEntry<TestJob> removed = actual.dequeue();
        assertEquals(entry("A", 2), removed);
        assertEquals(expected, actual);
    }

    @Test
    public void testDequeueHighestPriority() {
        PriorityJobQueue<TestJob> actual = createFromArgs(entry("low", 1),
                entry("high", 5), entry("mid", 3));
        PriorityJobQueue<TestJob> expected = createFromArgs(entry("mid", 3),
                entry("low", 1));
        JobEntry<TestJob> removed = actual.dequeue();
        assertEquals(entry("high", 5), removed);
        assertEquals(expected, actual);
    }

    @Test
    public void testDequeuePreservesEqualPriorityOrder() {
        PriorityJobQueue<TestJob> actual = createFromArgs(entry("A", 3),
                entry("B", 3), entry("C", 3));
        PriorityJobQueue<TestJob> expected = createFromArgs(entry("B", 3),
                entry("C", 3));
        assertEquals(entry("A", 3), actual.dequeue());
        assertEquals(expected, actual);
    }

    @Test
    public void testLengthEmpty() {
        PriorityJobQueue<TestJob> actual = createFromArgs();
        PriorityJobQueue<TestJob> expected = createFromArgs();
        assertEquals(0, actual.length());
        assertEquals(expected, actual);
    }

    @Test
    public void testLengthNonemptyPreservesQueue() {
        PriorityJobQueue<TestJob> actual = createFromArgs(entry("A", 1),
                entry("B", 5), entry("C", 3));
        PriorityJobQueue<TestJob> expected = createFromArgs(entry("A", 1),
                entry("B", 5), entry("C", 3));
        assertEquals(3, actual.length());
        assertEquals(expected, actual);
    }

    @Test
    public void testNewInstanceFromNonemptyQueue() {
        PriorityJobQueue<TestJob> actual = createFromArgs(entry("A", 5));
        PriorityJobQueue<TestJob> expectedOriginal = createFromArgs(
                entry("A", 5));
        PriorityJobQueue<TestJob> fresh = actual.newInstance();
        assertNotSame(actual, fresh);
        assertEquals(actual.getClass(), fresh.getClass());
        assertEquals(createFromArgs(), fresh);
        assertEquals(expectedOriginal, actual);
    }

    @Test
    public void testClearEmpty() {
        PriorityJobQueue<TestJob> actual = createFromArgs();
        PriorityJobQueue<TestJob> expected = createFromArgs();
        actual.clear();
        assertEquals(expected, actual);
    }

    @Test
    public void testClearNonempty() {
        PriorityJobQueue<TestJob> actual = createFromArgs(entry("A", 2),
                entry("B", 4));
        PriorityJobQueue<TestJob> expected = createFromArgs();
        actual.clear();
        assertEquals(expected, actual);
        actual.enqueue(new TestJob("C"), 3);
        assertEquals(createFromArgs(entry("C", 3)), actual);
    }

    @Test
    public void testTransferFromNonemptyToEmpty() {
        PriorityJobQueue<TestJob> source = createFromArgs(entry("A", 3),
                entry("B", 1));
        PriorityJobQueue<TestJob> actual = createFromArgs();
        PriorityJobQueue<TestJob> expected = createFromArgs(entry("A", 3),
                entry("B", 1));
        actual.transferFrom(source);
        assertEquals(expected, actual);
        assertEquals(createFromArgs(), source);
    }

    @Test
    public void testTransferFromReplacesDestination() {
        PriorityJobQueue<TestJob> source = createFromArgs(entry("A", 5));
        PriorityJobQueue<TestJob> actual = createFromArgs(entry("old", 2));
        PriorityJobQueue<TestJob> expected = createFromArgs(entry("A", 5));
        actual.transferFrom(source);
        assertEquals(expected, actual);
        assertEquals(createFromArgs(), source);
    }

    @Test
    public void testTransferFromEmptySource() {
        PriorityJobQueue<TestJob> source = createFromArgs();
        PriorityJobQueue<TestJob> actual = createFromArgs(entry("old", 2));
        actual.transferFrom(source);
        assertEquals(createFromArgs(), actual);
        assertEquals(createFromArgs(), source);
    }
}
