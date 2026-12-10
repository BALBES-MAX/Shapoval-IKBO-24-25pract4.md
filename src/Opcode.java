enum Opcode {
    PUSH(4, 19), LOAD(1, 16), STORE(3, 0), SHR(5, 0);

    static final int OPCODE_BITS = 3;
    final int code;
    final int operandBits;

    Opcode(int code, int operandBits) {
        this.code = code;
        this.operandBits = operandBits;
    }

    int maxOperand() {
        return (1 << operandBits) - 1;
    }
}
