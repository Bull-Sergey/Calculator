package calculator;

import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Перечисление поддерживаемых математических операторов с их приоритетом,
 * ассоциативностью, арностью и логикой вычисления.
 */
public enum Operator {
    /** Сложение двух операндов. */
    ADD("+", 1, false, false, args -> args[0] + args[1]),
    /** Вычитание правого операнда из левого. */
    SUB("-", 1, false, false, args -> args[0] - args[1]),
    /** Умножение двух операндов. */
    MUL("*", 2, false, false, args -> args[0] * args[1]),
    /** Деление левого операнда на правый с проверкой деления на ноль. */
    DIV("/", 2, false, false, args -> {
        if (args[1] == 0) throw new ArithmeticException("Деление на ноль");
        return (double)(int) (args[0]/args[1]);
    }),
    /** Возведение левого операнда в степень правого (правоассоциативный). */
    POW("^", 3, true, false, args -> Math.pow(args[0], args[1])),
    /** Унарный минус, изменяющий знак одного операнда (высший приоритет, правоассоциативный). */
    UNARY_MINUS("0-", 4, true, true, args -> -args[0]);

    private static final Map<String, Operator> BY_SYMBOL = Stream.of(values())
            .collect(Collectors.toMap(Operator::getSymbol, Function.identity()));

    private final String symbol;
    private final int precedence;
    private final boolean rightAssociative;
    private final boolean unary;
    private final Function<double[], Double> action;

    /**
     * Конструктор элемента перечисления оператора.
     *
     * @param symbol           строковое обозначение оператора.
     * @param precedence       числовой приоритет операции.
     * @param rightAssociative true, если оператор правоассоциативный.
     * @param unary            true, если оператор унарный (принимает 1 аргумент).
     * @param action           функция вычисления результата над массивом аргументов.
     */
    Operator(String symbol, int precedence, boolean rightAssociative, boolean unary, Function<double[], Double> action) {
        this.symbol = symbol;
        this.precedence = precedence;
        this.rightAssociative = rightAssociative;
        this.unary = unary;
        this.action = action;
    }

    /**
     * Находит оператор по его строковому символу.
     *
     * @param symbol строковое обозначение оператора (например, "+" или "0-").
     * @return {@link Optional} с найденным оператором или пустой Optional, если символ неизвестен.
     */
    public static Optional<Operator> fromSymbol(String symbol) {
        return Optional.ofNullable(BY_SYMBOL.get(symbol));
    }

    /**
     * Выполняет математическую операцию над переданными операндами.
     *
     * @param args массив числовых аргументов (1 для унарного, 2 для бинарного).
     * @return результат вычисления.
     */
    public double apply(double... args) {
        return action.apply(args);
    }

    /**
     * Возвращает строковый символ оператора.
     *
     * @return символ оператора.
     */
    public String getSymbol() {
        return symbol;
    }

    /**
     * Возвращает приоритет оператора.
     *
     * @return целочисленный приоритет (чем больше, тем выше).
     */
    public int getPrecedence() {
        return precedence;
    }

    /**
     * Проверяет, является ли оператор правоассоциативным.
     *
     * @return true, если правоассоциативный, иначе false.
     */
    public boolean isRightAssociative() {
        return rightAssociative;
    }

    /**
     * Проверяет, является ли оператор унарным.
     *
     * @return true, если оператор унарный, иначе false.
     */
    public boolean isUnary() {
        return unary;
    }
}
