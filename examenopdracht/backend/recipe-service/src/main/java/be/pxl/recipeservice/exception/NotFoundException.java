package be.pxl.recipeservice.exception;

/** Something that was asked for does not exist: HTTP 404. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
