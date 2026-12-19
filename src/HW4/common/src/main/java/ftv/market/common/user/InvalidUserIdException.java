package ftv.market.common.user;

public class InvalidUserIdException extends IllegalArgumentException {

    public InvalidUserIdException(String message) {
        super(message);
    }
}
