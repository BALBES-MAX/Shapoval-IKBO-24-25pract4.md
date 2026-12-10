import java.util.List;

final class MachineCode {
    static final int INSTRUCTION_SIZE = 3;
    static final int BYTE_BITS = 8;
    static final int BYTE_MASK = 0xff;

    private MachineCode() {
    }

    static byte[] encode(List<Instruction> program) {
        byte[] binary = new byte[program.size() * INSTRUCTION_SIZE];
        for (int i = 0; i < program.size(); i++) {
            Instruction instruction = program.get(i);
            int word = (instruction.operand() << Opcode.OPCODE_BITS) | instruction.opcode().code;
            int start = i * INSTRUCTION_SIZE;
            for (int b = 0; b < INSTRUCTION_SIZE; b++) {
                binary[start + b] = (byte) (word >>> (b * BYTE_BITS));
            }
        }
        return binary;
    }

    static Instruction decode(int word) {
        int opcodeMask = (1 << Opcode.OPCODE_BITS) - 1;
        Opcode opcode = Opcode.fromCode(word & opcodeMask);
        int operand = word >>> Opcode.OPCODE_BITS;
        if (operand > opcode.maxOperand()) {
            throw new IllegalArgumentException("nonzero reserved bits for " + opcode);
        }
        return new Instruction(opcode, operand);
    }

    static void printBytes(byte[] binary) {
        for (int i = 0; i < binary.length; i += INSTRUCTION_SIZE) {
            System.out.printf("0x%02X, 0x%02X, 0x%02X%n",
                    binary[i] & BYTE_MASK, binary[i + 1] & BYTE_MASK, binary[i + 2] & BYTE_MASK);
        }
    }
}
