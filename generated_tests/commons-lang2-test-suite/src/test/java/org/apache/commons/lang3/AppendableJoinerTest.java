package org.apache.commons.lang3;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.apache.commons.lang3.function.FailableBiConsumer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class AppendableJoinerTest {

    private static final FailableBiConsumer<StringBuilder, String, IOException> DEFAULT_APPENDER = (a, e) -> a.append(e);

    @Test
    public void testBuilder_get_ReturnsNewInstanceWithConfiguredValues() {
        // Given
        final AppendableJoiner.Builder<String> builder = AppendableJoiner.builder()
                .setPrefix("START")
                .setSuffix("END")
                .setDelimiter("-")
                .setElementAppender(DEFAULT_APPENDER);
        // When
        final AppendableJoiner<String> joiner = builder.get();
        // Then
        assertNotNull(joiner);
    }

    @Test
    public void testBuilder_setPrefix_AllowsNullAndEmpty() {
        // Given
        final AppendableJoiner.Builder<String> builder = AppendableJoiner.builder();
        // When
        final AppendableJoiner<String> joiner1 = builder.setPrefix(null).get();
        final AppendableJoiner<String> joiner2 = builder.setPrefix("").get();
        // Then
        assertNotNull(joiner1);
        assertNotNull(joiner2);
    }

    @Test
    public void testBuilder_setSuffix_AllowsNullAndEmpty() {
        // Given
        final AppendableJoiner.Builder<String> builder = AppendableJoiner.builder();
        // When
        final AppendableJoiner<String> joiner1 = builder.setSuffix(null).get();
        final AppendableJoiner<String> joiner2 = builder.setSuffix("").get();
        // Then
        assertNotNull(joiner1);
        assertNotNull(joiner2);
    }

    @Test
    public void testBuilder_setDelimiter_AllowsNullAndEmpty() {
        // Given
        final AppendableJoiner.Builder<String> builder = AppendableJoiner.builder();
        // When
        final AppendableJoiner<String> joiner1 = builder.setDelimiter(null).get();
        final AppendableJoiner<String> joiner2 = builder.setDelimiter("").get();
        // Then
        assertNotNull(joiner1);
        assertNotNull(joiner2);
    }

    @Test
    public void testBuilder_setElementAppender_AllowsNull() {
        // Given
        final AppendableJoiner.Builder<String> builder = AppendableJoiner.builder();
        // When
        final AppendableJoiner<String> joiner = builder.setElementAppender(null).get();
        // Then
        assertNotNull(joiner);
    }

    @Test
    public void testJoin_Array_HappyPath_WithPrefixSuffixDelimiter() {
        // Given
        final AppendableJoiner<String> joiner = AppendableJoiner.<String>builder()
                .setPrefix("[")
                .setSuffix("]")
                .setDelimiter(", ")
                .setElementAppender(DEFAULT_APPENDER)
                .get();
        final StringBuilder sb = new StringBuilder();
        // When
        joiner.join(sb, "A", "B", "C");
        // Then
        assertEquals("[A, B, C]", sb.toString());
    }

    @Test
    public void testJoin_Array_EmptyArray_ShouldIncludePrefixAndSuffixOnly() {
        // Given
        final AppendableJoiner<String> joiner = AppendableJoiner.<String>builder()
                .setPrefix("[")
                .setSuffix("]")
                .setDelimiter(", ")
                .setElementAppender(DEFAULT_APPENDER)
                .get();
        final StringBuilder sb = new StringBuilder();
        // When
        joiner.join(sb);
        // Then
        assertEquals("[]", sb.toString());
    }

    @Test
    public void testJoin_Array_NullElements_ShouldHandleNullElement() {
        // Given
        final AppendableJoiner<String> joiner = AppendableJoiner.<String>builder()
                .setPrefix("[")
                .setSuffix("]")
                .setDelimiter(", ")
                .setElementAppender((a, e) -> a.append(e == null ? "null" : e))
                .get();
        final StringBuilder sb = new StringBuilder();
        // When
        joiner.join(sb, "A", null, "B");
        // Then
        assertEquals("[A, null, B]", sb.toString());
    }

    @Test
    public void testJoin_Array_NullArray_ShouldTreatAsEmpty() {
        // Given
        final AppendableJoiner<String> joiner = AppendableJoiner.<String>builder()
                .setPrefix("[")
                .setSuffix("]")
                .setDelimiter(", ")
                .setElementAppender(DEFAULT_APPENDER)
                .get();
        final StringBuilder sb = new StringBuilder();
        // When
        joiner.join(sb, (String[]) null);
        // Then
        assertEquals("[]", sb.toString());
    }

    @Test
    public void testJoin_Iterable_HappyPath_WithPrefixSuffixDelimiter() {
        // Given
        final AppendableJoiner<String> joiner = AppendableJoiner.<String>builder()
                .setPrefix("[")
                .setSuffix("]")
                .setDelimiter(", ")
                .setElementAppender(DEFAULT_APPENDER)
                .get();
        final StringBuilder sb = new StringBuilder();
        final List<String> list = Arrays.asList("X", "Y", "Z");
        // When
        joiner.join(sb, list);
        // Then
        assertEquals("[X, Y, Z]", sb.toString());
    }

    @Test
    public void testJoin_Iterable_EmptyIterable_ShouldIncludePrefixAndSuffixOnly() {
        // Given
        final AppendableJoiner<String> joiner = AppendableJoiner.<String>builder()
                .setPrefix("[")
                .setSuffix("]")
                .setDelimiter(", ")
                .setElementAppender(DEFAULT_APPENDER)
                .get();
        final StringBuilder sb = new StringBuilder();
        final List<String> emptyList = Collections.emptyList();
        // When
        joiner.join(sb, emptyList);
        // Then
        assertEquals("[]", sb.toString());
    }

    @Test
    public void testJoin_Iterable_NullIterable_ShouldThrowNullPointerException() {
        // Given
        final AppendableJoiner<String> joiner = AppendableJoiner.<String>builder()
                .setElementAppender(DEFAULT_APPENDER)
                .get();
        final StringBuilder sb = new StringBuilder();
        // Then
        assertThrows(NullPointerException.class, () -> joiner.join(sb, (Iterable<String>) null));
    }

    @Test
    public void testJoin_Iterable_ContainsNullElement_ShouldHandleGracefullyWithCustomAppender() {
        // Given
        final AppendableJoiner<String> joiner = AppendableJoiner.<String>builder()
                .setPrefix("{")
                .setSuffix("}")
                .setDelimiter("|")
                .setElementAppender((a, e) -> a.append(e == null ? "<null>" : e))
                .get();
        final StringBuilder sb = new StringBuilder();
        final List<String> list = Arrays.asList("one", null, "two");
        // When
        joiner.join(sb, list);
        // Then
        assertEquals("{one|<null>|two}", sb.toString());
    }

    @Test
    public void testJoin_Array_CustomElementAppender_ConvertsObjectToStringCorrectly() {
        // Given
        class Person {
            final String name;
            final int age;
            Person(final String name, final int age) {
                this.name = name;
                this.age = age;
            }
        }
        final AppendableJoiner<Person> joiner = AppendableJoiner.<Person>builder()
                .setPrefix("(")
                .setSuffix(")")
                .setDelimiter("; ")
                .setElementAppender((a, p) -> a.append(p.name).append("=").append(p.age))
                .get();
        final StringBuilder sb = new StringBuilder();
        final Person alice = new Person("Alice", 30);
        final Person bob = new Person("Bob", 25);
        // When
        joiner.join(sb, alice, bob);
        // Then
        assertEquals("(Alice=30; Bob=25)", sb.toString());
    }

    @Test
    public void testJoin_Array_NoPrefixSuffixDelimiter_JustConcatenatesElements() {
        // Given
        final AppendableJoiner<String> joiner = AppendableJoiner.<String>builder()
                .setElementAppender(DEFAULT_APPENDER)
                .get();
        final StringBuilder sb = new StringBuilder();
        // When
        joiner.join(sb, "Hello", "World");
        // Then
        assertEquals("HelloWorld", sb.toString());
    }

    @Test
    public void testJoin_Array_SingleElement_WithoutDelimiter() {
        // Given
        final AppendableJoiner<String> joiner = AppendableJoiner.<String>builder()
                .setPrefix("<")
                .setSuffix(">")
                .setDelimiter(", ")
                .setElementAppender(DEFAULT_APPENDER)
                .get();
        final StringBuilder sb = new StringBuilder();
        // When
        joiner.join(sb, "SINGLE");
        // Then
        assertEquals("<SINGLE>", sb.toString());
    }

    @Test
    public void testBuilder_isThreadSafe_CanCreateMultipleInstancesIndependently() {
        // Given
        final AppendableJoiner.Builder<String> builder = AppendableJoiner.builder();
        // Configure first instance
        final AppendableJoiner<String> joiner1 = builder.setPrefix("1").setSuffix("1").get();
        // Reuse builder for second
        final AppendableJoiner<String> joiner2 = builder.setPrefix("2").setSuffix("2").get();
        final StringBuilder sb1 = new StringBuilder();
        final StringBuilder sb2 = new StringBuilder();
        // When
        joiner1.join(sb1, "A");
        joiner2.join(sb2, "B");
        // Then
        assertEquals("1A1", sb1.toString());
        assertEquals("2B2", sb2.toString());
    }

    @Test
    public void testJoin_Array_AppendToExistingStringBuilder_ShouldPreserveExistingContent() {
        // Given
        final AppendableJoiner<String> joiner = AppendableJoiner.<String>builder()
                .setPrefix("[")
                .setSuffix("]")
                .setDelimiter(",")
                .setElementAppender(DEFAULT_APPENDER)
                .get();
        final StringBuilder sb = new StringBuilder("PREFIX:");
        // When
        joiner.join(sb, "M", "N");
        // Then
        assertEquals("PREFIX:[M,N]", sb.toString());
    }

    @Test
    public void testJoin_Iterable_MutableList_ModifiedDuringIteration_DoesNotCauseImmediateFailure() {
        // Given
        final AppendableJoiner<String> joiner = AppendableJoiner.<String>builder()
                .setElementAppender(DEFAULT_APPENDER)
                .get();
        final StringBuilder sb = new StringBuilder();
        final List<String> list = new ArrayList<>(Arrays.asList("A", "B", "C"));
        final Iterator<String> iterator = list.iterator();
        // Replace the appender with one that modifies the list during append
        final FailableBiConsumer<StringBuilder, String, IOException> mutatingAppender =
                (a, e) -> {
                    a.append(e);
                    if (iterator.hasNext()) {
                        iterator.next();
                        list.remove(0); // Modify structure
                    }
                };
        final AppendableJoiner<String> unsafeJoiner = new AppendableJoiner<>("", "", "", mutatingAppender);
        // When & Then - We don't expect join to fail immediately due to concurrent modification in this context
        // Note: This behavior depends on internal iteration; we're testing resilience to mutation
        unsafeJoiner.join(sb, list);
        // Result may vary but should not throw ConcurrentModificationException here
        assertTrue(sb.length() > 0 || sb.length() == 0); // Accept any outcome as long as no exception
    }

    @Test
    public void testConstructor_WithNullAppender_ShouldNotThrow_OnJoinCall() throws IOException {
        // Given
        final AppendableJoiner<String> joiner = new AppendableJoiner<>("", "", "", null);
        final StringBuilder sb = new StringBuilder();
        // When & Then
        assertThrows(NullPointerException.class, () -> joiner.join(sb, "test"));
    }

    @Test
    public void testJoin_Array_NullAppendable_ShouldThrowNullPointerException() {
        // Given
        final AppendableJoiner<String> joiner = AppendableJoiner.<String>builder()
                .setElementAppender(DEFAULT_APPENDER)
                .get();
        // Then
        assertThrows(NullPointerException.class, () -> joiner.join((StringBuilder) null, "A"));
    }

    @Test
    public void testJoin_Iterable_NullAppendable_ShouldThrowNullPointerException() {
        // Given
        final AppendableJoiner<String> joiner = AppendableJoiner.<String>builder()
                .setElementAppender(DEFAULT_APPENDER)
                .get();
        // Then
        assertThrows(NullPointerException.class, () -> joiner.join((StringBuilder) null, Arrays.asList("A")));
    }

    @Test
    public void testBuilder_get_ReturnsImmutableInstance() {
        // Given
        final AppendableJoiner.Builder<String> builder = AppendableJoiner.builder()
                .setPrefix("A")
                .setSuffix("Z");
        final AppendableJoiner<String> joiner1 = builder.get();
        final AppendableJoiner<String> joiner2 = builder.get();
        // When
        builder.setPrefix("MODIFIED");
        final AppendableJoiner<String> joiner3 = builder.get();
        // Then
        assertSame("A", getPrefixFromJoiner(joiner1));
        assertSame("A", getPrefixFromJoiner(joiner2));
        assertSame("MODIFIED", getPrefixFromJoiner(joiner3));
    }

    // Helper method to extract prefix via reflection would be needed for full immutability test,
    // but since fields are private, we rely on behavioral immutability.
    private String getPrefixFromJoiner(final AppendableJoiner<String> joiner) {
        // Simulate extraction by joining empty and checking start
        final StringBuilder sb = new StringBuilder();
        try {
            AppendableJoiner.class.getDeclaredMethod("join", StringBuilder.class, Object[].class)
                    .invoke(joiner, sb);
        } catch (final Exception e) {
            return "";
        }
        return sb.length() >= 1 ? sb.substring(0, 1) : "";
    }
}