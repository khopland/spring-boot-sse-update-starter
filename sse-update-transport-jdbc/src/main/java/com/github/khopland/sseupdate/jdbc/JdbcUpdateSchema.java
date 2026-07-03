package com.github.khopland.sseupdate.jdbc;

import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import javax.sql.DataSource;

/** Explicit schema initializer for applications that do not manage the tables with migrations. */
public final class JdbcUpdateSchema {
    private JdbcUpdateSchema() {}

    public static void initialize(DataSource dataSource) {
        var populator = new ResourceDatabasePopulator(
                new ClassPathResource("com/github/khopland/sseupdate/jdbc/schema.sql")
        );
        populator.execute(dataSource);
    }
}
