package org.apache.commons.lang3.builder;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class DiffResultTest {

    private static final ToStringStyle STYLE = ToStringStyle.DEFAULT_STYLE;
    private static final String FORMAT = "%s differs from %s";

    // Mock Diff implementation for testing
    @SuppressWarnings("unchecked")
    private <T> List<Diff<T>> createDiffList(Diff<T>... diffs) {
        List<Diff<T>> list = new ArrayList<>();
        Collections.addAll(list, diffs);
        return list;
    }

    private static class SimpleDiff implements Diff<String> {
        private final String fieldName;
        private final String left;
        private final String right;

        SimpleDiff(final String fieldName, final String left, final String right) {
            this.fieldName = fieldName;
            this.left = left;
            this.right = right;
        }

        @Override
        public String getFieldName() {
            return fieldName;
        }

        @Override
        public String getLeft() {
            return left;
        }

        @Override
        public String getRight() {
            return right;
        }
    }

    @Test
    public void testConstructor_NullLhs_ThrowsNullPointerException() {
        final List<Diff<?>> diffList = Collections.emptyList();
        final NullPointerException thrown = assertThrows(NullPointerException.class,
                () -> new DiffResult<>(null, new Object(), diffList, STYLE, FORMAT));
        assertEquals("lhs", thrown.getMessage());
    }

    @Test
    public void testConstructor_NullRhs_ThrowsNullPointerException() {
        final List<Diff<?>> diffList = Collections.emptyList();
        final NullPointerException thrown = assertThrows(NullPointerException.class,
                () -> new DiffResult<>(new Object(), null, diffList, STYLE, FORMAT));
        assertEquals("rhs", thrown.getMessage());
    }

    @Test
    public void testConstructor_NullDiffList_ThrowsNullPointerException() {
        final NullPointerException thrown = assertThrows(NullPointerException.class,
                () -> new DiffResult<>(new Object(), new Object(), null, STYLE, FORMAT));
        assertEquals("diffList", thrown.getMessage());
    }

    @Test
    public void testConstructor_NullStyle_ThrowsNullPointerException() {
        final List<Diff<?>> diffList = Collections.emptyList();
        final NullPointerException thrown = assertThrows(NullPointerException.class,
                () -> new DiffResult<>(new Object(), new Object(), diffList, null, FORMAT));
        assertEquals("style", thrown.getMessage());
    }

    @Test
    public void testConstructor_NullToStringFormat_ThrowsNullPointerException() {
        final List<Diff<?>> diffList = Collections.emptyList();
        final NullPointerException thrown = assertThrows(NullPointerException.class,
                () -> new DiffResult<>(new Object(), new Object(), diffList, STYLE, null));
        assertEquals("toStringFormat", thrown.getMessage());
    }

    @Test
    public void testGetDiffs_ReturnsUnmodifiableList() {
        final List<Diff<String>> diffList = createDiffList(
                new SimpleDiff("name", "John", "Jane"));
        final DiffResult<String> result = new DiffResult<>("left", "right", diffList, STYLE, FORMAT);
        final List<Diff<?>> diffs = result.getDiffs();
        assertNotNull(diffs);
        assertThrows(UnsupportedOperationException.class, () -> diffs.add(null));
    }

    @Test
    public void testGetDiffs_EmptyList_ReturnsEmptyUnmodifiableList() {
        final List<Diff<String>> diffList = Collections.emptyList();
        final DiffResult<String> result = new DiffResult<>("left", "right", diffList, STYLE, FORMAT);
        final List<Diff<?>> diffs = result.getDiffs();
        assertNotNull(diffs);
        assertTrue(diffs.isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> diffs.add(null));
    }

    @Test
    public void testGetLeft_ReturnsLeftObject() {
        final String lhs = "left";
        final List<Diff<String>> diffList = Collections.emptyList();
        final DiffResult<String> result = new DiffResult<>(lhs, "right", diffList, STYLE, FORMAT);
        assertSame(lhs, result.getLeft());
    }

    @Test
    public void testGetRight_ReturnsRightObject() {
        final String rhs = "right";
        final List<Diff<String>> diffList = Collections.emptyList();
        final DiffResult<String> result = new DiffResult<>("left", rhs, diffList, STYLE, FORMAT);
        assertSame(rhs, result.getRight());
    }

    @Test
    public void testGetNumberOfDiffs_NoDifferences_ReturnsZero() {
        final List<Diff<String>> diffList = Collections.emptyList();
        final DiffResult<String> result = new DiffResult<>("left", "right", diffList, STYLE, FORMAT);
        assertEquals(0, result.getNumberOfDiffs());
    }

    @Test
    public void testGetNumberOfDiffs_WithDifferences_ReturnsCount() {
        final List<Diff<String>> diffList = createDiffList(
                new SimpleDiff("name", "John", "Jane"),
                new SimpleDiff("age", "25", "30"));
        final DiffResult<String> result = new DiffResult<>("left", "right", diffList, STYLE, FORMAT);
        assertEquals(2, result.getNumberOfDiffs());
    }

    @Test
    public void testGetToStringStyle_ReturnsStyle() {
        final DiffResult<String> result = new DiffResult<>("left", "right",
                Collections.emptyList(), STYLE, FORMAT);
        assertSame(STYLE, result.getToStringStyle());
    }

    @Test
    public void testIterator_HasNext_ReturnsTrueWhenNotEmpty() {
        final List<Diff<String>> diffList = createDiffList(new SimpleDiff("name", "a", "b"));
        final DiffResult<String> result = new DiffResult<>("left", "right", diffList, STYLE, FORMAT);
        final Iterator<Diff<?>> iterator = result.iterator();
        assertTrue(iterator.hasNext());
    }

    @Test
    public void testIterator_Next_ReturnsElement() {
        final SimpleDiff expectedDiff = new SimpleDiff("name", "John", "Jane");
        final List<Diff<String>> diffList = createDiffList(expectedDiff);
        final DiffResult<String> result = new DiffResult<>("left", "right", diffList, STYLE, FORMAT);
        final Iterator<Diff<?>> iterator = result.iterator();
        final Diff<?> actualDiff = iterator.next();
        assertSame(expectedDiff, actualDiff);
    }

    @Test
    public void testIterator_Remove_NotSupported() {
        final List<Diff<String>> diffList = createDiffList(new SimpleDiff("name", "a", "b"));
        final DiffResult<String> result = new DiffResult<>("left", "right", diffList, STYLE, FORMAT);
        final Iterator<Diff<?>> iterator = result.iterator();
        iterator.next();
        assertThrows(UnsupportedOperationException.class, iterator::remove);
    }

    @Test
    public void testToString_NoDifferences_ReturnsObjectsSameString() {
        final List<Diff<String>> diffList = Collections.emptyList();
        final DiffResult<String> result = new DiffResult<>("left", "right", diffList, STYLE, FORMAT);
        assertEquals(DiffResult.OBJECTS_SAME_STRING, result.toString());
    }

    @Test
    public void testToString_WithDifferences_ReturnsFormattedString() {
        final List<Diff<String>> diffList = createDiffList(
                new SimpleDiff("name", "John", "Jane"),
                new SimpleDiff("age", "25", "30"));
        final DiffResult<String> result = new DiffResult<>("left", "right", diffList, STYLE, FORMAT);
        final String toString = result.toString();
        assertTrue(toString.contains("name=John"));
        assertTrue(toString.contains("name=Jane"));
        assertTrue(toString.contains("age=25"));
        assertTrue(toString.contains("age=30"));
        assertTrue(toString.contains("differs from"));
    }

    @Test
    public void testToString_StyleParameter_NullStyle_ThrowsNullPointerException() {
        final DiffResult<String> result = new DiffResult<>("left", "right",
                Collections.emptyList(), STYLE, FORMAT);
        assertThrows(NullPointerException.class, () -> result.toString(null));
    }

    @Test
    public void testToString_StyleParameter_NoDifferences_ReturnsObjectsSameString() {
        final List<Diff<String>> diffList = Collections.emptyList();
        final DiffResult<String> result = new DiffResult<>("left", "right", diffList, STYLE, FORMAT);
        assertEquals(DiffResult.OBJECTS_SAME_STRING, result.toString(STYLE));
    }

    @Test
    public void testToString_StyleParameter_WithDifferences_ReturnsFormattedString() {
        final List<Diff<String>> diffList = createDiffList(
                new SimpleDiff("name", "John", "Jane"));
        final DiffResult<String> result = new DiffResult<>("left", "right", diffList, STYLE, FORMAT);
        final String toString = result.toString(STYLE);
        assertTrue(toString.contains("name=John"));
        assertTrue(toString.contains("name=Jane"));
        assertTrue(toString.contains("differs from"));
    }
}