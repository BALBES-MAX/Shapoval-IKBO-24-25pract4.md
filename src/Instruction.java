record Instruction(Opcode opcode, int operand) {
    String fields() {
        String a = "A=" + opcode.code;
        return opcode.operandBits == 0 ? a : a + ", B=" + operand;
    }
}
