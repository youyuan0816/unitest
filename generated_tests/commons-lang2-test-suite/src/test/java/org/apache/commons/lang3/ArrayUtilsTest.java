package org.apache.commons.lang3;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ArrayUtilsTest {

    /**
     * 测试构造函数是否可以被调用，并验证其弃用行为。
     * 虽然构造函数不用于标准编程，但应允许通过反射或工具调用。
     */
    @Test
    public void testConstructor_HappyPath_CanInstantiateDeprecated() {
        assertDoesNotThrow(() -> new ArrayUtils());
        assertNotNull(new ArrayUtils());
    }

    /**
     * 验证 ArrayUtils 实例化后是否为独立对象（即使不应被实例化）。
     */
    @Test
    public void testConstructor_IndependentInstances_AreNotSame() {
        ArrayUtils instance1 = new ArrayUtils();
        ArrayUtils instance2 = new ArrayUtils();
        assertNotSame(instance1, instance2);
    }

    /**
     * 验证类设计意图：工具类不应被继承或扩展使用。
     * 此处仅测试构造函数存在性，不鼓励子类化。
     */
    @Test
    public void testConstructor_DeprecatedUsage_WarnsWhenConstructed() {
        // 检查注解是否存在（编译期警告无法捕捉，但可通过反射确认）
        assertTrue(ArrayUtils.class.getConstructor().isAnnotationPresent(Deprecated.class));
    }

    /**
     * 验证构造函数文档说明：不应在标准编程中构造实例。
     * 通过实际调用静态方法来证明无需实例。
     */
    @Test
    public void testStaticMethodUsage_NoInstanceRequired_ForCloneIntArray() {
        int[] original = {2};
        int[] cloned = ArrayUtils.clone(original);

        assertNotNull(cloned);
        assertArrayEquals(original, cloned);
        assertNotSame(original, cloned);
    }

    /**
     * 边界条件测试：null 输入数组的克隆处理。
     */
    @Test
    public void testClone_NullInput_ReturnsNull() {
        int[] result = ArrayUtils.clone((int[]) null);
        assertNull(result);
    }

    /**
     * 边界条件测试：空数组克隆。
     */
    @Test
    public void testClone_EmptyArray_ReturnsNewEmptyArray() {
        int[] original = {};
        int[] cloned = ArrayUtils.clone(original);

        assertNotNull(cloned);
        assertEquals(0, cloned.length);
        assertNotSame(original, cloned);
    }

    /**
     * 原始类型数组测试：boolean[] 克隆功能正常。
     */
    @Test
    public void testClone_BooleanArray_HappyPath() {
        boolean[] original = {true, false, true};
        boolean[] cloned = ArrayUtils.clone(original);

        assertNotNull(cloned);
        assertArrayEquals(original, cloned);
        assertNotSame(original, cloned);
    }

    /**
     * 边界条件：null boolean[] 输入应返回 null。
     */
    @Test
    public void testClone_NullBooleanArray_ReturnsNull() {
        boolean[] result = ArrayUtils.clone((boolean[]) null);
        assertNull(result);
    }

    /**
     * 对象数组测试：String[] 克隆（浅拷贝）。
     */
    @Test
    public void testClone_StringArray_ShallowCopy() {
        String[] original = {"a", "b", "c"};
        String[] cloned = ArrayUtils.clone(original);

        assertNotNull(cloned);
        assertArrayEquals(original, cloned);
        assertNotSame(original, cloned);

        // 验证是浅拷贝：引用相同元素
        assertSame(original[0], cloned[0]);
    }

    /**
     * 边界条件：null String[] 输入返回 null。
     */
    @Test
    public void testClone_NullObjectArray_ReturnsNull() {
        String[] result = ArrayUtils.clone((String[]) null);
        assertNull(result);
    }

    /**
     * 边界条件：空对象数组克隆。
     */
    @Test
    public void testClone_EmptyObjectArray_ReturnsNewEmptyArray() {
        String[] original = {};
        String[] cloned = ArrayUtils.clone(original);

        assertNotNull(cloned);
        assertEquals(0, cloned.length);
        assertNotSame(original, cloned);
    }
}