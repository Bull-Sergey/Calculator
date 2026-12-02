package calculator;

import java.util.ArrayList;
import java.util.List;

/**
 * Вычислитель выражений, записанных в обратной польской записи (ОПЗ).
 * Сохраняет все промежуточные шаги редукции токенов для последующей визуализации.
 */
public class RpnEvaluator {

    /**
     * Запись, представляющая один шаг вычисления (схлопывания токенов) в ОПЗ.
     *
     * @param description текстовое описание выполненного действия (например, "3 + 4 = 7").
     * @param currentRpn  состояние списка токенов после выполнения данного шага.
     */
    public record EvaluationStep(String description, List<Token> currentRpn) {}

    /**
     * Вычисляет итоговое числовое значение выражения в ОПЗ.
     *
     * @param rpnTokens список токенов в порядке ОПЗ.
     * @return вычисленное числовое значение.
     * @throws IllegalArgumentException при некорректной структуре ОПЗ.
     * @throws ArithmeticException      при делении на ноль.
     */
    public double evaluate(List<Token> rpnTokens) {
        List<EvaluationStep> steps = evaluateWithSteps(rpnTokens);
        List<Token> finalTokens = steps.get(steps.size() - 1).currentRpn();
        return Double.parseDouble(finalTokens.get(0).value());
    }

    /**
     * Пошагово вычисляет выражение в ОПЗ, возвращая историю всех промежуточных состояний.
     *
     * @param rpnTokens исходный список токенов в порядке ОПЗ.
     * @return список шагов {@link EvaluationStep}, завершающийся одним токеном с итогом.
     * @throws IllegalArgumentException при нехватке операндов или неверной структуре ОПЗ.
     */
    public List<EvaluationStep> evaluateWithSteps(List<Token> rpnTokens) {
        validateInputTokens(rpnTokens);

        List<EvaluationStep> steps = new ArrayList<>();
        List<Token> workingList = new ArrayList<>(rpnTokens);

        while (workingList.size() > 1) {
            EvaluationStep step = performSingleReduction(workingList);
            steps.add(step);
        }

        validateFinalState(workingList);

        if (steps.isEmpty()) {
            steps.add(createSingleNumberStep(workingList));
        }

        return steps;
    }

    /**
     * Проверяет, что входной список токенов ОПЗ не является null или пустым.
     *
     * @param rpnTokens проверяемый список токенов.
     */
    private void validateInputTokens(List<Token> rpnTokens) {
        if (rpnTokens == null || rpnTokens.isEmpty()) {
            throw new IllegalArgumentException("Список токенов ОПЗ не может быть пустым.");
        }
    }

    /**
     * Находит первый слева оператор в текущем списке ОПЗ и выполняет его редукцию.
     *
     * @param workingList изменяемый список токенов ОПЗ.
     * @return описание выполненного шага и снимок нового состояния списка.
     * @throws IllegalArgumentException если не найдено ни одного оператора для свертки.
     */
    private EvaluationStep performSingleReduction(List<Token> workingList) {
        for (int i = 0; i < workingList.size(); i++) {
            Token current = workingList.get(i);
            if (current.type() == Token.Type.OPERATOR) {
                Operator op = resolveOperator(current);
                return op.isUnary()
                        ? applyUnaryStep(workingList, i, op)
                        : applyBinaryStep(workingList, i, op);
            }
        }
        throw new IllegalArgumentException("Некорректная структура выражения в ОПЗ.");
    }

    /**
     * Выполняет редукцию унарного оператора над предшествующим ему числовым токеном.
     *
     * @param workingList изменяемый список токенов ОПЗ.
     * @param opIndex     индекс унарного оператора в списке.
     * @param op          экземпляр унарного оператора.
     * @return шаг вычисления с обновленным списком токенов.
     */
    private EvaluationStep applyUnaryStep(List<Token> workingList, int opIndex, Operator op) {
        if (opIndex < 1 || workingList.get(opIndex - 1).type() != Token.Type.NUMBER) {
            throw new IllegalArgumentException("Отсутствует операнд для унарного оператора " + op.getSymbol());
        }

        double operand = Double.parseDouble(workingList.get(opIndex - 1).value());
        double result = op.apply(operand);
        String formatted = formatNumber(result);
        String description = op.getSymbol() + "(" + formatNumber(operand) + ") = " + formatted;

        workingList.remove(opIndex);
        workingList.set(opIndex - 1, new Token(Token.Type.NUMBER, formatted));

        return new EvaluationStep(description, new ArrayList<>(workingList));
    }

    /**
     * Выполняет редукцию бинарного оператора над двумя предшествующими ему числовыми токенами.
     *
     * @param workingList изменяемый список токенов ОПЗ.
     * @param opIndex     индекс бинарного оператора в списке.
     * @param op          экземпляр бинарного оператора.
     * @return шаг вычисления с обновленным списком токенов.
     */
    private EvaluationStep applyBinaryStep(List<Token> workingList, int opIndex, Operator op) {
        if (opIndex < 2
                || workingList.get(opIndex - 1).type() != Token.Type.NUMBER
                || workingList.get(opIndex - 2).type() != Token.Type.NUMBER) {
            throw new IllegalArgumentException("Недостаточно операндов для оператора " + op.getSymbol());
        }

        double left = Double.parseDouble(workingList.get(opIndex - 2).value());
        double right = Double.parseDouble(workingList.get(opIndex - 1).value());
        double result = op.apply(left, right);
        String formatted = formatNumber(result);
        String description = formatNumber(left) + " " + op.getSymbol() + " " + formatNumber(right) + " = " + formatted;

        workingList.remove(opIndex);
        workingList.remove(opIndex - 1);
        workingList.set(opIndex - 2, new Token(Token.Type.NUMBER, formatted));

        return new EvaluationStep(description, new ArrayList<>(workingList));
    }

    /**
     * Проверяет, что после завершения всех редукций остался ровно один числовой токен.
     *
     * @param workingList итоговый список токенов.
     */
    private void validateFinalState(List<Token> workingList) {
        if (workingList.size() != 1 || workingList.get(0).type() != Token.Type.NUMBER) {
            throw new IllegalArgumentException("Выражение не сведено к единому числу.");
        }
    }

    /**
     * Формирует шаг вычисления для тривиального выражения, состоящего из одного числа.
     *
     * @param workingList список из одного числового токена.
     * @return шаг с отформатированным результатом.
     */
    private EvaluationStep createSingleNumberStep(List<Token> workingList) {
        String formatted = formatNumber(Double.parseDouble(workingList.get(0).value()));
        workingList.set(0, new Token(Token.Type.NUMBER, formatted));
        return new EvaluationStep("Результат: " + formatted, new ArrayList<>(workingList));
    }

    /**
     * Извлекает {@link Operator} по строковому символу токена.
     *
     * @param token токен оператора.
     * @return элемент перечисления {@link Operator}.
     */
    private Operator resolveOperator(Token token) {
        return Operator.fromSymbol(token.value())
                .orElseThrow(() -> new IllegalArgumentException("Неизвестный оператор: " + token.value()));
    }

    /**
     * Форматирует число для чистого отображения (убирает дробную часть ".0" у целых чисел).
     *
     * @param value числовое значение.
     * @return отформатированная строка.
     */
    private String formatNumber(double value) {
        if (value == -0.0) {
            value = 0.0;
        }
        if (value == (long) value) {
            return String.format("%d", (long) value);
        }
        return String.valueOf(Math.round(value * 100000.0) / 100000.0);
    }
}
