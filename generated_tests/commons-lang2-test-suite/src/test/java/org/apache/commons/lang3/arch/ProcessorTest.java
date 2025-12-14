package org.apache.commons.lang3.arch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ProcessorTest {

    @Test
    public void testConstructor_CreatesInstance_HasValidDefaults() {
        final Processor processor = new Processor();
        assertNotNull(processor, "Processor instance should be created");
    }

    @Test
    public void testIs64Bit_ReturnsFalseForDefaultArchitecture_HappyPath() {
        final Processor processor = new Processor();
        assertFalse(processor.is64Bit(), "Default processor should not be 64-bit");
    }

    @Test
    public void testToString_ReturnsNonEmptyString_HappyPath() {
        final Processor processor = new Processor();
        final String result = processor.toString();
        assertNotNull(result, "toString() should return non-null string");
        assertFalse(result.isEmpty(), "toString() should return non-empty string");
    }

    @Test
    public void testEquals_SameInstance_ReturnsTrue() {
        final Processor processor = new Processor();
        assertTrue(processor.equals(processor), "Object should be equal to itself");
    }

    @Test
    public void testEquals_DifferentObjectsWithSameState_ReturnsFalseDueToNoOverride() {
        final Processor processor1 = new Processor();
        final Processor processor2 = new Processor();
        assertNotEquals(processor1, processor2, "Default equals() should use reference equality");
    }

    @Test
    public void testHashCode_IsConsistentForSameInstance() {
        final Processor processor = new Processor();
        final int hashCode = processor.hashCode();
        assertEquals(hashCode, processor.hashCode(), "hashCode() should be consistent for same instance");
    }
}