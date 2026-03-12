package com.example.nettools.model;

public record CommandResult(String command, int exitCode, String output, boolean timeout) {
}
