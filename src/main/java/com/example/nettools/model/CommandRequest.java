package com.example.nettools.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class CommandRequest {

    @NotNull(message = "Selecciona una herramienta")
    private ToolType tool;

    @NotBlank(message = "Indica un destino")
    @Pattern(
        regexp = "^[a-zA-Z0-9._:-]{1,253}$",
        message = "Destino no valido"
    )
    private String target;

    @Min(value = 1, message = "Puerto minimo 1")
    @Max(value = 65535, message = "Puerto maximo 65535")
    private Integer port;

    @Min(value = 1, message = "Minimo 1 intento")
    @Max(value = 10, message = "Maximo 10 intentos")
    private Integer count = 4;

    @Min(value = 1, message = "Minimo 1 salto")
    @Max(value = 64, message = "Maximo 64 saltos")
    private Integer tracerouteMaxHops = 20;

    @Min(value = 1, message = "Timeout minimo 1 segundo")
    @Max(value = 20, message = "Timeout maximo 20 segundos")
    private Integer tracerouteTimeoutSeconds = 3;

    public ToolType getTool() {
        return tool;
    }

    public void setTool(ToolType tool) {
        this.tool = tool;
    }

    public String getTarget() {
        return target;
    }

    public void setTarget(String target) {
        this.target = target;
    }

    public Integer getPort() {
        return port;
    }

    public void setPort(Integer port) {
        this.port = port;
    }

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }

    public Integer getTracerouteMaxHops() {
        return tracerouteMaxHops;
    }

    public void setTracerouteMaxHops(Integer tracerouteMaxHops) {
        this.tracerouteMaxHops = tracerouteMaxHops;
    }

    public Integer getTracerouteTimeoutSeconds() {
        return tracerouteTimeoutSeconds;
    }

    public void setTracerouteTimeoutSeconds(Integer tracerouteTimeoutSeconds) {
        this.tracerouteTimeoutSeconds = tracerouteTimeoutSeconds;
    }
}
