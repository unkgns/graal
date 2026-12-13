/*
 * Copyright (c) 2026, Oracle and/or its affiliates. All rights reserved.
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 * This code is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 only, as
 * published by the Free Software Foundation.  Oracle designates this
 * particular file as subject to the "Classpath" exception as provided
 * by Oracle in the LICENSE file that accompanied this code.
 *
 * This code is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 * version 2 for more details (a copy is included in the LICENSE file that
 * accompanied this code).
 *
 * You should have received a copy of the GNU General Public License version
 * 2 along with this work; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin St, Fifth Floor, Boston, MA 02110-1301 USA.
 *
 * Please contact Oracle, 500 Oracle Parkway, Redwood Shores, CA 94065 USA
 * or visit www.oracle.com if you need additional information or have any
 * questions.
 */
package jdk.graal.compiler.asm.riscv64;

import jdk.graal.compiler.asm.AbstractAddress;
import jdk.graal.compiler.asm.Assembler;
import jdk.graal.compiler.asm.Label;
import jdk.graal.compiler.debug.GraalError;
import jdk.vm.ci.code.Register;
import jdk.vm.ci.code.TargetDescription;
import jdk.vm.ci.riscv64.RISCV64;

/**
 * Minimal RV64IM assembler for the scalar operations implemented by the Graal RISC-V backend.
 */
public class RISCV64Assembler extends Assembler<RISCV64.CPUFeature> {

    private static final int OPCODE_LOAD = 0x03;
    private static final int OPCODE_IMMEDIATE = 0x13;
    private static final int OPCODE_AUIPC = 0x17;
    private static final int OPCODE_IMMEDIATE_WORD = 0x1B;
    private static final int OPCODE_STORE = 0x23;
    private static final int OPCODE_REGISTER = 0x33;
    private static final int OPCODE_ADD_WORD = 0x3B;
    private static final int OPCODE_JALR = 0x67;

    public RISCV64Assembler(TargetDescription target) {
        super(target, ((RISCV64) target.arch).getFeatures());
    }

    public void nop() {
        addi(RISCV64.x0, RISCV64.x0, 0);
    }

    /**
     * Materializes an arbitrary 64-bit constant. The byte-at-a-time sequence is intentionally
     * simple; peephole optimization can be added once the backend has a macro assembler.
     */
    public void li(Register rd, long value) {
        if (value >= -2048 && value <= 2047) {
            addi(rd, RISCV64.x0, (int) value);
            return;
        }
        addi(rd, RISCV64.x0, (int) ((value >>> 56) & 0xFF));
        for (int shift = 48; shift >= 0; shift -= 8) {
            slli(rd, rd, 8);
            int bits = (int) ((value >>> shift) & 0xFF);
            if (bits != 0) {
                ori(rd, rd, bits);
            }
        }
    }

    public void ret() {
        jalr(RISCV64.x0, RISCV64.x1, 0);
    }

    public void addi(Register rd, Register rs1, int immediate) {
        assert isSigned12(immediate) : immediate;
        emitInt(encodeI(immediate, rs1, 0, rd, OPCODE_IMMEDIATE));
    }

    public void auipc(Register rd, int immediate) {
        assert immediate >= 0 && immediate <= 0xFFFFF : immediate;
        emitInt((immediate << 12) | (registerNumber(rd) << 7) | OPCODE_AUIPC);
    }

    public void add(Register rd, Register rs1, Register rs2) {
        emitInt(encodeR(0, rs2, rs1, 0, rd, OPCODE_REGISTER));
    }

    public void addw(Register rd, Register rs1, Register rs2) {
        emitInt(encodeR(0, rs2, rs1, 0, rd, OPCODE_ADD_WORD));
    }

    public void sub(Register rd, Register rs1, Register rs2) {
        emitInt(encodeR(0x20, rs2, rs1, 0, rd, OPCODE_REGISTER));
    }

    public void subw(Register rd, Register rs1, Register rs2) {
        emitInt(encodeR(0x20, rs2, rs1, 0, rd, OPCODE_ADD_WORD));
    }

    public void sll(Register rd, Register rs1, Register rs2) {
        emitInt(encodeR(0, rs2, rs1, 1, rd, OPCODE_REGISTER));
    }

    public void srl(Register rd, Register rs1, Register rs2) {
        emitInt(encodeR(0, rs2, rs1, 5, rd, OPCODE_REGISTER));
    }

    public void sra(Register rd, Register rs1, Register rs2) {
        emitInt(encodeR(0x20, rs2, rs1, 5, rd, OPCODE_REGISTER));
    }

    public void sllw(Register rd, Register rs1, Register rs2) {
        emitInt(encodeR(0, rs2, rs1, 1, rd, OPCODE_ADD_WORD));
    }

    public void srlw(Register rd, Register rs1, Register rs2) {
        emitInt(encodeR(0, rs2, rs1, 5, rd, OPCODE_ADD_WORD));
    }

    public void sraw(Register rd, Register rs1, Register rs2) {
        emitInt(encodeR(0x20, rs2, rs1, 5, rd, OPCODE_ADD_WORD));
    }

    public void slli(Register rd, Register rs1, int shift) {
        assert shift >= 0 && shift < 64 : shift;
        emitInt(encodeI(shift, rs1, 1, rd, OPCODE_IMMEDIATE));
    }

    public void srli(Register rd, Register rs1, int shift) {
        assert shift >= 0 && shift < 64 : shift;
        emitInt(encodeI(shift, rs1, 5, rd, OPCODE_IMMEDIATE));
    }

    public void srai(Register rd, Register rs1, int shift) {
        assert shift >= 0 && shift < 64 : shift;
        emitInt(encodeI(shift, rs1, 5, rd, OPCODE_IMMEDIATE) | (0x20 << 25));
    }

    public void xori(Register rd, Register rs1, int immediate) {
        assert isSigned12(immediate) : immediate;
        emitInt(encodeI(immediate, rs1, 4, rd, OPCODE_IMMEDIATE));
    }

    public void ori(Register rd, Register rs1, int immediate) {
        assert isSigned12(immediate) : immediate;
        emitInt(encodeI(immediate, rs1, 6, rd, OPCODE_IMMEDIATE));
    }

    public void andi(Register rd, Register rs1, int immediate) {
        assert isSigned12(immediate) : immediate;
        emitInt(encodeI(immediate, rs1, 7, rd, OPCODE_IMMEDIATE));
    }

    public void and(Register rd, Register rs1, Register rs2) {
        emitInt(encodeR(0, rs2, rs1, 7, rd, OPCODE_REGISTER));
    }

    public void or(Register rd, Register rs1, Register rs2) {
        emitInt(encodeR(0, rs2, rs1, 6, rd, OPCODE_REGISTER));
    }

    public void xor(Register rd, Register rs1, Register rs2) {
        emitInt(encodeR(0, rs2, rs1, 4, rd, OPCODE_REGISTER));
    }

    public void mul(Register rd, Register rs1, Register rs2) {
        emitInt(encodeR(1, rs2, rs1, 0, rd, OPCODE_REGISTER));
    }

    public void mulw(Register rd, Register rs1, Register rs2) {
        emitInt(encodeR(1, rs2, rs1, 0, rd, OPCODE_ADD_WORD));
    }

    public void div(Register rd, Register rs1, Register rs2) {
        emitInt(encodeR(1, rs2, rs1, 4, rd, OPCODE_REGISTER));
    }

    public void divw(Register rd, Register rs1, Register rs2) {
        emitInt(encodeR(1, rs2, rs1, 4, rd, OPCODE_ADD_WORD));
    }

    public void divu(Register rd, Register rs1, Register rs2) {
        emitInt(encodeR(1, rs2, rs1, 5, rd, OPCODE_REGISTER));
    }

    public void divuw(Register rd, Register rs1, Register rs2) {
        emitInt(encodeR(1, rs2, rs1, 5, rd, OPCODE_ADD_WORD));
    }

    public void rem(Register rd, Register rs1, Register rs2) {
        emitInt(encodeR(1, rs2, rs1, 6, rd, OPCODE_REGISTER));
    }

    public void remw(Register rd, Register rs1, Register rs2) {
        emitInt(encodeR(1, rs2, rs1, 6, rd, OPCODE_ADD_WORD));
    }

    public void remu(Register rd, Register rs1, Register rs2) {
        emitInt(encodeR(1, rs2, rs1, 7, rd, OPCODE_REGISTER));
    }

    public void remuw(Register rd, Register rs1, Register rs2) {
        emitInt(encodeR(1, rs2, rs1, 7, rd, OPCODE_ADD_WORD));
    }

    public void ld(Register rd, int displacement, Register base) {
        assert isSigned12(displacement) : displacement;
        emitInt(encodeI(displacement, base, 3, rd, OPCODE_LOAD));
    }

    public void lb(Register rd, int displacement, Register base) {
        assert isSigned12(displacement) : displacement;
        emitInt(encodeI(displacement, base, 0, rd, OPCODE_LOAD));
    }

    public void lbu(Register rd, int displacement, Register base) {
        assert isSigned12(displacement) : displacement;
        emitInt(encodeI(displacement, base, 4, rd, OPCODE_LOAD));
    }

    public void lh(Register rd, int displacement, Register base) {
        assert isSigned12(displacement) : displacement;
        emitInt(encodeI(displacement, base, 1, rd, OPCODE_LOAD));
    }

    public void lhu(Register rd, int displacement, Register base) {
        assert isSigned12(displacement) : displacement;
        emitInt(encodeI(displacement, base, 5, rd, OPCODE_LOAD));
    }

    public void lw(Register rd, int displacement, Register base) {
        assert isSigned12(displacement) : displacement;
        emitInt(encodeI(displacement, base, 2, rd, OPCODE_LOAD));
    }

    public void lwu(Register rd, int displacement, Register base) {
        assert isSigned12(displacement) : displacement;
        emitInt(encodeI(displacement, base, 6, rd, OPCODE_LOAD));
    }

    public void sb(Register src, int displacement, Register base) {
        store(src, displacement, base, 0);
    }

    public void sh(Register src, int displacement, Register base) {
        store(src, displacement, base, 1);
    }

    public void sw(Register src, int displacement, Register base) {
        store(src, displacement, base, 2);
    }

    public void sd(Register src, int displacement, Register base) {
        store(src, displacement, base, 3);
    }

    private void store(Register src, int displacement, Register base, int funct3) {
        assert isSigned12(displacement) : displacement;
        int imm = displacement & 0xFFF;
        int encoding = ((imm >>> 5) << 25) | (registerNumber(src) << 20) | (registerNumber(base) << 15) | (funct3 << 12) | ((imm & 0x1F) << 7) | OPCODE_STORE;
        emitInt(encoding);
    }

    public void jalr(Register rd, Register rs1, int immediate) {
        assert isSigned12(immediate) : immediate;
        emitInt(encodeI(immediate, rs1, 0, rd, OPCODE_JALR));
    }

    private static int encodeI(int immediate, Register rs1, int funct3, Register rd, int opcode) {
        return ((immediate & 0xFFF) << 20) | (registerNumber(rs1) << 15) | (funct3 << 12) | (registerNumber(rd) << 7) | opcode;
    }

    private static int encodeR(int funct7, Register rs2, Register rs1, int funct3, Register rd, int opcode) {
        return (funct7 << 25) | (registerNumber(rs2) << 20) | (registerNumber(rs1) << 15) | (funct3 << 12) | (registerNumber(rd) << 7) | opcode;
    }

    private static int registerNumber(Register register) {
        int number = register.number;
        GraalError.guarantee(number >= 0 && number < 32, "Unexpected register: %s", register);
        return number;
    }

    private static boolean isSigned12(int value) {
        return value >= -2048 && value <= 2047;
    }

    @Override
    public void align(int modulus) {
        assert modulus > 0 && (modulus & (modulus - 1)) == 0 : modulus;
        while (position() % modulus != 0) {
            nop();
        }
    }

    @Override
    public void halt() {
        emitInt(0x00100073); // ebreak
    }

    @Override
    public void jmp(Label label) {
        throw GraalError.unimplemented("Branches are not implemented in the M1 RISC-V assembler");
    }

    @Override
    protected void patchJumpTarget(int branch, int jumpTarget) {
        throw GraalError.unimplemented("Branches are not implemented in the M1 RISC-V assembler");
    }

    @Override
    public AbstractAddress makeAddress(int transferSize, Register base, int displacement) {
        throw GraalError.unimplemented("Generic memory addresses are not implemented in the M1 RISC-V assembler");
    }

    @Override
    public AbstractAddress getPlaceholder(int instructionStartPosition) {
        return PlaceholderAddress.INSTANCE;
    }

    @Override
    public void ensureUniquePC() {
        nop();
    }

    @Override
    protected void patchRelativeJumpTarget(int pos, int jumpTargetOffset) {
        throw GraalError.unimplemented("Branches are not implemented in the M1 RISC-V assembler");
    }

    private static final class PlaceholderAddress extends AbstractAddress {
        static final PlaceholderAddress INSTANCE = new PlaceholderAddress();
    }
}
