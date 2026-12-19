package ftv.market.common.user;

public record UserId(String value) {

    public UserId {
        if (value == null || value.isBlank()) {
            throw new InvalidUserIdException("userId must not be blank");
        }
        value = value.strip();
    }
}
