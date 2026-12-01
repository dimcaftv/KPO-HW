package ftv.analyze.analysis;

import ftv.common.dto.CheckResultDto;

public interface BuildCheck {
    CheckResultDto run(byte[] source);
}
