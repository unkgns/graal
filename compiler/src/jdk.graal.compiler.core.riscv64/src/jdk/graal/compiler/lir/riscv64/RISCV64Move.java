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

import static jdk.graal.compiler.lir.LIRInstruction.OperandFlag.HINT;
import static jdk.graal.compiler.lir.LIRInstruction.OperandFlag.REG;
import static jdk.graal.compiler.lir.LIRInstruction.OperandFlag.STACK;
import static jdk.vm.ci.code.ValueUtil.asRegister;
import static jdk.vm.ci.code.ValueUtil.asStackSlot;
import static jdk.vm.ci.code.ValueUtil.isRegister;
import static jdk.vm.ci.code.ValueUtil.isStackSlot;

import jdk.graal.compiler.asm.riscv64.RISCV64Assembler;
import jdk.graal.compiler.debug.GraalError;
import jdk.graal.compiler.lir.LIRInstructionClass;
import jdk.graal.compiler.lir.Opcode;
import jdk.graal.compiler.lir.StandardOp.LoadConstantOp;
import jdk.graal.compiler.lir.StandardOp.ValueMoveOp;
import jdk.graal.compiler.lir.asm.CompilationResultBuilder;
import jdk.vm.ci.code.StackSlot;
import jdk.vm.ci.meta.AllocatableValue;
import jdk.vm.ci.meta.Constant;
import jdk.vm.ci.meta.JavaConstant;
import jdk.vm.ci.meta.JavaKind;
import jdk.vm.ci.meta.PlatformKind;
import jdk.vm.ci.riscv64.RISCV64;
import jdk.vm.ci.riscv64.RISCV64Kind;

public final class RISCV64Move {

    @Opcode("LOAD_CONSTANT")
    public static final class LoadInlineConstant extends RISCV64LIRInstruction implements LoadConstantOp {
        public static final LIRInstructionClass<LoadInlineConstant> TYPE = LIRInstructionClass.create(LoadInlineConstant.class);

        private final JavaConstant constant;
        @Def({REG, STACK}) private AllocatableValue result;

        public LoadInlineConstant(JavaConstant constant, AllocatableValue result) {
            super(TYPE);
            this.constant = constant;
            this.result = result;
        }

        @Override
        protected void emitCode(CompilationResultBuilder crb, RISCV64Assembler masm) {
            if (isRegister(result)) {
                constantToRegister(masm, asRegister(result), constant);
            } else {
                GraalError.guarantee(isStackSlot(result), "Unexpected constant destination: %s", result);
                constantToRegister(masm, RISCV64.x5, constant);
                emitStackStore(masm, RISCV64.x5, stackOffset(crb, result), result.getPlatformKind());
            }
        }

        @Override
        public Constant getConstant() {
            return constant;
        }

        @Override
        public AllocatableValue getResult() {
            return result;
        }

        @Override
        public boolean canRematerializeToStack() {
            return true;
        }
    }

    @Opcode("MOVE")
    public static final class Move extends RISCV64LIRInstruction implements ValueMoveOp {
        public static final LIRInstructionClass<Move> TYPE = LIRInstructionClass.create(Move.class);

        @Def({REG, STACK, HINT}) private AllocatableValue result;
        @Use({REG, STACK}) private AllocatableValue input;

        public Move(AllocatableValue result, AllocatableValue input) {
            super(TYPE);
            this.result = result;
            this.input = input;
        }

        @Override
        public AllocatableValue getInput() {
            return input;
        }

        @Override
        public AllocatableValue getResult() {
            return result;
        }

        @Override
        protected void emitCode(CompilationResultBuilder crb, RISCV64Assembler masm) {
            if (isRegister(result)) {
                if (isRegister(input)) {
                    if (!asRegister(result).equals(asRegister(input))) {
                        masm.add(asRegister(result), asRegister(input), RISCV64.x0);
                    }
                } else {
                    GraalError.guarantee(isStackSlot(input), "Unexpected move input: %s", input);
                    emitStackLoad(masm, asRegister(result), stackOffset(crb, input), input.getPlatformKind());
                }
            } else {
                GraalError.guarantee(isStackSlot(result), "Unexpected move result: %s", result);
                if (isRegister(input)) {
                    emitStackStore(masm, asRegister(input), stackOffset(crb, result), result.getPlatformKind());
                } else {
                    GraalError.guarantee(isStackSlot(input), "Unexpected move input: %s", input);
                    emitStackLoad(masm, RISCV64.x5, stackOffset(crb, input), input.getPlatformKind());
                    emitStackStore(masm, RISCV64.x5, stackOffset(crb, result), result.getPlatformKind());
                }
            }
        }
    }

    private static int stackOffset(CompilationResultBuilder crb, AllocatableValue value) {
        StackSlot slot = asStackSlot(value);
        int offset = crb.frameMap.offsetForStackSlot(slot);
        GraalError.guarantee(offset >= -2048 && offset <= 2047, "Stack slot offset does not fit a RISC-V immediate: %d", offset);
        return offset;
    }

    private static void emitStackLoad(RISCV64Assembler masm, jdk.vm.ci.code.Register result, int offset, PlatformKind kind) {
        switch ((RISCV64Kind) kind) {
            case BYTE:
                masm.lb(result, offset, RISCV64.x2);
                break;
            case WORD:
                masm.lh(result, offset, RISCV64.x2);
                break;
            case DWORD:
                masm.lw(result, offset, RISCV64.x2);
                break;
            case QWORD:
                masm.ld(result, offset, RISCV64.x2);
                break;
            default:
                throw GraalError.shouldNotReachHere("Unsupported spill load kind: " + kind);
        }
    }

    private static void emitStackStore(RISCV64Assembler masm, jdk.vm.ci.code.Register input, int offset, PlatformKind kind) {
        switch ((RISCV64Kind) kind) {
            case BYTE:
                masm.sb(input, offset, RISCV64.x2);
                break;
            case WORD:
                masm.sh(input, offset, RISCV64.x2);
                break;
            case DWORD:
                masm.sw(input, offset, RISCV64.x2);
                break;
            case QWORD:
                masm.sd(input, offset, RISCV64.x2);
                break;
            default:
                throw GraalError.shouldNotReachHere("Unsupported spill store kind: " + kind);
        }
    }

    private static void constantToRegister(RISCV64Assembler masm, jdk.vm.ci.code.Register result, JavaConstant constant) {
        JavaKind kind = constant.getJavaKind().getStackKind();
        switch (kind) {
            case Boolean:
            case Byte:
            case Char:
            case Short:
            case Int:
                masm.li(result, constant.asInt());
                break;
            case Long:
                masm.li(result, constant.asLong());
                break;
            case Object:
                GraalError.guarantee(constant.isNull(), "Non-null object constants require patching: %s", constant);
                masm.li(result, 0);
                break;
            default:
                throw GraalError.shouldNotReachHere("Unsupported constant kind: " + kind);
        }
    }
}
