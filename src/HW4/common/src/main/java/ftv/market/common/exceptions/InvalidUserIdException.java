package ftv.market.common.exceptions;

public class InvalidUserIdException extends IllegalArgumentException {

    public InvalidUserIdException(String message) {
        super(message);
    }
}
