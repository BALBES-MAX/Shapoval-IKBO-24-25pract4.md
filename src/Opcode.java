enum Opcode {
    PUSH(4, 19), LOAD(1, 16), STORE(3, 0), SHR(5, 0);

    static final int OPCODE_BITS = 3;
    final int code;
    final int operandBits;

    Opcode(int code, int operandBits) {
        this.code = code;
        this.operandBits = operandBits;
    }

    static Opcode fromCode(int code) {
        return switch (code) {
            case 4 -> PUSH;
            case 1 -> LOAD;
            case 3 -> STORE;
            case 5 -> SHR;
            default -> throw new IllegalArgumentException("unknown opcode: " + code);
        };
    }

    int maxOperand() {
        return (1 << operandBits) - 1;
    }
}
