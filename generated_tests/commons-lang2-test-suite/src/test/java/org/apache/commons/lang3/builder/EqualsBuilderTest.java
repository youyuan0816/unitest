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

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

@TestInstance(Lifecycle.PER_CLASS)
public class EqualsBuilderTest {

    @Test
    public void testReflectionEquals_ObjectNullNull_ReturnsTrue() {
        assertTrue(EqualsBuilder.reflectionEquals(null, null));
    }

    @Test
    public void testReflectionEquals_ObjectNonNullNull_ReturnsFalse() {
        final Object obj = new Object();
        assertFalse(EqualsBuilder.reflectionEquals(obj, null));
    }

    @Test
    public void testReflectionEquals_ObjectNullNonNull_ReturnsFalse() {
        final Object obj = new Object();
        assertFalse(EqualsBuilder.reflectionEquals(null, obj));
    }

    @Test
    public void testReflectionEquals_ObjectSameInstance_ReturnsTrue() {
        final Object obj = new Object();
        assertTrue(EqualsBuilder.reflectionEquals(obj, obj));
    }

    @Test
    public void testReflectionEquals_StringEqualValues_ReturnsTrue() {
        final String str1 = "test";
        final String str2 = "test";
        assertTrue(EqualsBuilder.reflectionEquals(str1, str2));
    }

    @Test
    public void testReflectionEquals_StringDifferentValues_ReturnsFalse() {
        final String str1 = "test1";
        final String str2 = "test2";
        assertFalse(EqualsBuilder.reflectionEquals(str1, str2));
    }

    @Test
    public void testReflectionEquals_IntegerEqualValues_ReturnsTrue() {
        final Integer i1 = 42;
        final Integer i2 = 42;
        assertTrue(EqualsBuilder.reflectionEquals(i1, i2));
    }

    @Test
    public void testReflectionEquals_IntegerDifferentValues_ReturnsFalse() {
        final Integer i1 = 42;
        final Integer i2 = 43;
        assertFalse(EqualsBuilder.reflectionEquals(i1, i2));
    }

    @Test
    public void testReflectionEquals_ArraysEqual_ReturnsTrue() {
        final int[] array1 = {1, 2, 3};
        final int[] array2 = {1, 2, 3};
        assertTrue(EqualsBuilder.reflectionEquals(array1, array2));
    }

    @Test
    public void testReflectionEquals_ArraysDifferentLength_ReturnsFalse() {
        final int[] array1 = {1, 2};
        final int[] array2 = {1, 2, 3};
        assertFalse(EqualsBuilder.reflectionEquals(array1, array2));
    }

    @Test
    public void testReflectionEquals_ArraysDifferentElements_ReturnsFalse() {
        final int[] array1 = {1, 2, 3};
        final int[] array2 = {1, 2, 4};
        assertFalse(EqualsBuilder.reflectionEquals(array1, array2));
    }

    @Test
    public void testReflectionEquals_NestedArraysEqual_ReturnsTrue() {
        final int[][] nested1 = {{1, 2}, {3, 4}};
        final int[][] nested2 = {{1, 2}, {3, 4}};
        assertTrue(EqualsBuilder.reflectionEquals(nested1, nested2));
    }

    @Test
    public void testReflectionEquals_NestedArraysDifferent_ReturnsFalse() {
        final int[][] nested1 = {{1, 2}, {3, 4}};
        final int[][] nested2 = {{1, 2}, {3, 5}};
        assertFalse(EqualsBuilder.reflectionEquals(nested1, nested2));
    }

    @Test
    public void testReflectionEquals_WithExcludeField_SingleExcludedField_IgnoresThatField() {
        final TestClassWithFields obj1 = new TestClassWithFields("a", "b");
        final TestClassWithFields obj2 = new TestClassWithFields("a", "c");
        assertTrue(EqualsBuilder.reflectionEquals(obj1, obj2, "field2"));
    }

    @Test
    public void testReflectionEquals_WithExcludeField_MultipleExcludedFields_IgnoresAllExcluded() {
        final TestClassWithFields obj1 = new TestClassWithFields("x", "y");
        final TestClassWithFields obj2 = new TestClassWithFields("p", "q");
        assertTrue(EqualsBuilder.reflectionEquals(obj1, obj2, "field1", "field2"));
    }

    @Test
    public void testReflectionEquals_WithExcludeField_NoExcludedFields_ConsidersAllFields() {
        final TestClassWithFields obj1 = new TestClassWithFields("a", "b");
        final TestClassWithFields obj2 = new TestClassWithFields("a", "c");
        assertFalse(EqualsBuilder.reflectionEquals(obj1, obj2));
    }

    @Test
    public void testReflectionEquals_WithEqualsExcludeAnnotation_ExcludedByAnnotation_IgnoresAnnotatedField() {
        final TestClassWithAnnotation obj1 = new TestClassWithAnnotation("a", "b");
        final TestClassWithAnnotation obj2 = new TestClassWithAnnotation("a", "c");
        assertTrue(EqualsBuilder.reflectionEquals(obj1, obj2));
    }

    @Test
    public void testReflectionEquals_WithEqualsExcludeAnnotationAndExplicit_ExcludesBothWays() {
        final TestClassWithAnnotationAndExplicit obj1 = new TestClassWithAnnotationAndExplicit("a", "b", "c");
        final TestClassWithAnnotationAndExplicit obj2 = new TestClassWithAnnotationAndExplicit("a", "x", "y");
        assertTrue(EqualsBuilder.reflectionEquals(obj1, obj2, "field2"));
    }

    @Test
    public void testReflectionEquals_WithTransientField_IncludesTransientByDefault_ReturnsFalseIfDiffers() {
        final TestClassWithTransient obj1 = new TestClassWithTransient("a", "b");
        final TestClassWithTransient obj2 = new TestClassWithTransient("a", "c");
        assertFalse(EqualsBuilder.reflectionEquals(obj1, obj2));
    }

    @Test
    public void testReflectionEquals_WithTransientField_ExcludeTransient_TrueIgnoresTransient() {
        final TestClassWithTransient obj1 = new TestClassWithTransient("a", "b");
        final TestClassWithTransient obj2 = new TestClassWithTransient("a", "c");
        assertTrue(EqualsBuilder.reflectionEquals(obj1, obj2, true));
    }

    @Test
    public void testReflectionEquals_WithStaticField_ExcludeStatic_TrueIgnoresStatic() {
        TestClassWithStatic.fieldStatic = "value1";
        final TestClassWithStatic obj1 = new TestClassWithStatic("a");
        TestClassWithStatic.fieldStatic = "value2";
        final TestClassWithStatic obj2 = new TestClassWithStatic("a");
        assertTrue(EqualsBuilder.reflectionEquals(obj1, obj2, true));
    }

    @Test
    public void testReflectionEquals_WithStaticField_ExcludeStatic_FalseConsidersStatic_ReturnsFalse() {
        TestClassWithStatic.fieldStatic = "value1";
        final TestClassWithStatic obj1 = new TestClassWithStatic("a");
        TestClassWithStatic.fieldStatic = "value2";
        final TestClassWithStatic obj2 = new TestClassWithStatic("a");
        assertFalse(EqualsBuilder.reflectionEquals(obj1, obj2, false));
    }

    @Test
    public void testReflectionEquals_ComplexObjectHierarchyEqual_ReturnsTrue() {
        final ComplexTestClass obj1 = new ComplexTestClass("name", 42, new Nested("x"));
        final ComplexTestClass obj2 = new ComplexTestClass("name", 42, new Nested("x"));
        assertTrue(EqualsBuilder.reflectionEquals(obj1, obj2));
    }

    @Test
    public void testReflectionEquals_ComplexObjectHierarchyDifferent_ReturnsFalse() {
        final ComplexTestClass obj1 = new ComplexTestClass("name", 42, new Nested("x"));
        final ComplexTestClass obj2 = new ComplexTestClass("name", 43, new Nested("x"));
        assertFalse(EqualsBuilder.reflectionEquals(obj1, obj2));
    }

    @Test
    public void testReflectionEquals_CollectionEqual_ReturnsTrue() {
        final List<String> list1 = new ArrayList<>();
        list1.add("a");
        list1.add("b");

        final List<String> list2 = new ArrayList<>();
        list2.add("a");
        list2.add("b");

        assertTrue(EqualsBuilder.reflectionEquals(list1, list2));
    }

    @Test
    public void testReflectionEquals_CollectionDifferentOrder_ReturnsFalse() {
        final List<String> list1 = new ArrayList<>();
        list1.add("a");
        list1.add("b");

        final List<String> list2 = new ArrayList<>();
        list2.add("b");
        list2.add("a");

        assertFalse(EqualsBuilder.reflectionEquals(list1, list2));
    }

    // Test classes used in the tests below

    private static class TestClassWithFields {
        private String field1;
        private String field2;

        public TestClassWithFields(final String field1, final String field2) {
            this.field1 = field1;
            this.field2 = field2;
        }
    }

    private static class TestClassWithAnnotation {
        private String field1;
        @EqualsExclude
        private String field2;

        public TestClassWithAnnotation(final String field1, final String field2) {
            this.field1 = field1;
            this.field2 = field2;
        }
    }

    private static class TestClassWithAnnotationAndExplicit {
        @EqualsExclude
        private String field1;
        private String field2;
        private String field3;

        public TestClassWithAnnotationAndExplicit(final String field1, final String field2, final String field3) {
            this.field1 = field1;
            this.field2 = field2;
            this.field3 = field3;
        }
    }

    private static class TestClassWithTransient {
        private String field1;
        private transient String field2;

        public TestClassWithTransient(final String field1, final String field2) {
            this.field1 = field1;
            this.field2 = field2;
        }
    }

    private static class TestClassWithStatic {
        private String instanceField;
        static String fieldStatic;

        public TestClassWithStatic(final String instanceField) {
            this.instanceField = instanceField;
        }
    }

    private static class Nested {
        private String value;

        public Nested(final String value) {
            this.value = value;
        }
    }

    private static class ComplexTestClass {
        private String name;
        private int number;
        private Nested nested;

        public ComplexTestClass(final String name, final int number, final Nested nested) {
            this.name = name;
            this.number = number;
            this.nested = nested;
        }
    }
}