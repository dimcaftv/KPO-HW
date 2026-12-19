package ftv.market.common.user;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UserIdTest {

    @Test
    void stripsValidUserId() {
        assertEquals("u1", new UserId(" u1 ").value());
    }

    @Test
    void rejectsBlankUserId() {
        assertThrows(InvalidUserIdException.class, () -> new UserId(null));
        assertThrows(InvalidUserIdException.class, () -> new UserId(" "));
    }
}
