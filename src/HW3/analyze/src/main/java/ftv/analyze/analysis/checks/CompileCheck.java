package ftv.analyze.analysis.checks;

import ftv.analyze.analysis.BuildCheck;
import ftv.analyze.analysis.utils.CCompiler;
import ftv.common.dto.CheckResultDto;
import org.springframework.stereotype.Component;

@Component
public class CompileCheck implements BuildCheck {

    private final CCompiler compiler;

    public CompileCheck(CCompiler compiler) {
        this.compiler = compiler;
    }

    @Override
    public String name() {
        return "compile";
    }

    @Override
    public CheckResultDto run(byte[] source) {
        CCompiler.CompileResult result = compiler.compile(source);
        return new CheckResultDto(name(), result.success(), result.details());
    }
}
