package calculator;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Основной класс JavaFX приложения калькулятора с визуализацией обратной польской записи.
 */
public class Calculator extends Application {

    /**
     * Загружает интерфейс из calculator.fxml и открывает главное окно размером 750x750 пикселей.
     *
     * @param stage главное окно приложения.
     * @throws IOException если файл разметки calculator.fxml недоступен.
     */
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Calculator.class.getResource("calculator.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 750, 750);
        stage.setTitle("Калькулятор ОПЗ (Обратная польская запись)");
        stage.setScene(scene);
        stage.setResizable(true);
        stage.show();
    }

    /**
     * Точка входа в приложение.
     *
     * @param args аргументы командной строки.
     */
    public static void main(String[] args) {
        launch(args);
    }
}
