package org.apache.commons.lang3;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class BitFieldTest {

    /**
     * Test that the constructor correctly stores the mask value.
     */
    @Test
    public void testConstructor_HappyPath_MaskPreserved() {
        final int mask = 0xFF;
        final BitField field = new BitField(mask);
        assertEquals(mask, field.getMask());
    }

    /**
     * Test clear method when the target value has bits set in the masked region.
     */
    @Test
    public void testClear_HappyPath_BitsClearedInMaskedRegion() {
        final BitField field = new BitField(0xFF); // lower byte
        final int valueWithBitsSet = 0x12345678;
        final int expected = 0x12345600;
        assertEquals(expected, field.clear(valueWithBitsSet));
    }

    /**
     * Test clear method when no bits are set in the masked region.
     */
    @Test
    public void testClear_NoBitsSetInMask_OriginalValueReturned() {
        final BitField field = new BitField(0xFF00); // second byte
        final int valueWithoutOverlap = 0x12345678;
        final int cleared = field.clear(valueWithoutOverlap);
        assertEquals(valueWithoutOverlap & ~0xFF00, cleared);
    }

    /**
     * Test clearing all bits (mask 0xFFFFFFFF).
     */
    @Test
    public void testClear_FullMask_AllBitsCleared() {
        final BitField field = new BitField(0xFFFFFFFF);
        assertEquals(0, field.clear(0xDEADBEEF));
    }

    /**
     * Test clearByte method on a byte-sized field.
     */
    @Test
    public void testClearByte_HappyPath_LowerByteCleared() {
        final BitField field = new BitField(0xFF);
        final byte value = (byte) 0xFF;
        final byte result = field.clearByte(value);
        assertEquals((byte) 0x00, result);
    }

    /**
     * Test clearShort method on a short-sized field.
     */
    @Test
    public void testClearShort_HappyPath_MaskedBitsClearedInShort() {
        final BitField field = new BitField(0xFF00);
        final short value = (short) 0xFFFF;
        final short result = field.clearShort(value);
        assertEquals((short) 0x00FF, result);
    }

    /**
     * Test isSet method returns true when all masked bits are set.
     */
    @Test
    public void testIsSet_AllMaskedBitsSet_ReturnsTrue() {
        final BitField field = new BitField(0xFF);
        assertTrue(field.isSet(0xFF));
    }

    /**
     * Test isSet method returns false when none of the masked bits are set.
     */
    @Test
    public void testIsSet_NoMaskedBitsSet_ReturnsFalse() {
        final BitField field = new BitField(0xFF);
        assertFalse(field.isSet(0));
    }

    /**
     * Test isSet method with partial overlap but not all required bits set.
     */
    @Test
    public void testIsSet_PartialBitsSet_ReturnsFalse() {
        final BitField field = new BitField(0xF0); // upper 4 bits of byte
        assertFalse(field.isSet(0x0F)); // only lower 4 bits set
    }

    /**
     * Test isSet for single-bit flag being active.
     */
    @Test
    public void testIsSet_SingleBitFlagActive_ReturnsTrue() {
        final BitField field = new BitField(0x1000000);
        assertTrue(field.isSet(0x1000000));
    }

    /**
     * Test isSetByte method on a byte value.
     */
    @Test
    public void testIsSetByte_HappyPath_CorrectlyDetectsSetBits() {
        final BitField field = new BitField(0x80); // highest bit in byte
        assertTrue(field.isSetByte((byte) 0x80));
        assertFalse(field.isSetByte((byte) 0x7F));
    }

    /**
     * Test isSetShort method on a short value.
     */
    @Test
    public void testIsSetShort_HappyPath_CorrectlyDetectsSetBits() {
        final BitField field = new BitField(0x8000); // highest bit in short
        assertTrue(field.isSetShort((short) 0x8000));
        assertFalse(field.isSetShort((short) 0x7FFF));
    }

    /**
     * Test getValue method extracts correct unsigned value from masked region.
     */
    @Test
    public void testGetValue_HappyPath_ExtractsRightAlignedValue() {
        final BitField field = new BitField(0xFF00); // bits 8-15
        final int value = 0x12345678;
        final int expected = (value >> 8) & 0xFF;
        assertEquals(expected, field.getValue(value));
    }

    /**
     * Test getValue returns zero when no bits are set in the masked area.
     */
    @Test
    public void testGetValue_NoBitsSet_ReturnsZero() {
        final BitField field = new BitField(0xFF00);
        assertEquals(0, field.getValue(0));
    }

    /**
     * Test getValueByte extracts correct byte-aligned value.
     */
    @Test
    public void testGetValueByte_HappyPath_ExtractsCorrectByte() {
        final BitField field = new BitField(0xFF00);
        final short input = (short) 0x1234;
        final int expected = (input >> 8) & 0xFF;
        assertEquals(expected, field.getValueByte(input));
    }

    /**
     * Test getValueShort extracts correct shifted value from short.
     */
    @Test
    public void testGetValueShort_HappyPath_ExtractsCorrectValue() {
        final BitField field = new BitField(0x0F00); // middle 4 bits of higher byte
        final short input = (short) 0x0A00;
        final int expected = (input >> 8) & 0x0F;
        assertEquals(expected, field.getValueShort(input));
    }

    /**
     * Test setValue correctly sets the data within the masked region.
     */
    @Test
    public void testSetValue_HappyPath_DataInsertedIntoMaskedRegion() {
        final BitField field = new BitField(0xFF); // lower byte
        final int original = 0x12345678;
        final int newValue = 0xAB;
        final int expected = 0x123456AB;
        assertEquals(expected, field.setValue(original, newValue));
    }

    /**
     * Test setValue clears previous value in masked region before setting new one.
     */
    @Test
    public void testSetValue_PreviousBitsCleared_NewValueSet() {
        final BitField field = new BitField(0xFF);
        final int original = 0x12345678;
        final int updated = field.setValue(original, 0x12);
        final int reupdated = field.setValue(updated, 0x34);
        assertEquals(0x12345634, reupdated);
    }

    /**
     * Test setValue wraps large input values to fit in field size.
     */
    @Test
    public void testSetValue_ValueExceedsFieldSize_WrappedToMaskWidth() {
        final BitField field = new BitField(0x03); // 2 bits
        final int result = field.setValue(0, 0xFF); // should take only last 2 bits: 0b11
        assertEquals(0x3, result);
    }

    /**
     * Test setValueByte applies value correctly within byte boundaries.
     */
    @Test
    public void testSetValueByte_HappyPath_UpdatesByteField() {
        final BitField field = new BitField(0xFF);
        final byte original = (byte) 0x00;
        final byte result = field.setValueByte(original, (byte) 0x55);
        assertEquals((byte) 0x55, result);
    }

    /**
     * Test setValueShort updates the correct portion of a short.
     */
    @Test
    public void testSetValueShort_HappyPath_UpdatesShortField() {
        final BitField field = new BitField(0xFF00);
        final short original = (short) 0x1234;
        final short result = field.setValueShort(original, 0xAB);
        assertEquals((short) 0xAB34, result);
    }

    /**
     * Test set method turns on all bits defined by the mask.
     */
    @Test
    public void testSet_HappyPath_AllMaskBitsTurnedOn() {
        final BitField field = new BitField(0xFF00);
        final int original = 0x12345678;
        final int expected = original | 0xFF00;
        assertEquals(expected, field.set(original));
    }

    /**
     * Test set does not affect bits outside the mask.
     */
    @Test
    public void testSet_OtherBitsUnchanged() {
        final BitField field = new BitField(0x000F);
        final int original = 0xABCDEF90;
        final int result = field.set(original);
        assertAll(
            () -> assertEquals(0x000F, result & 0x000F), // lower 4 bits set
            () -> assertEquals(original & 0xFFFFFFF0, result & 0xFFFFFFF0) // other bits same
        );
    }

    /**
     * Test setByte sets the masked bits in a byte.
     */
    @Test
    public void testSetByte_HappyPath_MaskedBitsSetInByte() {
        final BitField field = new BitField(0x0F);
        final byte original = (byte) 0xF0;
        final byte result = field.setByte(original);
        assertEquals((byte) 0xFF, result);
    }

    /**
     * Test setShort sets the masked bits in a short.
     */
    @Test
    public void testSetShort_HappyPath_MaskedBitsSetInShort() {
        final BitField field = new BitField(0x00FF);
        final short original = (short) 0x1200;
        final short result = field.setShort(original);
        assertEquals((short) 0x12FF, result);
    }

    /**
     * Test clear method with negative integer value.
     */
    @Test
    public void testClear_NegativeValue_BitsClearedInMaskedRegion() {
        final BitField field = new BitField(0xFF);
        final int negative = -1; // All bits set: 0xFFFFFFFF
        final int cleared = field.clear(negative);
        assertEquals(0xFFFFFF00, cleared);
    }

    /**
     * Test getValue with negative number properly masks and shifts.
     */
    @Test
    public void testGetValue_NegativeInput_ExtractsUnsignedValue() {
        final BitField field = new BitField(0xFF00);
        final int value = 0x8000; // signed negative if interpreted as int
        final int expected = (value >> 8) & 0xFF;
        assertEquals(expected, field.getValue(value));
    }

    /**
     * Test that zero mask leads to safe behavior (no exceptions).
     */
    @Test
    public void testZeroMask_GetValueReturnsZero() {
        final BitField field = new BitField(0x0);
        assertAll(
            () -> assertEquals(0, field.getValue(0xDEADBEEF)),
            () -> assertFalse(field.isSet(0xDEADBEEF)),
            () -> assertEquals(0xDEADBEEF, field.clear(0xDEADBEEF)),
            () -> assertEquals(0xDEADBEEF, field.set(0xDEADBEEF))
        );
    }

    /**
     * Test that full mask (all 32 bits) behaves correctly.
     */
    @Test
    public void testFullMask_SetValueReplacesEntireInt() {
        final BitField field = new BitField(0xFFFFFFFF);
        final int result = field.setValue(0x12345678, 0xABCDEF00);
        assertEquals(0xABCDEF00, result);
    }

    /**
     * Test isSet with mixed bit patterns where only part of mask matches.
     */
    @Test
    public void testIsSet_PartialOverlapButNotAllBits_ReturnsFalse() {
        final BitField field = new BitField(0x0C); // bits 2 and 3
        assertFalse(field.isSet(0x04)); // only bit 2 set
        assertFalse(field.isSet(0x08)); // only bit 3 set
        assertTrue(field.isSet(0x0C)); // both bits set
    }
}