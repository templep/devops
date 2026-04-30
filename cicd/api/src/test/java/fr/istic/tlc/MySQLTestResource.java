package fr.istic.tlc;

import java.util.HashMap;
import java.util.Map;

import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.utility.DockerImageName;

import io.quarkus.test.common.QuarkusTestResourceLifecycleManager;

/**
 * Testcontainers lifecycle manager : démarre un conteneur MySQL réel avant les
 * tests et injecte l'URL JDBC dans la configuration Quarkus afin que les tests
 * d'intégration s'exécutent sur une vraie base de données.
 */
public class MySQLTestResource implements QuarkusTestResourceLifecycleManager {

    private static final MySQLContainer<?> MYSQL =
            new MySQLContainer<>(DockerImageName.parse("mysql:8.0"))
                    .withDatabaseName("tlc")
                    .withUsername("tlc")
                    .withPassword("tlc");

    @Override
    public Map<String, String> start() {
        MYSQL.start();
        Map<String, String> config = new HashMap<>();
        config.put("quarkus.datasource.jdbc.url",
                MYSQL.getJdbcUrl() + "?useUnicode=true&serverTimezone=Europe/Paris");
        config.put("quarkus.datasource.username", MYSQL.getUsername());
        config.put("quarkus.datasource.password", MYSQL.getPassword());
        // Laisser Hibernate créer le schéma lors des tests (Flyway est désactivé)
        config.put("quarkus.hibernate-orm.database.generation", "drop-and-create");
        return config;
    }

    @Override
    public void stop() {
        if (MYSQL.isRunning()) {
            MYSQL.stop();
        }
    }
}
