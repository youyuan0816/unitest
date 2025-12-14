package org.apache.commons.lang3;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.annotation.Annotation;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Method;
import java.util.Arrays;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class AnnotationUtilsTest {

    @Retention(RetentionPolicy.RUNTIME)
    @Target({})
    private @interface TestAnnotation {
        String value() default "";
        int number() default 0;
        Class<?> clazz() default Void.class;
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target({})
    private @interface InheritedTestAnnotation {
        String value() default "";
    }

    @InheritedTestAnnotation(value = "inherited")
    private static class ParentClass {}

    private static class ChildClass extends ParentClass {}

    @Test
    public void testGetAnnotation_HappyPath_ReturnsExpectedAnnotation() {
        final Method method = getMethod("annotatedMethod");
        final TestAnnotation annotation = AnnotationUtils.getAnnotation(method, TestAnnotation.class);
        assertNotNull(annotation);
        assertEquals("test", annotation.value());
        assertEquals(42, annotation.number());
    }

    @Test
    public void testGetAnnotation_NullMethod_ReturnsNull() {
        final TestAnnotation annotation = AnnotationUtils.getAnnotation((Method) null, TestAnnotation.class);
        assertNull(annotation);
    }

    @Test
    public void testGetAnnotation_NullAnnotationClass_ThrowsNullPointerException() {
        final Method method = getMethod("annotatedMethod");
        assertThrows(NullPointerException.class, () -> AnnotationUtils.getAnnotation(method, (Class<TestAnnotation>) null));
    }

    @Test
    public void testGetAnnotation_NotPresent_ReturnsNull() {
        final Method method = getMethod("nonAnnotatedMethod");
        final TestAnnotation annotation = AnnotationUtils.getAnnotation(method, TestAnnotation.class);
        assertNull(annotation);
    }

    @Test
    public void testGetAnnotations_HappyPath_ReturnsAllAnnotations() {
        final Method method = getMethod("annotatedMethod");
        final Annotation[] annotations = AnnotationUtils.getAnnotations(method);
        assertNotNull(annotations);
        assertTrue(annotations.length >= 1);
        assertTrue(Arrays.stream(annotations).anyMatch(a -> a.annotationType() == TestAnnotation.class));
    }

    @Test
    public void testGetAnnotations_NullMethod_ReturnsEmptyArray() {
        final Annotation[] annotations = AnnotationUtils.getAnnotations((Method) null);
        assertNotNull(annotations);
        assertEquals(0, annotations.length);
    }

    @Test
    public void testIsValidAnnotationMemberType_HappyPath_PrimitiveTypesAreValid() {
        assertTrue(AnnotationUtils.isValidAnnotationMemberType(byte.class));
        assertTrue(AnnotationUtils.isValidAnnotationMemberType(short.class));
        assertTrue(AnnotationUtils.isValidAnnotationMemberType(int.class));
        assertTrue(AnnotationUtils.isValidAnnotationMemberType(long.class));
        assertTrue(AnnotationUtils.isValidAnnotationMemberType(float.class));
        assertTrue(AnnotationUtils.isValidAnnotationMemberType(double.class));
        assertTrue(AnnotationUtils.isValidAnnotationMemberType(boolean.class));
        assertTrue(AnnotationUtils.isValidAnnotationMemberType(char.class));
    }

    @Test
    public void testIsValidAnnotationMemberType_HappyPath_WrapperTypesAreValid() {
        assertTrue(AnnotationUtils.isValidAnnotationMemberType(Byte.class));
        assertTrue(AnnotationUtils.isValidAnnotationMemberType(Short.class));
        assertTrue(AnnotationUtils.isValidAnnotationMemberType(Integer.class));
        assertTrue(AnnotationUtils.isValidAnnotationMemberType(Long.class));
        assertTrue(AnnotationUtils.isValidAnnotationMemberType(Float.class));
        assertTrue(AnnotationUtils.isValidAnnotationMemberType(Double.class));
        assertTrue(AnnotationUtils.isValidAnnotationMemberType(Boolean.class));
        assertTrue(AnnotationUtils.isValidAnnotationMemberType(Character.class));
    }

    @Test
    public void testIsValidAnnotationMemberType_HappyPath_StringAndClassAreValid() {
        assertTrue(AnnotationUtils.isValidAnnotationMemberType(String.class));
        assertTrue(AnnotationUtils.isValidAnnotationMemberType(Class.class));
    }

    @Test
    public void testIsValidAnnotationMemberType_HappyPath_AnnotationTypeIsValid() {
        assertTrue(AnnotationUtils.isValidAnnotationMemberType(TestAnnotation.class));
    }

    @Test
    public void testIsValidAnnotationMemberType_HappyPath_ArrayOfValidTypesAreValid() {
        assertTrue(AnnotationUtils.isValidAnnotationMemberType(byte[].class));
        assertTrue(AnnotationUtils.isValidAnnotationMemberType(short[].class));
        assertTrue(AnnotationUtils.isValidAnnotationMemberType(int[].class));
        assertTrue(AnnotationUtils.isValidAnnotationMemberType(long[].class));
        assertTrue(AnnotationUtils.isValidAnnotationMemberType(float[].class));
        assertTrue(AnnotationUtils.isValidAnnotationMemberType(double[].class));
        assertTrue(AnnotationUtils.isValidAnnotationMemberType(boolean[].class));
        assertTrue(AnnotationUtils.isValidAnnotationMemberType(char[].class));
        assertTrue(AnnotationUtils.isValidAnnotationMemberType(String[].class));
        assertTrue(AnnotationUtils.isValidAnnotationMemberType(Class[].class));
        assertTrue(AnnotationUtils.isValidAnnotationMemberType(TestAnnotation[].class));
    }

    @Test
    public void testIsValidAnnotationMemberType_NegativeCase_InvalidTypesReturnFalse() {
        assertFalse(AnnotationUtils.isValidAnnotationMemberType(void.class));
        assertFalse(AnnotationUtils.isValidAnnotationMemberType(Void.class));
        assertFalse(AnnotationUtils.isValidAnnotationMemberType(Object.class));
        assertFalse(AnnotationUtils.isValidAnnotationMemberType(new Object().getClass()));
    }

    @Test
    public void testIsValidAnnotationMemberType_NullInput_ReturnsFalse() {
        assertFalse(AnnotationUtils.isValidAnnotationMemberType(null));
    }

    @Test
    public void testHashCode_HappyPath_CalculatesConsistentHashCode() {
        final TestAnnotation ann1 = createProxy(TestAnnotation.class, "value", "test", "number", 42);
        final TestAnnotation ann2 = createProxy(TestAnnotation.class, "value", "test", "number", 42);
        assertEquals(AnnotationUtils.hashCode(ann1), AnnotationUtils.hashCode(ann2));
    }

    @Test
    public void testHashCode_NullAnnotation_ReturnsZero() {
        assertEquals(0, AnnotationUtils.hashCode(null));
    }

    @Test
    public void testToString_HappyPath_ReturnsNonEmptyString() {
        final TestAnnotation annotation = createProxy(TestAnnotation.class, "value", "test");
        final String str = AnnotationUtils.toString(annotation);
        assertNotNull(str);
        assertFalse(str.isEmpty());
    }

    @Test
    public void testToString_NullAnnotation_ReturnsNull() {
        assertNull(AnnotationUtils.toString(null));
    }

    @Test
    public void testEquals_HappyPath_SameAnnotationInstance_ReturnsTrue() {
        final TestAnnotation ann = createProxy(TestAnnotation.class, "value", "test");
        assertTrue(AnnotationUtils.equals(ann, ann));
    }

    @Test
    public void testEquals_HappyPath_EquivalentProxies_ReturnTrue() {
        final TestAnnotation ann1 = createProxy(TestAnnotation.class, "value", "test", "number", 1);
        final TestAnnotation ann2 = createProxy(TestAnnotation.class, "value", "test", "number", 1);
        assertTrue(AnnotationUtils.equals(ann1, ann2));
    }

    @Test
    public void testEquals_NegativeCase_DifferentValues_ReturnFalse() {
        final TestAnnotation ann1 = createProxy(TestAnnotation.class, "value", "test1");
        final TestAnnotation ann2 = createProxy(TestAnnotation.class, "value", "test2");
        assertFalse(AnnotationUtils.equals(ann1, ann2));
    }

    @Test
    public void testEquals_NullLeft_ReturnsFalse() {
        final TestAnnotation ann = createProxy(TestAnnotation.class);
        assertFalse(AnnotationUtils.equals(null, ann));
    }

    @Test
    public void testEquals_NullRight_ReturnsFalse() {
        final TestAnnotation ann = createProxy(TestAnnotation.class);
        assertFalse(AnnotationUtils.equals(ann, null));
    }

    @Test
    public void testEquals_BothNull_ReturnsTrue() {
        assertTrue(AnnotationUtils.equals(null, null));
    }

    @Test
    public void testCloneIfPossible_HappyPath_ClonesArray() {
        final TestAnnotation[] array = new TestAnnotation[] {
            createProxy(TestAnnotation.class, "value", "first"),
            createProxy(TestAnnotation.class, "value", "second")
        };
        final Object clone = AnnotationUtils.cloneIfPossible(array);
        assertNotNull(clone);
        assertNotSame(array, clone);
        assertArrayEquals(array, (Object[]) clone);
    }

    @Test
    public void testCloneIfPossible_NullInput_ReturnsNull() {
        assertNull(AnnotationUtils.cloneIfPossible(null));
    }

    @Test
    public void testCloneIfPossible_NonCloneable_ReturnsNull() {
        final String str = "not cloneable";
        assertNull(AnnotationUtils.cloneIfPossible(str));
    }

    @Test
    public void testGetInheritedAnnotation_HappyPath_InheritedAnnotationFound() {
        final InheritedTestAnnotation ann = AnnotationUtils.getInheritedAnnotation(
            ChildClass.class, InheritedTestAnnotation.class);
        assertNotNull(ann);
        assertEquals("inherited", ann.value());
    }

    @Test
    public void testGetInheritedAnnotation_NotInherited_ReturnsNull() {
        final TestAnnotation ann = AnnotationUtils.getInheritedAnnotation(
            ChildClass.class, TestAnnotation.class);
        assertNull(ann);
    }

    @Test
    public void testGetInheritedAnnotation_NullClass_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class,
            () -> AnnotationUtils.getInheritedAnnotation(null, InheritedTestAnnotation.class));
    }

    @Test
    public void testGetInheritedAnnotation_NullAnnotationClass_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class,
            () -> AnnotationUtils.getInheritedAnnotation(ChildClass.class, (Class<InheritedTestAnnotation>) null));
    }

    // Utility to retrieve a method from this test class by name
    private Method getMethod(final String name) {
        try {
            return getClass().getDeclaredMethod(name);
        } catch (final NoSuchMethodException e) {
            throw new AssertionError("Method not found: " + name, e);
        }
    }

    // Simulate an annotation proxy with specified values
    @SuppressWarnings("unchecked")
    private <T extends Annotation> T createProxy(final Class<T> annotationType, final Object... keyValuePairs) {
        if (keyValuePairs.length % 2 != 0) {
            throw new IllegalArgumentException("Key-value pairs must be even in number");
        }
        return (T) java.lang.reflect.Proxy.newProxyInstance(
            getClass().getClassLoader(),
            new Class<?>[]{annotationType},
            (proxy, method, args) -> {
                final String methodName = method.getName();
                for (int i = 0; i < keyValuePairs.length; i += 2) {
                    if (methodName.equals(keyValuePairs[i])) {
                        return keyValuePairs[i + 1];
                    }
                }
                // Default to method's default value if available
                return method.getDefaultValue();
            });
    }

    @TestAnnotation(value = "test", number = 42)
    private void annotatedMethod() {}

    private void nonAnnotatedMethod() {}
}