package org.apache.commons.lang3.builder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Comparator;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class CompareToBuilderTest {

    /**
     * Test for append(Object, Object) with equal objects.
     * Expected: comparison result is 0.
     */
    @Test
    public void testAppend_ObjectEqual_HasZeroComparison() {
        final String str1 = "test";
        final int result = new CompareToBuilder().append(str1, str1).toComparison();
        assertEquals(0, result);
    }

    /**
     * Test for append(Object, Object) with non-equal objects where left < right.
     * Expected: comparison result is negative.
     */
    @Test
    public void testAppend_ObjectLeftLessThanRight_HasNegativeComparison() {
        final String str1 = "a";
        final String str2 = "b";
        final int result = new CompareToBuilder().append(str1, str2).toComparison();
        assertTrue(result < 0);
    }

    /**
     * Test for append(Object, Object) with non-equal objects where left > right.
     * Expected: comparison result is positive.
     */
    @Test
    public void testAppend_ObjectLeftGreaterThanRight_HasPositiveComparison() {
        final String str1 = "b";
        final String str2 = "a";
        final int result = new CompareToBuilder().append(str1, str2).toComparison();
        assertTrue(result > 0);
    }

    /**
     * Test for append(Object, Object) with one null and one non-null object.
     * Expected: comparison result is negative when first is null, positive when second is null.
     */
    @Test
    public void testAppend_ObjectWithNullValues_HandlesNullCorrectly() {
        final String str = "test";
        final int result1 = new CompareToBuilder().append(null, str).toComparison();
        final int result2 = new CompareToBuilder().append(str, null).toComparison();
        assertTrue(result1 < 0);
        assertTrue(result2 > 0);
    }

    /**
     * Test for append(int, int) with equal values.
     * Expected: comparison result is 0.
     */
    @Test
    public void testAppend_PrimitiveIntEqual_HasZeroComparison() {
        final int val = 5;
        final int result = new CompareToBuilder().append(val, val).toComparison();
        assertEquals(0, result);
    }

    /**
     * Test for append(int, int) with left < right.
     * Expected: comparison result is negative.
     */
    @Test
    public void testAppend_PrimitiveIntLeftLessThanRight_HasNegativeComparison() {
        final int left = 3;
        final int right = 5;
        final int result = new CompareToBuilder().append(left, right).toComparison();
        assertTrue(result < 0);
    }

    /**
     * Test for append(int, int) with left > right.
     * Expected: comparison result is positive.
     */
    @Test
    public void testAppend_PrimitiveIntLeftGreaterThanRight_HasPositiveComparison() {
        final int left = 7;
        final int right = 4;
        final int result = new CompareToBuilder().append(left, right).toComparison();
        assertTrue(result > 0);
    }

    /**
     * Test for append(boolean, boolean) with equal values.
     * Expected: comparison result is 0.
     */
    @Test
    public void testAppend_PrimitiveBooleanEqual_HasZeroComparison() {
        final boolean val = true;
        final int result = new CompareToBuilder().append(val, val).toComparison();
        assertEquals(0, result);
    }

    /**
     * Test for append(boolean, boolean) with false vs true.
     * Expected: comparison result is negative (false < true).
     */
    @Test
    public void testAppend_PrimitiveBooleanFalseVsTrue_HasNegativeComparison() {
        final int result = new CompareToBuilder().append(false, true).toComparison();
        assertTrue(result < 0);
    }

    /**
     * Test for append(boolean, boolean) with true vs false.
     * Expected: comparison result is positive (true > false).
     */
    @Test
    public void testAppend_PrimitiveBooleanTrueVsFalse_HasPositiveComparison() {
        final int result = new CompareToBuilder().append(true, false).toComparison();
        assertTrue(result > 0);
    }

    /**
     * Test for appendSuper(int) with zero value.
     * Expected: does not affect the comparison if subsequent fields are equal.
     */
    @Test
    public void testAppendSuper_ZeroDoesNotOverrideSubsequentComparison() {
        final int superResult = 0;
        final int result = new CompareToBuilder()
                .appendSuper(superResult)
                .append("a", "b")
                .toComparison();
        assertTrue(result < 0);
    }

    /**
     * Test for appendSuper(int) with non-zero value.
     * Expected: immediately returns the super result without considering further fields.
     */
    @Test
    public void testAppendSuper_NonZeroStopsFurtherComparison() {
        final int superResult = -1;
        final int result = new CompareToBuilder()
                .appendSuper(superResult)
                .append("b", "a") // This should be ignored
                .toComparison();
        assertEquals(-1, result);
    }

    /**
     * Test for reflectionCompare(Object, Object) with two nulls.
     * Expected: returns 0 (equal).
     */
    @Test
    public void testReflectionCompare_BothNull_ReturnsZero() {
        final int result = CompareToBuilder.reflectionCompare(null, null);
        assertEquals(0, result);
    }

    /**
     * Test for reflectionCompare(Object, Object) with one null.
     * Expected: throws NullPointerException.
     */
    @Test
    public void testReflectionCompare_OneNull_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> CompareToBuilder.reflectionCompare("test", null));
        assertThrows(NullPointerException.class, () -> CompareToBuilder.reflectionCompare(null, "test"));
    }

    /**
     * Test for reflectionCompare(Object, Object) with incompatible types.
     * Expected: throws ClassCastException.
     */
    @Test
    public void testReflectionCompare_IncompatibleTypes_ThrowsClassCastException() {
        assertThrows(ClassCastException.class, () -> CompareToBuilder.reflectionCompare(new Object(), "test"));
    }

    /**
     * Test for reflectionCompare(Object, Object) with equal objects of same class.
     * Expected: returns 0.
     */
    @Test
    public void testReflectionCompare_EqualObjects_ReturnsZero() {
        final TestObject obj1 = new TestObject("same", 10);
        final TestObject obj2 = new TestObject("same", 10);
        final int result = CompareToBuilder.reflectionCompare(obj1, obj2);
        assertEquals(0, result);
    }

    /**
     * Test for reflectionCompare(Object, Object) with different field values.
     * Expected: returns non-zero based on field comparison.
     */
    @Test
    public void testReflectionCompare_DifferentFieldValues_ReturnsNonZero() {
        final TestObject obj1 = new TestObject("a", 10);
        final TestObject obj2 = new TestObject("b", 10);
        final int result = CompareToBuilder.reflectionCompare(obj1, obj2);
        assertTrue(result < 0); // "a" < "b"
    }

    /**
     * Test for reflectionCompare(Object, Object, boolean) with transient fields included.
     * Expected: transient field affects comparison when compareTransients is true.
     */
    @Test
    public void testReflectionCompare_WithTransientsIncluded_TakesTransientIntoAccount() {
        final TestObjectWithTransient obj1 = new TestObjectWithTransient("test", 10, "transientA");
        final TestObjectWithTransient obj2 = new TestObjectWithTransient("test", 10, "transientB");
        final int result = CompareToBuilder.reflectionCompare(obj1, obj2, true);
        assertNotEquals(0, result); // Should differ due to transient field
    }

    /**
     * Test for reflectionCompare(Object, Object, boolean) with transient fields excluded.
     * Expected: transient field does not affect comparison.
     */
    @Test
    public void testReflectionCompare_WithTransientsExcluded_IgnoresTransientField() {
        final TestObjectWithTransient obj1 = new TestObjectWithTransient("test", 10, "transientA");
        final TestObjectWithTransient obj2 = new TestObjectWithTransient("test", 10, "transientB");
        final int result = CompareToBuilder.reflectionCompare(obj1, obj2, false);
        assertEquals(0, result); // Transient ignored, others equal
    }

    /**
     * Test that CompareToBuilder handles inheritance correctly via reflectionCompare.
     * Parent class fields should be compared.
     */
    @Test
    public void testReflectionCompare_WithInheritance_ComparesSuperclassFields() {
        final ChildObject child1 = new ChildObject("parent", 100);
        final ChildObject child2 = new ChildObject("zebra", 100);
        final int result = CompareToBuilder.reflectionCompare(child1, child2);
        assertTrue(result < 0); // "parent" < "zebra"
    }

    // Supporting test classes

    private static class TestObject {
        private String name;
        private int value;

        TestObject(final String name, final int value) {
            this.name = name;
            this.value = value;
        }
    }

    private static class TestObjectWithTransient {
        private String name;
        private int value;
        private transient String trans;

        TestObjectWithTransient(final String name, final int value, final String trans) {
            this.name = name;
            this.value = value;
            this.trans = trans;
        }
    }

    private static class ParentObject {
        private String parentName;

        ParentObject(final String parentName) {
            this.parentName = parentName;
        }
    }

    private static class ChildObject extends ParentObject {
        private int value;

        ChildObject(final String parentName, final int value) {
            super(parentName);
            this.value = value;
        }
    }
}