import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class InterpreterTest {
    public static void main(String[] args) throws Exception {
        checkMemory("copy", 1100, 7, 11, 42);
        var machine = new VirtualMachine(MachineCode.encode(Assembler.parse(List.of(
                "PUSH,1100", "PUSH,0", "LOAD,0", "STORE"))));
        machine.run();
        equal(100, machine.read(1100), "reading the first instruction byte as data");
        System.out.println("InterpreterTest: OK");
    }

    private static void checkMemory(String fixture, int start, int... expected) throws Exception {
        Path file = Path.of("tests/fixtures", fixture + ".csv");
        var program = Assembler.parse(Files.readAllLines(file));
        var machine = new VirtualMachine(MachineCode.encode(program));
        machine.run();
        for (int i = 0; i < expected.length; i++) {
            equal(expected[i], machine.read(start + i), "address " + (start + i));
        }
    }

    private static void equal(int expected, int actual, String details) {
        if (actual != expected) {
            throw new AssertionError(details + " expected " + expected + ", got " + actual);
        }
    }
}
