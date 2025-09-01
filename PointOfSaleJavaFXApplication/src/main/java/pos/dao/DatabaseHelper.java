package pos.dao;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;

public class DatabaseHelper {

    private static final HikariDataSource dataSource;

    static {
        try {
            Class.forName("org.postgresql.Driver");

            HikariConfig config = new HikariConfig();
            config.setJdbcUrl("jdbc:postgresql://ep-mute-rain-a2u3hxwo-pooler.eu-central-1.aws.neon.tech:5432/neondb?sslmode=require&channel_binding=require");
            config.setUsername("neondb_owner");
            config.setPassword("npg_boGdzn17QRgf");

            config.setMaximumPoolSize(3);
            config.setMinimumIdle(2);
            config.setIdleTimeout(60000);
            config.setMaxLifetime(300000);
            config.setConnectionTimeout(30000);
            config.setInitializationFailTimeout(-1);

            dataSource = new HikariDataSource(config);

        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            throw new RuntimeException("PostgreSQL Driver not found");
        }
    }

    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }
}
