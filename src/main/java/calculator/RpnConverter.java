package calculator;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Конвертер выражений из инфиксной записи в обратную польскую запись (ОПЗ)
 * на базе алгоритма сортировочной станции Дейкстры.
 */
public class RpnConverter {

    /**
     * Преобразует список токенов из инфиксной нотации в постфиксную (ОПЗ).
     *
     * @param infixTokens список токенов в инфиксном порядке.
     * @return список токенов в порядке обратной польской записи.
     * @throws IllegalArgumentException при пустых или несогласованных скобках, неизвестном операторе или пустом списке.
     */
    public List<Token> convertToRpn(List<Token> infixTokens) {
        if (infixTokens == null || infixTokens.isEmpty()) {
            throw new IllegalArgumentException("Список входных токенов не может быть пустым.");
        }

        List<Token> output = new ArrayList<>();
        Deque<Token> operatorStack = new ArrayDeque<>();

        for (int i = 0; i < infixTokens.size(); i++) {
            Token current = infixTokens.get(i);
            Token previous = (i > 0) ? infixTokens.get(i - 1) : null;
            processToken(current, previous, output, operatorStack);
        }

        flushRemainingOperators(output, operatorStack);

        if (output.isEmpty()) {
            throw new IllegalArgumentException("Выражение не содержит операндов.");
        }

        return output;
    }

    /**
     * Маршрутизирует обработку отдельного токена в зависимости от его типа.
     *
     * @param token         текущий обрабатываемый токен.
     * @param previousToken предыдущий токен в инфиксной записи (может быть null для первого элемента).
     * @param output        выходной список токенов в порядке ОПЗ.
     * @param operatorStack стек для временного хранения операторов и открывающих скобок.
     */
    private void processToken(Token token, Token previousToken, List<Token> output, Deque<Token> operatorStack) {
        switch (token.type()) {
            case NUMBER -> output.add(token);
            case OPERATOR -> handleOperator(token, output, operatorStack);
            case LEFT_PAREN -> operatorStack.push(token);
            case RIGHT_PAREN -> handleRightParenthesis(previousToken, output, operatorStack);
        }
    }

    /**
     * Обрабатывает токен-оператор: выталкивает из стека в выходной список все операторы,
     * имеющие более высокий (или равный при левой ассоциативности) приоритет, после чего помещает текущий оператор в стек.
     *
     * @param operatorToken токен текущего оператора.
     * @param output        выходной список токенов в порядке ОПЗ.
     * @param operatorStack стек операторов.
     */
    private void handleOperator(Token operatorToken, List<Token> output, Deque<Token> operatorStack) {
        Operator currentOp = resolveOperator(operatorToken);

        while (!operatorStack.isEmpty() && operatorStack.peek().type() == Token.Type.OPERATOR) {
            Operator topOp = resolveOperator(operatorStack.peek());
            if (shouldPopOperator(currentOp, topOp)) {
                output.add(operatorStack.pop());
            } else {
                break;
            }
        }

        operatorStack.push(operatorToken);
    }

    /**
     * Обрабатывает закрывающую круглую скобку ')': проверяет, что скобки не пустые,
     * и переносит операторы из стека в выходной список до открывающей скобки '('.
     *
     * @param previousToken токен, стоявший непосредственно перед закрывающей скобкой.
     * @param output        выходной список токенов в порядке ОПЗ.
     * @param operatorStack стек операторов.
     * @throws IllegalArgumentException если скобки пустые "()" или отсутствует открывающая скобка.
     */
    private void handleRightParenthesis(Token previousToken, List<Token> output, Deque<Token> operatorStack) {
        if (previousToken != null && previousToken.type() == Token.Type.LEFT_PAREN) {
            throw new IllegalArgumentException("Ошибка в скобках: пустые скобки '()' недопустимы.");
        }

        boolean foundLeftParen = false;

        while (!operatorStack.isEmpty()) {
            Token top = operatorStack.pop();
            if (top.type() == Token.Type.LEFT_PAREN) {
                foundLeftParen = true;
                break;
            }
            output.add(top);
        }

        if (!foundLeftParen) {
            throw new IllegalArgumentException("Ошибка в скобках: отсутствует открывающая скобка.");
        }
    }

    /**
     * Переносит все оставшиеся в стеке операторы в выходной список после завершения чтения выражения.
     * Проверяет отсутствие незакрытых скобок в стеке.
     *
     * @param output        выходной список токенов в порядке ОПЗ.
     * @param operatorStack стек операторов.
     * @throws IllegalArgumentException если в стеке остались незакрытые скобки.
     */
    private void flushRemainingOperators(List<Token> output, Deque<Token> operatorStack) {
        while (!operatorStack.isEmpty()) {
            Token top = operatorStack.pop();
            if (top.type() == Token.Type.LEFT_PAREN || top.type() == Token.Type.RIGHT_PAREN) {
                throw new IllegalArgumentException("Ошибка в скобках: незакрытая скобка.");
            }
            output.add(top);
        }
    }

    /**
     * Определяет, нужно ли вытолкнуть оператор с вершины стека перед добавлением нового оператора.
     *
     * @param currentOp текущий обрабатываемый оператор.
     * @param topOp     оператор на вершине стека.
     * @return true, если оператор с вершины стека должен быть перенесен в выходной список.
     */
    private boolean shouldPopOperator(Operator currentOp, Operator topOp) {
        return currentOp.isRightAssociative()
                ? currentOp.getPrecedence() < topOp.getPrecedence()
                : currentOp.getPrecedence() <= topOp.getPrecedence();
    }

    /**
     * Извлекает объект {@link Operator} по строковому значению токена.
     *
     * @param token токен с типом {@link Token.Type#OPERATOR}.
     * @return соответствующий элемент перечисления {@link Operator}.
     * @throws IllegalArgumentException если символ оператора не распознан.
     */
    private Operator resolveOperator(Token token) {
        return Operator.fromSymbol(token.value())
                .orElseThrow(() -> new IllegalArgumentException("Неизвестный оператор: " + token.value()));
    }
}
