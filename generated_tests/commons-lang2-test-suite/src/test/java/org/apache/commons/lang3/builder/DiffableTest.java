package org.apache.commons.lang3.builder;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class DiffableTest {

    /**
     * A concrete implementation of Diffable for testing purposes.
     */
    private static class TestDiffable implements Diffable<TestDiffable> {
        private final String value;

        TestDiffable(final String value) {
            this.value = value;
        }

        @Override
        public DiffResult<TestDiffable> diff(final TestDiffable obj) {
            if (obj == null) {
                throw new NullPointerException("Cannot diff against null");
            }
            final DiffBuilder<TestDiffable> builder = new DiffBuilder<>(this, obj);
            if (!equals(obj)) {
                builder.append("value", this.value, obj.value);
            }
            return builder.build();
        }

        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null || getClass() != obj.getClass()) {
                return false;
            }
            final TestDiffable that = (TestDiffable) obj;
            return value != null ? value.equals(that.value) : that.value == null;
        }

        @Override
        public int hashCode() {
            return value != null ? value.hashCode() : 0;
        }
    }

    /**
     * Test diff method when comparing equal objects.
     * Expected: The DiffResult should have no differences and be consistent with equals.
     */
    @Test
    void testDiff_HappyPath_EqualObjects_NoDifferences() {
        final TestDiffable obj1 = new TestDiffable("same");
        final TestDiffable obj2 = new TestDiffable("same");
        final DiffResult<TestDiffable> result = obj1.diff(obj2);
        assertTrue(result.getDiffs().isEmpty(), "No differences expected for equal objects");
        assertEquals("", result.toString(), "String representation should be empty for no differences");
    }

    /**
     * Test diff method when comparing unequal objects.
     * Expected: The DiffResult should contain the detected differences.
     */
    @Test
    void testDiff_HappyPath_UnequalObjects_ContainsDifferences() {
        final TestDiffable obj1 = new TestDiffable("first");
        final TestDiffable obj2 = new TestDiffable("second");
        final DiffResult<TestDiffable> result = obj1.diff(obj2);
        assertFalse(result.getDiffs().isEmpty(), "Differences should be present for unequal objects");
        assertEquals(1, result.getDiffs().size(), "One difference should be reported");
        assertTrue(result.toString().contains("value"), "Difference description should mention 'value'");
    }

    /**
     * Test diff method when the other object is null.
     * Expected: NullPointerException should be thrown as per contract.
     */
    @Test
    void testDiff_ExceptionCase_NullObject_ThrowsNullPointerException() {
        final TestDiffable obj1 = new TestDiffable("test");
        final NullPointerException exception = assertThrows(
            NullPointerException.class,
            () -> obj1.diff(null),
            "diff(null) should throw NullPointerException"
        );
        assertNotNull(exception.getMessage());
    }

    /**
     * Test consistency between equals and diff methods.
     * If two objects are equal, then diff result must be empty (consistent with equals).
     */
    @Test
    void testDiff_ConsistencyWithEquals_EqualImpliesEmptyDiff() {
        final TestDiffable obj1 = new TestDiffable("value");
        final TestDiffable obj2 = new TestDiffable("value");
        assertTrue(obj1.equals(obj2), "Objects should be equal");
        final DiffResult<TestDiffable> diffResult = obj1.diff(obj2);
        assertTrue(diffResult.getDiffs().isEmpty(), "diff result should be empty when objects are equal");
    }

    /**
     * Test consistency between equals and diff methods for unequal objects.
     * If two objects are not equal, then diff result may contain differences.
     */
    @Test
    void testDiff_ConsistencyWithEquals_UnequalImpliesNonEmptyDiffPossibility() {
        final TestDiffable obj1 = new TestDiffable("a");
        final TestDiffable obj2 = new TestDiffable("b");
        assertFalse(obj1.equals(obj2), "Objects should not be equal");
        final DiffResult<TestDiffable> diffResult = obj1.diff(obj2);
        assertFalse(diffResult.getDiffs().isEmpty(), "diff result should reflect differences");
    }
}