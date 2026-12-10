package finanzasestudiantes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Reemplaza al Main de Swing: arranca el servidor web. */
@SpringBootApplication
public class FinanzasWebApplication {
    public static void main(String[] args) {
        SpringApplication.run(FinanzasWebApplication.class, args);
    }
}
