import java.util.ArrayDeque;
import java.util.Deque;

final class VirtualMachine {
    static final int MEMORY_SIZE = 1 << 20;
    private final int[] memory = new int[MEMORY_SIZE];
    private final Deque<Integer> stack = new ArrayDeque<>();
    private final int programSize;

    VirtualMachine(byte[] program) {
        if (program.length % MachineCode.INSTRUCTION_SIZE != 0 || program.length > memory.length) {
            throw new IllegalArgumentException("invalid binary length: " + program.length);
        }
        programSize = program.length;
        for (int i = 0; i < programSize; i++) {
            memory[i] = Byte.toUnsignedInt(program[i]);
        }
    }

    void run() {
        for (int pc = 0; pc < programSize; pc += MachineCode.INSTRUCTION_SIZE) {
            try {
                execute(MachineCode.decode(fetch(pc)));
            } catch (IllegalArgumentException | IllegalStateException e) {
                throw new IllegalStateException("instruction at byte " + pc + ": " + e.getMessage(), e);
            }
        }
    }

    int read(long address) {
        return memory[checkedAddress(address)];
    }

    void write(int address, int value) {
        memory[checkedAddress(address)] = value;
    }

    private static int checkedAddress(long address) {
        if (address < 0 || address >= MEMORY_SIZE) {
            throw new IllegalArgumentException("memory address out of range: " + address);
        }
        return (int) address;
    }

    private int fetch(int pc) {
        int word = 0;
        for (int i = 0; i < MachineCode.INSTRUCTION_SIZE; i++) {
            int cell = memory[pc + i];
            if ((cell & ~MachineCode.BYTE_MASK) != 0) {
                throw new IllegalArgumentException("instruction cell is outside byte range at " + (pc + i));
            }
            word |= cell << (i * MachineCode.BYTE_BITS);
        }
        return word;
    }

    private void execute(Instruction instruction) {
        switch (instruction.opcode()) {
            case PUSH -> stack.push(instruction.operand());
            case LOAD -> stack.push(read((long) pop() + instruction.operand()));
            case STORE -> {
                int value = pop();
                write(pop(), value);
            }
            case SHR -> shiftRight();
        }
    }

    private void shiftRight() {
        int value = pop();
        int amount = pop();
        write(pop(), value >> amount);
    }

    private int pop() {
        if (stack.isEmpty()) {
            throw new IllegalStateException("stack underflow");
        }
        return stack.pop();
    }
}
