package org.apache.commons.lang3.builder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.lang.reflect.Field;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

@TestInstance(Lifecycle.PER_CLASS)
public class ReflectionTest {

    private static class TestClass {
        public String publicField = "public";
        private String privateField = "private";
        protected String protectedField = "protected";
        String defaultField = "default";
    }

    /**
     * 测试正常路径：访问公共字段，期望成功返回字段值。
     */
    @Test
    public void testGetUnchecked_HappyPath_PublicField_ReturnsValue() throws Exception {
        final Field field = TestClass.class.getField("publicField");
        final TestClass obj = new TestClass();
        final Object result = Reflection.getUnchecked(field, obj);
        assertEquals("public", result);
    }

    /**
     * 测试边界条件：访问私有字段，通过反射设置可访问后，期望成功返回字段值。
     */
    @Test
    public void testGetUnchecked_Boundary_PrivateFieldWithAccessible_ReturnsValue() throws Exception {
        final Field field = TestClass.class.getDeclaredField("privateField");
        field.setAccessible(true);
        final TestClass obj = new TestClass();
        final Object result = Reflection.getUnchecked(field, obj);
        assertEquals("private", result);
    }

    /**
     * 测试异常情况：传入 null 字段，期望抛出 IllegalArgumentException（包装 NullPointerException）。
     */
    @Test
    public void testGetUnchecked_Exception_NullField_ThrowsIllegalArgumentException() {
        final IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> Reflection.getUnchecked(null, new Object())
        );
        assertNotNull(exception.getCause());
        assertEquals(NullPointerException.class, exception.getCause().getClass());
    }

    /**
     * 测试异常情况：访问不可访问的私有字段（未调用 setAccessible(true)），期望捕获 IllegalAccessException 并转为 IllegalArgumentException。
     */
    @Test
    public void testGetUnchecked_Exception_IllegalAccess_ThrowsIllegalArgumentException() throws Exception {
        final Field field = TestClass.class.getDeclaredField("privateField"); // 不设为可访问
        final TestClass obj = new TestClass();
        final IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> Reflection.getUnchecked(field, obj)
        );
        assertNotNull(exception.getCause());
        assertEquals(IllegalAccessException.class, exception.getCause().getClass());
    }

    /**
     * 测试正常路径：访问受保护字段，在同一包内通过反射可访问，期望成功返回值。
     */
    @Test
    public void testGetUnchecked_HappyPath_ProtectedField_ReturnsValue() throws Exception {
        final Field field = TestClass.class.getDeclaredField("protectedField");
        field.setAccessible(true);
        final TestClass obj = new TestClass();
        final Object result = Reflection.getUnchecked(field, obj);
        assertEquals("protected", result);
    }

    /**
     * 测试正常路径：访问包默认访问权限字段，通过反射设为可访问后，期望成功返回值。
     */
    @Test
    public void testGetUnchecked_HappyPath_PackagePrivateField_ReturnsValue() throws Exception {
        final Field field = TestClass.class.getDeclaredField("defaultField");
        field.setAccessible(true);
        final TestClass obj = new TestClass();
        final Object result = Reflection.getUnchecked(field, obj);
        assertEquals("default", result);
    }

    /**
     * 测试边界条件：访问静态字段（虽然方法通用，但测试其兼容性），期望正确返回值。
     */
    @Test
    public void testGetUnchecked_Boundary_StaticField_ReturnsValue() throws Exception {
        final Field field = String.class.getField("CASE_INSENSITIVE_ORDER");
        final Object result = Reflection.getUnchecked(field, null); // 静态字段实例为 null
        assertNotNull(result);
    }
}