package org.apache.commons.lang3.builder;

import org.apache.commons.lang3.function.FailableSupplier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class AbstractSupplierTest {

    /**
     * 测试构造函数是否能正常创建实例。
     * 预期：实例不为 null，且类型正确。
     */
    @Test
    public void testConstructor_HappyPath_CreatesInstance() {
        TestAbstractSupplier<String, TestAbstractSupplier<String, ?, Exception>, Exception> supplier =
                new TestAbstractSupplier<>();

        assertNotNull(supplier);
        assertTrue(supplier instanceof AbstractSupplier);
        assertTrue(supplier instanceof FailableSupplier);
    }

    /**
     * 测试 asThis() 方法返回当前实例并正确转换为子类类型。
     * 预期：asThis() 返回的实例与 this 相同，且可以安全地作为子类使用。
     */
    @Test
    public void testAsThis_HappyPath_ReturnsThisAsSubtype() {
        TestAbstractSupplier<String, TestAbstractSupplier<String, ?, Exception>, Exception> supplier =
                new TestAbstractSupplier<>();

        TestAbstractSupplier<String, TestAbstractSupplier<String, ?, Exception>, Exception> result = supplier.asThis();

        assertSame(supplier, result, "asThis() should return the same instance");
    }

    /**
     * 测试 asThis() 在继承层次中仍保持正确的子类类型。
     * 预期：链式调用中 asThis() 始终返回正确类型的构建器。
     */
    @Test
    public void testAsThis_InInheritance_ReturnsCorrectSubtype() {
        SubTestAbstractSupplier subSupplier = new SubTestAbstractSupplier();

        SubTestAbstractSupplier result = subSupplier.asThis();

        assertSame(subSupplier, result, "asThis() should preserve concrete subclass type");
    }

    /**
     * 测试泛型类型参数 T 的灵活性：支持不同返回类型。
     * 预期：能够创建针对不同类型 T 的子类实例。
     */
    @Test
    public void testGeneric_T_AllowsDifferentResultTypes() {
        TestAbstractSupplier<String, ?, Exception> stringSupplier = new TestAbstractSupplier<>();
        TestAbstractSupplier<Integer, ?, Exception> integerSupplier = new TestAbstractSupplier<>();

        assertNotNull(stringSupplier);
        assertNotNull(integerSupplier);
    }

    /**
     * 测试泛型类型参数 E 的灵活性：支持不同异常类型。
     * 预期：能够创建抛出不同异常类型的子类实例。
     */
    @Test
    public void testGeneric_E_AllowsDifferentExceptionTypes() {
        TestAbstractSupplier<String, ?, Exception> withException = new TestAbstractSupplier<>();
        TestAbstractSupplier<String, ?, RuntimeException> withRuntimeException = new TestAbstractSupplier<>();

        assertNotNull(withException);
        assertNotNull(withRuntimeException);
    }

    // Mock implementations for testing

    /**
     * 具体子类用于测试抽象基类行为。
     */
    private static class TestAbstractSupplier<T, B extends AbstractSupplier<T, B, E>, E extends Throwable>
            extends AbstractSupplier<T, B, E> {
        // 实现抽象类以允许实例化
    }

    /**
     * 二级子类用于验证 asThis() 是否保留实际运行时类型。
     */
    private static class SubTestAbstractSupplier
            extends TestAbstractSupplier<String, SubTestAbstractSupplier, Exception> {
        // 进一步子类化以测试类型保留
    }
}