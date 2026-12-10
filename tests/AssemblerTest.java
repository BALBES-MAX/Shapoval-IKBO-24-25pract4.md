import java.util.HexFormat;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class AssemblerTest {
    public static void main(String[] args) throws Exception {
        var program = Assembler.parse(Files.readAllLines(Path.of("tests/fixtures/spec.csv")));
        var fields = program.stream().map(Instruction::fields).toList();
        check(fields.equals(List.of("A=4, B=291", "A=1, B=600", "A=3", "A=5")), fields.toString());
        check(Assembler.parse(List.of("# ignored", "", "load,65535")).size() == 1, "CSV comments");
        var hex = HexFormat.of().withUpperCase();
        check(hex.formatHex(MachineCode.encode(program)).equals("1C0900C11200030000050000"), "machine bytes");
        rejects("PUSH,524288");
        rejects("LOAD,65536");
        rejects("STORE,");
        rejects("SHR,1");
        rejects("PUSH,-1");
        rejects("UNKNOWN");
        System.out.println("AssemblerTest: OK");
    }

    private static void rejects(String line) {
        try {
            Assembler.parse(List.of(line));
            throw new AssertionError("Invalid line accepted: " + line);
        } catch (IllegalArgumentException e) {
            check(e.getMessage().startsWith("line 1:"), e.getMessage());
        }
    }

    private static void check(boolean condition, String details) {
        if (!condition) {
            throw new AssertionError(details);
        }
    }
}
