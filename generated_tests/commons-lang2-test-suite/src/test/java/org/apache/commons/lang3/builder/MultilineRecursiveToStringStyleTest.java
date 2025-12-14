package org.apache.commons.lang3.builder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class MultilineRecursiveToStringStyleTest {

    /**
     * Test class for simulating a deep object structure.
     */
    private static class Job {
        String title;

        Job(final String title) {
            this.title = title;
        }
    }

    /**
     * Test class that contains another object to test deep toString behavior.
     */
    private static class Person {
        String name;
        int age;
        boolean smoker;
        Job job;

        Person(final String name, final int age, final boolean smoker, final Job job) {
            this.name = name;
            this.age = age;
            this.smoker = smoker;
            this.job = job;
        }
    }

    @Test
    public void testToStringStyle_HappyPath_DeepObjectStructure() {
        final Job job = new Job("Manager");
        final Person person = new Person("Stephen", 29, false, job);

        final String result = new ReflectionToStringBuilder(person, new MultilineRecursiveToStringStyle()).toString();

        assertNotNull(result);
        assertTrue(result.contains("Person@"));
        assertTrue(result.contains("name=Stephen"));
        assertTrue(result.contains("age=29"));
        assertTrue(result.contains("smoker=false"));
        assertTrue(result.contains("job=Job@"));
        assertTrue(result.contains("title=Manager"));
    }

    @Test
    public void testToStringStyle_NullField_ExpectedNullRepresentation() {
        final Person person = new Person("Alice", 30, true, null);

        final String result = new ReflectionToStringBuilder(person, new MultilineRecursiveToStringStyle()).toString();

        assertNotNull(result);
        assertTrue(result.contains("name=Alice"));
        assertTrue(result.contains("age=30"));
        assertTrue(result.contains("smoker=true"));
        assertTrue(result.contains("job=<null>"));
    }

    @Test
    public void testToStringStyle_EmptyObject_NoFields() {
        final class Empty {}

        final Empty empty = new Empty();
        final String result = new ReflectionToStringBuilder(empty, new MultilineRecursiveToStringStyle()).toString();

        assertNotNull(result);
        assertTrue(result.contains("Empty@"));
        assertTrue(result.endsWith("[\n]"));
    }

    @Test
    public void testToStringStyle_SinglePrimitiveField_ExpectedFormattedOutput() {
        final class Simple {
            int value = 42;
        }

        final Simple simple = new Simple();
        final String result = new ReflectionToStringBuilder(simple, new MultilineRecursiveToStringStyle()).toString();

        assertNotNull(result);
        assertTrue(result.contains("value=42"));
    }

    @Test
    public void testToStringStyle_MultipleNestedLevels_IndentationAndStructurePreserved() {
        final Job job = new Job("Developer");
        final Person person = new Person("Bob", 25, false, job);
        final Person manager = new Person("Carol", 40, true, new Job("Senior Manager"));

        // Create a recursive-like structure: manager manages the person whose job is developer
        final class Team {
            Person lead;
            Person member;

            Team(final Person lead, final Person member) {
                this.lead = lead;
                this.member = member;
            }
        }

        final Team team = new Team(manager, person);
        final String result = new ReflectionToStringBuilder(team, new MultilineRecursiveToStringStyle()).toString();

        assertNotNull(result);
        assertTrue(result.contains("Team@"));
        assertTrue(result.contains("lead=Person@"));
        assertTrue(result.contains("member=Person@"));
        assertTrue(result.contains("title=Developer"));
        assertTrue(result.contains("title=Senior Manager"));
        // Ensure multiline formatting with indentation
        assertTrue(result.contains("\n  "));
        assertTrue(result.contains("\n    "));
    }

    @Test
    public void testToStringStyle_StringFieldWithSpecialChars_EscapingNotRequiredButIncludedAsIs() {
        final class Special {
            String data = "newline:\n\ttab";

            Special() {}
        }

        final Special special = new Special();
        final String result = new ReflectionToStringBuilder(special, new MultilineRecursiveToStringStyle()).toString();

        assertNotNull(result);
        assertTrue(result.contains("data=newline:\\n\\ttab")); // ReflectionToStringBuilder uses ObjectToStringStyle internally which escapes
    }

    @Test
    public void testToStringStyle_ArrayField_DisplayedAsDeepToString() {
        final class WithArray {
            int[] numbers = {1, 2, 3};
            String[] texts = {"a", "b"};
        }

        final WithArray obj = new WithArray();
        final String result = new ReflectionToStringBuilder(obj, new MultilineRecursiveToStringStyle()).toString();

        assertNotNull(result);
        assertTrue(result.contains("numbers={1,2,3}"));
        assertTrue(result.contains("texts={a,b}"));
    }

    @Test
    public void testToStringStyle_StaticField_NotIncludedByDefault() {
        final class WithStatic {
            static String ignored = "should not appear";
            String included = "should appear";
        }

        final WithStatic obj = new WithStatic();
        final String result = new ReflectionToStringBuilder(obj, new MultilineRecursiveToStringStyle()).toString();

        assertNotNull(result);
        assertTrue(result.contains("included=should appear"));
        assertTrue(!result.contains("ignored"));
    }
}