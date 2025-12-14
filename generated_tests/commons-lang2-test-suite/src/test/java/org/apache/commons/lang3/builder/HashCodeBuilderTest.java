package org.apache.commons.lang3.builder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class HashCodeBuilderTest {

    @Test
    public void testReflectionHashCode_ObjectWithNullFields_ReturnsConsistentHashCode() {
        final TestObject obj = new TestObject();
        obj.str = null;
        obj.num = 0;
        obj.list = null;

        final int hashCode1 = HashCodeBuilder.reflectionHashCode(obj);
        final int hashCode2 = HashCodeBuilder.reflectionHashCode(obj);

        assertEquals(hashCode1, hashCode2);
    }

    @Test
    public void testReflectionHashCode_DifferentObjectsWithSameFieldValues_HaveEqualHashCodes() {
        final TestObject obj1 = new TestObject();
        obj1.str = "test";
        obj1.num = 42;
        obj1.list = new ArrayList<>();

        final TestObject obj2 = new TestObject();
        obj2.str = "test";
        obj2.num = 42;
        obj2.list = new ArrayList<>();

        final int hash1 = HashCodeBuilder.reflectionHashCode(obj1);
        final int hash2 = HashCodeBuilder.reflectionHashCode(obj2);

        assertEquals(hash1, hash2);
    }

    @Test
    public void testReflectionHashCode_DifferentFieldValues_HaveDifferentHashCodes() {
        final TestObject obj1 = new TestObject();
        obj1.str = "test1";
        obj1.num = 1;

        final TestObject obj2 = new TestObject();
        obj2.str = "test2";
        obj2.num = 2;

        final int hash1 = HashCodeBuilder.reflectionHashCode(obj1);
        final int hash2 = HashCodeBuilder.reflectionHashCode(obj2);

        assertNotEquals(hash1, hash2);
    }

    @Test
    public void testReflectionHashCode_WhenExcludedFieldIsDifferent_HashCodesAreEqual() {
        final ExcludedFieldObject obj1 = new ExcludedFieldObject();
        obj1.normalField = "same";
        obj1.excludedField = "different1";

        final ExcludedFieldObject obj2 = new ExcludedFieldObject();
        obj2.normalField = "same";
        obj2.excludedField = "different2";

        final int hash1 = HashCodeBuilder.reflectionHashCode(obj1);
        final int hash2 = HashCodeBuilder.reflectionHashCode(obj2);

        assertEquals(hash1, hash2);
    }

    @Test
    public void testReflectionHashCode_IncludeSuperClassFields_ConsidersInheritedFields() {
        final SubClassObject obj1 = new SubClassObject();
        obj1.baseValue = 100;
        obj1.subValue = "sub";

        final SubClassObject obj2 = new SubClassObject();
        obj2.baseValue = 100;
        obj2.subValue = "sub";

        final int hash1 = HashCodeBuilder.reflectionHashCode(obj1, true);
        final int hash2 = HashCodeBuilder.reflectionHashCode(obj2, true);

        assertEquals(hash1, hash2);
    }

    @Test
    public void testReflectionHashCode_DoNotIncludeSuperClassFields_IgnoresInheritedFields() {
        final SubClassObject obj1 = new SubClassObject();
        obj1.baseValue = 100;
        obj1.subValue = "unique";

        final SubClassObject obj2 = new SubClassObject();
        obj2.baseValue = 999; // different but ignored
        obj2.subValue = "unique";

        final int hash1 = HashCodeBuilder.reflectionHashCode(obj1, false);
        final int hash2 = HashCodeBuilder.reflectionHashCode(obj2, false);

        assertEquals(hash1, hash2);
    }

    @Test
    public void testReflectionHashCode_ArrayFields_HandlesArrayContentProperly() {
        final ArrayHolder obj1 = new ArrayHolder();
        obj1.data = new int[]{1, 2, 3};

        final ArrayHolder obj2 = new ArrayHolder();
        obj2.data = new int[]{1, 2, 3};

        final ArrayHolder obj3 = new ArrayHolder();
        obj3.data = new int[]{3, 2, 1};

        final int hash1 = HashCodeBuilder.reflectionHashCode(obj1);
        final int hash2 = HashCodeBuilder.reflectionHashCode(obj2);
        final int hash3 = HashCodeBuilder.reflectionHashCode(obj3);

        assertEquals(hash1, hash2);
        assertNotEquals(hash1, hash3);
    }

    @Test
    public void testReflectionHashCode_NullObject_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> {
            HashCodeBuilder.reflectionHashCode((Object) null);
        });
    }

    @Test
    public void testReflectionHashCode_CustomExcludeFieldNames_IgnoresSpecifiedFields() {
        final TestObject obj1 = new TestObject();
        obj1.str = "common";
        obj1.num = 10;
        obj1.list = new ArrayList<>();
        obj1.list.add("same");

        final TestObject obj2 = new TestObject();
        obj2.str = "common";
        obj2.num = 20; // will be excluded
        obj2.list = new ArrayList<>();
        obj2.list.add("same");

        final int hash1 = HashCodeBuilder.reflectionHashCode(obj1, "num");
        final int hash2 = HashCodeBuilder.reflectionHashCode(obj2, "num");

        assertEquals(hash1, hash2);
    }

    @Test
    public void testReflectionHashCode_BooleanPrimitiveAndObject_AreHandledCorrectly() {
        final BooleanFields obj1 = new BooleanFields();
        obj1.primitiveBool = true;
        obj1.objectBool = Boolean.FALSE;

        final BooleanFields obj2 = new BooleanFields();
        obj2.primitiveBool = true;
        obj2.objectBool = Boolean.FALSE;

        final int hash1 = HashCodeBuilder.reflectionHashCode(obj1);
        final int hash2 = HashCodeBuilder.reflectionHashCode(obj2);

        assertEquals(hash1, hash2);
    }

    @Test
    public void testReflectionHashCode_MutableObjectAfterChange_HashCodeChanges() {
        final TestObject obj = new TestObject();
        obj.str = "initial";
        final int initialHash = HashCodeBuilder.reflectionHashCode(obj);

        obj.str = "modified";
        final int modifiedHash = HashCodeBuilder.reflectionHashCode(obj);

        assertNotEquals(initialHash, modifiedHash);
    }

    @Test
    public void testReflectionHashCode_TransientField_IsIncludedUnlessExcluded() {
        final TransientFieldObject obj1 = new TransientFieldObject();
        obj1.value = "normal";
        obj1.transientValue = "transient";

        final TransientFieldObject obj2 = new TransientFieldObject();
        obj2.value = "normal";
        obj2.transientValue = "different";

        final int hash1 = HashCodeBuilder.reflectionHashCode(obj1);
        final int hash2 = HashCodeBuilder.reflectionHashCode(obj2);

        assertNotEquals(hash1, hash2);
    }

    // === Test Classes ===

    private static class TestObject {
        private String str;
        private int num;
        private List<String> list;
    }

    private static class ExcludedFieldObject {
        private String normalField;
        @HashCodeExclude
        private String excludedField;
    }

    private static class BaseClassObject {
        private int baseValue;
    }

    private static class SubClassObject extends BaseClassObject {
        private String subValue;
    }

    private static class ArrayHolder {
        private int[] data;
    }

    private static class BooleanFields {
        private boolean primitiveBool;
        private Boolean objectBool;
    }

    private static class TransientFieldObject {
        private String value;
        private transient String transientValue;
    }
}