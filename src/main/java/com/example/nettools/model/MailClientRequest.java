package com.example.nettools.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class MailClientRequest {

    @NotBlank(message = "Indica el host SMTP")
    @Pattern(regexp = "^[a-zA-Z0-9._-]{1,253}$", message = "Host SMTP no valido")
    private String host;

    @Min(value = 1, message = "Puerto minimo 1")
    @Max(value = 65535, message = "Puerto maximo 65535")
    private Integer port = 587;

    private String username;

    private String password;

    private boolean sslEnabled;

    private boolean startTlsEnabled = true;

    @Min(value = 1000, message = "Timeout minimo 1000 ms")
    @Max(value = 30000, message = "Timeout maximo 30000 ms")
    private Integer timeoutMs = 5000;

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

    public boolean isStartTlsEnabled() {
        return startTlsEnabled;
    }

    public void setStartTlsEnabled(boolean startTlsEnabled) {
        this.startTlsEnabled = startTlsEnabled;
    }

    public Integer getTimeoutMs() {
        return timeoutMs;
    }

    public void setTimeoutMs(Integer timeoutMs) {
        this.timeoutMs = timeoutMs;
    }
}
