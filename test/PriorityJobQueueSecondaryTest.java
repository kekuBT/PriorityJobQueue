import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import components.priorityjobqueue.Job;
import components.priorityjobqueue.JobEntry;
import components.priorityjobqueue.PriorityJobQueue;
import components.priorityjobqueue.PriorityJobQueue1L;

/** Tests interface and the Object common methods. */
public class PriorityJobQueueSecondaryTest {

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
    public void testIsEmptyOnEmptyQueue() {
        PriorityJobQueue<TestJob> actual = createFromArgs();
        PriorityJobQueue<TestJob> expected = createFromArgs();
        assertTrue(actual.isEmpty());
        assertEquals(expected, actual);
    }

    @Test
    public void testIsEmptyOnNonemptyQueue() {
        PriorityJobQueue<TestJob> actual = createFromArgs(entry("A", 3));
        PriorityJobQueue<TestJob> expected = createFromArgs(entry("A", 3));
        assertFalse(actual.isEmpty());
        assertEquals(expected, actual);
    }

    @Test
    public void testPeekSingleJobPreservesQueue() {
        PriorityJobQueue<TestJob> actual = createFromArgs(entry("A", 3));
        PriorityJobQueue<TestJob> expected = createFromArgs(entry("A", 3));
        assertEquals(entry("A", 3), actual.peek());
        assertEquals(expected, actual);
    }

    @Test
    public void testPeekHighestPriorityPreservesQueue() {
        PriorityJobQueue<TestJob> actual = createFromArgs(entry("low", 1),
                entry("high", 5), entry("mid", 3));
        PriorityJobQueue<TestJob> expected = createFromArgs(entry("low", 1),
                entry("high", 5), entry("mid", 3));
        assertEquals(entry("high", 5), actual.peek());
        assertEquals(expected, actual);
    }

    @Test
    public void testPeekEqualPrioritiesPreservesQueue() {
        PriorityJobQueue<TestJob> actual = createFromArgs(entry("A", 3),
                entry("B", 3));
        PriorityJobQueue<TestJob> expected = createFromArgs(entry("A", 3),
                entry("B", 3));
        assertEquals(entry("A", 3), actual.peek());
        assertEquals(expected, actual);
    }

    @Test
    public void testCountPriorityOnEmptyQueue() {
        PriorityJobQueue<TestJob> actual = createFromArgs();
        PriorityJobQueue<TestJob> expected = createFromArgs();
        assertEquals(0, actual.countPriority(5));
        assertEquals(expected, actual);
    }

    @Test
    public void testCountPriorityMissingPriority() {
        PriorityJobQueue<TestJob> actual = createFromArgs(entry("A", 1),
                entry("B", 5));
        PriorityJobQueue<TestJob> expected = createFromArgs(entry("A", 1),
                entry("B", 5));
        assertEquals(0, actual.countPriority(3));
        assertEquals(expected, actual);
    }

    @Test
    public void testCountPriorityMultipleMatchesPreservesQueue() {
        PriorityJobQueue<TestJob> actual = createFromArgs(entry("A", 3),
                entry("B", 5), entry("C", 3), entry("D", 1));
        PriorityJobQueue<TestJob> expected = createFromArgs(entry("A", 3),
                entry("B", 5), entry("C", 3), entry("D", 1));
        assertEquals(2, actual.countPriority(3));
        assertEquals(expected, actual);
    }

    @Test
    public void testEqualsSameValuePreservesQueues() {
        PriorityJobQueue<TestJob> actual = createFromArgs(entry("A", 2),
                entry("B", 5));
        PriorityJobQueue<TestJob> expected = createFromArgs(entry("A", 2),
                entry("B", 5));
        assertEquals(expected, actual);
        assertEquals(actual, expected);
        assertEquals(createFromArgs(entry("A", 2), entry("B", 5)), actual);
    }

    @Test
    public void testEqualsDifferentLengths() {
        PriorityJobQueue<TestJob> actual = createFromArgs(entry("A", 3));
        PriorityJobQueue<TestJob> other = createFromArgs(entry("A", 3),
                entry("B", 3));
        assertNotEquals(other, actual);
        assertEquals(createFromArgs(entry("A", 3)), actual);
        assertEquals(createFromArgs(entry("A", 3), entry("B", 3)), other);
    }

    @Test
    public void testEqualsDifferentPriority() {
        PriorityJobQueue<TestJob> actual = createFromArgs(entry("A", 3));
        PriorityJobQueue<TestJob> other = createFromArgs(entry("A", 5));
        assertNotEquals(other, actual);
        assertEquals(createFromArgs(entry("A", 3)), actual);
        assertEquals(createFromArgs(entry("A", 5)), other);
    }

    @Test
    public void testEqualsDifferentEqualPriorityOrder() {
        PriorityJobQueue<TestJob> actual = createFromArgs(entry("A", 3),
                entry("B", 3));
        PriorityJobQueue<TestJob> other = createFromArgs(entry("B", 3),
                entry("A", 3));
        assertNotEquals(other, actual);
        assertEquals(createFromArgs(entry("A", 3), entry("B", 3)), actual);
        assertEquals(createFromArgs(entry("B", 3), entry("A", 3)), other);
    }

    @Test
    public void testHashCodeForEqualQueues() {
        PriorityJobQueue<TestJob> actual = createFromArgs(entry("A", 5),
                entry("B", 2));
        PriorityJobQueue<TestJob> expected = createFromArgs(entry("A", 5),
                entry("B", 2));
        assertEquals(expected.hashCode(), actual.hashCode());
        assertEquals(expected, actual);
    }

    @Test
    public void testToStringEmptyPreservesQueue() {
        PriorityJobQueue<TestJob> actual = createFromArgs();
        PriorityJobQueue<TestJob> expected = createFromArgs();
        assertEquals("[]", actual.toString());
        assertEquals(expected, actual);
    }

    @Test
    public void testToStringNonemptyPreservesQueue() {
        PriorityJobQueue<TestJob> actual = createFromArgs(entry("A", 5),
                entry("B", 1));
        PriorityJobQueue<TestJob> expected = createFromArgs(entry("A", 5),
                entry("B", 1));
        String text = actual.toString();
        assertTrue(text.contains("A"));
        assertTrue(text.contains("B"));
        assertTrue(text.indexOf("A") < text.indexOf("B"));
        assertEquals(expected, actual);
    }

    @Test
    public void testJobEntryFieldsAndEquality() {
        JobEntry<TestJob> first = entry("A", 5);
        JobEntry<TestJob> same = entry("A", 5);
        JobEntry<TestJob> different = entry("A", 4);
        assertEquals(same, first);
        assertEquals(same.hashCode(), first.hashCode());
        assertNotEquals(different, first);
        assertEquals(new TestJob("A"), first.job());
        assertEquals(5, first.priority());
    }
}