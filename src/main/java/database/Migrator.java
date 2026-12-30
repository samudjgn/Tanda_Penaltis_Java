package database;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.output.MigrateResult;

public class Migrator {

    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/torneo_penaltis";
        String user = System.getenv("DB_TEST_USER");
        String password = System.getenv("DB_TEST_PASSWORD");

        MigrateResult migrate = Flyway.configure().dataSource(url, user, password).load().migrate();

        System.out.println(migrate.migrationsExecuted);
    }
}
