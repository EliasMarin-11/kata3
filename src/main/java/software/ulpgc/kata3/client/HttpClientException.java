package software.ulpgc.kata3.client;
public class HttpClientException extends Exception {
    public enum ErrorType {
        HTTP_STATUS,
        CONNECTION_OR_TIMEOUT,
        INVALID_JSON
    }

    private final ErrorType errorType;

    public HttpClientException(ErrorType errorType, String message) {
        super(message);
        this.errorType = errorType;
    }

    public HttpClientException(ErrorType errorType, String message, Throwable cause) {
        super(message, cause);
        this.errorType = errorType;
    }

    public ErrorType errorType() { return errorType; } }
