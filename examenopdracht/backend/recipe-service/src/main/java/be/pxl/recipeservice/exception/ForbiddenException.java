package be.pxl.recipeservice.exception;

/** The role in the X-ROLE header is not allowed to do this: HTTP 403. */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}
