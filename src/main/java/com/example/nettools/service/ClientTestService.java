package com.example.nettools.service;

import com.example.nettools.model.ClientTestResult;
import com.example.nettools.model.DatabaseClientRequest;
import com.example.nettools.model.DatabaseType;
import com.example.nettools.model.LdapClientRequest;
import com.example.nettools.model.MailClientRequest;
import jakarta.mail.Authenticator;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Hashtable;
import java.util.Properties;
import javax.naming.NamingEnumeration;
import javax.naming.directory.SearchControls;
import javax.naming.directory.SearchResult;
import javax.naming.ldap.InitialLdapContext;
import javax.naming.ldap.StartTlsRequest;
import javax.naming.ldap.StartTlsResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ClientTestService {

    private static final Logger log = LoggerFactory.getLogger(ClientTestService.class);

    public ClientTestResult testLdap(LdapClientRequest request) {
        log.info("Inicio prueba LDAP: host={}, port={}, ssl={}, startTls={}",
            request.getHost(), request.getPort(), request.isSslEnabled(), request.isStartTlsEnabled());
        if (request.isSslEnabled() && request.isStartTlsEnabled()) {
            log.warn("Configuracion LDAP invalida: SSL y StartTLS activos a la vez");
            throw new IllegalArgumentException("No puedes activar SSL y StartTLS al mismo tiempo en LDAP");
        }

        String scheme = request.isSslEnabled() ? "ldaps" : "ldap";
        String providerUrl = scheme + "://" + request.getHost().trim() + ":" + request.getPort();

        Hashtable<String, String> env = new Hashtable<>();
        env.put(javax.naming.Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.ldap.LdapCtxFactory");
        env.put(javax.naming.Context.PROVIDER_URL, providerUrl);
        env.put("com.sun.jndi.ldap.connect.timeout", String.valueOf(request.getTimeoutMs()));
        env.put("com.sun.jndi.ldap.read.timeout", String.valueOf(request.getTimeoutMs()));

        boolean withCredentials = hasText(request.getBindDn());
        env.put(javax.naming.Context.SECURITY_AUTHENTICATION, withCredentials ? "simple" : "none");

        if (withCredentials) {
            env.put(javax.naming.Context.SECURITY_PRINCIPAL, request.getBindDn().trim());
            env.put(javax.naming.Context.SECURITY_CREDENTIALS, safeValue(request.getBindPassword()));
        }

        StartTlsResponse tls = null;
        InitialLdapContext ctx = null;
        try {
            ctx = new InitialLdapContext(env, null);
            if (request.isStartTlsEnabled()) {
                tls = (StartTlsResponse) ctx.extendedOperation(new StartTlsRequest());
                tls.negotiate();
            }

            SearchControls controls = new SearchControls();
            controls.setSearchScope(SearchControls.SUBTREE_SCOPE);
            controls.setCountLimit(5);

            String filter = hasText(request.getSearchFilter()) ? request.getSearchFilter().trim() : "(objectClass=*)";
            int count = 0;
            NamingEnumeration<SearchResult> results = ctx.search(request.getBaseDn().trim(), filter, controls);
            while (results.hasMore()) {
                results.next();
                count++;
            }

            log.info("Prueba LDAP OK: host={}, port={}, entries={}", request.getHost(), request.getPort(), count);
            return new ClientTestResult(
                "LDAP",
                true,
                "Conexion LDAP OK contra " + providerUrl + " | Base DN: " + request.getBaseDn().trim()
                    + " | Filtro: " + filter + " | Entradas encontradas (max 5): " + count
            );
        } catch (Exception ex) {
            log.error("Prueba LDAP con error: host={}, port={}, message={}",
                request.getHost(), request.getPort(), ex.getMessage(), ex);
            return new ClientTestResult(
                "LDAP",
                false,
                "Error en prueba LDAP: " + ex.getMessage()
            );
        } finally {
            if (ctx != null) {
                try {
                    ctx.close();
                } catch (Exception ignored) {
                }
            }
            if (tls != null) {
                try {
                    tls.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    public ClientTestResult testMail(MailClientRequest request) {
        log.info("Inicio prueba SMTP: host={}, port={}, ssl={}, startTls={}, auth={}",
            request.getHost(), request.getPort(), request.isSslEnabled(),
            request.isStartTlsEnabled(), hasText(request.getUsername()));
        if (request.isSslEnabled() && request.isStartTlsEnabled()) {
            log.warn("Configuracion SMTP invalida: SSL y StartTLS activos a la vez");
            throw new IllegalArgumentException("No puedes activar SSL y StartTLS al mismo tiempo en SMTP");
        }

        boolean authEnabled = hasText(request.getUsername());
        if (authEnabled && !hasText(request.getPassword())) {
            log.warn("Configuracion SMTP invalida: usuario informado sin password");
            throw new IllegalArgumentException("Si indicas usuario SMTP, debes indicar password");
        }

        Properties props = new Properties();
        props.put("mail.smtp.host", request.getHost().trim());
        props.put("mail.smtp.port", String.valueOf(request.getPort()));
        props.put("mail.smtp.connectiontimeout", String.valueOf(request.getTimeoutMs()));
        props.put("mail.smtp.timeout", String.valueOf(request.getTimeoutMs()));
        props.put("mail.smtp.auth", String.valueOf(authEnabled));

        if (request.isSslEnabled()) {
            props.put("mail.smtp.ssl.enable", "true");
        }

        if (request.isStartTlsEnabled()) {
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.starttls.required", "true");
        }

        Session session;
        if (authEnabled) {
            String username = request.getUsername().trim();
            String password = request.getPassword();
            session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(username, password);
                }
            });
        } else {
            session = Session.getInstance(props);
        }

        try (Transport transport = session.getTransport("smtp")) {
            if (authEnabled) {
                transport.connect(request.getHost().trim(), request.getPort(), request.getUsername().trim(), request.getPassword());
            } else {
                transport.connect();
            }

            log.info("Prueba SMTP OK: host={}, port={}, ssl={}, startTls={}, auth={}",
                request.getHost(), request.getPort(), request.isSslEnabled(), request.isStartTlsEnabled(), authEnabled);
            return new ClientTestResult(
                "CORREO",
                true,
                "Conexion SMTP OK contra " + request.getHost().trim() + ":" + request.getPort()
                    + " | SSL=" + request.isSslEnabled() + " | STARTTLS=" + request.isStartTlsEnabled()
                    + " | AUTH=" + authEnabled
            );
        } catch (Exception ex) {
            log.error("Prueba SMTP con error: host={}, port={}, message={}",
                request.getHost(), request.getPort(), ex.getMessage(), ex);
            return new ClientTestResult(
                "CORREO",
                false,
                "Error en prueba SMTP: " + ex.getMessage()
            );
        }
    }

    public ClientTestResult testDatabase(DatabaseClientRequest request) {
        log.info("Inicio prueba BBDD: type={}, host={}, port={}, ssl={}",
            request.getDatabaseType(), request.getHost(), request.getPort(), request.isSslEnabled());
        validateDatabaseRequest(request);

        String url = buildJdbcUrl(request);
        Properties props = new Properties();
        props.setProperty("user", request.getUsername().trim());
        props.setProperty("password", request.getPassword());
        props.setProperty("connectTimeout", String.valueOf(request.getTimeoutMs()));

        switch (request.getDatabaseType()) {
            case POSTGRES -> {
                props.setProperty("loginTimeout", String.valueOf(request.getTimeoutMs() / 1000));
                props.setProperty("ssl", String.valueOf(request.isSslEnabled()));
            }
            case MYSQL -> props.setProperty("sslMode", request.isSslEnabled() ? "REQUIRED" : "DISABLED");
            case SQLSERVER -> props.setProperty("encrypt", String.valueOf(request.isSslEnabled()));
            case ORACLE -> props.setProperty("oracle.net.CONNECT_TIMEOUT", String.valueOf(request.getTimeoutMs()));
            default -> {
            }
        }

        try {
            DriverManager.setLoginTimeout(Math.max(1, request.getTimeoutMs() / 1000));
            try (Connection ignored = DriverManager.getConnection(url, props)) {
                log.info("Prueba BBDD OK: type={}, url={}", request.getDatabaseType(), url);
                return new ClientTestResult(
                    "BBDD " + request.getDatabaseType().name(),
                    true,
                    "Conexion JDBC OK contra " + url + " | SSL=" + request.isSslEnabled()
                );
            }
        } catch (Exception ex) {
            log.error("Prueba BBDD con error: type={}, host={}, port={}, message={}",
                request.getDatabaseType(), request.getHost(), request.getPort(), ex.getMessage(), ex);
            return new ClientTestResult(
                "BBDD " + request.getDatabaseType().name(),
                false,
                "Error en prueba JDBC: " + ex.getMessage()
            );
        }
    }

    private void validateDatabaseRequest(DatabaseClientRequest request) {
        if (request.getDatabaseType() == null) {
            log.warn("Validacion BBDD: tipo no informado");
            throw new IllegalArgumentException("Selecciona tipo de base de datos");
        }

        boolean needsDatabaseName = request.getDatabaseType() == DatabaseType.POSTGRES
            || request.getDatabaseType() == DatabaseType.MYSQL
            || request.getDatabaseType() == DatabaseType.SQLSERVER;

        if (needsDatabaseName && !hasText(request.getDatabaseName())) {
            log.warn("Validacion BBDD: nombre de base de datos obligatorio para {}", request.getDatabaseType().name());
            throw new IllegalArgumentException("El nombre de base de datos es obligatorio para " + request.getDatabaseType().name());
        }

        if (request.getDatabaseType() == DatabaseType.ORACLE && !hasText(request.getServiceName())) {
            log.warn("Validacion BBDD: service name obligatorio para ORACLE");
            throw new IllegalArgumentException("El Service Name es obligatorio para ORACLE");
        }
    }

    private String buildJdbcUrl(DatabaseClientRequest request) {
        String host = request.getHost().trim();
        int port = request.getPort();

        return switch (request.getDatabaseType()) {
            case POSTGRES -> "jdbc:postgresql://" + host + ":" + port + "/" + request.getDatabaseName().trim();
            case MYSQL -> "jdbc:mysql://" + host + ":" + port + "/" + request.getDatabaseName().trim();
            case SQLSERVER -> "jdbc:sqlserver://" + host + ":" + port + ";databaseName=" + request.getDatabaseName().trim();
            case ORACLE -> "jdbc:oracle:thin:@//" + host + ":" + port + "/" + request.getServiceName().trim();
        };
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private String safeValue(String value) {
        return value == null ? "" : value;
    }
}
