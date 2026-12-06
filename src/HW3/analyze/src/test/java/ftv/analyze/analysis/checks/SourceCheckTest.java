package ftv.analyze.analysis.checks;

import ftv.common.dto.CheckResultDto;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SourceCheckTest {

    private final SourceCheck check = new SourceCheck();

    @Test
    void acceptsPlainC() {
        CheckResultDto result = check.run("int main(void) { return 0; }".getBytes(StandardCharsets.UTF_8));
        assertTrue(result.passed());
    }

    @Test
    void rejectsEmptyFile() {
        assertFalse(check.run(new byte[0]).passed());
    }

    @Test
    void rejectsBinary() {
        assertFalse(check.run(new byte[]{1, 0, 2, 3}).passed());
    }
}
