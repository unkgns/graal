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
import jdk.graal.compiler.lir.CastValue;
import jdk.graal.compiler.lir.LIRFrameState;
import jdk.graal.compiler.lir.Variable;
import jdk.graal.compiler.lir.gen.ArithmeticLIRGenerator;
import jdk.graal.compiler.lir.riscv64.RISCV64AddressValue;
import jdk.graal.compiler.lir.riscv64.RISCV64ArithmeticOp;
import jdk.graal.compiler.lir.riscv64.RISCV64MemoryOp;
import jdk.vm.ci.meta.AllocatableValue;
import jdk.vm.ci.meta.PlatformKind;
import jdk.vm.ci.meta.Value;
import jdk.vm.ci.meta.ValueKind;
import jdk.vm.ci.riscv64.RISCV64Kind;

/**
 * Scalar integer arithmetic support for the M1 RISC-V backend.
 */
public class RISCV64ArithmeticLIRGenerator extends ArithmeticLIRGenerator {

    @Override
    public RISCV64LIRGenerator getLIRGen() {
        return (RISCV64LIRGenerator) super.getLIRGen();
    }

    private static <T> T unsupported(String operation) {
        throw GraalError.unimplemented(String.format("%s is not implemented in the M1 RISC-V backend", operation));
    }

    @Override
    protected boolean isNumericInteger(PlatformKind kind) {
        return ((RISCV64Kind) kind).isInteger();
    }

    private Variable emitBinary(LIRKind resultKind, RISCV64ArithmeticOp.Op longOp, RISCV64ArithmeticOp.Op wordOp, Value a, Value b) {
        GraalError.guarantee(isNumericInteger(a.getPlatformKind()) && isNumericInteger(b.getPlatformKind()), "Expected integer operands: %s, %s", a, b);
        Variable result = getLIRGen().newVariable(resultKind);
        RISCV64ArithmeticOp.Op op = resultKind.getPlatformKind() == RISCV64Kind.DWORD ? wordOp : longOp;
        getLIRGen().append(new RISCV64ArithmeticOp.BinaryOp(op, result, asAllocatable(a), asAllocatable(b)));
        return result;
    }

    private static boolean isWordResult(LIRKind kind) {
        return kind.getPlatformKind() == RISCV64Kind.DWORD;
    }

    @Override
    protected Variable emitAdd(LIRKind resultKind, Value a, Value b, boolean setFlags) {
        GraalError.guarantee(!setFlags, "Flag-setting addition is not implemented in M1");
        return emitBinary(resultKind, RISCV64ArithmeticOp.Op.ADD, RISCV64ArithmeticOp.Op.ADDW, a, b);
    }

    @Override
    protected Variable emitSub(LIRKind resultKind, Value a, Value b, boolean setFlags) {
        GraalError.guarantee(!setFlags, "Flag-setting subtraction is not implemented in M1");
        return emitBinary(resultKind, RISCV64ArithmeticOp.Op.SUB, RISCV64ArithmeticOp.Op.SUBW, a, b);
    }

    @Override
    public Value emitNegate(Value input, boolean setFlags) {
        GraalError.guarantee(!setFlags, "Flag-setting negation is not implemented in M1");
        LIRKind kind = LIRKind.combine(input);
        Variable result = getLIRGen().newVariable(kind);
        getLIRGen().append(new RISCV64ArithmeticOp.NegateOp(isWordResult(kind), result, asAllocatable(input)));
        return result;
    }

    @Override
    public Value emitMul(Value a, Value b, boolean setFlags) {
        GraalError.guarantee(!setFlags, "Flag-setting multiplication is not implemented in M1");
        return emitBinary(LIRKind.combine(a, b), RISCV64ArithmeticOp.Op.MUL, RISCV64ArithmeticOp.Op.MULW, a, b);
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
        return emitBinary(LIRKind.combine(a, b), RISCV64ArithmeticOp.Op.DIV, RISCV64ArithmeticOp.Op.DIVW, a, b);
    }

    @Override
    public Value emitRem(Value a, Value b, LIRFrameState state) {
        return emitBinary(LIRKind.combine(a, b), RISCV64ArithmeticOp.Op.REM, RISCV64ArithmeticOp.Op.REMW, a, b);
    }

    @Override
    public Value emitUDiv(Value a, Value b, LIRFrameState state) {
        return emitBinary(LIRKind.combine(a, b), RISCV64ArithmeticOp.Op.DIVU, RISCV64ArithmeticOp.Op.DIVUW, a, b);
    }

    @Override
    public Value emitURem(Value a, Value b, LIRFrameState state) {
        return emitBinary(LIRKind.combine(a, b), RISCV64ArithmeticOp.Op.REMU, RISCV64ArithmeticOp.Op.REMUW, a, b);
    }

    @Override
    public Value emitNot(Value input) {
        LIRKind kind = LIRKind.combine(input);
        Variable result = getLIRGen().newVariable(kind);
        getLIRGen().append(new RISCV64ArithmeticOp.NotOp(result, asAllocatable(input)));
        return result;
    }

    @Override
    public Value emitAnd(Value a, Value b) {
        return emitBinary(LIRKind.combine(a, b), RISCV64ArithmeticOp.Op.AND, RISCV64ArithmeticOp.Op.AND, a, b);
    }

    @Override
    public Value emitOr(Value a, Value b) {
        return emitBinary(LIRKind.combine(a, b), RISCV64ArithmeticOp.Op.OR, RISCV64ArithmeticOp.Op.OR, a, b);
    }

    @Override
    public Value emitXor(Value a, Value b) {
        return emitBinary(LIRKind.combine(a, b), RISCV64ArithmeticOp.Op.XOR, RISCV64ArithmeticOp.Op.XOR, a, b);
    }

    @Override
    public Value emitXorFP(Value a, Value b) {
        return unsupported("Floating-point xor");
    }

    @Override
    public Value emitShl(Value a, Value b) {
        return emitBinary(LIRKind.combine(a, b), RISCV64ArithmeticOp.Op.SLL, RISCV64ArithmeticOp.Op.SLLW, a, b);
    }

    @Override
    public Value emitShr(Value a, Value b) {
        return emitBinary(LIRKind.combine(a, b), RISCV64ArithmeticOp.Op.SRA, RISCV64ArithmeticOp.Op.SRAW, a, b);
    }

    @Override
    public Value emitUShr(Value a, Value b) {
        return emitBinary(LIRKind.combine(a, b), RISCV64ArithmeticOp.Op.SRL, RISCV64ArithmeticOp.Op.SRLW, a, b);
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
        GraalError.guarantee(isNumericInteger(inputVal.getPlatformKind()), "Expected integer input: %s", inputVal);
        if (inputVal.getPlatformKind() == RISCV64Kind.QWORD && bits <= 32) {
            LIRKind resultKind = LIRKind.combine(inputVal).changeType(kindForBits(bits));
            return new CastValue(resultKind, asAllocatable(inputVal));
        }
        return inputVal;
    }

    @Override
    public Value emitSignExtend(Value inputVal, int fromBits, int toBits) {
        GraalError.guarantee(fromBits <= toBits && toBits <= 64, "Invalid extension: %d -> %d", fromBits, toBits);
        if (fromBits == toBits) {
            return inputVal;
        }
        LIRKind resultKind = LIRKind.combine(inputVal).changeType(kindForBits(toBits));
        Variable result = getLIRGen().newVariable(resultKind);
        getLIRGen().append(new RISCV64ArithmeticOp.ExtendOp(result, asAllocatable(inputVal), fromBits, true));
        return result;
    }

    @Override
    public Value emitZeroExtend(Value inputVal, int fromBits, int toBits, boolean requiresExplicitZeroExtend, boolean requiresLIRKindChange) {
        GraalError.guarantee(fromBits <= toBits && toBits <= 64, "Invalid extension: %d -> %d", fromBits, toBits);
        if (fromBits == toBits) {
            return inputVal;
        }
        LIRKind resultKind = LIRKind.combine(inputVal).changeType(kindForBits(toBits));
        Variable result = getLIRGen().newVariable(resultKind);
        getLIRGen().append(new RISCV64ArithmeticOp.ExtendOp(result, asAllocatable(inputVal), fromBits, false));
        return result;
    }

    private static RISCV64Kind kindForBits(int bits) {
        if (bits <= 8) {
            return RISCV64Kind.BYTE;
        } else if (bits <= 16) {
            return RISCV64Kind.WORD;
        } else if (bits <= 32) {
            return RISCV64Kind.DWORD;
        }
        return RISCV64Kind.QWORD;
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
        GraalError.guarantee(memoryOrder == MemoryOrderMode.PLAIN, "Only plain loads are implemented in M1: %s", memoryOrder);
        RISCV64Kind memoryKind = (RISCV64Kind) kind.getPlatformKind();
        GraalError.guarantee(memoryKind.isInteger(), "Only integer loads are implemented in M1: %s", memoryKind);
        LIRKind resultKind = getLIRGen().toRegisterKind(kind);
        if (extendKind.isExtended()) {
            resultKind = kind.changeType(extendKind.getExtendedBitSize() <= 32 ? RISCV64Kind.DWORD : RISCV64Kind.QWORD);
        }
        Variable result = getLIRGen().newVariable(resultKind);
        RISCV64AddressValue loadAddress = getLIRGen().asAddressValue(address);
        getLIRGen().append(new RISCV64MemoryOp.LoadOp(memoryKind, extendKind.isZeroExtend(), result, loadAddress, state));
        return result;
    }

    @Override
    public void emitStore(ValueKind<?> kind, Value address, Value input, LIRFrameState state, MemoryOrderMode memoryOrder) {
        GraalError.guarantee(memoryOrder == MemoryOrderMode.PLAIN, "Only plain stores are implemented in M1: %s", memoryOrder);
        RISCV64Kind memoryKind = (RISCV64Kind) kind.getPlatformKind();
        GraalError.guarantee(memoryKind.isInteger(), "Only integer stores are implemented in M1: %s", memoryKind);
        RISCV64AddressValue storeAddress = getLIRGen().asAddressValue(address);
        getLIRGen().append(new RISCV64MemoryOp.StoreOp(memoryKind, storeAddress, asAllocatable(input), state));
    }

    @Override
    public Value emitFusedMultiplyAdd(Value a, Value b, Value c) {
        return unsupported("Fused multiply-add");
    }

    AllocatableValue asAllocatableValue(Value value) {
        return asAllocatable(value);
    }
}
