/**
 * Описание модуля приложения калькулятора с визуализацией обратной польской записи.
 */
module calculator {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.junit.jupiter.api;

    opens calculator to javafx.fxml, org.junit.platform.commons;
    exports calculator;
}
