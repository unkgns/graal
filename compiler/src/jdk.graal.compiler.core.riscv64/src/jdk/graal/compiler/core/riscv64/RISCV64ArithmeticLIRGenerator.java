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
package jdk.graal.compiler.core.riscv64;

import jdk.graal.compiler.core.common.LIRKind;
import jdk.graal.compiler.core.common.calc.FloatConvert;
import jdk.graal.compiler.core.common.memory.MemoryExtendKind;
import jdk.graal.compiler.core.common.memory.MemoryOrderMode;
import jdk.graal.compiler.debug.GraalError;
import jdk.graal.compiler.lir.LIRFrameState;
import jdk.graal.compiler.lir.Variable;
import jdk.graal.compiler.lir.gen.ArithmeticLIRGenerator;
import jdk.graal.compiler.lir.riscv64.RISCV64ArithmeticOp;
import jdk.vm.ci.meta.AllocatableValue;
import jdk.vm.ci.meta.PlatformKind;
import jdk.vm.ci.meta.Value;
import jdk.vm.ci.meta.ValueKind;
import jdk.vm.ci.riscv64.RISCV64Kind;

/**
 * M1 arithmetic support. Only integer addition is implemented.
 */
public class RISCV64ArithmeticLIRGenerator extends ArithmeticLIRGenerator {

    private static <T> T unsupported(String operation) {
        throw GraalError.unimplemented(String.format("%s is not implemented in the M1 RISC-V backend", operation));
    }

    @Override
    protected boolean isNumericInteger(PlatformKind kind) {
        return ((RISCV64Kind) kind).isInteger();
    }

    @Override
    protected Variable emitAdd(LIRKind resultKind, Value a, Value b, boolean setFlags) {
        GraalError.guarantee(!setFlags, "Flag-setting addition is not implemented in M1");
        GraalError.guarantee(isNumericInteger(a.getPlatformKind()) && isNumericInteger(b.getPlatformKind()), "M1 only supports integer addition: %s + %s", a, b);
        Variable result = getLIRGen().newVariable(resultKind);
        RISCV64ArithmeticOp.Op op = resultKind.getPlatformKind() == RISCV64Kind.DWORD ? RISCV64ArithmeticOp.Op.ADDW : RISCV64ArithmeticOp.Op.ADD;
        getLIRGen().append(new RISCV64ArithmeticOp.BinaryOp(op, result, asAllocatable(a), asAllocatable(b)));
        return result;
    }

    @Override
    protected Variable emitSub(LIRKind resultKind, Value a, Value b, boolean setFlags) {
        return unsupported("Integer subtraction");
    }

    @Override
    public Value emitNegate(Value input, boolean setFlags) {
        return unsupported("Negation");
    }

    @Override
    public Value emitMul(Value a, Value b, boolean setFlags) {
        return unsupported("Multiplication");
    }

    @Override
    public Value emitMulHigh(Value a, Value b) {
        return unsupported("Signed multiply high");
    }

    @Override
    public Value emitUMulHigh(Value a, Value b) {
        return unsupported("Unsigned multiply high");
    }

    @Override
    public Value emitDiv(Value a, Value b, LIRFrameState state) {
        return unsupported("Division");
    }

    @Override
    public Value emitRem(Value a, Value b, LIRFrameState state) {
        return unsupported("Remainder");
    }

    @Override
    public Value emitUDiv(Value a, Value b, LIRFrameState state) {
        return unsupported("Unsigned division");
    }

    @Override
    public Value emitURem(Value a, Value b, LIRFrameState state) {
        return unsupported("Unsigned remainder");
    }

    @Override
    public Value emitNot(Value input) {
        return unsupported("Bitwise not");
    }

    @Override
    public Value emitAnd(Value a, Value b) {
        return unsupported("Bitwise and");
    }

    @Override
    public Value emitOr(Value a, Value b) {
        return unsupported("Bitwise or");
    }

    @Override
    public Value emitXor(Value a, Value b) {
        return unsupported("Bitwise xor");
    }

    @Override
    public Value emitXorFP(Value a, Value b) {
        return unsupported("Floating-point xor");
    }

    @Override
    public Value emitShl(Value a, Value b) {
        return unsupported("Left shift");
    }

    @Override
    public Value emitShr(Value a, Value b) {
        return unsupported("Arithmetic right shift");
    }

    @Override
    public Value emitUShr(Value a, Value b) {
        return unsupported("Unsigned right shift");
    }

    @Override
    public Value emitFloatConvert(FloatConvert op, Value inputVal, boolean canBeNaN, boolean canOverflow) {
        return unsupported("Floating-point conversion");
    }

    @Override
    public Value emitReinterpret(LIRKind to, Value inputVal) {
        return unsupported("Reinterpretation");
    }

    @Override
    public Value emitNarrow(Value inputVal, int bits) {
        return unsupported("Narrowing conversion");
    }

    @Override
    public Value emitSignExtend(Value inputVal, int fromBits, int toBits) {
        return unsupported("Sign extension");
    }

    @Override
    public Value emitZeroExtend(Value inputVal, int fromBits, int toBits, boolean requiresExplicitZeroExtend, boolean requiresLIRKindChange) {
        return unsupported("Zero extension");
    }

    @Override
    public Value emitMathAbs(Value input) {
        return unsupported("Math.abs");
    }

    @Override
    public Value emitMathSqrt(Value input) {
        return unsupported("Math.sqrt");
    }

    @Override
    public Value emitMathSignum(Value input) {
        return unsupported("Math.signum");
    }

    @Override
    public Value emitMathCopySign(Value magnitude, Value sign) {
        return unsupported("Math.copySign");
    }

    @Override
    public Value emitBitCount(Value operand) {
        return unsupported("Bit count");
    }

    @Override
    public Value emitBitScanForward(Value operand) {
        return unsupported("Bit scan forward");
    }

    @Override
    public Value emitBitScanReverse(Value operand) {
        return unsupported("Bit scan reverse");
    }

    @Override
    public Variable emitLoad(LIRKind kind, Value address, LIRFrameState state, MemoryOrderMode memoryOrder, MemoryExtendKind extendKind) {
        return unsupported("Load");
    }

    @Override
    public void emitStore(ValueKind<?> kind, Value address, Value input, LIRFrameState state, MemoryOrderMode memoryOrder) {
        throw GraalError.unimplemented("Store is not implemented in the M1 RISC-V backend");
    }

    @Override
    public Value emitFusedMultiplyAdd(Value a, Value b, Value c) {
        return unsupported("Fused multiply-add");
    }

    AllocatableValue asAllocatableValue(Value value) {
        return asAllocatable(value);
    }
}
