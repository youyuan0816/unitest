package org.apache.commons.lang3.builder;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

@TestInstance(Lifecycle.PER_CLASS)
public class DiffTest {

    @Test
    void testConstructorAndGetters_HappyPath_ReturnsExpectedValues() {
        final String fieldName = "testField";
        final Integer leftValue = 100;
        final Integer rightValue = 200;
        final Class<Integer> type = Integer.class;

        final Diff<Integer> diff = new Diff<>(fieldName, type) {
            @Override
            public Integer getLeft() {
                return leftValue;
            }

            @Override
            public Integer getRight() {
                return rightValue;
            }
        };

        assertEquals(fieldName, diff.getFieldName());
        assertSame(type, diff.getType());
        assertEquals(leftValue, diff.getLeft());
        assertEquals(rightValue, diff.getRight());
    }

    @Test
    void testConstructor_NullFieldName_ThrowsNullPointerException() {
        final Class<String> type = String.class;
        try {
            new Diff<>(null, type) {
                @Override
                public String getLeft() {
                    return "left";
                }

                @Override
                public String getRight() {
                    return "right";
                }
            };
            fail("Expected NullPointerException");
        } catch (final NullPointerException e) {
            assertEquals("fieldName", e.getMessage());
        }
    }

    @Test
    void testConstructor_NullType_AllowedAndReturnsNull() {
        final String fieldName = "testField";

        final Diff<Object> diff = new Diff<>(fieldName, null) {
            @Override
            public Object getLeft() {
                return "left";
            }

            @Override
            public Object getRight() {
                return "right";
            }
        };

        assertEquals(fieldName, diff.getFieldName());
        assertNull(diff.getType());
    }

    @Test
    void testToString_HappyPath_ContainsFieldNameAndValues() {
        final String fieldName = "value";
        final Integer leftValue = 5;
        final Integer rightValue = 10;

        final Diff<Integer> diff = new Diff<>(fieldName, Integer.class) {
            @Override
            public Integer getLeft() {
                return leftValue;
            }

            @Override
            public Integer getRight() {
                return rightValue;
            }
        };

        final String result = diff.toString();
        assertTrue(result.contains(fieldName));
        assertTrue(result.contains(String.valueOf(leftValue)));
        assertTrue(result.contains(String.valueOf(rightValue)));
    }

    @Test
    void testToString_LeftIsNull_ShowsNullInString() {
        final String fieldName = "optional";
        final Integer rightValue = 42;

        final Diff<Integer> diff = new Diff<>(fieldName, Integer.class) {
            @Override
            public Integer getLeft() {
                return null;
            }

            @Override
            public Integer getRight() {
                return rightValue;
            }
        };

        final String result = diff.toString();
        assertTrue(result.contains(fieldName));
        assertTrue(result.contains("null"));
        assertTrue(result.contains(String.valueOf(rightValue)));
    }

    @Test
    void testToString_RightIsNull_ShowsNullInString() {
        final String fieldName = "optional";
        final Integer leftValue = 42;

        final Diff<Integer> diff = new Diff<>(fieldName, Integer.class) {
            @Override
            public Integer getLeft() {
                return leftValue;
            }

            @Override
            public Integer getRight() {
                return null;
            }
        };

        final String result = diff.toString();
        assertTrue(result.contains(fieldName));
        assertTrue(result.contains(String.valueOf(leftValue)));
        assertTrue(result.contains("null"));
    }

    @Test
    void testToString_BothSidesNull_ShowsNullForBoth() {
        final String fieldName = "data";

        final Diff<String> diff = new Diff<>(fieldName, String.class) {
            @Override
            public String getLeft() {
                return null;
            }

            @Override
            public String getRight() {
                return null;
            }
        };

        final String result = diff.toString();
        assertTrue(result.contains(fieldName));
        assertTrue(result.contains("null"));
        assertEquals(2, countOccurrences(result, "null"));
    }

    @Test
    void testToString_TypeIsNull_DoesNotCauseError() {
        final String fieldName = "raw";

        final Diff<Object> diff = new Diff<>(fieldName, null) {
            @Override
            public Object getLeft() {
                return "A";
            }

            @Override
            public Object getRight() {
                return "B";
            }
        };

        final String result = diff.toString();
        assertTrue(result.contains(fieldName));
        assertTrue(result.contains("A"));
        assertTrue(result.contains("B"));
    }

    @Test
    void testSDiff_GettersReturnSuppliedValues() {
        final String fieldName = "list";
        final List<Integer> leftList = List.of(1, 2, 3);
        final List<Integer> rightList = List.of(4, 5, 6);

        final Diff<List<Integer>> sDiff = new SDiff<>(
                fieldName,
                () -> leftList,
                () -> rightList,
                List.class);

        assertEquals(fieldName, sDiff.getFieldName());
        assertSame(List.class, sDiff.getType());
        assertSame(leftList, sDiff.getLeft());
        assertSame(rightList, sDiff.getRight());
    }

    @Test
    void testSDiff_SerializableSupplierImplementsSerializable() {
        assertTrue(SerializableSupplier.class.isAssignableFrom(() -> "test"));
    }

    private int countOccurrences(final String str, final String substr) {
        int count = 0;
        int idx = 0;
        while ((idx = str.indexOf(substr, idx)) != -1) {
            count++;
            idx += substr.length();
        }
        return count;
    }
}