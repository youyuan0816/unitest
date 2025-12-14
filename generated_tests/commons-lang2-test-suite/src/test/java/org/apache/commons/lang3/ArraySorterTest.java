package org.apache.commons.lang3;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.util.Arrays;
import java.util.Comparator;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ArraySorterTest {

    @Test
    public void testSort_byteArray_HappyPath_ReturnsSortedAscending() {
        byte[] array = {3, 1, 4, 1, 5};
        byte[] result = ArraySorter.sort(array);
        assertSame(array, result);
        assertArrayEquals(new byte[]{1, 1, 3, 4, 5}, array);
    }

    @Test
    public void testSort_byteArray_NullInput_ReturnsNull() {
        byte[] result = ArraySorter.sort((byte[]) null);
        assertNull(result);
    }

    @Test
    public void testSort_byteArray_EmptyArray_ReturnsEmptyArray() {
        byte[] array = {};
        byte[] result = ArraySorter.sort(array);
        assertSame(array, result);
        assertTrue(array.length == 0);
    }

    @Test
    public void testSort_charArray_HappyPath_ReturnsSortedAscending() {
        char[] array = {'d', 'a', 'c', 'b'};
        char[] result = ArraySorter.sort(array);
        assertSame(array, result);
        assertArrayEquals(new char[]{'a', 'b', 'c', 'd'}, array);
    }

    @Test
    public void testSort_charArray_NullInput_ReturnsNull() {
        char[] result = ArraySorter.sort((char[]) null);
        assertNull(result);
    }

    @Test
    public void testSort_charArray_EmptyArray_ReturnsEmptyArray() {
        char[] array = {};
        char[] result = ArraySorter.sort(array);
        assertSame(array, result);
        assertTrue(array.length == 0);
    }

    @Test
    public void testSort_doubleArray_HappyPath_ReturnsSortedAscending() {
        double[] array = {3.14, 1.41, 2.71, 1.73};
        double[] result = ArraySorter.sort(array);
        assertSame(array, result);
        assertArrayEquals(new double[]{1.41, 1.73, 2.71, 3.14}, array, 0.001);
    }

    @Test
    public void testSort_doubleArray_WithNaNAndInfinity_SortsCorrectly() {
        double[] array = {Double.NaN, Double.POSITIVE_INFINITY, 1.0, Double.NEGATIVE_INFINITY};
        double[] result = ArraySorter.sort(array);
        assertSame(array, result);
        // NaN is considered greater than any other value by Arrays.sort()
        assertArrayEquals(new double[]{Double.NEGATIVE_INFINITY, 1.0, Double.POSITIVE_INFINITY, Double.NaN}, array, 0.0);
    }

    @Test
    public void testSort_doubleArray_NullInput_ReturnsNull() {
        double[] result = ArraySorter.sort((double[]) null);
        assertNull(result);
    }

    @Test
    public void testSort_doubleArray_EmptyArray_ReturnsEmptyArray() {
        double[] array = {};
        double[] result = ArraySorter.sort(array);
        assertSame(array, result);
        assertTrue(array.length == 0);
    }

    @Test
    public void testSort_floatArray_HappyPath_ReturnsSortedAscending() {
        float[] array = {3.14f, 1.41f, 2.71f, 1.73f};
        float[] result = ArraySorter.sort(array);
        assertSame(array, result);
        assertArrayEquals(new float[]{1.41f, 1.73f, 2.71f, 3.14f}, array, 0.001f);
    }

    @Test
    public void testSort_floatArray_WithNaNAndInfinity_SortsCorrectly() {
        float[] array = {Float.NaN, Float.POSITIVE_INFINITY, 1.0f, Float.NEGATIVE_INFINITY};
        float[] result = ArraySorter.sort(array);
        assertSame(array, result);
        assertArrayEquals(new float[]{Float.NEGATIVE_INFINITY, 1.0f, Float.POSITIVE_INFINITY, Float.NaN}, array, 0.0f);
    }

    @Test
    public void testSort_floatArray_NullInput_ReturnsNull() {
        float[] result = ArraySorter.sort((float[]) null);
        assertNull(result);
    }

    @Test
    public void testSort_floatArray_EmptyArray_ReturnsEmptyArray() {
        float[] array = {};
        float[] result = ArraySorter.sort(array);
        assertSame(array, result);
        assertTrue(array.length == 0);
    }

    @Test
    public void testSort_intArray_HappyPath_ReturnsSortedAscending() {
        int[] array = {5, 2, 8, 1, 9};
        int[] result = ArraySorter.sort(array);
        assertSame(array, result);
        assertArrayEquals(new int[]{1, 2, 5, 8, 9}, array);
    }

    @Test
    public void testSort_intArray_NullInput_ReturnsNull() {
        int[] result = ArraySorter.sort((int[]) null);
        assertNull(result);
    }

    @Test
    public void testSort_intArray_EmptyArray_ReturnsEmptyArray() {
        int[] array = {};
        int[] result = ArraySorter.sort(array);
        assertSame(array, result);
        assertTrue(array.length == 0);
    }

    @Test
    public void testSort_longArray_HappyPath_ReturnsSortedAscending() {
        long[] array = {5L, 2L, 8L, 1L, 9L};
        long[] result = ArraySorter.sort(array);
        assertSame(array, result);
        assertArrayEquals(new long[]{1L, 2L, 5L, 8L, 9L}, array);
    }

    @Test
    public void testSort_longArray_NullInput_ReturnsNull() {
        long[] result = ArraySorter.sort((long[]) null);
        assertNull(result);
    }

    @Test
    public void testSort_longArray_EmptyArray_ReturnsEmptyArray() {
        long[] array = {};
        long[] result = ArraySorter.sort(array);
        assertSame(array, result);
        assertTrue(array.length == 0);
    }

    @Test
    public void testSort_shortArray_HappyPath_ReturnsSortedAscending() {
        short[] array = {5, 2, 8, 1, 9};
        short[] result = ArraySorter.sort(array);
        assertSame(array, result);
        assertArrayEquals(new short[]{1, 2, 5, 8, 9}, array);
    }

    @Test
    public void testSort_shortArray_NullInput_ReturnsNull() {
        short[] result = ArraySorter.sort((short[]) null);
        assertNull(result);
    }

    @Test
    public void testSort_shortArray_EmptyArray_ReturnsEmptyArray() {
        short[] array = {};
        short[] result = ArraySorter.sort(array);
        assertSame(array, result);
        assertTrue(array.length == 0);
    }

    @Test
    public void testSort_objectArray_HappyPath_ReturnsSortedAscending() {
        String[] array = {"banana", "apple", "cherry"};
        String[] result = ArraySorter.sort(array);
        assertSame(array, result);
        assertArrayEquals(new String[]{"apple", "banana", "cherry"}, array);
    }

    @Test
    public void testSort_objectArray_NullInput_ReturnsNull() {
        String[] result = ArraySorter.sort((String[]) null);
        assertNull(result);
    }

    @Test
    public void testSort_objectArray_EmptyArray_ReturnsEmptyArray() {
        String[] array = {};
        String[] result = ArraySorter.sort(array);
        assertSame(array, result);
        assertTrue(array.length == 0);
    }

    @Test
    public void testSort_objectArray_WithComparator_HappyPath_ReturnsSortedByComparator() {
        String[] array = {"cherry", "date", "apple", "banana"};
        Comparator<String> comparator = Comparator.comparing(String::length).thenComparing(Comparator.naturalOrder());
        String[] result = ArraySorter.sort(array, comparator);
        assertSame(array, result);
        assertArrayEquals(new String[]{"date", "apple", "banana", "cherry"}, array);
    }

    @Test
    public void testSort_objectArray_WithNullComparator_UsesNaturalOrdering() {
        Integer[] array = {3, 1, 4, 1, 5};
        Integer[] result = ArraySorter.sort(array, null);
        assertSame(array, result);
        assertArrayEquals(new Integer[]{1, 1, 3, 4, 5}, array);
    }

    @Test
    public void testSort_objectArray_NullArrayWithComparator_ReturnsNull() {
        String[] result = ArraySorter.sort((String[]) null, Comparator.naturalOrder());
        assertNull(result);
    }

    @Test
    public void testConstructor_IsDeprecatedAndConstructsInstance() {
        assertDoesNotThrow(() -> {
            @SuppressWarnings("deprecation")
            ArraySorter sorter = new ArraySorter();
            assertNotNull(sorter);
        });
    }
}