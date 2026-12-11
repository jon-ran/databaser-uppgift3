
package gym;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;

public class JpaUtil {

    private static final HikariDataSource dataSource;
    private static final EntityManagerFactory entityManagerFactory;

    static {
        HikariConfig config = new HikariConfig();

        config.setJdbcUrl(
                System.getenv().getOrDefault(
                        "DB_URL",
                        "jdbc:mysql://localhost:3306/gymdb"
                )
        );

        config.setUsername(
                System.getenv().getOrDefault("DB_USER", "root")
        );

        config.setPassword(
                System.getenv("DB_PASSWORD")
        );

        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setPoolName("GymHikariPool");

        dataSource = new HikariDataSource(config);

        Map<String, Object> properties = new HashMap<>();
        properties.put("jakarta.persistence.nonJtaDataSource", dataSource);

        System.out.println(
                "persistence.xml hittad: " +
                        JpaUtil.class.getClassLoader()
                                .getResource("META-INF/persistence.xml")
        );

        entityManagerFactory =
                Persistence.createEntityManagerFactory("gymPU", properties);
    }

    public static EntityManagerFactory getEntityManagerFactory() {
        return entityManagerFactory;
    }

    public static void close() {
        if (entityManagerFactory.isOpen()) {
            entityManagerFactory.close();
        }

        if (!dataSource.isClosed()) {
            dataSource.close();
        }
    }
}
