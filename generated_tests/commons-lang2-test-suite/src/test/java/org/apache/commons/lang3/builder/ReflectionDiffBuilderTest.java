package org.apache.commons.lang3.builder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ReflectionDiffBuilderTest {

    @Test
    public void testDiffWithNullObjects_ShouldReturnEmptyDiffResult() {
        final DiffResult result = new ReflectionDiffBuilder(null, null).build();
        assertTrue(result.getDifferences().isEmpty());
    }

    @Test
    public void testDiffWithSameObjectInstance_ShouldReturnEmptyDiffResult() {
        final SampleClass obj = new SampleClass("test", 100);
        final DiffResult result = new ReflectionDiffBuilder(obj, obj).build();
        assertTrue(result.getDifferences().isEmpty());
    }

    @Test
    public void testDiffWithEqualObjects_ShouldReturnEmptyDiffResult() {
        final SampleClass obj1 = new SampleClass("test", 100);
        final SampleClass obj2 = new SampleClass("test", 100);
        final DiffResult result = new ReflectionDiffBuilder(obj1, obj2).build();
        assertTrue(result.getDifferences().isEmpty());
    }

    @Test
    public void testDiffWithDifferentFieldValue_ShouldIncludeDifferenceInResult() {
        final SampleClass obj1 = new SampleClass("test1", 100);
        final SampleClass obj2 = new SampleClass("test2", 100);
        final DiffResult result = new ReflectionDiffBuilder(obj1, obj2).build();
        assertEquals(1, result.getDifferences().size());
        assertTrue(result.toString().contains("value"));
        assertEquals("test1", result.getDifferences().get("value").getLeft());
        assertEquals("test2", result.getDifferences().get("value").getRight());
    }

    @Test
    public void testDiffWithOneNullObject_ShouldShowNullDifference() {
        final SampleClass obj1 = new SampleClass("test", 100);
        final DiffResult result = new ReflectionDiffBuilder(obj1, null).build();
        assertTrue(result.toString().contains("right=null"));
    }

    @Test
    public void testDiffWithExcludedFieldUsingDiffExcludeAnnotation_ShouldNotIncludeInComparison() {
        final ClassWithExcludedField obj1 = new ClassWithExcludedField("visible", "hidden1");
        final ClassWithExcludedField obj2 = new ClassWithExcludedField("visible", "hidden2");
        final DiffResult result = new ReflectionDiffBuilder(obj1, obj2).build();
        assertEquals(1, result.getDifferences().size(), "Only 'normalField' should be compared");
        assertTrue(result.getDifferences().containsKey("normalField"));
        assertNull(result.getDifferences().get("sensitiveField"), "Excluded field should not appear in diff");
    }

    @Test
    public void testDiffWithStaticFields_ShouldIgnoreStaticFields() {
        final ClassWithStaticField obj1 = new ClassWithStaticField("a");
        final ClassWithStaticField obj2 = new ClassWithStaticField("a");
        // Modify static field
        ClassWithStaticField.staticField = "value1";
        obj1.instanceField = "modified";
        final DiffResult result = new ReflectionDiffBuilder(obj1, obj2).build();
        assertEquals(1, result.getDifferences().size());
        assertTrue(result.getDifferences().containsKey("instanceField"));
        assertEquals("modified", result.getDifferences().get("instanceField").getLeft());
        assertEquals("a", result.getDifferences().get("instanceField").getRight());
    }

    // Test classes used for testing

    private static class SampleClass {
        private String value;
        private int number;

        public SampleClass(final String value, final int number) {
            this.value = value;
            this.number = number;
        }
    }

    private static class ClassWithExcludedField {
        private String normalField;
        @DiffExclude
        private String sensitiveField;

        public ClassWithExcludedField(final String normalField, final String sensitiveField) {
            this.normalField = normalField;
            this.sensitiveField = sensitiveField;
        }
    }

    private static class ClassWithStaticField {
        private String instanceField;
        static String staticField = "default";

        public ClassWithStaticField(final String instanceField) {
            this.instanceField = instanceField;
        }
    }
}