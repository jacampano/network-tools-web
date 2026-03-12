package com.example.nettools.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class LdapClientRequest {

    @NotBlank(message = "Indica el host LDAP")
    @Pattern(regexp = "^[a-zA-Z0-9._-]{1,253}$", message = "Host LDAP no valido")
    private String host;

    @Min(value = 1, message = "Puerto minimo 1")
    @Max(value = 65535, message = "Puerto maximo 65535")
    private Integer port = 389;

    @NotBlank(message = "Indica el Base DN")
    private String baseDn;

    private String bindDn;

    private String bindPassword;

    private String searchFilter = "(objectClass=*)";

    private boolean sslEnabled;

    private boolean startTlsEnabled;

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

    public String getBaseDn() {
        return baseDn;
    }

    public void setBaseDn(String baseDn) {
        this.baseDn = baseDn;
    }

    public String getBindDn() {
        return bindDn;
    }

    public void setBindDn(String bindDn) {
        this.bindDn = bindDn;
    }

    public String getBindPassword() {
        return bindPassword;
    }

    public void setBindPassword(String bindPassword) {
        this.bindPassword = bindPassword;
    }

    public String getSearchFilter() {
        return searchFilter;
    }

    public void setSearchFilter(String searchFilter) {
        this.searchFilter = searchFilter;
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
