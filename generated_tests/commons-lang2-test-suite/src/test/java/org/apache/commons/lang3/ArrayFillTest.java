package org.apache.commons.lang3;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ArrayFillTest {

    /**
     * 测试 fill 方法在正常对象数组路径下的行为：数组被正确填充，且返回原数组引用。
     */
    @Test
    public void testFill_HappyPath_ObjectArray_ReturnsFilledArray() {
        String[] array = {"a", "b", "c"};
        String[] result = ArrayFill.fill(array, "x");
        assertSame(array, result);
        assertArrayEquals(new String[]{"x", "x", "x"}, array);
    }

    /**
     * 测试 fill 方法处理 null 数组的情况：应安全返回 null 而不抛出异常。
     */
    @Test
    public void testFill_BoundaryCondition_NullArray_ReturnsNull() {
        String[] result = ArrayFill.fill((String[]) null, "value");
        assertNull(result);
    }

    /**
     * 测试 fill 方法处理空数组的情况：不抛异常，数组保持为空。
     */
    @Test
    public void testFill_BoundaryCondition_EmptyArray_ReturnsEmptyArray() {
        Integer[] array = {};
        Integer[] result = ArrayFill.fill(array, 42);
        assertSame(array, result);
        assertEquals(0, array.length);
    }

    /**
     * 测试 fill 方法对原始类型包装类数组的处理（如 Integer[]）：所有元素被正确替换。
     */
    @Test
    public void testFill_HappyPath_IntegerArray_FillsAllElements() {
        Integer[] array = {1, 2, 3};
        ArrayFill.fill(array, 0);
        assertArrayEquals(new Integer[]{0, 0, 0}, array);
    }

    /**
     * 测试 fill 方法对布尔包装类数组 Boolean[] 的填充行为。
     */
    @Test
    public void testFill_HappyPath_BooleanArray_FillsAllElements() {
        Boolean[] array = {true, false, true};
        ArrayFill.fill(array, false);
        assertArrayEquals(new Boolean[]{false, false, false}, array);
    }

    /**
     * 测试 fill 方法对自定义对象数组的填充：所有元素引用被设为相同值。
     */
    @Test
    public void testFill_HappyPath_CustomObjectArray_FillsWithSameReference() {
        Object obj1 = new Object();
        Object obj2 = new Object();
        Object[] array = {obj1, obj2, null};
        Object[] result = ArrayFill.fill(array, obj1);
        assertSame(array, result);
        for (Object elem : array) {
            assertSame(elem, obj1);
        }
    }

    /**
     * 测试 fill 方法对泛型数组填充 null 值的行为：所有元素应被设为 null。
     */
    @Test
    public void testFill_HappyPath_ArrayWithNullValue_SetsAllElementsToNull() {
        String[] array = {"a", "b", "c"};
        ArrayFill.fill(array, null);
        assertArrayEquals(new String[]{null, null, null}, array);
    }

    /**
     * 验证工具类私有构造函数是否防止实例化：尝试调用构造函数应抛出 AssertionError 或通过反射触发异常。
     */
    @Test
    public void testConstructor_Privacy_PreventsInstantiation() {
        assertThrows(Exception.class, () -> {
            ArrayFill.class.getDeclaredConstructor().newInstance();
        });
    }
}