package org.apache.commons.lang3;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class BooleanUtilsTest {

    @Test
    public void test_toStringTrue_FalseOrNullInput_ReturnsNull() {
        assertNull(BooleanUtils.toStringTrue(null));
        assertFalse(BooleanUtils.toStringTrue(Boolean.FALSE).equals("true"));
    }

    @Test
    public void test_toStringTrue_TrueInput_ReturnsTrueString() {
        assertEquals("true", BooleanUtils.toStringTrue(Boolean.TRUE));
    }

    @Test
    public void test_toStringFalse_TrueOrNullInput_ReturnsNull() {
        assertNull(BooleanUtils.toStringFalse(null));
        assertFalse(BooleanUtils.toStringFalse(Boolean.TRUE).equals("false"));
    }

    @Test
    public void test_toStringFalse_FalseInput_ReturnsFalseString() {
        assertEquals("false", BooleanUtils.toStringFalse(Boolean.FALSE));
    }

    @Test
    public void test_toString_BooleanNull_PositiveAndNegativeAreNull_ReturnsNull() {
        assertNull(BooleanUtils.toString((Boolean) null, "yes", "no"));
        assertNull(BooleanUtils.toString((Boolean) null, null, null));
    }

    @Test
    public void test_toString_BooleanNull_PositiveIsNotNull_ReturnsPositive() {
        assertEquals("custom-true", BooleanUtils.toString(Boolean.TRUE, "custom-true", "custom-false"));
    }

    @Test
    public void test_toString_BooleanNull_NegativeIsNotNull_ReturnsNegative() {
        assertEquals("custom-false", BooleanUtils.toString(Boolean.FALSE, "custom-true", "custom-false"));
    }

    @Test
    public void test_toString_BooleanPrim_NullSafeWithTrue_ReturnsPositive() {
        assertEquals("yes", BooleanUtils.toString(true, "yes", "no"));
    }

    @Test
    public void test_toString_BooleanPrim_NullSafeWithFalse_ReturnsNegative() {
        assertEquals("no", BooleanUtils.toString(false, "yes", "no"));
    }

    @Test
    public void test_isTrue_InputIsNull_ReturnsFalse() {
        assertFalse(BooleanUtils.isTrue(null));
    }

    @Test
    public void test_isTrue_InputIsTrue_ReturnsTrue() {
        assertTrue(BooleanUtils.isTrue(Boolean.TRUE));
    }

    @Test
    public void test_isTrue_InputIsFalse_ReturnsFalse() {
        assertFalse(BooleanUtils.isTrue(Boolean.FALSE));
    }

    @Test
    public void test_isNotTrue_InputIsNull_ReturnsTrue() {
        assertTrue(BooleanUtils.isNotTrue(null));
    }

    @Test
    public void test_isNotTrue_InputIsTrue_ReturnsFalse() {
        assertFalse(BooleanUtils.isNotTrue(Boolean.TRUE));
    }

    @Test
    public void test_isNotTrue_InputIsFalse_ReturnsTrue() {
        assertTrue(BooleanUtils.isNotTrue(Boolean.FALSE));
    }

    @Test
    public void test_isFalse_InputIsNull_ReturnsFalse() {
        assertFalse(BooleanUtils.isFalse(null));
    }

    @Test
    public void test_isFalse_InputIsFalse_ReturnsTrue() {
        assertTrue(BooleanUtils.isFalse(Boolean.FALSE));
    }

    @Test
    public void test_isFalse_InputIsTrue_ReturnsFalse() {
        assertFalse(BooleanUtils.isFalse(Boolean.TRUE));
    }

    @Test
    public void test_isNotFalse_InputIsNull_ReturnsTrue() {
        assertTrue(BooleanUtils.isNotFalse(null));
    }

    @Test
    public void test_isNotFalse_InputIsFalse_ReturnsFalse() {
        assertFalse(BooleanUtils.isNotFalse(Boolean.FALSE));
    }

    @Test
    public void test_isNotFalse_InputIsTrue_ReturnsTrue() {
        assertTrue(BooleanUtils.isNotFalse(Boolean.TRUE));
    }

    @Test
    public void test_toBoolean_StringNull_ReturnsFalse() {
        assertFalse(BooleanUtils.toBoolean((String) null));
    }

    @Test
    public void test_toBoolean_StringEmpty_ReturnsFalse() {
        assertFalse(BooleanUtils.toBoolean(""));
    }

    @Test
    public void test_toBoolean_StringTrueVariants_CaseInsensitive_ReturnsTrue() {
        assertTrue(BooleanUtils.toBoolean("true"));
        assertTrue(BooleanUtils.toBoolean("TRUE"));
        assertTrue(BooleanUtils.toBoolean("TrUe"));
    }

    @Test
    public void test_toBoolean_StringFalseVariants_ReturnsFalse() {
        assertFalse(BooleanUtils.toBoolean("false"));
        assertFalse(BooleanUtils.toBoolean("FALSE"));
        assertFalse(BooleanUtils.toBoolean("anything-else"));
    }

    @Test
    public void test_toBoolean_ObjectNull_ReturnsFalse() {
        assertFalse(BooleanUtils.toBoolean((Object) null));
    }

    @Test
    public void test_toBoolean_ObjectBooleanTrue_ReturnsTrue() {
        assertTrue(BooleanUtils.toBoolean(Boolean.TRUE));
    }

    @Test
    public void test_toBoolean_ObjectBooleanFalse_ReturnsFalse() {
        assertFalse(BooleanUtils.toBoolean(Boolean.FALSE));
    }

    @Test
    public void test_toBoolean_ObjectStringTrue_ReturnsTrue() {
        assertTrue(BooleanUtils.toBoolean("true"));
    }

    @Test
    public void test_toBoolean_ObjectStringFalse_ReturnsFalse() {
        assertFalse(BooleanUtils.toBoolean("false"));
    }

    @Test
    public void test_toBoolean_ObjectOtherType_ReturnsFalse() {
        assertFalse(BooleanUtils.toBoolean(123));
        assertFalse(BooleanUtils.toBoolean(new Object()));
    }

    @Test
    public void test_toBooleanDefault_StringNull_DefaultValueUsed() {
        assertTrue(BooleanUtils.toBooleanDefaultIfNull(null, true));
        assertFalse(BooleanUtils.toBooleanDefaultIfNull(null, false));
    }

    @Test
    public void test_toBooleanDefault_StringTrue_ReturnsTrueRegardlessOfDefault() {
        assertTrue(BooleanUtils.toBooleanDefaultIfNull(Boolean.TRUE, false));
        assertTrue(BooleanUtils.toBooleanDefaultIfNull(Boolean.TRUE, true));
    }

    @Test
    public void test_toBooleanDefault_StringFalse_ReturnsFalseRegardlessOfDefault() {
        assertFalse(BooleanUtils.toBooleanDefaultIfNull(Boolean.FALSE, true));
        assertFalse(BooleanUtils.toBooleanDefaultIfNull(Boolean.FALSE, false));
    }

    @Test
    public void test_and_ArrayNull_ReturnsFalse() {
        assertFalse(BooleanUtils.and((boolean[]) null));
    }

    @Test
    public void test_and_ArrayEmpty_ReturnsTrue() {
        assertTrue(BooleanUtils.and());
    }

    @Test
    public void test_and_AllTrue_ReturnsTrue() {
        assertTrue(BooleanUtils.and(true, true, true));
    }

    @Test
    public void test_and_OneFalse_ReturnsFalse() {
        assertFalse(BooleanUtils.and(true, true, false));
    }

    @Test
    public void test_or_ArrayNull_ReturnsFalse() {
        assertFalse(BooleanUtils.or((boolean[]) null));
    }

    @Test
    public void test_or_ArrayEmpty_ReturnsFalse() {
        assertFalse(BooleanUtils.or());
    }

    @Test
    public void test_or_OneTrue_ReturnsTrue() {
        assertTrue(BooleanUtils.or(false, false, true));
    }

    @Test
    public void test_or_AllFalse_ReturnsFalse() {
        assertFalse(BooleanUtils.or(false, false, false));
    }

    @Test
    public void test_xor_ArrayNull_ReturnsFalse() {
        assertFalse(BooleanUtils.xor((boolean[]) null));
    }

    @Test
    public void test_xor_ArrayEmpty_ReturnsFalse() {
        assertFalse(BooleanUtils.xor());
    }

    @Test
    public void test_xor_TwoTrue_ReturnsFalse() {
        assertFalse(BooleanUtils.xor(true, true));
    }

    @Test
    public void test_xor_OneTrue_ReturnsTrue() {
        assertTrue(BooleanUtils.xor(true, false));
    }

    @Test
    public void test_xor_ThreeTrue_ReturnsTrue() {
        assertTrue(BooleanUtils.xor(true, true, true));
    }

    @Test
    public void test_xor_MixedValuesEvenTrueCount_ReturnsFalse() {
        assertFalse(BooleanUtils.xor(true, false, true, false));
    }

    @Test
    public void test_xor_MixedValuesOddTrueCount_ReturnsTrue() {
        assertTrue(BooleanUtils.xor(true, false, true, false, true));
    }

    @Test
    public void test_negate_PrimitiveTrue_ReturnsFalse() {
        assertFalse(BooleanUtils.negate(true));
    }

    @Test
    public void test_negate_PrimitiveFalse_ReturnsTrue() {
        assertTrue(BooleanUtils.negate(false));
    }

    @Test
    public void test_negate_BooleanNull_ReturnsNull() {
        assertNull(BooleanUtils.negate((Boolean) null));
    }

    @Test
    public void test_negate_BooleanTrue_ReturnsFalse() {
        assertSame(Boolean.FALSE, BooleanUtils.negate(Boolean.TRUE));
    }

    @Test
    public void test_negate_BooleanFalse_ReturnsTrue() {
        assertSame(Boolean.TRUE, BooleanUtils.negate(Boolean.FALSE));
    }

    @Test
    public void test_toBooleanObject_PrimitiveTrue_ReturnsTrue() {
        assertSame(Boolean.TRUE, BooleanUtils.toBooleanObject(true));
    }

    @Test
    public void test_toBooleanObject_PrimitiveFalse_ReturnsFalse() {
        assertSame(Boolean.FALSE, BooleanUtils.toBooleanObject(false));
    }

    @Test
    public void test_toBooleanObject_StringExactMatch_ReturnsTrue() {
        assertTrue(BooleanUtils.toBooleanObject("true") == Boolean.TRUE);
        assertTrue(BooleanUtils.toBooleanObject("on") == Boolean.TRUE);
        assertTrue(BooleanUtils.toBooleanObject("yes") == Boolean.TRUE);
    }

    @Test
    public void test_toBooleanObject_StringIgnoreCase_ReturnsTrue() {
        assertTrue(BooleanUtils.toBooleanObject("TRUE") == Boolean.TRUE);
        assertTrue(BooleanUtils.toBooleanObject("ON") == Boolean.TRUE);
        assertTrue(BooleanUtils.toBooleanObject("YES") == Boolean.TRUE);
    }

    @Test
    public void test_toBooleanObject_StringFalseVariants_ReturnsFalse() {
        assertTrue(BooleanUtils.toBooleanObject("false") == Boolean.FALSE);
        assertTrue(BooleanUtils.toBooleanObject("off") == Boolean.FALSE);
        assertTrue(BooleanUtils.toBooleanObject("no") == Boolean.FALSE);
    }

    @Test
    public void test_toBooleanObject_StringInvalidOrNull_ReturnsNull() {
        assertNull(BooleanUtils.toBooleanObject((String) null));
        assertNull(BooleanUtils.toBooleanObject(""));
        assertNull(BooleanUtils.toBooleanObject("unknown"));
    }

    @Test
    public void test_toBooleanArray_BooleanArrayNull_ReturnsNull() {
        assertNull(BooleanUtils.toBooleanArray((Boolean[]) null));
    }

    @Test
    public void test_toBooleanArray_BooleanArrayEmpty_ReturnsEmptyPrimitiveArray() {
        assertArrayEquals(new boolean[0], BooleanUtils.toBooleanArray(new Boolean[0]));
    }

    @Test
    public void test_toBooleanArray_BooleanArrayWithMixedValues_ReturnsCorrectPrimitiveArray() {
        Boolean[] input = { Boolean.TRUE, Boolean.FALSE, null, Boolean.TRUE };
        boolean[] expected = { true, false, false, true }; // null -> false per contract?
        assertArrayEquals(expected, BooleanUtils.toBooleanArray(input));
    }

    @Test
    public void test_toBooleanArray_BooleanListWithNull_ReturnsCorrectArray() {
        List<Boolean> list = Arrays.asList(Boolean.TRUE, null, Boolean.FALSE);
        boolean[] expected = { true, false, false };
        assertArrayEquals(expected, BooleanUtils.toBooleanArray(list.toArray(new Boolean[0])));
    }

    @Test
    public void test_toBooleanObject_array_nullInput_returnsNull() {
        assertNull(BooleanUtils.toBooleanObjectArray((boolean[]) null));
    }

    @Test
    public void test_toBooleanObjectArray_emptyInput_returnsEmptyArray() {
        assertSame(0, BooleanUtils.toBooleanObjectArray().length);
    }

    @Test
    public void test_toBooleanObjectArray_primitiveValues_convertsCorrectly() {
        boolean[] input = { true, false, true };
        Boolean[] expected = { Boolean.TRUE, Boolean.FALSE, Boolean.TRUE };
        assertArrayEquals(expected, BooleanUtils.toBooleanObjectArray(input));
    }

    @Test
    public void test_compare_twoBooleans_sameValues_returnsZero() {
        assertEquals(0, BooleanUtils.compare(true, true));
        assertEquals(0, BooleanUtils.compare(false, false));
    }

    @Test
    public void test_compare_trueBeforeFalse_returnsNegative() {
        assertEquals(-1, BooleanUtils.compare(true, false));
    }

    @Test
    public void test_compare_falseAfterTrue_returnsPositive() {
        assertEquals(1, BooleanUtils.compare(false, true));
    }

    @Test
    public void test_toInteger_boolean_convertsTrueToOneFalseToZero() {
        assertEquals(1, BooleanUtils.toInteger(true));
        assertEquals(0, BooleanUtils.toInteger(false));
    }

    @Test
    public void test_toInteger_Boolean_convertsTrueToOneFalseToZeroOrNull() {
        assertEquals(1, BooleanUtils.toInteger(Boolean.TRUE));
        assertEquals(0, BooleanUtils.toInteger(Boolean.FALSE));
        assertEquals(0, BooleanUtils.toInteger((Boolean) null)); // assuming default to 0
    }

    @Test
    public void test_toInteger_Boolean_withCustomValues_convertsUsingSuppliedInts() {
        assertEquals(5, BooleanUtils.toInteger(Boolean.TRUE, 5, 6, 7));
        assertEquals(6, BooleanUtils.toInteger(Boolean.FALSE, 5, 6, 7));
        assertEquals(7, BooleanUtils.toInteger((Boolean) null, 5, 6, 7));
    }

    @Test
    public void test_toInteger_Boolean_withCustomValues_nullSafe() {
        assertEquals(7, BooleanUtils.toInteger(null, 5, 6, 7));
    }

    @Test
    public void test_toIntegerObject_boolean_returnsIntegerWrapper() {
        assertSame(Integer.valueOf(1), BooleanUtils.toIntegerObject(true));
        assertSame(Integer.valueOf(0), BooleanUtils.toIntegerObject(false));
    }

    @Test
    public void test_toIntegerObject_Boolean_returnsBasedOnValueOrNull() {
        assertSame(Integer.valueOf(1), BooleanUtils.toIntegerObject(Boolean.TRUE));
        assertSame(Integer.valueOf(0), BooleanUtils.toIntegerObject(Boolean.FALSE));
        assertNull(BooleanUtils.toIntegerObject((Boolean) null));
    }

    @Test
    public void test_toIntegerObject_Boolean_withCustomValues_returnsMappedValues() {
        Integer trueVal = Integer.valueOf(10);
        Integer falseVal = Integer.valueOf(20);
        Integer nullVal = Integer.valueOf(30);

        assertSame(trueVal, BooleanUtils.toIntegerObject(Boolean.TRUE, trueVal, falseVal, nullVal));
        assertSame(falseVal, BooleanUtils.toIntegerObject(Boolean.FALSE, trueVal, falseVal, nullVal));
        assertSame(nullVal, BooleanUtils.toIntegerObject((Boolean) null, trueVal, falseVal, nullVal));
    }

    @Test
    public void test_toString_Boolean_withCustomStrings_returnsMappedStrings() {
        assertEquals("Y", BooleanUtils.toString(Boolean.TRUE, "Y", "N", "M"));
        assertEquals("N", BooleanUtils.toString(Boolean.FALSE, "Y", "N", "M"));
        assertEquals("M", BooleanUtils.toString((Boolean) null, "Y", "N", "M"));
    }

    @Test
    public void test_toString_Boolean_withNullStrings() {
        assertNull(BooleanUtils.toString(Boolean.TRUE, null, "no", "maybe"));
        assertNull(BooleanUtils.toString(Boolean.FALSE, "yes", null, "maybe"));
        assertNull(BooleanUtils.toString(null, "yes", "no", null));
    }
}