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
package jdk.graal.compiler.lir.riscv64;

import static jdk.graal.compiler.lir.LIRInstruction.OperandFlag.REG;
import static jdk.vm.ci.code.ValueUtil.asRegister;

import jdk.graal.compiler.asm.riscv64.RISCV64Assembler;
import jdk.graal.compiler.lir.LIRInstructionClass;
import jdk.graal.compiler.lir.Opcode;
import jdk.graal.compiler.lir.asm.CompilationResultBuilder;
import jdk.vm.ci.code.Register;
import jdk.vm.ci.meta.AllocatableValue;
import jdk.vm.ci.riscv64.RISCV64;

public final class RISCV64ArithmeticOp {

    public enum Op {
        ADD,
        ADDW,
        SUB,
        SUBW,
        MUL,
        MULW,
        DIV,
        DIVW,
        DIVU,
        DIVUW,
        REM,
        REMW,
        REMU,
        REMUW,
        AND,
        OR,
        XOR,
        SLL,
        SLLW,
        SRL,
        SRLW,
        SRA,
        SRAW
    }

    @Opcode("BINARY")
    public static final class BinaryOp extends RISCV64LIRInstruction {
        public static final LIRInstructionClass<BinaryOp> TYPE = LIRInstructionClass.create(BinaryOp.class);

        private final Op op;
        @Def({REG}) private AllocatableValue result;
        @Use({REG}) private AllocatableValue left;
        @Use({REG}) private AllocatableValue right;

        public BinaryOp(Op op, AllocatableValue result, AllocatableValue left, AllocatableValue right) {
            super(TYPE);
            this.op = op;
            this.result = result;
            this.left = left;
            this.right = right;
        }

        @Override
        protected void emitCode(CompilationResultBuilder crb, RISCV64Assembler masm) {
            switch (op) {
                case ADD:
                    masm.add(asRegister(result), asRegister(left), asRegister(right));
                    break;
                case ADDW:
                    masm.addw(asRegister(result), asRegister(left), asRegister(right));
                    break;
                case SUB:
                    masm.sub(asRegister(result), asRegister(left), asRegister(right));
                    break;
                case SUBW:
                    masm.subw(asRegister(result), asRegister(left), asRegister(right));
                    break;
                case MUL:
                    masm.mul(asRegister(result), asRegister(left), asRegister(right));
                    break;
                case MULW:
                    masm.mulw(asRegister(result), asRegister(left), asRegister(right));
                    break;
                case DIV:
                    masm.div(asRegister(result), asRegister(left), asRegister(right));
                    break;
                case DIVW:
                    masm.divw(asRegister(result), asRegister(left), asRegister(right));
                    break;
                case DIVU:
                    masm.divu(asRegister(result), asRegister(left), asRegister(right));
                    break;
                case DIVUW:
                    masm.divuw(asRegister(result), asRegister(left), asRegister(right));
                    break;
                case REM:
                    masm.rem(asRegister(result), asRegister(left), asRegister(right));
                    break;
                case REMW:
                    masm.remw(asRegister(result), asRegister(left), asRegister(right));
                    break;
                case REMU:
                    masm.remu(asRegister(result), asRegister(left), asRegister(right));
                    break;
                case REMUW:
                    masm.remuw(asRegister(result), asRegister(left), asRegister(right));
                    break;
                case AND:
                    masm.and(asRegister(result), asRegister(left), asRegister(right));
                    break;
                case OR:
                    masm.or(asRegister(result), asRegister(left), asRegister(right));
                    break;
                case XOR:
                    masm.xor(asRegister(result), asRegister(left), asRegister(right));
                    break;
                case SLL:
                    masm.sll(asRegister(result), asRegister(left), asRegister(right));
                    break;
                case SLLW:
                    masm.sllw(asRegister(result), asRegister(left), asRegister(right));
                    break;
                case SRL:
                    masm.srl(asRegister(result), asRegister(left), asRegister(right));
                    break;
                case SRLW:
                    masm.srlw(asRegister(result), asRegister(left), asRegister(right));
                    break;
                case SRA:
                    masm.sra(asRegister(result), asRegister(left), asRegister(right));
                    break;
                case SRAW:
                    masm.sraw(asRegister(result), asRegister(left), asRegister(right));
                    break;
                default:
                    throw new IllegalStateException(op.name());
            }
        }
    }

    @Opcode("NEGATE")
    public static final class NegateOp extends RISCV64LIRInstruction {
        public static final LIRInstructionClass<NegateOp> TYPE = LIRInstructionClass.create(NegateOp.class);

        private final boolean word;
        @Def({REG}) private AllocatableValue result;
        @Use({REG}) private AllocatableValue input;

        public NegateOp(boolean word, AllocatableValue result, AllocatableValue input) {
            super(TYPE);
            this.word = word;
            this.result = result;
            this.input = input;
        }

        @Override
        protected void emitCode(CompilationResultBuilder crb, RISCV64Assembler masm) {
            Register dst = asRegister(result);
            Register src = asRegister(input);
            if (word) {
                masm.subw(dst, RISCV64.x0, src);
            } else {
                masm.sub(dst, RISCV64.x0, src);
            }
        }
    }

    @Opcode("NOT")
    public static final class NotOp extends RISCV64LIRInstruction {
        public static final LIRInstructionClass<NotOp> TYPE = LIRInstructionClass.create(NotOp.class);

        @Def({REG}) private AllocatableValue result;
        @Use({REG}) private AllocatableValue input;

        public NotOp(AllocatableValue result, AllocatableValue input) {
            super(TYPE);
            this.result = result;
            this.input = input;
        }

        @Override
        protected void emitCode(CompilationResultBuilder crb, RISCV64Assembler masm) {
            masm.xori(asRegister(result), asRegister(input), -1);
        }
    }

    @Opcode("EXTEND")
    public static final class ExtendOp extends RISCV64LIRInstruction {
        public static final LIRInstructionClass<ExtendOp> TYPE = LIRInstructionClass.create(ExtendOp.class);

        private final int fromBits;
        private final boolean signExtend;
        @Def({REG}) private AllocatableValue result;
        @Use({REG}) private AllocatableValue input;

        public ExtendOp(AllocatableValue result, AllocatableValue input, int fromBits, boolean signExtend) {
            super(TYPE);
            assert fromBits > 0 && fromBits <= 64 : fromBits;
            this.result = result;
            this.input = input;
            this.fromBits = fromBits;
            this.signExtend = signExtend;
        }

        @Override
        protected void emitCode(CompilationResultBuilder crb, RISCV64Assembler masm) {
            Register dst = asRegister(result);
            Register src = asRegister(input);
            int shift = 64 - fromBits;
            if (fromBits == 64) {
                if (!dst.equals(src)) {
                    masm.add(dst, src, RISCV64.x0);
                }
            } else {
                masm.slli(dst, src, shift);
                if (signExtend) {
                    masm.srai(dst, dst, shift);
                } else {
                    masm.srli(dst, dst, shift);
                }
            }
        }
    }
}
