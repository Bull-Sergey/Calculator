package calculator;

import java.util.ArrayList;
import java.util.List;

/**
 * Лексический анализатор математических выражений.
 * Преобразует входную строку в список токенов {@link Token}, поддерживая только целые числа,
 * круглые скобки, бинарные операторы и унарный минус ("0-").
 */
public class Tokenizer {

    /**
     * Разбивает строку математического выражения на последовательность токенов.
     *
     * @param expression строка с математическим выражением.
     * @return список токенов {@link Token}.
     * @throws IllegalArgumentException если строка пуста, содержит дробные числа или недопустимые символы.
     */
    public List<Token> tokenize(String expression) {
        validateNotBlank(expression);

        List<Token> tokens = new ArrayList<>();
        int index = 0;

        while (index < expression.length()) {
            char current = expression.charAt(index);

            if (Character.isWhitespace(current)) {
                index++;
            } else if (Character.isDigit(current)) {
                index = parseIntegerToken(expression, index, tokens);
            } else if (isParenthesis(current)) {
                index = parseParenthesisToken(current, index, tokens);
            } else if (isOperatorSymbol(current)) {
                index = parseOperatorToken(current, index, tokens);
            } else {
                throw new IllegalArgumentException(
                        "Недопустимый символ '" + current + "' на позиции " + index + ". Разрешены только целые числа."
                );
            }
        }

        return tokens;
    }

    /**
     * Проверяет, что входная строка не равна null и не состоит только из пробелов.
     *
     * @param expression проверяемая строка.
     * @throws IllegalArgumentException если строка пуста.
     */
    private void validateNotBlank(String expression) {
        if (expression == null || expression.isBlank()) {
            throw new IllegalArgumentException("Выражение не может быть пустым.");
        }
    }

    /**
     * Проверяет, является ли символ круглой скобкой.
     *
     * @param c проверяемый символ.
     * @return true, если символ '(' или ')'.
     */
    private boolean isParenthesis(char c) {
        return c == '(' || c == ')';
    }

    /**
     * Проверяет, зарегистрирован ли символ как оператор в перечислении {@link Operator}.
     *
     * @param c проверяемый символ.
     * @return true, если оператор поддерживается.
     */
    private boolean isOperatorSymbol(char c) {
        return Operator.fromSymbol(String.valueOf(c)).isPresent();
    }

    /**
     * Считывает целое число, состоящее только из цифр, и добавляет его в список токенов.
     *
     * @param expression исходная строка выражения.
     * @param startIndex индекс первой цифры числа.
     * @param tokens     результирующий список токенов.
     * @return индекс символа, следующего сразу за прочитанным числом.
     */
    private int parseIntegerToken(String expression, int startIndex, List<Token> tokens) {
        int i = startIndex;
        StringBuilder numberBuilder = new StringBuilder();

        while (i < expression.length() && Character.isDigit(expression.charAt(i))) {
            numberBuilder.append(expression.charAt(i));
            i++;
        }

        tokens.add(new Token(Token.Type.NUMBER, numberBuilder.toString()));
        return i;
    }

    /**
     * Создает токен открывающей или закрывающей скобки и сдвигает текущую позицию на 1.
     *
     * @param parenChar символ скобки ('(' или ')').
     * @param index     текущая позиция в строке.
     * @param tokens    результирующий список токенов.
     * @return следующая позиция в строке (index + 1).
     */
    private int parseParenthesisToken(char parenChar, int index, List<Token> tokens) {
        Token.Type type = (parenChar == '(') ? Token.Type.LEFT_PAREN : Token.Type.RIGHT_PAREN;
        tokens.add(new Token(type, String.valueOf(parenChar)));
        return index + 1;
    }

    /**
     * Создает токен оператора, определяя для символа '-', является ли он унарным или бинарным.
     *
     * @param opChar символ оператора.
     * @param index  текущая позиция в строке.
     * @param tokens список уже распознанных токенов.
     * @return следующая позиция в строке (index + 1).
     */
    private int parseOperatorToken(char opChar, int index, List<Token> tokens) {
        if (opChar == '-' && isUnaryContext(tokens)) {
            tokens.add(new Token(Token.Type.OPERATOR, Operator.UNARY_MINUS.getSymbol()));
        } else {
            tokens.add(new Token(Token.Type.OPERATOR, String.valueOf(opChar)));
        }
        return index + 1;
    }

    /**
     * Определяет, должен ли знак '-' интерпретироваться как унарный минус.
     *
     * @param tokens список уже распознанных токенов.
     * @return true, если контекст требует унарного минуса.
     */
    private boolean isUnaryContext(List<Token> tokens) {
        if (tokens.isEmpty()) {
            return true;
        }
        Token.Type lastType = tokens.get(tokens.size() - 1).type();
        return lastType == Token.Type.LEFT_PAREN || lastType == Token.Type.OPERATOR;
    }
}
