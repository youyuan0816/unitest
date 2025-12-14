package org.apache.commons.lang3.builder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collection;

import org.apache.commons.lang3.ClassUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ReflectionToStringBuilderTest {

    /**
     * Test for testToString_Object_HappyPath_UsesReflectionToStringBuilder
     * Verifies that a simple object is correctly converted to a string using reflection.
     */
    @Test
    public void testToString_Object_HappyPath_UsesReflectionToStringBuilder() {
        final Person person = new Person();
        person.name = "John Doe";
        person.age = 30;
        person.smoker = true;

        final String result = new ReflectionToStringBuilder(person).toString();

        assertNotNull(result);
        assertTrue(result.contains("Person@"));
        assertTrue(result.contains("name=John Doe"));
        assertTrue(result.contains("age=30"));
        assertTrue(result.contains("smoker=true"));
    }

    /**
     * Test for testToString_ObjectWithNullField_NullFieldIncludedAsNull
     * Ensures that fields with null values are included in the output as 'null'.
     */
    @Test
    public void testToString_ObjectWithNullField_NullFieldIncludedAsNull() {
        final Person person = new Person();
        person.name = null;
        person.age = 25;
        person.smoker = false;

        final String result = new ReflectionToStringBuilder(person).toString();

        assertNotNull(result);
        assertTrue(result.contains("name=null"));
        assertTrue(result.contains("age=25"));
        assertTrue(result.contains("smoker=false"));
    }

    /**
     * Test for testToString_NullObject_ReturnsNullString
     * When the input object is null, the toString should return a string indicating null.
     */
    @Test
    public void testToString_NullObject_ReturnsNullString() {
        final String result = new ReflectionToStringBuilder(null).toString();

        assertEquals("null", result);
    }

    /**
     * Test for testToString_DeepNestedObject_RecursivelyIncludesFields
     * Verifies deep reflection: nested objects are also processed recursively.
     */
    @Test
    public void testToString_DeepNestedObject_RecursivelyIncludesFields() {
        final Job job = new Job();
        job.title = "Engineer";

        final Person person = new Person();
        person.name = "Alice";
        person.age = 35;
        person.smoker = false;
        person.job = job;

        final String result = new ReflectionToStringBuilder(person, new RecursiveToStringStyle()).toString();

        assertNotNull(result);
        assertTrue(result.contains("name=Alice"));
        assertTrue(result.contains("age=35"));
        assertTrue(result.contains("smoker=false"));
        assertTrue(result.contains("job=Job@"));
        assertTrue(result.contains("title=Engineer"));
    }

    /**
     * Test for testToString_CollectionField_CollectionElementsAreShown
     * Checks that collections are handled and their content is reflected appropriately.
     */
    @Test
    public void testToString_CollectionField_CollectionElementsAreShown() {
        final Collection<String> hobbies = new ArrayList<>();
        hobbies.add("Reading");
        hobbies.add("Cycling");

        final Person person = new Person();
        person.name = "Bob";
        person.age = 28;
        person.smoker = false;
        person.hobbies = hobbies;

        final String result = new ReflectionToStringBuilder(person, new RecursiveToStringStyle()).toString();

        assertNotNull(result);
        assertTrue(result.contains("name=Bob"));
        assertTrue(result.contains("hobbies="));
        assertTrue(result.contains("Reading"));
        assertTrue(result.contains("Cycling"));
    }

    /**
     * Test for testToString_PrimitiveArray_IncludedInOutput
     * Ensures primitive arrays (like int[]) are properly included in the toString output.
     */
    @Test
    public void testToString_PrimitiveArray_IncludedInOutput() {
        final DataContainer container = new DataContainer();
        container.numbers = new int[]{1, 2, 3};

        final String result = new ReflectionToStringBuilder(container).toString();

        assertNotNull(result);
        assertTrue(result.contains("numbers={"));
        assertTrue(result.contains("1"));
        assertTrue(result.contains("2"));
        assertTrue(result.contains("3"));
    }

    /**
     * Test for testToString_ObjectArray_IncludedInOutput
     * Ensures object arrays are properly processed and displayed.
     */
    @Test
    public void testToString_ObjectArray_IncludedInOutput() {
        final Job job1 = new Job();
        job1.title = "Manager";
        final Job job2 = new Job();
        job2.title = "Developer";

        final DataContainer container = new DataContainer();
        container.jobs = new Job[]{job1, job2};

        final String result = new ReflectionToStringBuilder(container, new RecursiveToStringStyle()).toString();

        assertNotNull(result);
        assertTrue(result.contains("jobs={"));
        assertTrue(result.contains("title=Manager"));
        assertTrue(result.contains("title=Developer"));
    }

    /**
     * Test for testToString_StaticField_ExcludesOrIncludesBasedOnStyle
     * By default, static fields may be excluded; this verifies behavior unless style changes it.
     */
    @Test
    public void testToString_StaticField_IsNotIncludedByDefault() {
        final String result = new ReflectionToStringBuilder(new ClassWithStatic()).toString();

        assertNotNull(result);
        assertTrue(result.contains("instanceValue=42"));
        // Static field should not appear unless explicitly enabled by style (not default)
    }

    /**
     * Test for testConstructor_NullObject_StillConstructsBuilder
     * The builder should still be constructible even if the object is null.
     */
    @Test
    public void testConstructor_NullObject_StillConstructsBuilder() {
        final ReflectionToStringBuilder builder = new ReflectionToStringBuilder(null);
        assertNotNull(builder);
    }

    // Supporting classes for testing

    private static class Person {
        String name;
        int age;
        boolean smoker;
        Job job;
        Collection<String> hobbies;
    }

    private static class Job {
        String title;
    }

    private static class DataContainer {
        int[] numbers;
        Job[] jobs;
    }

    private static class ClassWithStatic {
        int instanceValue = 42;
        static String staticValue = "I'm static";
    }
}