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
package jdk.graal.compiler.hotspot.riscv64;

import static jdk.graal.compiler.lir.LIRInstruction.OperandFlag.ILLEGAL;
import static jdk.graal.compiler.lir.LIRInstruction.OperandFlag.REG;
import static jdk.vm.ci.code.ValueUtil.asRegister;

import jdk.graal.compiler.asm.riscv64.RISCV64Assembler;
import jdk.graal.compiler.lir.LIRInstructionClass;
import jdk.graal.compiler.lir.Opcode;
import jdk.graal.compiler.lir.StandardOp.BlockEndOp;
import jdk.graal.compiler.lir.asm.CompilationResultBuilder;
import jdk.graal.compiler.lir.riscv64.RISCV64LIRInstruction;
import jdk.vm.ci.meta.Value;
import jdk.vm.ci.riscv64.RISCV64;

/**
 * Restores the minimal M1 frame and returns to the caller. No safepoint is emitted.
 */
@Opcode("RETURN")
public final class RISCV64HotSpotReturnOp extends RISCV64LIRInstruction implements BlockEndOp {

    public static final LIRInstructionClass<RISCV64HotSpotReturnOp> TYPE = LIRInstructionClass.create(RISCV64HotSpotReturnOp.class);

    @Use({REG, ILLEGAL}) private Value result;

    public RISCV64HotSpotReturnOp(Value result) {
        super(TYPE);
        assert result.equals(Value.ILLEGAL) || asRegister(result).equals(RISCV64.x10) : result;
        this.result = result;
    }

    @Override
    protected void emitCode(CompilationResultBuilder crb, RISCV64Assembler masm) {
        int frameSize = crb.frameMap.frameSize();
        int totalFrameSize = crb.frameMap.totalFrameSize();
        masm.ld(RISCV64.x1, frameSize, RISCV64.x2);
        masm.ld(RISCV64.x8, frameSize + 8, RISCV64.x2);
        masm.addi(RISCV64.x2, RISCV64.x2, totalFrameSize);
        masm.ret();
        crb.frameContext.returned(crb);
    }
}
