package calculator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * тесты , проверяющие сложные приоритеты,
 * вложенные и пустые скобки, а также пустые списки токенов.
 */
class RpnConverterEdgeCasesTest {

    private Tokenizer tokenizer;
    private RpnConverter converter;

    @BeforeEach
    void setUp() {
        tokenizer = new Tokenizer();
        converter = new RpnConverter();
    }

    /**
     * Проверяет перевод выражения с двойным унарным минусом перед скобкой: "--(3 + 4)".
     */
    @Test
    @DisplayName("Перевод двойного унарного минуса перед скобками в ОПЗ")
    void testDoubleUnaryBeforeParentheses() {
        List<Token> rpn = converter.convertToRpn(tokenizer.tokenize("--(3 + 4)"));
        String rpnStr = rpn.stream().map(Token::value).collect(Collectors.joining(" "));
        assertEquals("3 4 + 0- 0-", rpnStr);
    }

    /**
     * Проверяет приоритет унарного минуса над возведением в степень: "-2 ^ 2" -> "2 0- 2 ^".
     */
    @Test
    @DisplayName("Приоритет унарного минуса относительно возведения в степень")
    void testUnaryMinusAndPowerPrecedence() {
        List<Token> rpn = converter.convertToRpn(tokenizer.tokenize("-2 ^ 2"));
        String rpnStr = rpn.stream().map(Token::value).collect(Collectors.joining(" "));
        assertEquals("2 0- 2 ^", rpnStr);
    }

    /**
     * Проверяет обработку пустых скобок "()", в том числе внутри составных выражений ("5 + ()", "2 * (3 - ())"),
     * а также пустого или null списка токенов.
     */
    @Test
    @DisplayName("Ошибка при пустых скобках в любом месте выражения и пустом вводе")
    void testEmptyParenthesesAndEmptyInput() {
        assertThrows(IllegalArgumentException.class,
                () -> converter.convertToRpn(Collections.emptyList()),
                "Пустой список токенов должен вызывать ошибку");
        assertThrows(IllegalArgumentException.class,
                () -> converter.convertToRpn(null),
                "Передача null должна вызывать ошибку");
        assertThrows(IllegalArgumentException.class,
                () -> converter.convertToRpn(tokenizer.tokenize("()")),
                "Одиночные пустые скобки '()' должны вызывать ошибку");
        assertThrows(IllegalArgumentException.class,
                () -> converter.convertToRpn(tokenizer.tokenize("5 + ()")),
                "Пустые скобки после оператора '5 + ()' должны вызывать ошибку");
        assertThrows(IllegalArgumentException.class,
                () -> converter.convertToRpn(tokenizer.tokenize("2 * (3 - ())")),
                "Вложенные пустые скобки '2 * (3 - ())' должны вызывать ошибку");
    }
}
