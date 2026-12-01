package ftv.analyze.analysis.checks;

import ftv.analyze.analysis.BuildCheck;
import ftv.common.dto.CheckResultDto;
import org.springframework.stereotype.Component;

@Component
public class SourceCheck implements BuildCheck {

    private static final int MAX_SOURCE_BYTES = 1024 * 1024;

    @Override
    public CheckResultDto run(byte[] source) {
        if (source == null || source.length == 0) {
            return new CheckResultDto("source", false, "file is empty");
        }
        if (source.length > MAX_SOURCE_BYTES) {
            return new CheckResultDto("source", false, "file is too large; max " + MAX_SOURCE_BYTES + " bytes");
        }
        for (byte b : source) {
            if (b == 0) {
                return new CheckResultDto("source", false, "file is binary, not a C source");
            }
        }
        return new CheckResultDto("source", true, "single C source, " + source.length + " bytes");
    }
}
