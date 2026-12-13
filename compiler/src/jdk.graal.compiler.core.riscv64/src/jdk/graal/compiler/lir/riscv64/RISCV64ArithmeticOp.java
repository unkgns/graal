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
import jdk.vm.ci.meta.AllocatableValue;

public final class RISCV64ArithmeticOp {

    public enum Op {
        ADD,
        ADDW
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
                default:
                    throw new IllegalStateException(op.name());
            }
        }
    }
}
