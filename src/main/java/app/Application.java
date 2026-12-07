package app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import ui.MainApp;

@SpringBootApplication(scanBasePackages = {"app", "aspect", "config"})
public class Application {

    public static void main(String[] args) {
        javafx.application.Application.launch(MainApp.class, args);
    }
}