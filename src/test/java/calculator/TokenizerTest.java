package calculator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Модульные тесты для класса {@link Tokenizer} в режиме только целых чисел.
 */
class TokenizerTest {

    private Tokenizer tokenizer;

    @BeforeEach
    void setUp() {
        tokenizer = new Tokenizer();
    }

    /**
     * Проверяет корректность распознавания целых чисел, скобок, унарного ("u-") и бинарного ("-") минусов.
     */
    @Test
    @DisplayName("Токенизация целых чисел с унарным и бинарным минусом")
    void testUnaryAndBinaryMinusWithIntegers() {
        List<Token> tokens = tokenizer.tokenize("-15 * (-3 - -20)");
        assertEquals(List.of(
                new Token(Token.Type.OPERATOR, "0-"),
                new Token(Token.Type.NUMBER, "15"),
                new Token(Token.Type.OPERATOR, "*"),
                new Token(Token.Type.LEFT_PAREN, "("),
                new Token(Token.Type.OPERATOR, "0-"),
                new Token(Token.Type.NUMBER, "3"),
                new Token(Token.Type.OPERATOR, "-"),
                new Token(Token.Type.OPERATOR, "0-"),
                new Token(Token.Type.NUMBER, "20"),
                new Token(Token.Type.RIGHT_PAREN, ")")
        ), tokens);
    }

    /**
     * Проверяет выброс исключений при пустом вводе, дробных числах (с точкой или запятой) и буквах.
     */
    @Test
    @DisplayName("Запрет дробных чисел и недопустимых символов в токенизаторе")
    void testRejectDecimalsAndInvalidInput() {
        assertThrows(IllegalArgumentException.class, () -> tokenizer.tokenize(""),
                "Пустая строка должна вызывать ошибку");
        assertThrows(IllegalArgumentException.class, () -> tokenizer.tokenize("3.5 + 2"),
                "Дробное число с точкой должно вызывать ошибку");
        assertThrows(IllegalArgumentException.class, () -> tokenizer.tokenize("3,5 + 2"),
                "Дробное число с запятой должно вызывать ошибку");
        assertThrows(IllegalArgumentException.class, () -> tokenizer.tokenize(".5"),
                "Число, начинающееся с точки, должно вызывать ошибку");
        assertThrows(IllegalArgumentException.class, () -> tokenizer.tokenize("2 + x"),
                "Неизвестный символ должен вызывать ошибку");
    }
}
