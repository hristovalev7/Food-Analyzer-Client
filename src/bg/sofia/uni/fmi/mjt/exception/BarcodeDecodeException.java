package bg.sofia.uni.fmi.mjt.exception;

public class BarcodeDecodeException extends Exception {
    public BarcodeDecodeException(String message) {
        super(message);
    }

    public BarcodeDecodeException(String message, Throwable cause) {
        super(message, cause);
    }
}
