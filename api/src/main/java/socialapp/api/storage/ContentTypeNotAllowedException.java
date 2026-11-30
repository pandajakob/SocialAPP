package socialapp.api.storage;

public class ContentTypeNotAllowedException extends RuntimeException {
    public ContentTypeNotAllowedException(String message) {
        super(message);
    }
}
