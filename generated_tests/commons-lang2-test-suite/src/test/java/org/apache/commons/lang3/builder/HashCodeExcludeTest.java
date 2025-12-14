package org.apache.commons.lang3.builder;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class HashCodeExcludeTest {

    @Test
    public void testAnnotationRetention_RetentionPolicyRuntime_ExpectedRetention() {
        // 验证注解的保留策略为 RUNTIME，确保可以在运行时通过反射访问
        Retention retention = HashCodeExclude.class.getAnnotation(Retention.class);
        assertNotNull(retention);
        assertEquals(RetentionPolicy.RUNTIME, retention.value());
    }

    @Test
    public void testAnnotationTarget_ElementField_ExpectedTarget() {
        // 验证注解的目标类型为 FIELD，确保只能应用于字段
        Target target = HashCodeExclude.class.getAnnotation(Target.class);
        assertNotNull(target);
        ElementType[] types = target.value();
        assertEquals(1, types.length);
        assertEquals(ElementType.FIELD, types[0]);
    }

    @Test
    public void testAnnotationIsPresentOnClassDeclaration_UsageAllowedAsFieldAnnotation() {
        // 验证该注解本身被正确声明为可应用于字段，通过测试一个使用它的示例字段（通过反射模拟场景）
        // 虽然不能直接获取字段上的注解而不创建测试类，但可以确认其设计意图
        class TestClassWithExcludedField {
            @HashCodeExclude
            private String sensitiveData;
        }

        try {
            var field = TestClassWithExcludedField.class.getDeclaredField("sensitiveData");
            assertTrue(field.isAnnotationPresent(HashCodeExclude.class));
        } catch (NoSuchFieldException e) {
            throw new RuntimeException("Field should exist for testing purpose", e);
        }
    }

    @Test
    public void testAnnotationIsEmpty_NoAttributes_ReturnsNoMembers() {
        // 验证注解接口中没有定义任何元素（即空注解），符合源码中的 "// empty" 注释
        var methods = HashCodeExclude.class.getMethods();
        long nonInheritedMethods = java.util.Arrays.stream(methods)
                .filter(m -> !m.getDeclaringClass().equals(Object.class))
                .count();
        // 默认注解方法如 hashCode(), equals(), toString() 不计入；此处仅检查是否有自定义属性方法
        // Java 注解默认会包含一些方法，但我们关注的是是否有 value() 或其他成员
        long attributeMethods = java.util.Arrays.stream(methods)
                .filter(m -> !m.getName().equals("hashCode") && !m.getName().equals("equals") && !m.getName().equals("toString"))
                .count();
        // 期望：无自定义属性方法
        assertEquals(0, attributeMethods);
    }
}