package cl.duoc.nutrivida;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada del backend de NutriVida.
 * Al ejecutarlo se levanta Tomcat en http://localhost:8080
 * y la documentación Swagger en http://localhost:8080/swagger-ui.html
 */
@SpringBootApplication
public class NutrividaBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(NutrividaBackendApplication.class, args);
    }
}
