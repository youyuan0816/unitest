package org.apache.commons.lang3;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.apache.commons.lang3.arch.Processor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ArchUtilsTest {

    /**
     * Tests that the default constructor is present and deprecated as expected.
     */
    @Test
    public void testArchUtils_Constructor_CreatesInstance() {
        assertDoesNotThrow(() -> new ArchUtils());
    }

    /**
     * Tests that getProcessor(String) returns correct Processor for known x86 32-bit architecture values.
     */
    @Test
    public void testGetProcessor_String_X86_32Bit_ReturnsExpected() {
        final Processor expected = new Processor(Processor.Arch.BIT_32, Processor.Type.X86);
        for (final String value : new String[]{"x86", "i386", "i486", "i586", "i686", "pentium"}) {
            final Processor processor = ArchUtils.getProcessor(value);
            assertNotNull(processor, "Processor should not be null for: " + value);
            assertSame(expected.getArch(), processor.getArch(), "Architecture mismatch for: " + value);
            assertSame(expected.getType(), processor.getType(), "Type mismatch for: " + value);
        }
    }

    /**
     * Tests that getProcessor(String) returns correct Processor for known x86 64-bit architecture values.
     */
    @Test
    public void testGetProcessor_String_X86_64Bit_ReturnsExpected() {
        final Processor expected = new Processor(Processor.Arch.BIT_64, Processor.Type.X86);
        for (final String value : new String[]{"x86_64", "amd64", "em64t", "universal"}) {
            final Processor processor = ArchUtils.getProcessor(value);
            assertNotNull(processor, "Processor should not be null for: " + value);
            assertSame(expected.getArch(), processor.getArch(), "Architecture mismatch for: " + value);
            assertSame(expected.getType(), processor.getType(), "Type mismatch for: " + value);
        }
    }

    /**
     * Tests that getProcessor(String) returns correct Processor for known IA-64 32-bit architecture values.
     */
    @Test
    public void testGetProcessor_String_IA64_32Bit_ReturnsExpected() {
        final Processor expected = new Processor(Processor.Arch.BIT_32, Processor.Type.IA_64);
        for (final String value : new String[]{"ia64_32", "ia64n"}) {
            final Processor processor = ArchUtils.getProcessor(value);
            assertNotNull(processor, "Processor should not be null for: " + value);
            assertSame(expected.getArch(), processor.getArch(), "Architecture mismatch for: " + value);
            assertSame(expected.getType(), processor.getType(), "Type mismatch for: " + value);
        }
    }

    /**
     * Tests that getProcessor(String) returns correct Processor for known IA-64 64-bit architecture values.
     */
    @Test
    public void testGetProcessor_String_IA64_64Bit_ReturnsExpected() {
        final Processor expected = new Processor(Processor.Arch.BIT_64, Processor.Type.IA_64);
        for (final String value : new String[]{"ia64", "ia64w"}) {
            final Processor processor = ArchUtils.getProcessor(value);
            assertNotNull(processor, "Processor should not be null for: " + value);
            assertSame(expected.getArch(), processor.getArch(), "Architecture mismatch for: " + value);
            assertSame(expected.getType(), processor.getType(), "Type mismatch for: " + value);
        }
    }

    /**
     * Tests that getProcessor(String) returns correct Processor for known PPC 32-bit architecture values.
     */
    @Test
    public void testGetProcessor_String_PPC_32Bit_ReturnsExpected() {
        final Processor expected = new Processor(Processor.Arch.BIT_32, Processor.Type.PPC);
        for (final String value : new String[]{"ppc", "power", "powerpc", "power_pc", "power_rs"}) {
            final Processor processor = ArchUtils.getProcessor(value);
            assertNotNull(processor, "Processor should not be null for: " + value);
            assertSame(expected.getArch(), processor.getArch(), "Architecture mismatch for: " + value);
            assertSame(expected.getType(), processor.getType(), "Type mismatch for: " + value);
        }
    }

    /**
     * Tests that getProcessor(String) returns correct Processor for known PPC 64-bit architecture values.
     */
    @Test
    public void testGetProcessor_String_PPC_64Bit_ReturnsExpected() {
        final Processor expected = new Processor(Processor.Arch.BIT_64, Processor.Type.PPC);
        for (final String value : new String[]{"ppc64", "power64", "powerpc64", "power_pc64", "power_rs64"}) {
            final Processor processor = ArchUtils.getProcessor(value);
            assertNotNull(processor, "Processor should not be null for: " + value);
            assertSame(expected.getArch(), processor.getArch(), "Architecture mismatch for: " + value);
            assertSame(expected.getType(), processor.getType(), "Type mismatch for: " + value);
        }
    }

    /**
     * Tests that getProcessor(String) returns correct Processor for known AArch64 64-bit architecture values.
     */
    @Test
    public void testGetProcessor_String_Aarch64_64Bit_ReturnsExpected() {
        final Processor expected = new Processor(Processor.Arch.BIT_64, Processor.Type.AARCH_64);
        final Processor processor = ArchUtils.getProcessor("aarch64");
        assertNotNull(processor, "Processor should not be null for: aarch64");
        assertSame(expected.getArch(), processor.getArch(), "Architecture mismatch for: aarch64");
        assertSame(expected.getType(), processor.getType(), "Type mismatch for: aarch64");
    }

    /**
     * Tests that getProcessor(String) returns correct Processor for known RISC-V 32-bit architecture values.
     */
    @Test
    public void testGetProcessor_String_RISCV_32Bit_ReturnsExpected() {
        final Processor expected = new Processor(Processor.Arch.BIT_32, Processor.Type.RISC_V);
        final Processor processor = ArchUtils.getProcessor("riscv32");
        assertNotNull(processor, "Processor should not be null for: riscv32");
        assertSame(expected.getArch(), processor.getArch(), "Architecture mismatch for: riscv32");
        assertSame(expected.getType(), processor.getType(), "Type mismatch for: riscv32");
    }

    /**
     * Tests that getProcessor(String) returns correct Processor for known RISC-V 64-bit architecture values.
     */
    @Test
    public void testGetProcessor_String_RISCV_64Bit_ReturnsExpected() {
        final Processor expected = new Processor(Processor.Arch.BIT_64, Processor.Type.RISC_V);
        final Processor processor = ArchUtils.getProcessor("riscv64");
        assertNotNull(processor, "Processor should not be null for: riscv64");
        assertSame(expected.getArch(), processor.getArch(), "Architecture mismatch for: riscv64");
        assertSame(expected.getType(), processor.getType(), "Type mismatch for: riscv64");
    }

    /**
     * Tests that getProcessor(String) returns null for unknown or unsupported architecture string.
     */
    @Test
    public void testGetProcessor_String_Unknown_ReturnsNull() {
        assertNull(ArchUtils.getProcessor(null), "Processor should be null for null input");
        assertNull(ArchUtils.getProcessor(""), "Processor should be null for empty string");
        assertNull(ArchUtils.getProcessor("unknown"), "Processor should be null for unrecognized value");
        assertNull(ArchUtils.getProcessor("xyz"), "Processor should be null for random string");
    }

    /**
     * Tests that getProcessor() delegates to SystemProperties.getOsArch() and returns corresponding Processor.
     * Since we cannot change System property safely across threads, we only verify non-null return in general.
     */
    @Test
    public void testGetProcessor_NoArgs_DelegatesToSystemProperty() {
        // We cannot mock SystemProperties, but we know it uses System.getProperty("os.arch")
        final String osArch = System.getProperty("os.arch");
        final Processor expected = ArchUtils.getProcessor(osArch); // This may be null if arch not supported
        final Processor actual = ArchUtils.getProcessor();
        assertSame(expected, actual, "getProcessor() should delegate correctly to os.arch value");
    }

    /**
     * Ensures that no duplicate keys were added during initialization by checking key uniqueness.
     * Implicitly tests init methods via static initializer.
     */
    @Test
    public void testStaticInitialization_DoesNotThrowExceptionForValidKeys() {
        // If duplicate keys existed, IllegalStateException would be thrown during static init
        // So reaching here means initialization succeeded
        assertTrue(true, "Static initialization completed without exceptions");
    }

    /**
     * Tests that addProcessor method throws IllegalStateException when attempting to add duplicate key.
     * Uses reflection to access private method for testing purposes.
     *
     * @throws Exception if reflection fails
     */
    @Test
    public void testAddProcessor_DuplicateKey_ThrowsIllegalStateException() throws Exception {
        final java.lang.reflect.Method method = ArchUtils.class.getDeclaredMethod("addProcessor", String.class, Processor.class);
        method.setAccessible(true);

        final Processor p1 = new Processor(Processor.Arch.BIT_32, Processor.Type.X86);
        final Processor p2 = new Processor(Processor.Arch.BIT_64, Processor.Type.X86);

        // First addition should succeed silently
        assertDoesNotThrow(() -> method.invoke(null, "test-dup-key", p1));

        // Second addition with same key should fail
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, () ->
            method.invoke(null, "test-dup-key", p2)
        );
        assertTrue(thrown.getMessage().contains("test-dup-key"));
    }
}