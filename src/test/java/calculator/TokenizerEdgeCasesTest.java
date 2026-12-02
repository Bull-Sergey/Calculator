package calculator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Расширенные модульные тесты для {@link Tokenizer}, проверяющие граничные случаи
 * для целочисленных выражений и цепочек унарных минусов.
 */
class TokenizerEdgeCasesTest {

    private Tokenizer tokenizer;

    @BeforeEach
    void setUp() {
        tokenizer = new Tokenizer();
    }

    /**
     * Проверяет распознавание цепочки из нескольких подряд идущих унарных минусов ("---5").
     */
    @Test
    @DisplayName("Токенизация множественных подряд идущих унарных минусов")
    void testMultipleConsecutiveUnaryMinuses() {
        List<Token> tokens = tokenizer.tokenize("---5");
        assertEquals(List.of(
                new Token(Token.Type.OPERATOR, "0-"),
                new Token(Token.Type.OPERATOR, "0-"),
                new Token(Token.Type.OPERATOR, "0-"),
                new Token(Token.Type.NUMBER, "5")
        ), tokens);
    }

    /**
     * Проверяет разбор слитных выражений с многозначными целыми числами без пробелов.
     */
    @Test
    @DisplayName("Токенизация многозначных целых чисел без пробелов")
    void testMultiDigitIntegersWithoutSpaces() {
        List<Token> tokens = tokenizer.tokenize("-100*(25+750)/5");
        assertEquals(List.of(
                new Token(Token.Type.OPERATOR, "0-"),
                new Token(Token.Type.NUMBER, "100"),
                new Token(Token.Type.OPERATOR, "*"),
                new Token(Token.Type.LEFT_PAREN, "("),
                new Token(Token.Type.NUMBER, "25"),
                new Token(Token.Type.OPERATOR, "+"),
                new Token(Token.Type.NUMBER, "750"),
                new Token(Token.Type.RIGHT_PAREN, ")"),
                new Token(Token.Type.OPERATOR, "/"),
                new Token(Token.Type.NUMBER, "5")
        ), tokens);
    }

    /**
     * Проверяет выброс исключения при передаче null и любых десятичных разделителей.
     */
    @Test
    @DisplayName("Ошибка при null и десятичных точках")
    void testNullAndDecimalPoints() {
        assertThrows(IllegalArgumentException.class, () -> tokenizer.tokenize(null));
        assertThrows(IllegalArgumentException.class, () -> tokenizer.tokenize("10.0"));
        assertThrows(IllegalArgumentException.class, () -> tokenizer.tokenize("2 + ."));
    }
}
