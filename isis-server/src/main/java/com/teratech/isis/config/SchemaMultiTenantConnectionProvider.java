package com.teratech.isis.config;

import org.hibernate.engine.jdbc.connections.spi.MultiTenantConnectionProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Objects;
import java.util.regex.Pattern;

@Component
public class SchemaMultiTenantConnectionProvider implements MultiTenantConnectionProvider<String> {

    private static final Logger log = LoggerFactory.getLogger(SchemaMultiTenantConnectionProvider.class);
    private static final Pattern VALID_SCHEMA_PATTERN = Pattern.compile("^[a-z][a-z0-9_]{0,62}$");

    private final DataSource dataSource;

    public SchemaMultiTenantConnectionProvider(DataSource dataSource) {
        this.dataSource = Objects.requireNonNull(dataSource, "dataSource must not be null");
    }

    @Override
    public Connection getAnyConnection() throws SQLException {
        return dataSource.getConnection();
    }

    @Override
    public void releaseAnyConnection(Connection connection) throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }

    @Override
    public Connection getConnection(String tenantIdentifier) throws SQLException {
        String schema = sanitizeSchema(tenantIdentifier);
        log.trace("Acquisition de connexion pour le schéma {}", schema);

        Connection connection = getAnyConnection();
        try {
            setSearchPath(connection, schema);
            return connection;
        } catch (SQLException | RuntimeException e) {
            log.error("Impossible de positionner search_path sur le schéma {}", schema, e);
            closeQuietly(connection);
            throw e;
        }
    }

    @Override
    public void releaseConnection(String tenantIdentifier, Connection connection) throws SQLException {
        log.trace("Libération de connexion pour le schéma {}", tenantIdentifier);
        try {
            if (connection != null && !connection.isClosed()) {
                String defaultSchema = sanitizeSchema(com.teratech.config.TenantContext.DEFAULT_TENANT);
                setSearchPath(connection, defaultSchema);
            }
        } catch (SQLException e) {
            log.warn("Impossible de réinitialiser search_path vers {}", com.teratech.config.TenantContext.DEFAULT_TENANT, e);
        } finally {
            releaseAnyConnection(connection);
        }
    }

    private void setSearchPath(Connection connection, String schema) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            // Identifiant validé et encadré par des guillemets doubles
            statement.execute("SET search_path TO \"" + schema + "\"");
        }
    }

    private String sanitizeSchema(String rawTenant) {
        if (rawTenant == null) {
            throw new IllegalArgumentException("Identifiant de tenant nul");
        }
        String normalized = rawTenant.trim().toLowerCase();
        if (!VALID_SCHEMA_PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException("Nom de schéma invalide : " + rawTenant);
        }
        return normalized;
    }

    private void closeQuietly(Connection connection) {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException closeEx) {
                log.debug("Erreur lors de la fermeture de la connexion après échec", closeEx);
            }
        }
    }

    @Override
    public boolean supportsAggressiveRelease() {
        return false;
    }

    @Override
    public boolean isUnwrappableAs(Class<?> unwrapType) {
        return unwrapType != null && (
                unwrapType.isInstance(this) || DataSource.class.isAssignableFrom(unwrapType)
        );
    }

    @Override
    public <T> T unwrap(Class<T> unwrapType) {
        if (unwrapType == null) {
            return null;
        }
        if (unwrapType.isInstance(this)) {
            return unwrapType.cast(this);
        }
        if (DataSource.class.isAssignableFrom(unwrapType)) {
            return unwrapType.cast(dataSource);
        }
        return null;
    }
}