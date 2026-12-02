package calculator;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.List;

/**
 * Контроллер интерфейса JavaFX, связывающий форму calculator.fxml с логикой
 * разбора выражений, перевода в ОПЗ и покадровой анимацией вычислений.
 */
public class CalculatorController {

    @FXML
    private TextField expressionField;

    @FXML
    private Button calculateButton;

    @FXML
    private Slider speedSlider;

    @FXML
    private Label speedValueLabel;

    @FXML
    private Label statusLabel;

    @FXML
    private Pane tokensPane;

    @FXML
    private Pane rpnPane;

    @FXML
    private VBox stepsContainer;

    private final Tokenizer tokenizer = new Tokenizer();
    private final RpnConverter rpnConverter = new RpnConverter();
    private final RpnEvaluator rpnEvaluator = new RpnEvaluator();
    private SequentialTransition activeAnimation;

    /**
     * Инициализирует контроллер после загрузки FXML-разметки.
     * Привязывает отображение текущего значения ползунка скорости анимации.
     * Настраивает отображение скорости анимации и фильтр ввода только для целых чисел.
     */
    @FXML
    public void initialize() {
        speedSlider.valueProperty().addListener((obs, oldVal, newVal) ->
                speedValueLabel.setText(newVal.intValue() + " мс")
        );
        configureIntegerInputFilter();
    }

    /**
     * Обрабатывает нажатие кнопки "Результат".
     * Очищает предыдущие визуальные элементы, выполняет расчеты и запускает анимацию.
     */
    @FXML
    public void onCalculateClicked() {
        resetBoard();

        String input = expressionField.getText();
        try {
            List<Token> tokens = tokenizer.tokenize(input);
            List<Token> rpnTokens = rpnConverter.convertToRpn(tokens);
            List<RpnEvaluator.EvaluationStep> steps = rpnEvaluator.evaluateWithSteps(rpnTokens);

            showInfoStatus("Выражение корректно. Идёт визуализация...");
            playFullAnimation(tokens, rpnTokens, steps);
        } catch (Exception ex) {
            showErrorStatus("Ошибка: " + ex.getMessage());
        }
    }

    /**
     * Останавливает текущую анимацию (если она выполняется) и очищает все панели отображения.
     */
    private void resetBoard() {
        if (activeAnimation != null) {
            activeAnimation.stop();
        }
        tokensPane.getChildren().clear();
        rpnPane.getChildren().clear();
        stepsContainer.getChildren().clear();
    }

    /**
     * Отображает информационное сообщение зеленого цвета в строке статуса.
     *
     * @param message текст сообщения.
     */
    private void showInfoStatus(String message) {
        statusLabel.setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold;");
        statusLabel.setText(message);
    }

    /**
     * Отображает сообщение об ошибке красного цвета в строке статуса.
     *
     * @param message текст ошибки.
     */
    private void showErrorStatus(String message) {
        statusLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
        statusLabel.setText(message);
    }

    /**
     * Собирает и запускает единую последовательную анимацию из трех этапов:
     * выделение токенов, перестроение в ОПЗ и пошаговое схлопывание в результат.
     *
     * @param tokens    список токенов исходного выражения.
     * @param rpnTokens список токенов в порядке ОПЗ.
     * @param steps     список промежуточных шагов вычисления.
     */
    private void playFullAnimation(List<Token> tokens, List<Token> rpnTokens, List<RpnEvaluator.EvaluationStep> steps) {
        double durationMs = speedSlider.getValue();
        SequentialTransition masterSequence = new SequentialTransition();

        animateInfixTokens(tokens, durationMs, masterSequence);
        animateRpnTokens(rpnTokens, durationMs, masterSequence);
        animateEvaluationSteps(steps, durationMs, masterSequence);

        String finalResult = steps.get(steps.size() - 1).currentRpn().get(0).value();
        masterSequence.setOnFinished(e -> showInfoStatus("Готово! Итоговый результат: " + finalResult));

        activeAnimation = masterSequence;
        activeAnimation.play();
    }

    /**
     * Этап 1: Плавно выделяет токены из верхней строки ввода и выстраивает их в ряд.
     *
     * @param tokens     список исходных токенов.
     * @param durationMs длительность анимации одного элемента в миллисекундах.
     * @param sequence   главная последовательность анимаций.
     */
    private void animateInfixTokens(List<Token> tokens, double durationMs, SequentialTransition sequence) {
        double currentX = 15.0;
        for (int i = 0; i < tokens.size(); i++) {
            Token token = tokens.get(i);
            Label badge = createTokenBadge(token);
            double startX = Math.min(i * 28.0 + 15.0, 620.0);
            double targetX = currentX;
            currentX += calculateBadgeWidth(token);

            tokensPane.getChildren().add(badge);
            placeAndAnimateDrop(badge, startX, targetX, -35.0, durationMs, sequence);
        }
    }

    /**
     * Этап 2: Плавно выстраивает токены в порядке обратной польской записи (ОПЗ).
     *
     * @param rpnTokens  список токенов в порядке ОПЗ.
     * @param durationMs длительность анимации одного элемента в миллисекундах.
     * @param sequence   главная последовательность анимаций.
     */
    private void animateRpnTokens(List<Token> rpnTokens, double durationMs, SequentialTransition sequence) {
        double rpnX = 15.0;
        for (Token token : rpnTokens) {
            Label badge = createTokenBadge(token);
            double targetX = rpnX;
            rpnX += calculateBadgeWidth(token);

            rpnPane.getChildren().add(badge);
            placeAndAnimateDrop(badge, targetX, targetX, -30.0, durationMs * 0.7, sequence);
        }
    }

    /**
     * Позиционирует бейдж токена и добавляет анимацию его плавного перемещения и проявления.
     *
     * @param badge      графический элемент токена.
     * @param startX     начальная координата X.
     * @param targetX    конечная координата X.
     * @param startY     начальная координата Y.
     * @param durationMs длительность анимации в миллисекундах.
     * @param sequence   главная последовательность анимаций.
     */
    private void placeAndAnimateDrop(Label badge, double startX, double targetX, double startY,
                                     double durationMs, SequentialTransition sequence) {
        double targetY = 18.0;
        if (durationMs <= 0) {
            badge.setLayoutX(targetX);
            badge.setLayoutY(targetY);
            badge.setOpacity(1.0);
            return;
        }

        badge.setLayoutX(startX);
        badge.setLayoutY(startY);
        badge.setOpacity(0.0);

        TranslateTransition move = new TranslateTransition(Duration.millis(durationMs), badge);
        move.setToX(targetX - startX);
        move.setToY(targetY - startY);

        FadeTransition fade = new FadeTransition(Duration.millis(durationMs), badge);
        fade.setToValue(1.0);

        sequence.getChildren().add(new ParallelTransition(move, fade));
    }

    /**
     * Этап 3: Создает и анимирует строчки с промежуточными результатами слияния токенов.
     *
     * @param steps      список промежуточных шагов вычисления.
     * @param durationMs длительность анимации одной строки в миллисекундах.
     * @param sequence   главная последовательность анимаций.
     */
    private void animateEvaluationSteps(List<RpnEvaluator.EvaluationStep> steps, double durationMs,
                                        SequentialTransition sequence) {
        for (int s = 0; s < steps.size(); s++) {
            boolean isFinal = (s == steps.size() - 1);
            HBox stepRow = buildStepRow(s + 1, steps.get(s), isFinal);
            stepsContainer.getChildren().add(stepRow);

            if (durationMs <= 0) {
                stepRow.setOpacity(1.0);
                stepRow.setTranslateY(0.0);
            } else {
                stepRow.setOpacity(0.0);
                stepRow.setTranslateY(-15.0);

                FadeTransition fadeRow = new FadeTransition(Duration.millis(durationMs), stepRow);
                fadeRow.setToValue(1.0);

                TranslateTransition slideRow = new TranslateTransition(Duration.millis(durationMs), stepRow);
                slideRow.setToY(0.0);

                sequence.getChildren().add(new ParallelTransition(fadeRow, slideRow));
            }
        }
    }

    /**
     * Формирует горизонтальный контейнер (строку) для одного шага вычисления ОПЗ.
     *
     * @param stepNumber порядковый номер шага.
     * @param step       данные о шаге вычисления.
     * @param isFinal    признак того, что этот шаг является финальным результатом.
     * @return настроенный контейнер {@link HBox}.
     */
    private HBox buildStepRow(int stepNumber, RpnEvaluator.EvaluationStep step, boolean isFinal) {
        HBox stepRow = new HBox(10.0);
        stepRow.setAlignment(Pos.CENTER_LEFT);
        stepRow.setStyle("-fx-background-color: #ffffff; -fx-padding: 10; -fx-border-color: "
                + (isFinal ? "#22c55e" : "#cbd5e1") + "; -fx-border-radius: 6; -fx-background-radius: 6;");

        Label actionLabel = new Label("Шаг " + stepNumber + " [" + step.description() + "]:");
        actionLabel.setMinWidth(210.0);
        actionLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");
        stepRow.getChildren().add(actionLabel);

        for (Token token : step.currentRpn()) {
            Label tokenBadge = createTokenBadge(token);
            if (isFinal) { applyFinalResultStyle(tokenBadge);
            }
            stepRow.getChildren().add(tokenBadge);
        }
        return stepRow;
    }
    /**
     * Вычисляет ширину смещения по оси X для размещения следующего бейджа токена.
     *
     * @param token объект токена.
     * @return ширина шага в пикселях.
     */
    private double calculateBadgeWidth(Token token) {
        return Math.max(42.0, token.value().length() * 11.0 + 22.0);
    }
    /**
     * Применяет акцентный зеленый стиль к бейджу финального результата.
     *
     * @param badge графический бейдж итогового числа.
     */
    private void applyFinalResultStyle(Label badge) {
        badge.setStyle("-fx-background-color: #dcfce7; -fx-border-color: #16a34a; "
                + "-fx-text-fill: #14532d; -fx-font-weight: bold; -fx-padding: 6 12; "
                + "-fx-background-radius: 6; -fx-border-radius: 6;");
    }
    /**
     * Создает визуальный бейдж для токена с цветовой кодировкой по его типу.
     *
     * @param token объект токена.
     * @return настроенный компонент {@link Label}.
     */
    private Label createTokenBadge(Token token) {
        Label label = new Label(token.value());
        label.setAlignment(Pos.CENTER);
        label.setMinWidth(34.0);
        label.setPrefHeight(36.0);
        String colorStyle = switch (token.type()) {
            case NUMBER -> "-fx-background-color: #eff6ff; -fx-border-color: #3b82f6; -fx-text-fill: #1e3a8a;";
            case OPERATOR -> {
                boolean isUnary = Operator.UNARY_MINUS.getSymbol().equals(token.value());
                yield isUnary
                        ? "-fx-background-color: #fae8ff; -fx-border-color: #d946ef; -fx-text-fill: #701a75;"
                        : "-fx-background-color: #fef3c7; -fx-border-color: #f59e0b; -fx-text-fill: #78350f;";
            }
            case LEFT_PAREN, RIGHT_PAREN -> "-fx-background-color: #f1f5f9; -fx-border-color: #64748b; -fx-text-fill: #334155;";
        };
        label.setStyle(colorStyle + " -fx-font-weight: bold; -fx-font-size: 14px; "
                + "-fx-padding: 5 10; -fx-background-radius: 6; -fx-border-radius: 6;");
        return label;
    }
    /**
     * Устанавливает фильтр на поле ввода выражения, запрещающий ввод точек, запятых и букв.
     * Разрешены только цифры, пробелы, круглые скобки и поддерживаемые операторы (+, -, *, /, ^).
     */
    private void configureIntegerInputFilter() {
        expressionField.setTextFormatter(new javafx.scene.control.TextFormatter<>(change -> {
            String newText = change.getControlNewText();
            if (newText.matches("[0-9+\\-*/^()\\s]*")) {
                return change;
            }
            return null;
        }));
    }
}
