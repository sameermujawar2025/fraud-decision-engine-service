package com.tao.orchestrator.exception;

public class DownstreamException extends RuntimeException {
    private final String service;
    private final int status;

    public DownstreamException(String service, int status, String message) {
        super(message);
        this.service = service;
        this.status = status;
    }

    public String getService() { return service; }
    public int getStatus() { return status; }
}
