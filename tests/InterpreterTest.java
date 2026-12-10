import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class InterpreterTest {
    public static void main(String[] args) throws Exception {
        checkMemory("copy", 1100, 7, 11, 42);
        checkMemory("shift", 1200, 5);
        checkSignedShift();
        checkVectors();
        var machine = new VirtualMachine(MachineCode.encode(Assembler.parse(List.of(
                "PUSH,1100", "PUSH,0", "LOAD,0", "STORE"))));
        machine.run();
        equal(100, machine.read(1100), "reading the first instruction byte as data");
        System.out.println("InterpreterTest: OK");
    }

    private static void checkSignedShift() {
        var machine = new VirtualMachine(MachineCode.encode(Assembler.parse(List.of(
                "PUSH,1200", "PUSH,2", "PUSH,1300", "LOAD,0", "SHR"))));
        machine.write(1300, -20);
        machine.run();
        equal(-5, machine.read(1200), "arithmetic shift preserves the sign");
    }

    private static void checkVectors() throws Exception {
        checkVector(1, new int[] {160, 32, 63, 0, 8, 31, 3, 9, 1, 0},
                new int[] {0, 1, 2, 3, 4, 5, 1, 0, 9, 10});
        checkVector(2, new int[] {0, 1, 1, 1, 1, 1, 0, 0, 0, 0},
                new int[] {0, 0, 1, 1, 2, 2, 3, 3, 4, 31});
        checkVector(3, new int[] {1, 2, 2, 1, 1, 1, 1, 1, 1, 0},
                new int[] {18, 17, 16, 15, 16, 15, 10, 8, 7, 4});
    }

    private static void checkVector(int example, int[] expected, int[] amounts) throws Exception {
        var machine = runFile(Path.of("examples", "vector-" + example + ".csv"));
        checkRange(machine, 2000, expected);
        checkRange(machine, 2010, amounts);
    }

    private static void checkMemory(String fixture, int start, int... expected) throws Exception {
        Path file = Path.of("tests/fixtures", fixture + ".csv");
        checkRange(runFile(file), start, expected);
    }

    private static VirtualMachine runFile(Path file) throws Exception {
        var program = Assembler.parse(Files.readAllLines(file));
        var machine = new VirtualMachine(MachineCode.encode(program));
        machine.run();
        return machine;
    }

    private static void checkRange(VirtualMachine machine, int start, int[] expected) {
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
