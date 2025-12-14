package org.apache.commons.lang3.builder;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class BuilderTest {

    /**
     * Test that a concrete implementation of Builder correctly constructs the final object
     * after configuration via method chaining.
     */
    @Test
    void testBuild_HappyPath_ReturnsFullyConfiguredObject() {
        // Given: A builder with initial state
        final String fontName = "Arial";
        FontBuilder builder = new FontBuilder(fontName);

        // When: Configuration methods are chained and build is called
        final Font font = builder.bold().size(14).build();

        // Then: The resulting object reflects all configurations
        assertNotNull(font);
        assertEquals(fontName, font.getName());
        assertTrue(font.isBold());
        assertEquals(14, font.getSize());
    }

    /**
     * Test that calling build multiple times returns consistent results
     * when no further mutations occur after the first build.
     */
    @Test
    void testBuild_IdempotentAfterFinalization_ReturnsSameConfiguration() {
        // Given: A fully configured builder
        FontBuilder builder = new FontBuilder("Times").bold().size(18);

        // When: build is called twice
        final Font firstResult = builder.build();
        final Font secondResult = builder.build();

        // Then: Both results have identical properties
        assertNotNull(firstResult);
        assertNotNull(secondResult);
        assertEquals(firstResult.getName(), secondResult.getName());
        assertEquals(firstResult.getStyle(), secondResult.getStyle());
        assertEquals(firstResult.getSize(), secondResult.getSize());
        assertNotSame(firstResult, secondResult); // Different instances unless builder caches
    }

    /**
     * Test that intermediate configuration methods return the same instance
     * to allow method chaining (fluent interface).
     */
    @Test
    void testFluentInterface_ConfigurationMethods_ReturnThis() {
        // Given: A new builder instance
        FontBuilder builder = new FontBuilder("Verdana");

        // When: Calling configuration methods
        FontBuilder boldBuilder = builder.bold();
        FontBuilder sizedBuilder = boldBuilder.size(16);

        // Then: Each method returns the same instance
        assertSame(builder, boldBuilder);
        assertSame(boldBuilder, sizedBuilder);
    }

    /**
     * Test that build() returns an object in a valid state even if no additional
     * configuration methods are called beyond construction.
     */
    @Test
    void testBuild_NoAdditionalConfiguration_ReturnsDefaultConfiguredObject() {
        // Given: A builder with only default settings
        FontBuilder builder = new FontBuilder("Courier");

        // When: build is called without further configuration
        Font font = builder.build();

        // Then: Object has defaults as per constructor (plain style, size 12)
        assertNotNull(font);
        assertEquals("Courier", font.getName());
        assertFalse(font.isBold());
        assertFalse(font.isItalic());
        assertEquals(Font.PLAIN, font.getStyle());
        assertEquals(12, font.getSize());
    }

    /**
     * Test that null values are handled appropriately during configuration,
     * if applicable. In this case, font name should not be null.
     */
    @Test
    void testConstructor_NullFontName_ThrowsException() {
        // When & Then: Constructing with null font name should fail fast
        Exception exception = assertThrows(NullPointerException.class, () -> {
            new FontBuilder(null);
        });

        assertTrue(exception.getMessage().contains("fontName"));
    }

    // Supporting test classes below

    /**
     * Minimal Font-like class for testing purposes.
     */
    private static class Font {
        static final int PLAIN = 0;
        static final int BOLD = 1;
        static final int ITALIC = 2;

        private final String name;
        private final int style;
        private final int size;

        Font(String name, int style, int size) {
            this.name = name;
            this.style = style;
            this.size = size;
        }

        public String getName() {
            return name;
        }

        public int getStyle() {
            return style;
        }

        public int getSize() {
            return size;
        }

        public boolean isBold() {
            return (style & BOLD) != 0;
        }

        public boolean isItalic() {
            return (style & ITALIC) != 0;
        }
    }

    /**
     * Test implementation of Builder<Font> used to verify contract compliance.
     */
    private static class FontBuilder implements Builder<Font> {
        private String fontName;
        private int style = Font.PLAIN;
        private int size = 12;

        FontBuilder(String fontName) {
            if (fontName == null) throw new NullPointerException("fontName");
            this.fontName = fontName;
        }

        public FontBuilder bold() {
            this.style |= Font.BOLD;
            return this;
        }

        public FontBuilder italic() {
            this.style |= Font.ITALIC;
            return this;
        }

        public FontBuilder size(int size) {
            this.size = size;
            return this;
        }

        @Override
        public Font build() {
            return new Font(fontName, style, size);
        }
    }
}