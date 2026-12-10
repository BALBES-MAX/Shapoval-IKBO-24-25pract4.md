import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class Assembler {
    private static final int REQUIRED_ARGUMENTS = 2;
    private static final int MODE_INDEX = REQUIRED_ARGUMENTS;

    private Assembler() {
    }

    public static void main(String[] args) {
        try {
            run(args);
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Assembler: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void run(String[] args) throws IOException {
        if (args.length < REQUIRED_ARGUMENTS || args.length > REQUIRED_ARGUMENTS + 1) {
            throw new IllegalArgumentException("Usage: Assembler <source.csv> <output.bin> [--test|--fields]");
        }
        String mode = args.length > MODE_INDEX ? args[MODE_INDEX] : "";
        if (!mode.isEmpty() && !isMode(mode)) {
            throw new IllegalArgumentException("unknown mode: " + mode);
        }
        List<Instruction> program = parse(Files.readAllLines(Path.of(args[0])));
        byte[] binary = MachineCode.encode(program);
        Files.write(Path.of(args[1]), binary);
        if (mode.equals("--fields")) {
            program.forEach(instruction -> System.out.println(instruction.fields()));
        }
        if (mode.equals("--test")) {
            MachineCode.printBytes(binary);
        }
        System.out.println("Instructions: " + program.size());
    }

    private static boolean isMode(String mode) {
        return mode.equals("--test") || mode.equals("--fields");
    }

    static List<Instruction> parse(List<String> lines) {
        List<Instruction> program = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).split("#", 2)[0].strip();
            if (line.isEmpty()) {
                continue;
            }
            try {
                program.add(parseInstruction(line));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("line " + (i + 1) + ": " + e.getMessage(), e);
            }
        }
        return program;
    }

    private static Instruction parseInstruction(String line) {
        String[] fields = line.split(",", -1);
        Opcode opcode = parseOpcode(fields[0].strip());
        boolean hasOperand = opcode.operandBits != 0;
        int expectedFields = hasOperand ? 2 : 1;
        if (fields.length != expectedFields) {
            throw new IllegalArgumentException(opcode + " expects " + (expectedFields - 1) + " operands");
        }
        int operand = hasOperand ? parseOperand(fields[1].strip(), opcode.maxOperand()) : 0;
        return new Instruction(opcode, operand);
    }

    private static Opcode parseOpcode(String name) {
        try {
            return Opcode.valueOf(name.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("unknown opcode: " + name, e);
        }
    }

    private static int parseOperand(String value, int max) {
        if (!value.matches("[0-9]+")) {
            throw new IllegalArgumentException("expected an unsigned decimal integer: " + value);
        }
        int operand = Integer.parseInt(value);
        if (operand > max) {
            throw new IllegalArgumentException("operand must be in 0.." + max);
        }
        return operand;
    }
}
