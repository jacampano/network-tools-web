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
import org.springframework.stereotype.Service;

@Service
public class NetworkCommandService {

    private final CommandExecutionProperties executionProperties;

    public NetworkCommandService(CommandExecutionProperties executionProperties) {
        this.executionProperties = executionProperties;
    }

    public CommandResult execute(CommandRequest request) {
        validateRequest(request);

        List<String> cmd = toCommand(request);
        ProcessBuilder builder = new ProcessBuilder(cmd);
        builder.redirectErrorStream(true);

        try {
            Process process = builder.start();
            boolean finished = process.waitFor(
                executionProperties.getTimeoutSeconds(),
                TimeUnit.SECONDS
            );

            if (!finished) {
                process.destroyForcibly();
                return new CommandResult(String.join(" ", cmd), -1,
                    "El comando supero el timeout de "
                        + executionProperties.getTimeoutSeconds() + " segundos.", true);
            }

            String output;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                process.getInputStream(),
                StandardCharsets.UTF_8
            ))) {
                output = reader.lines().reduce("", (acc, line) -> acc + line + System.lineSeparator());
            }

            return new CommandResult(
                String.join(" ", cmd),
                process.exitValue(),
                output.isBlank() ? "(sin salida)" : output,
                false
            );
        } catch (Exception ex) {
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
    }

    private List<String> toCommand(CommandRequest request) {
        String target = request.getTarget().trim();
        int count = request.getCount() != null ? request.getCount() : 4;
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
                cmd.add("20");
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
}
