package org.apache.commons.lang3.builder;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.builder.DiffBuilder.Builder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

@TestInstance(Lifecycle.PER_CLASS)
public class DiffBuilderTest {

    @Test
    public void testBuilder_HappyPath_ReturnsConfiguredDiffBuilder() {
        final String left = "left";
        final String right = "right";
        final ToStringStyle style = ToStringStyle.SHORT_PREFIX_STYLE;

        final Builder<String> builder = DiffBuilder.<String>builder()
                .setLeft(left)
                .setRight(right)
                .setStyle(style);

        final DiffBuilder<String> diffBuilder = builder.build();

        assertNotNull(diffBuilder);
        assertSame(left, diffBuilder.left);
        assertSame(right, diffBuilder.right);
        assertSame(style, diffBuilder.style);
        assertTrue(diffBuilder.testObjectsEquals);
    }

    @Test
    public void testBuilder_WithNullStyle_UsesDefaultStyle() {
        final Builder<String> builder = DiffBuilder.<String>builder()
                .setLeft("a")
                .setRight("b")
                .setStyle(null);

        final DiffBuilder<String> diffBuilder = builder.build();

        assertNotNull(diffBuilder);
        assertSame(ToStringStyle.DEFAULT_STYLE, diffBuilder.style);
    }

    @Test
    public void testBuilder_WithNullToStringFormat_UsesDefaultFormat() {
        final Builder<String> builder = DiffBuilder.<String>builder()
                .setLeft("a")
                .setRight("b")
                .setToStringFormat(null);

        final DiffBuilder<String> diffBuilder = builder.build();

        assertNotNull(diffBuilder);
        assertEquals(DiffBuilder.TO_STRING_FORMAT, diffBuilder.toStringFormat);
    }

    @Test
    public void testBuilder_SetTestObjectsEqualsFalse_AllowsAppendOnEqualObjects() {
        final String obj = "same";
        final Builder<String> builder = DiffBuilder.<String>builder()
                .setLeft(obj)
                .setRight(obj)
                .setTestObjectsEquals(false);

        final DiffBuilder<String> diffBuilder = builder.build();
        final DiffResult<String> result = diffBuilder.append("value", obj, obj).build();

        assertNotNull(result);
        assertFalse(result.iterator().hasNext()); // No diffs expected even if equal because append was called
    }

    @Test
    public void testBuild_WhenLeftAndRightAreSameObject_ReturnsEmptyDiffResult() {
        final String obj = "same";
        final DiffResult<String> result = DiffBuilder.<String>builder()
                .setLeft(obj)
                .setRight(obj)
                .build()
                .build();

        assertNotNull(result);
        assertFalse(result.iterator().hasNext());
    }

    @Test
    public void testBuild_WhenLeftAndRightAreEqual_ReturnsEmptyDiffResult() {
        final Integer left = Integer.valueOf(42);
        final Integer right = Integer.valueOf(42);
        final DiffResult<Integer> result = DiffBuilder.<Integer>builder()
                .setLeft(left)
                .setRight(right)
                .build()
                .build();

        assertNotNull(result);
        assertFalse(result.iterator().hasNext());
    }

    @Test
    public void testBuild_WhenLeftAndRightAreNotEqual_AppendsDiffs() {
        final Person left = new Person("Alice", 30, false);
        final Person right = new Person("Bob", 25, true);

        final DiffResult<Person> result = DiffBuilder.<Person>builder()
                .setLeft(left)
                .setRight(right)
                .build()
                .append("name", left.name, right.name)
                .append("age", left.age, right.age)
                .append("smoker", left.smoker, right.smoker)
                .build();

        assertNotNull(result);
        final List<Diff<?>> diffs = new ArrayList<>();
        result.iterator().forEachRemaining(diffs::add);
        assertEquals(3, diffs.size());
        assertEquals("name", diffs.get(0).getFieldName());
        assertEquals("age", diffs.get(1).getFieldName());
        assertEquals("smoker", diffs.get(2).getFieldName());
    }

    @Test
    public void testBuild_WithCustomToStringFormat_UsesProvidedFormatInToString() {
        final String left = "old";
        final String right = "new";
        final String format = "[%s -> %s]";
        final DiffResult<String> result = DiffBuilder.<String>builder()
                .setLeft(left)
                .setRight(right)
                .setToStringFormat(format)
                .build()
                .append("value", left, right)
                .build();

        final String toString = result.toString();
        assertTrue(toString.contains("[old -> new]"));
    }

    @Test
    public void testAppend_StringFields_DifferentValues_AddsDiff() {
        final DiffBuilder<String> builder = new DiffBuilder<>("a", "b", null, true, null);
        final DiffBuilder<String> resultBuilder = builder.append("value", "x", "y");

        assertNotNull(resultBuilder);
        final List<Diff<?>> diffs = (List<Diff<?>>) getFieldValue(resultBuilder, "diffs");
        assertEquals(1, diffs.size());
        assertEquals("value", diffs.get(0).getFieldName());
        assertEquals("x", diffs.get(0).getLeft());
        assertEquals("y", diffs.get(0).getRight());
    }

    @Test
    public void testAppend_StringFields_SameValues_DoesNotAddDiff() {
        final DiffBuilder<String> builder = new DiffBuilder<>("a", "b", null, true, null);
        final DiffBuilder<String> resultBuilder = builder.append("value", "x", "x");

        final List<Diff<?>> diffs = (List<Diff<?>>) getFieldValue(resultBuilder, "diffs");
        assertNull(diffs); // No list created yet
    }

    @Test
    public void testAppend_PrimitiveInt_DifferentValues_AddsDiff() {
        final DiffBuilder<Object> builder = new DiffBuilder<>(new Object(), new Object(), null, true, null);
        final DiffBuilder<Object> resultBuilder = builder.append("number", 1, 2);

        final List<Diff<?>> diffs = (List<Diff<?>>) getFieldValue(resultBuilder, "diffs");
        assertEquals(1, diffs.size());
        assertEquals("number", diffs.get(0).getFieldName());
        assertEquals(Integer.valueOf(1), diffs.get(0).getLeft());
        assertEquals(Integer.valueOf(2), diffs.get(0).getRight());
    }

    @Test
    public void testAppend_PrimitiveInt_SameValues_DoesNotAddDiff() {
        final DiffBuilder<Object> builder = new DiffBuilder<>(new Object(), new Object(), null, true, null);
        final DiffBuilder<Object> resultBuilder = builder.append("number", 5, 5);

        final List<Diff<?>> diffs = (List<Diff<?>>) getFieldValue(resultBuilder, "diffs");
        assertNull(diffs);
    }

    @Test
    public void testAppend_Array_DifferentContents_AddsDiff() {
        final int[] leftArray = {1, 2};
        final int[] rightArray = {1, 3};
        final DiffBuilder<int[]> builder = new DiffBuilder<>(leftArray, rightArray, null, true, null);
        final DiffBuilder<int[]> resultBuilder = builder.append("array", leftArray, rightArray);

        final List<Diff<?>> diffs = (List<Diff<?>>) getFieldValue(resultBuilder, "diffs");
        assertEquals(1, diffs.size());
        assertArrayEquals(leftArray, (int[]) diffs.get(0).getLeft());
        assertArrayEquals(rightArray, (int[]) diffs.get(0).getRight());
    }

    @Test
    public void testAppend_Array_SameReference_DoesNotAddDiff() {
        final int[] array = {1, 2};
        final DiffBuilder<int[]> builder = new DiffBuilder<>(array, array, null, true, null);
        final DiffBuilder<int[]> resultBuilder = builder.append("array", array, array);

        final List<Diff<?>> diffs = (List<Diff<?>>) getFieldValue(resultBuilder, "diffs");
        assertNull(diffs);
    }

    @Test
    public void testAppend_NullLeftAndNonNullRight_AddsDiff() {
        final DiffBuilder<String> builder = new DiffBuilder<>(null, "non-null", null, true, null);
        final DiffBuilder<String> resultBuilder = builder.append("field", null, "value");

        final List<Diff<?>> diffs = (List<Diff<?>>) getFieldValue(resultBuilder, "diffs");
        assertEquals(1, diffs.size());
        assertNull(diffs.get(0).getLeft());
        assertEquals("value", diffs.get(0).getRight());
    }

    @Test
    public void testAppend_NonNullLeftAndNullRight_AddsDiff() {
        final DiffBuilder<String> builder = new DiffBuilder<>("non-null", null, null, true, null);
        final DiffBuilder<String> resultBuilder = builder.append("field", "value", null);

        final List<Diff<?>> diffs = (List<Diff<?>>) getFieldValue(resultBuilder, "diffs");
        assertEquals(1, diffs.size());
        assertEquals("value", diffs.get(0).getLeft());
        assertNull(diffs.get(0).getRight());
    }

    @Test
    public void testAppend_BothNull_DoesNotAddDiff() {
        final DiffBuilder<String> builder = new DiffBuilder<>(null, null, null, true, null);
        final DiffBuilder<String> resultBuilder = builder.append("field", null, null);

        final List<Diff<?>> diffs = (List<Diff<?>>) getFieldValue(resultBuilder, "diffs");
        assertNull(diffs);
    }

    @Test
    public void testBuild_AfterAppendingMultipleTimes_ReturnsAllDiffs() {
        final Person left = new Person("Alice", 30, false);
        final Person right = new Person("Bob", 25, true);

        final DiffResult<Person> result = DiffBuilder.<Person>builder()
                .setLeft(left)
                .setRight(right)
                .build()
                .append("name", left.name, right.name)
                .append("age", left.age, right.age)
                .append("smoker", left.smoker, right.smoker)
                .build();

        final List<Diff<?>> diffs = new ArrayList<>();
        result.iterator().forEachRemaining(diffs::add);
        assertEquals(3, diffs.size());
        assertEquals("name", diffs.get(0).getFieldName());
        assertEquals("age", diffs.get(1).getFieldName());
        assertEquals("smoker", diffs.get(2).getFieldName());
    }

    @Test
    public void testBuilder_SetLeftNull_IsAllowed() {
        final Builder<String> builder = DiffBuilder.<String>builder().setLeft(null);
        final DiffBuilder<String> diffBuilder = builder.build();
        assertNull(diffBuilder.left);
    }

    @Test
    public void testBuilder_SetRightNull_IsAllowed() {
        final Builder<String> builder = DiffBuilder.<String>builder().setRight(null);
        final DiffBuilder<String> diffBuilder = builder.build();
        assertNull(diffBuilder.right);
    }

    private Object getFieldValue(final Object object, final String fieldName) {
        try {
            final java.lang.reflect.Field field = DiffBuilder.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.get(object);
        } catch (final Exception e) {
            fail("Unable to access field: " + fieldName, e);
            return null;
        }
    }

    // Supporting test class
    public static class Person {
        public String name;
        public int age;
        public boolean smoker;

        public Person(final String name, final int age, final boolean smoker) {
            this.name = name;
            this.age = age;
            this.smoker = smoker;
        }
    }
}