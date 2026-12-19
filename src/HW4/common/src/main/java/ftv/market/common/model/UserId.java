package ftv.market.common.model;

import ftv.market.common.exceptions.InvalidUserIdException;

public record UserId(String value) {

    public UserId {
        if (value == null || value.isBlank()) {
            throw new InvalidUserIdException("userId must not be blank");
        }
        value = value.strip();
    }
}
