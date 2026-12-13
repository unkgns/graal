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

import static jdk.graal.compiler.lir.LIRInstruction.OperandFlag.COMPOSITE;
import static jdk.graal.compiler.lir.LIRInstruction.OperandFlag.REG;
import static jdk.vm.ci.code.ValueUtil.asRegister;

import jdk.graal.compiler.asm.riscv64.RISCV64Assembler;
import jdk.graal.compiler.debug.GraalError;
import jdk.graal.compiler.lir.LIRFrameState;
import jdk.graal.compiler.lir.LIRInstructionClass;
import jdk.graal.compiler.lir.Opcode;
import jdk.graal.compiler.lir.StandardOp;
import jdk.graal.compiler.lir.asm.CompilationResultBuilder;
import jdk.vm.ci.code.Register;
import jdk.vm.ci.meta.AllocatableValue;
import jdk.vm.ci.meta.Value;
import jdk.vm.ci.riscv64.RISCV64Kind;

/**
 * Scalar integer load and store operations. The memory access itself, rather than an address
 * computation, carries the implicit exception state.
 */
public final class RISCV64MemoryOp {

    private abstract static class MemoryOp extends RISCV64LIRInstruction implements StandardOp.ImplicitNullCheck {
        protected final RISCV64Kind accessKind;
        @Use({COMPOSITE}) protected RISCV64AddressValue address;
        @State protected LIRFrameState state;

        MemoryOp(LIRInstructionClass<? extends MemoryOp> type, RISCV64Kind accessKind, RISCV64AddressValue address, LIRFrameState state) {
            super(type);
            this.accessKind = accessKind;
            this.address = address;
            this.state = state;
        }

        @Override
        public boolean makeNullCheckFor(Value value, LIRFrameState nullCheckState, int implicitNullCheckLimit) {
            if (state == null && value.equals(address.getBase()) && !address.hasIndex()) {
                int displacement = address.getDisplacement();
                if (displacement >= 0 && displacement < implicitNullCheckLimit) {
                    state = nullCheckState;
                    return true;
                }
            }
            return false;
        }

        void recordImplicitException(CompilationResultBuilder crb, RISCV64Assembler masm, int memoryAccessPosition) {
            GraalError.guarantee(memoryAccessPosition == masm.position() - Integer.BYTES, "Unexpected RISC-V memory access size");
            if (state != null) {
                crb.recordImplicitException(memoryAccessPosition, state);
            }
        }
    }

    @Opcode("LOAD")
    public static final class LoadOp extends MemoryOp {
        public static final LIRInstructionClass<LoadOp> TYPE = LIRInstructionClass.create(LoadOp.class);

        private final boolean zeroExtend;
        @Def({REG}) private AllocatableValue result;

        public LoadOp(RISCV64Kind accessKind, boolean zeroExtend, AllocatableValue result, RISCV64AddressValue address, LIRFrameState state) {
            super(TYPE, accessKind, address, state);
            this.zeroExtend = zeroExtend;
            this.result = result;
        }

        @Override
        protected void emitCode(CompilationResultBuilder crb, RISCV64Assembler masm) {
            Register base = address.getAddressRegister(masm);
            int displacement = address.getAddressDisplacement();
            Register dst = asRegister(result);
            int position = masm.position();
            switch (accessKind) {
                case BYTE:
                    if (zeroExtend) {
                        masm.lbu(dst, displacement, base);
                    } else {
                        masm.lb(dst, displacement, base);
                    }
                    break;
                case WORD:
                    if (zeroExtend) {
                        masm.lhu(dst, displacement, base);
                    } else {
                        masm.lh(dst, displacement, base);
                    }
                    break;
                case DWORD:
                    if (zeroExtend) {
                        masm.lwu(dst, displacement, base);
                    } else {
                        masm.lw(dst, displacement, base);
                    }
                    break;
                case QWORD:
                    GraalError.guarantee(!zeroExtend, "A 64-bit load cannot be zero-extended");
                    masm.ld(dst, displacement, base);
                    break;
                default:
                    throw GraalError.shouldNotReachHereUnexpectedValue(accessKind);
            }
            recordImplicitException(crb, masm, position);
        }
    }

    @Opcode("STORE")
    public static final class StoreOp extends MemoryOp {
        public static final LIRInstructionClass<StoreOp> TYPE = LIRInstructionClass.create(StoreOp.class);

        @Use({REG}) private AllocatableValue input;

        public StoreOp(RISCV64Kind accessKind, RISCV64AddressValue address, AllocatableValue input, LIRFrameState state) {
            super(TYPE, accessKind, address, state);
            this.input = input;
        }

        @Override
        protected void emitCode(CompilationResultBuilder crb, RISCV64Assembler masm) {
            Register base = address.getAddressRegister(masm);
            int displacement = address.getAddressDisplacement();
            Register src = asRegister(input);
            int position = masm.position();
            switch (accessKind) {
                case BYTE:
                    masm.sb(src, displacement, base);
                    break;
                case WORD:
                    masm.sh(src, displacement, base);
                    break;
                case DWORD:
                    masm.sw(src, displacement, base);
                    break;
                case QWORD:
                    masm.sd(src, displacement, base);
                    break;
                default:
                    throw GraalError.shouldNotReachHereUnexpectedValue(accessKind);
            }
            recordImplicitException(crb, masm, position);
        }
    }
}
