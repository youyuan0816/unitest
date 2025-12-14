package org.apache.commons.lang3.builder;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

@TestInstance(Lifecycle.PER_CLASS)
public class DiffExcludeTest {

    /**
     * Test that DiffExclude is annotated with @Retention(RUNTIME).
     */
    @Test
    public void testDiffExclude_HasRetentionAnnotation_ExpectRuntimeRetention() {
        Retention retention = DiffExclude.class.getAnnotation(Retention.class);
        assertNotNull(retention);
        assertEquals(RetentionPolicy.RUNTIME, retention.value());
    }

    /**
     * Test that DiffExclude is annotated with @Target(ElementType.FIELD).
     */
    @Test
    public void testDiffExclude_HasTargetAnnotation_ExpectFieldTarget() {
        Target target = DiffExclude.class.getAnnotation(Target.class);
        assertNotNull(target);
        assertEquals(1, target.value().length);
        assertEquals(ElementType.FIELD, target.value()[0]);
    }

    /**
     * Test that the annotation can be applied to a field and is accessible via reflection.
     */
    @Test
    public void testDiffExclude_OnField_IsDetectedByReflection() throws Exception {
        class TestClass {
            @DiffExclude
            private String excludedField;
        }

        Field field = TestClass.class.getDeclaredField("excludedField");
        Annotation annotation = field.getAnnotation(DiffExclude.class);
        assertNotNull(annotation);
        assertTrue(annotation instanceof DiffExclude);
    }

    /**
     * Test that multiple fields can be annotated with @DiffExclude.
     */
    @Test
    public void testDiffExclude_MultipleFields_AnnotationAppliesToAll() throws Exception {
        class TestClass {
            @DiffExclude
            private String field1;
            @DiffExclude
            private int field2;
            @DiffExclude
            private Object field3;
        }

        Field[] fields = TestClass.class.getDeclaredFields();
        assertEquals(3, fields.length);

        for (Field field : fields) {
            assertNotNull(field.getAnnotation(DiffExclude.class),
                    "Field " + field.getName() + " should have @DiffExclude");
        }
    }

    /**
     * Test that a field without @DiffExclude does not have the annotation.
     */
    @Test
    public void testDiffExclude_FieldWithoutAnnotation_NoAnnotationPresent() throws Exception {
        class TestClass {
            private String normalField;
        }

        Field field = TestClass.class.getDeclaredField("normalField");
        DiffExclude annotation = field.getAnnotation(DiffExclude.class);
        assertNull(annotation, "Field should not have @DiffExclude annotation");
    }
}