package org.apache.commons.lang3.builder;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

@TestInstance(Lifecycle.PER_CLASS)
public class EqualsExcludeTest {

    /**
     * Test class with a field annotated with @EqualsExclude to verify annotation presence.
     */
    private static class TestClassWithAnnotatedField {
        @EqualsExclude
        private String excludedField;
    }

    /**
     * Test class with a field not annotated to verify absence of @EqualsExclude.
     */
    private static class TestClassWithoutAnnotatedField {
        private String normalField;
    }

    @Test
    public void testAnnotationTarget_FieldOnly_ExpectedTargetElementType() throws Exception {
        // Given: The EqualsExclude annotation type
        Class<EqualsExclude> annotationType = EqualsExclude.class;

        // When: Retrieve the @Target annotation from EqualsExclude
        Target target = annotationType.getAnnotation(Target.class);

        // Then: Ensure it is only applicable to fields
        assertTrue(target.value().length == 1, "Expected @EqualsExclude to target only one element type");
        assertTrue(target.value()[0] == ElementType.FIELD,
                "Expected @EqualsExclude to be applicable only to fields");
    }

    @Test
    public void testAnnotationRetention_RuntimeRetention_ExpectedRetentionPolicy() throws Exception {
        // Given: The EqualsExclude annotation type
        Class<EqualsExclude> annotationType = EqualsExclude.class;

        // When: Retrieve the @Retention annotation from EqualsExclude
        Retention retention = annotationType.getAnnotation(Retention.class);

        // Then: Ensure retention policy is RUNTIME
        assertNotNull(retention, "Expected @EqualsExclude to have @Retention annotation");
        assertEquals(RetentionPolicy.RUNTIME, retention.value(),
                "Expected @EqualsExclude to have RUNTIME retention");
    }

    @Test
    public void testFieldWithEqualsExcludeAnnotation_HasAnnotation_ExpectedAnnotationPresent() throws Exception {
        // Given: A class containing a field with @EqualsExclude
        Field field = TestClassWithAnnotatedField.class.getDeclaredField("excludedField");

        // When: Check if the annotation is present
        boolean hasAnnotation = field.isAnnotationPresent(EqualsExclude.class);
        Annotation annotation = field.getAnnotation(EqualsExclude.class);

        // Then: Confirm annotation is present and non-null
        assertTrue(hasAnnotation, "Expected field 'excludedField' to have @EqualsExclude annotation");
        assertNotNull(annotation, "Expected @EqualsExclude annotation instance to be non-null");
    }

    @Test
    public void testFieldWithoutEqualsExcludeAnnotation_NoAnnotation_ExpectedAnnotationAbsent() throws Exception {
        // Given: A class containing a field without @EqualsExclude
        Field field = TestClassWithoutAnnotatedField.class.getDeclaredField("normalField");

        // When: Check if the annotation is present
        boolean hasAnnotation = field.isAnnotationPresent(EqualsExclude.class);
        Annotation annotation = field.getAnnotation(EqualsExclude.class);

        // Then: Confirm annotation is absent and returns null
        assertFalse(hasAnnotation, "Expected field 'normalField' to not have @EqualsExclude annotation");
        assertNull(annotation, "Expected @EqualsExclude annotation instance to be null");
    }

    @Test
    public void testAnnotationIsRepeatableOrNot_NotRepeatable_ExpectedNoRepeatableAnnotation() throws Exception {
        // Given: The EqualsExclude annotation type
        Class<EqualsExclude> annotationType = EqualsExclude.class;

        // When: Check for @Repeatable annotation
        boolean isRepeatable = annotationType.isAnnotationPresent(java.lang.annotation.Repeatable.class);

        // Then: Confirm it is not marked as repeatable
        assertFalse(isRepeatable, "Expected @EqualsExclude to not be repeatable");
    }
}