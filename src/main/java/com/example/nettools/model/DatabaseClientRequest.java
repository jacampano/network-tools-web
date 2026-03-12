package com.example.nettools.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class DatabaseClientRequest {

    @NotNull(message = "Selecciona tipo de base de datos")
    private DatabaseType databaseType = DatabaseType.POSTGRES;

    @NotBlank(message = "Indica el host de la base de datos")
    @Pattern(regexp = "^[a-zA-Z0-9._-]{1,253}$", message = "Host de base de datos no valido")
    private String host;

    @Min(value = 1, message = "Puerto minimo 1")
    @Max(value = 65535, message = "Puerto maximo 65535")
    private Integer port = 5432;

    private String databaseName;

    private String serviceName;

    @NotBlank(message = "Indica el usuario de la base de datos")
    private String username;

    @NotBlank(message = "Indica el password de la base de datos")
    private String password;

    private boolean sslEnabled;

    @Min(value = 1000, message = "Timeout minimo 1000 ms")
    @Max(value = 30000, message = "Timeout maximo 30000 ms")
    private Integer timeoutMs = 5000;

    public DatabaseType getDatabaseType() {
        return databaseType;
    }

    public void setDatabaseType(DatabaseType databaseType) {
        this.databaseType = databaseType;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public Integer getPort() {
        return port;
    }

    public void setPort(Integer port) {
        this.port = port;
    }

    public String getDatabaseName() {
        return databaseName;
    }

    public void setDatabaseName(String databaseName) {
        this.databaseName = databaseName;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isSslEnabled() {
        return sslEnabled;
    }

    public void setSslEnabled(boolean sslEnabled) {
        this.sslEnabled = sslEnabled;
    }

    public Integer getTimeoutMs() {
        return timeoutMs;
    }

    public void setTimeoutMs(Integer timeoutMs) {
        this.timeoutMs = timeoutMs;
    }
}
