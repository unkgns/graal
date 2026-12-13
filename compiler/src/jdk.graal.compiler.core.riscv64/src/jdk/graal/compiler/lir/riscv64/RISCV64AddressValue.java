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

import static jdk.vm.ci.code.ValueUtil.asRegister;
import static jdk.vm.ci.code.ValueUtil.isRegister;

import java.util.EnumSet;

import jdk.graal.compiler.asm.riscv64.RISCV64Assembler;
import jdk.graal.compiler.debug.GraalError;
import jdk.graal.compiler.lir.CompositeValue;
import jdk.graal.compiler.lir.InstructionValueConsumer;
import jdk.graal.compiler.lir.InstructionValueProcedure;
import jdk.graal.compiler.lir.LIRInstruction;
import jdk.graal.compiler.lir.LIRInstruction.OperandFlag;
import jdk.vm.ci.code.Register;
import jdk.vm.ci.meta.AllocatableValue;
import jdk.vm.ci.meta.Value;
import jdk.vm.ci.meta.ValueKind;
import jdk.vm.ci.riscv64.RISCV64;

public final class RISCV64AddressValue extends CompositeValue {

    private static final EnumSet<OperandFlag> flags = EnumSet.of(OperandFlag.REG, OperandFlag.ILLEGAL);

    @Component({OperandFlag.REG, OperandFlag.ILLEGAL}) private AllocatableValue base;
    @Component({OperandFlag.REG, OperandFlag.ILLEGAL}) private AllocatableValue index;
    private final int displacement;

    public RISCV64AddressValue(ValueKind<?> kind, AllocatableValue base, AllocatableValue index, int displacement) {
        super(kind);
        this.base = base;
        this.index = index;
        this.displacement = displacement;
    }

    public AllocatableValue getBase() {
        return base;
    }

    public AllocatableValue getIndex() {
        return index;
    }

    public int getDisplacement() {
        return displacement;
    }

    public boolean hasIndex() {
        return !index.equals(Value.ILLEGAL);
    }

    public boolean hasDisplacement() {
        return displacement != 0;
    }

    public Register getBaseRegister() {
        GraalError.guarantee(isRegister(base), "Address base must be in a register: %s", base);
        return asRegister(base);
    }

    /**
     * Emits an address computation into the reserved scratch register when dynamic indexing is
     * required.
     */
    public Register getAddressRegister(RISCV64Assembler masm) {
        Register baseRegister = getBaseRegister();
        if (!hasIndex()) {
            return baseRegister;
        }
        Register indexRegister = asRegister(index);
        masm.add(RISCV64.x6, baseRegister, indexRegister);
        if (hasDisplacement()) {
            masm.addi(RISCV64.x6, RISCV64.x6, displacement);
        }
        return RISCV64.x6;
    }

    public int getAddressDisplacement() {
        return hasIndex() ? 0 : displacement;
    }

    @Override
    public CompositeValue forEachComponent(LIRInstruction inst, LIRInstruction.OperandMode mode, InstructionValueProcedure proc) {
        AllocatableValue newBase = (AllocatableValue) proc.doValue(inst, base, mode, flags);
        AllocatableValue newIndex = (AllocatableValue) proc.doValue(inst, index, mode, flags);
        if (!base.identityEquals(newBase) || !index.identityEquals(newIndex)) {
            return new RISCV64AddressValue(getValueKind(), newBase, newIndex, displacement);
        }
        return this;
    }

    @Override
    protected void visitEachComponent(LIRInstruction inst, LIRInstruction.OperandMode mode, InstructionValueConsumer proc) {
        proc.visitValue(inst, base, mode, flags);
        proc.visitValue(inst, index, mode, flags);
    }

    @Override
    public String toString() {
        return String.format("{base: %s, index: %s, displacement: %d}", base, index, displacement);
    }
}
