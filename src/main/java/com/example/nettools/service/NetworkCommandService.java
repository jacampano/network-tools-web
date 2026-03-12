package com.example.nettools.service;

import com.example.nettools.config.CommandExecutionProperties;
import com.example.nettools.model.CommandRequest;
import com.example.nettools.model.CommandResult;
import com.example.nettools.model.ToolType;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NetworkCommandService {

    private static final Logger log = LoggerFactory.getLogger(NetworkCommandService.class);

    private final CommandExecutionProperties executionProperties;

    public NetworkCommandService(CommandExecutionProperties executionProperties) {
        this.executionProperties = executionProperties;
    }

    public CommandResult execute(CommandRequest request) {
        log.info("Inicio ejecucion herramienta de red: tool={}, target={}", request.getTool(), request.getTarget());
        validateRequest(request);

        List<String> cmd = toCommand(request);
        int timeoutSeconds = resolveExecutionTimeoutSeconds(request);
        log.info("Comando preparado: command='{}', timeoutSeconds={}", String.join(" ", cmd), timeoutSeconds);
        ProcessBuilder builder = new ProcessBuilder(cmd);
        builder.redirectErrorStream(true);

        try {
            Process process = builder.start();
            boolean finished = process.waitFor(
                timeoutSeconds,
                TimeUnit.SECONDS
            );

            if (!finished) {
                process.destroyForcibly();
                log.warn("Comando de red finalizado por timeout: command='{}', timeoutSeconds={}",
                    String.join(" ", cmd), timeoutSeconds);
                return new CommandResult(String.join(" ", cmd), -1,
                    "El comando supero el timeout de "
                        + timeoutSeconds + " segundos.", true);
            }

            String output;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                process.getInputStream(),
                StandardCharsets.UTF_8
            ))) {
                output = reader.lines().reduce("", (acc, line) -> acc + line + System.lineSeparator());
            }

            CommandResult result = new CommandResult(
                String.join(" ", cmd),
                process.exitValue(),
                output.isBlank() ? "(sin salida)" : output,
                false
            );
            log.info("Comando de red finalizado: command='{}', exitCode={}", result.command(), result.exitCode());
            return result;
        } catch (Exception ex) {
            log.error("Error ejecutando comando de red: command='{}', message={}", String.join(" ", cmd), ex.getMessage(), ex);
            return new CommandResult(
                String.join(" ", cmd),
                -1,
                "Error ejecutando comando: " + ex.getMessage(),
                false
            );
        }
    }

    private void validateRequest(CommandRequest request) {
        if (request.getTool() == ToolType.TCP_CHECK && request.getPort() == null) {
            throw new IllegalArgumentException("El puerto es obligatorio para TCP Check");
        }
        if (request.getTool() != ToolType.TCP_CHECK && request.getPort() != null) {
            request.setPort(null);
        }
        if (request.getTool() != ToolType.TRACEROUTE) {
            if (request.getTracerouteMaxHops() == null) {
                request.setTracerouteMaxHops(20);
            }
            if (request.getTracerouteTimeoutSeconds() == null) {
                request.setTracerouteTimeoutSeconds(3);
            }
        }
    }

    private List<String> toCommand(CommandRequest request) {
        String target = request.getTarget().trim();
        int count = request.getCount() != null ? request.getCount() : 4;
        int tracerouteMaxHops = request.getTracerouteMaxHops() != null ? request.getTracerouteMaxHops() : 20;
        int tracerouteTimeout = request.getTracerouteTimeoutSeconds() != null ? request.getTracerouteTimeoutSeconds() : 3;
        List<String> cmd = new ArrayList<>();

        switch (request.getTool()) {
            case PING -> {
                cmd.add("ping");
                cmd.add("-c");
                cmd.add(String.valueOf(count));
                cmd.add(target);
            }
            case TRACEROUTE -> {
                cmd.add("traceroute");
                cmd.add("-m");
                cmd.add(String.valueOf(tracerouteMaxHops));
                cmd.add("-w");
                cmd.add(String.valueOf(tracerouteTimeout));
                cmd.add(target);
            }
            case NSLOOKUP -> {
                cmd.add("nslookup");
                cmd.add(target);
            }
            case TCP_CHECK -> {
                cmd.add("nc");
                cmd.add("-vz");
                cmd.add("-w");
                cmd.add("3");
                cmd.add(target);
                cmd.add(String.valueOf(request.getPort()));
            }
            default -> throw new IllegalArgumentException("Herramienta no soportada");
        }

        return cmd;
    }

    private int resolveExecutionTimeoutSeconds(CommandRequest request) {
        int defaultTimeout = executionProperties.getTimeoutSeconds();

        if (request.getTool() != ToolType.TRACEROUTE) {
            return defaultTimeout;
        }

        int maxHops = request.getTracerouteMaxHops() != null ? request.getTracerouteMaxHops() : 20;
        int perHopTimeout = request.getTracerouteTimeoutSeconds() != null ? request.getTracerouteTimeoutSeconds() : 3;

        int calculated = maxHops * perHopTimeout;
        return Math.max(1, calculated);
    }
}
