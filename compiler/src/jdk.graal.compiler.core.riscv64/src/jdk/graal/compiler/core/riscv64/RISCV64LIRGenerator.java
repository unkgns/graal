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
import jdk.graal.compiler.core.common.CompressEncoding;
import jdk.graal.compiler.core.common.calc.Condition;
import jdk.graal.compiler.core.common.memory.BarrierType;
import jdk.graal.compiler.core.common.memory.MemoryOrderMode;
import jdk.graal.compiler.core.common.spi.ForeignCallLinkage;
import jdk.graal.compiler.debug.GraalError;
import jdk.graal.compiler.lir.LIRFrameState;
import jdk.graal.compiler.lir.LIRInstruction;
import jdk.graal.compiler.lir.LabelRef;
import jdk.graal.compiler.lir.SwitchStrategy;
import jdk.graal.compiler.lir.Variable;
import jdk.graal.compiler.lir.gen.LIRGenerationResult;
import jdk.graal.compiler.lir.gen.LIRGenerator;
import jdk.graal.compiler.lir.gen.MoveFactory;
import jdk.graal.compiler.lir.riscv64.RISCV64AddressValue;
import jdk.graal.compiler.phases.util.Providers;
import jdk.vm.ci.code.Register;
import jdk.vm.ci.code.StackSlot;
import jdk.vm.ci.meta.AllocatableValue;
import jdk.vm.ci.meta.JavaConstant;
import jdk.vm.ci.meta.PlatformKind;
import jdk.vm.ci.meta.Value;
import jdk.vm.ci.meta.ValueKind;
import jdk.vm.ci.riscv64.RISCV64Kind;

/**
 * LIR generator for the M1 RISC-V backend.
 */
public abstract class RISCV64LIRGenerator extends LIRGenerator {

    public RISCV64LIRGenerator(RISCV64ArithmeticLIRGenerator arithmeticLIRGen, MoveFactory moveFactory, Providers providers, LIRGenerationResult lirGenRes) {
        super(new RISCV64LIRKindTool(), arithmeticLIRGen, null, moveFactory, providers, lirGenRes);
    }

    @Override
    public <K extends ValueKind<K>> K toRegisterKind(K kind) {
        switch ((RISCV64Kind) kind.getPlatformKind()) {
            case BYTE:
            case WORD:
                return kind.changeType(RISCV64Kind.DWORD);
            default:
                return kind;
        }
    }

    public RISCV64AddressValue asAddressValue(Value address) {
        if (address instanceof RISCV64AddressValue addressValue) {
            return addressValue;
        }
        return new RISCV64AddressValue(address.getValueKind(), asAllocatable(address), Value.ILLEGAL, 0);
    }

    private static <T> T unsupported(String operation) {
        throw GraalError.unimplemented(String.format("%s is not implemented in the M1 RISC-V backend", operation));
    }

    @Override
    public void emitJump(LabelRef label) {
        unsupported("Branches");
    }

    @Override
    public void emitCompareBranch(PlatformKind cmpKind, Value left, Value right, Condition cond, boolean unorderedIsTrue, LabelRef trueDestination, LabelRef falseDestination,
                    double trueDestinationProbability) {
        unsupported("Comparison branches");
    }

    @Override
    public void emitOverflowCheckBranch(LabelRef overflow, LabelRef noOverflow, LIRKind cmpKind, double overflowProbability) {
        unsupported("Overflow branches");
    }

    @Override
    public void emitIntegerTestBranch(Value left, Value right, LabelRef trueDestination, LabelRef falseDestination, double trueSuccessorProbability) {
        unsupported("Integer test branches");
    }

    @Override
    public void emitOpMaskTestBranch(Value left, boolean negateLeft, Value right, LabelRef trueDestination, LabelRef falseDestination, double trueSuccessorProbability) {
        unsupported("Op mask test branches");
    }

    @Override
    public void emitOpMaskOrTestBranch(Value left, Value right, boolean allZeros, LabelRef trueDestination, LabelRef falseDestination, double trueSuccessorProbability) {
        unsupported("Op mask or test branches");
    }

    @Override
    public Variable emitConditionalMove(PlatformKind cmpKind, Value leftVal, Value right, Condition cond, boolean unorderedIsTrue, Value trueValue, Value falseValue) {
        return unsupported("Conditional moves");
    }

    @Override
    public Variable emitIntegerTestMove(Value leftVal, Value right, Value trueValue, Value falseValue) {
        return unsupported("Integer test moves");
    }

    @Override
    public Variable emitOpMaskTestMove(Value leftVal, boolean negateLeft, Value right, Value trueValue, Value falseValue) {
        return unsupported("Op mask test moves");
    }

    @Override
    public Variable emitOpMaskOrTestMove(Value leftVal, Value right, boolean allZeros, Value trueValue, Value falseValue) {
        return unsupported("Op mask or test moves");
    }

    @Override
    protected void emitForeignCallOp(ForeignCallLinkage linkage, Value result, Value[] arguments, Value[] temps, LIRFrameState info) {
        unsupported("Foreign calls");
    }

    @Override
    public void emitStrategySwitch(SwitchStrategy strategy, AllocatableValue key, LabelRef[] keyTargets, LabelRef defaultTarget) {
        unsupported("Strategy switches");
    }

    @Override
    protected void emitRangeTableSwitch(int lowKey, LabelRef defaultTarget, LabelRef[] targets, SwitchStrategy remainingStrategy, LabelRef[] remainingTargets, AllocatableValue key,
                    boolean inputMayBeOutOfRange, boolean mayEmitThreadedCode) {
        unsupported("Range table switches");
    }

    @Override
    protected void emitHashTableSwitch(JavaConstant[] keys, LabelRef defaultTarget, LabelRef[] targets, AllocatableValue value, Value hash) {
        unsupported("Hash table switches");
    }

    @Override
    protected JavaConstant zapValueForKind(PlatformKind kind) {
        return unsupported("Stack and register zapping");
    }

    @Override
    public LIRInstruction createZapRegisters(Register[] zappedRegisters, JavaConstant[] zapValues) {
        return unsupported("Register zapping");
    }

    @Override
    public LIRInstruction createZapArgumentSpace(StackSlot[] zappedStack, JavaConstant[] zapValues) {
        return unsupported("Argument stack zapping");
    }

    @Override
    public int getArrayLengthOffset() {
        return unsupported("Array accesses");
    }

    @Override
    public Variable emitAddress(AllocatableValue stackslot) {
        return unsupported("Stack addresses");
    }

    @Override
    public void emitNullCheck(Value address, LIRFrameState state) {
        unsupported("Null checks");
    }

    @Override
    public Variable emitLogicCompareAndSwap(LIRKind accessKind, Value address, Value expectedValue, Value newValue, Value trueValue, Value falseValue, MemoryOrderMode memoryOrder,
                    BarrierType barrierType) {
        return unsupported("Logical compare-and-swap");
    }

    @Override
    public Value emitValueCompareAndSwap(LIRKind accessKind, Value address, Value expectedValue, Value newValue, MemoryOrderMode memoryOrder, BarrierType barrierType) {
        return unsupported("Value compare-and-swap");
    }

    @Override
    public Value emitAtomicReadAndWrite(LIRKind accessKind, Value address, Value newValue, BarrierType barrierType) {
        return unsupported("Atomic read and write");
    }

    @Override
    public Value emitAtomicReadAndAdd(LIRKind accessKind, Value address, Value delta) {
        return unsupported("Atomic read and add");
    }

    @Override
    public void emitMembar(int barriers) {
        unsupported("Memory barriers");
    }

    @Override
    public Variable emitReverseBytes(Value operand) {
        return unsupported("Byte reversal");
    }

    @Override
    public void emitPause() {
        unsupported("Pause");
    }

    @Override
    public void emitPrefetchAllocate(Value address) {
        unsupported("Allocation prefetch");
    }

    @Override
    public Value emitCompress(Value pointer, CompressEncoding encoding, boolean nonNull) {
        return unsupported("Pointer compression");
    }

    @Override
    public Value emitUncompress(Value pointer, CompressEncoding encoding, boolean nonNull) {
        return unsupported("Pointer decompression");
    }

    @Override
    public void emitSpeculationFence() {
        unsupported("Speculation fence");
    }

    @Override
    public void emitCacheWriteback(Value address) {
        unsupported("Cache writeback");
    }

    @Override
    public void emitCacheWritebackSync(boolean isPreSync) {
        unsupported("Cache writeback synchronization");
    }
}
