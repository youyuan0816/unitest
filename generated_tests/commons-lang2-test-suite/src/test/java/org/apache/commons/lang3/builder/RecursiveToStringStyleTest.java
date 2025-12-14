package org.apache.commons.lang3.builder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collection;

import org.apache.commons.lang3.reflect.FieldUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class RecursiveToStringStyleTest {

    /**
     * Test that the default constructor does not throw any exception and creates an instance.
     */
    @Test
    public void testConstructor_HappyPath_CreatesInstance() {
        final RecursiveToStringStyle style = new RecursiveToStringStyle();
        assertTrue(style instanceof RecursiveToStringStyle);
    }

    /**
     * Test that accept(Class) returns true by default for any class.
     */
    @Test
    public void testAccept_Class_NonPrimitiveClass_ReturnsTrue() {
        final RecursiveToStringStyle style = new RecursiveToStringStyle();
        assertTrue(style.accept(String.class));
    }

    /**
     * Test that appendDetail handles a custom object recursively when it's not a primitive wrapper or String.
     */
    @Test
    public void testAppendDetail_Object_NonPrimitiveType_AppendsRecursiveToString() {
        final RecursiveToStringStyle style = new RecursiveToStringStyle();
        final StringBuffer buffer = new StringBuffer();
        final Job job = new Job("Manager");
        style.appendDetail(buffer, "job", job);
        final String result = buffer.toString();
        assertEquals("Job@" + Integer.toHexString(System.identityHashCode(job)) +
                "[title=Manager]", result);
    }

    /**
     * Test that appendDetail does not recurse on String values but uses standard formatting.
     */
    @Test
    public void testAppendDetail_Object_StringValue_DoesNotRecurse() {
        final RecursiveToStringStyle style = new RecursiveToStringStyle();
        final StringBuffer buffer = new StringBuffer();
        style.appendDetail(buffer, "name", "Stephen");
        final String result = buffer.toString();
        assertEquals("Stephen", result);
    }

    /**
     * Test that appendDetail does not recurse on primitive wrapper types (e.g., Integer).
     */
    @Test
    public void testAppendDetail_Object_PrimitiveWrapper_DoesNotRecurse() {
        final RecursiveToStringStyle style = new RecursiveToStringStyle();
        final StringBuffer buffer = new StringBuffer();
        style.appendDetail(buffer, "age", Integer.valueOf(29));
        final String result = buffer.toString();
        assertEquals("29", result);
    }

    /**
     * Test that appendDetail with Collection appends class name, identity hash, and delegates to array.
     */
    @Test
    public void testAppendDetail_Collection_RecursivelyFormatsElements() {
        final RecursiveToStringStyle style = new RecursiveToStringStyle();
        final StringBuffer buffer = new StringBuffer();
        final Collection<Job> jobs = new ArrayList<>();
        jobs.add(new Job("Developer"));
        jobs.add(new Job("Tester"));

        // Use reflection to call protected method
        invokeAppendDetail(style, buffer, "jobs", jobs);

        final String result = buffer.toString();
        assertTrue(result.startsWith("Collection@" + Integer.toHexString(System.identityHashCode(jobs))));
        assertTrue(result.contains("Job@"));
        assertTrue(result.contains("title=Developer"));
        assertTrue(result.contains("title=Tester"));
    }

    /**
     * Helper method to invoke the protected appendDetail(Collection) via reflection.
     */
    private void invokeAppendDetail(final RecursiveToStringStyle style, final StringBuffer buffer,
                                   final String fieldName, final Collection<?> coll) {
        try {
            final var method = RecursiveToStringStyle.class.getDeclaredMethod(
                    "appendDetail", StringBuffer.class, String.class, Collection.class);
            method.setAccessible(true);
            method.invoke(style, buffer, fieldName, coll);
        } catch (final Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Inner class used for testing deep toString functionality.
     */
    public static class Job {
        private String title;

        public Job(final String title) {
            this.title = title;
        }

        // Manual getter for reflection-based ToStringBuilder
        public String getTitle() {
            return title;
        }
    }
}