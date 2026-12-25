package ml.kalanblowso.reporting.application.service;

public class UnauthorizedExportException extends RuntimeException {
    public UnauthorizedExportException(String message) {
        super(message);
    }
}
