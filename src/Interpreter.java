import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Interpreter {
    private static final int REQUIRED_ARGUMENTS = 4;

    private Interpreter() {
    }

    public static void main(String[] args) {
        try {
            run(args);
        } catch (IOException | IllegalArgumentException | IllegalStateException e) {
            System.err.println("Interpreter: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void run(String[] args) throws IOException {
        if (args.length != REQUIRED_ARGUMENTS) {
            throw new IllegalArgumentException("Usage: Interpreter <program.bin> <dump.json> <start> <end>");
        }
        int start = Integer.parseInt(args[2]);
        int end = Integer.parseInt(args[3]);
        if (start < 0 || end < start || end >= VirtualMachine.MEMORY_SIZE) {
            throw new IllegalArgumentException("invalid inclusive dump range: " + start + ".." + end);
        }
        VirtualMachine machine = new VirtualMachine(Files.readAllBytes(Path.of(args[0])));
        machine.run();
        writeDump(Path.of(args[1]), machine, start, end);
    }

    private static void writeDump(Path file, VirtualMachine machine, int start, int end) throws IOException {
        try (var writer = Files.newBufferedWriter(file)) {
            writer.write("{\n");
            for (int address = start; address <= end; address++) {
                writer.write("  \"" + address + "\": " + machine.read(address));
                writer.write(address == end ? "\n" : ",\n");
            }
            writer.write("}\n");
        }
    }
}
