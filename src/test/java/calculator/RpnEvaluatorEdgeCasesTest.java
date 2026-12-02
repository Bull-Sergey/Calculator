package calculator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Расширенные модульные тесты для {@link RpnEvaluator}, проверяющие синтаксические аномалии
 * (отсутствие операторов, висячие операторы) и граничные математические вычисления.
 */
class RpnEvaluatorEdgeCasesTest {

    private Tokenizer tokenizer;
    private RpnConverter converter;
    private RpnEvaluator evaluator;

    @BeforeEach
    void setUp() {
        tokenizer = new Tokenizer();
        converter = new RpnConverter();
        evaluator = new RpnEvaluator();
    }

    /**
     * Вспомогательный метод для полного прогона строкового выражения до числового результата.
     */
    private double calculate(String expression) {
        return evaluator.evaluate(converter.convertToRpn(tokenizer.tokenize(expression)));
    }

    /**
     * Проверяет вычисление двойного и тройного унарного минуса: "--5" -> 5, "---5" -> -5.
     */
    @Test
    @DisplayName("Вычисление двойного и тройного унарного минуса")
    void testDoubleAndTripleUnaryMinus() {
        assertEquals(5.0, calculate("--5"), 1e-6);
        assertEquals(-5.0, calculate("---5"), 1e-6);
        assertEquals(7.0, calculate("--(3 + 4)"), 1e-6);
    }

    /**
     * Проверяет вычисление выражения, состоящего из одного числа (в том числе с избыточными скобками).
     */
    @Test
    @DisplayName("Вычисление одиночного числа и числа в глубоких скобках")
    void testSingleNumberAndDeepParentheses() {
        assertEquals(42.0, calculate("42"), 1e-6);
        assertEquals(-42.0, calculate("(((-42)))"), 1e-6);
    }

    /**
     * Проверяет отсутствие отрицательного нуля ("-0") при умножении отрицательного числа на ноль.
     */
    @Test
    @DisplayName("Нормализация отрицательного нуля (-0 -> 0)")
    void testNegativeZeroNormalization() {
        List<RpnEvaluator.EvaluationStep> steps = evaluator.evaluateWithSteps(
                converter.convertToRpn(tokenizer.tokenize("-5 * 0"))
        );
        String finalDisplay = steps.get(steps.size() - 1).currentRpn().get(0).value();
        assertEquals("0", finalDisplay, "Результат не должен отображаться как '-0'");
    }

    /**
     * Проверяет выброс исключения при отсутствии оператора между числами ("2 3")
     * или между числом и скобкой ("2 (3 + 4)").
     */
    @Test
    @DisplayName("Ошибка при отсутствии оператора между операндами")
    void testMissingOperatorBetweenOperands() {
        assertThrows(IllegalArgumentException.class, () -> calculate("2 3"),
                "Два числа подряд без оператора должны вызывать ошибку");
        assertThrows(IllegalArgumentException.class, () -> calculate("2 (3 + 4)"),
                "Неявное умножение без знака '*' должно вызывать ошибку");
    }

    /**
     * Проверяет выброс исключения при нехватке операндов ("5 +", "* 5", "u-").
     */
    @Test
    @DisplayName("Ошибка при висячих операторах без операндов")
    void testDanglingOperators() {
        assertThrows(IllegalArgumentException.class, () -> calculate("5 +"));
        assertThrows(IllegalArgumentException.class, () -> calculate("* 5"));
        assertThrows(IllegalArgumentException.class, () -> calculate("-"));
        assertThrows(IllegalArgumentException.class, () -> calculate("5 + * 2"));
    }
}
