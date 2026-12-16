package smarthotel2.model;

/**
 * Exception custom ketika kamar tidak ditemukan.
 */
public class KamarTidakDitemukanException extends Exception {
    public KamarTidakDitemukanException(String message) {
        super(message);
    }
}