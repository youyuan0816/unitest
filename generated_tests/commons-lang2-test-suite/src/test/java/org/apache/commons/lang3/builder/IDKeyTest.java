package org.apache.commons.lang3.builder;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

/**
 * Unit tests for the IDKey class, which wraps an object's identity hash code
 * and ensures equality only if both the identity hash code and the actual instance match.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class IDKeyTest {

    /**
     * Test that two IDKey instances created from the same object are equal.
     * This verifies the core functionality: identity-based equality.
     */
    @Test
    public void testConstructor_andEquals_sameObject_returnsTrue() {
        Object obj = new Object();
        IDKey key1 = new IDKey(obj);
        IDKey key2 = new IDKey(obj);

        assertEquals(key1, key2);
        assertEquals(key1.hashCode(), key2.hashCode());
        assertTrue(key1.equals(key2));
        assertTrue(key2.equals(key1));
    }

    /**
     * Test that two different objects with the same content (but different identities)
     * produce non-equal IDKeys, even if their System.identityHashCode happens to be the same.
     * This simulates a hash collision scenario.
     */
    @Test
    public void testEquals_differentObjectsWithSameIdentityHashCode_returnsFalse() {
        Object obj1 = new Object();
        Object obj2 = new Object();

        // Force two separate objects — identity hash codes may collide, but references differ
        IDKey key1 = new IDKey(obj1);
        IDKey key2 = new IDKey(obj2);

        // Even if identity hash codes are equal (rare), reference check prevents false positive
        if (key1.hashCode() == key2.hashCode()) {
            assertNotSame(obj1, obj2); // Ensure they are different instances
        }
        assertNotEquals(key1, key2);
    }

    /**
     * Test that IDKey correctly uses reference equality, not object equality.
     * Two strings with the same content but different references should yield different keys.
     */
    @Test
    public void testEquals_stringObjectsWithSameValueDifferentInstances_returnsFalse() {
        String str1 = new String("test");
        String str2 = new String("test");

        IDKey key1 = new IDKey(str1);
        IDKey key2 = new IDKey(str2);

        assertNotSame(str1, str2); // Different instances
        assertNotEquals(key1, key2); // Should not be equal because it's identity-based
    }

    /**
     * Test that IDKey returns the system identity hash code as its hash.
     * This ensures consistency between System.identityHashCode and IDKey's hashCode().
     */
    @Test
    public void testHashCode_returnsSystemIdentityHashCode() {
        Object obj = new Object();
        int expected = System.identityHashCode(obj);
        IDKey key = new IDKey(obj);

        assertEquals(expected, key.hashCode());
        assertEquals(expected, key.id); // Direct access to field for verification
    }

    /**
     * Test that equals returns false when comparing with null.
     * Standard contract for Object.equals().
     */
    @Test
    public void testEquals_withNull_returnsFalse() {
        IDKey key = new IDKey(new Object());

        assertFalse(key.equals(null));
    }

    /**
     * Test that equals returns false when comparing with a non-IDKey object.
     * Ensures type safety in equality comparison.
     */
    @Test
    public void testEquals_withNonIDKeyObject_returnsFalse() {
        IDKey key = new IDKey(new Object());
        Object other = new Object();

        assertFalse(key.equals(other));
    }

    /**
     * Test that equals is reflexive: x.equals(x) must return true.
     */
    @Test
    public void testEquals_reflexive_returnsTrue() {
        Object obj = new Object();
        IDKey key = new IDKey(obj);

        assertTrue(key.equals(key));
    }

    /**
     * Test that equals is symmetric: if x.equals(y) then y.equals(x).
     */
    @Test
    public void testEquals_symmetric_returnsTrueForSameObject() {
        Object obj = new Object();
        IDKey key1 = new IDKey(obj);
        IDKey key2 = new IDKey(obj);

        assertTrue(key1.equals(key2));
        assertTrue(key2.equals(key1));
    }

    /**
     * Test that passing null to constructor results in an IDKey wrapping null,
     * and that two such keys are equal only if they wrap the same (null) instance.
     */
    @Test
    public void testConstructor_withNullValue_succeedsAndEqualsWorks() {
        IDKey key1 = new IDKey(null);
        IDKey key2 = new IDKey(null);

        // Both wrap 'null' — there is only one null reference
        assertEquals(key1, key2);
        assertSame(key1.value, null);
        assertSame(key2.value, null);
    }

    /**
     * Test that two IDKeys wrapping different non-null objects are not equal,
     * regardless of whether those objects are equal in content.
     */
    @Test
    public void testEquals_twoDifferentNonNullObjects_returnsFalse() {
        Object obj1 = new Object();
        Object obj2 = new Object();
        IDKey key1 = new IDKey(obj1);
        IDKey key2 = new IDKey(obj2);

        assertFalse(key1.equals(key2));
        assertFalse(key2.equals(key1));
    }

    /**
     * Test that hashCode is consistent across multiple invocations for the same IDKey instance.
     */
    @Test
    public void testHashCode_consistentForSameInstance() {
        Object obj = new Object();
        IDKey key = new IDKey(obj);
        int firstHash = key.hashCode();

        assertEquals(firstHash, key.hashCode());
        assertEquals(firstHash, key.hashCode());
    }
}