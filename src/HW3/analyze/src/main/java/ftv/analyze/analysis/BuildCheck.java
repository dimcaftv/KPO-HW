package ftv.analyze.analysis;

import ftv.common.dto.CheckResultDto;

public interface BuildCheck {
    String name();

    CheckResultDto run(byte[] source);
}
