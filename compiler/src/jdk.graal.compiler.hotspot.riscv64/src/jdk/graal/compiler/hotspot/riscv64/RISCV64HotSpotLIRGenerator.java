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

import jdk.graal.compiler.core.riscv64.RISCV64ArithmeticLIRGenerator;
import jdk.graal.compiler.core.riscv64.RISCV64LIRGenerator;
import jdk.graal.compiler.core.riscv64.RISCV64MoveFactory;
import jdk.graal.compiler.debug.GraalError;
import jdk.graal.compiler.hotspot.GraalHotSpotVMConfig;
import jdk.graal.compiler.hotspot.HotSpotLIRGenerationResult;
import jdk.graal.compiler.hotspot.HotSpotLIRGenerator;
import jdk.graal.compiler.hotspot.meta.HotSpotProviders;
import jdk.graal.compiler.lir.VirtualStackSlot;
import jdk.graal.compiler.lir.gen.LIRGenerationResult;
import jdk.graal.compiler.lir.LIRFrameState;
import jdk.vm.ci.code.Register;
import jdk.vm.ci.meta.AllocatableValue;
import jdk.vm.ci.meta.DeoptimizationAction;
import jdk.vm.ci.meta.DeoptimizationReason;
import jdk.vm.ci.meta.JavaKind;
import jdk.vm.ci.meta.Value;

public class RISCV64HotSpotLIRGenerator extends RISCV64LIRGenerator implements HotSpotLIRGenerator {

    private final GraalHotSpotVMConfig config;

    public RISCV64HotSpotLIRGenerator(HotSpotProviders providers, GraalHotSpotVMConfig config, LIRGenerationResult lirGenRes) {
        super(new RISCV64ArithmeticLIRGenerator(), new RISCV64MoveFactory(), providers, lirGenRes);
        this.config = config;
    }

    @Override
    public HotSpotProviders getProviders() {
        return (HotSpotProviders) super.getProviders();
    }

    @Override
    public HotSpotLIRGenerationResult getResult() {
        return (HotSpotLIRGenerationResult) super.getResult();
    }

    @Override
    public void emitReturn(JavaKind kind, Value input, AllocatableValue tailCallTarget, AllocatableValue[] additionalReturns) {
        GraalError.guarantee(Value.ILLEGAL.equals(tailCallTarget), "Custom return addresses are not supported");
        GraalError.guarantee(additionalReturns.length == 0, "Additional return values are not implemented in M1");
        AllocatableValue result = Value.ILLEGAL;
        if (input != null) {
            result = resultOperandFor(kind, input.getValueKind());
            emitMove(result, input);
        }
        append(new RISCV64HotSpotReturnOp(result));
    }

    @Override
    public void emitDeoptimizeCaller(DeoptimizationAction action, DeoptimizationReason reason) {
        throw GraalError.unimplemented("Deoptimization is not implemented in M1");
    }

    @Override
    public void emitDeoptimizeWithExceptionInCaller(Value exception) {
        throw GraalError.unimplemented("Deoptimization is not implemented in M1");
    }

    @Override
    public void emitDeoptimize(Value actionAndReason, Value failedSpeculation, LIRFrameState state) {
        throw GraalError.unimplemented("Deoptimization is not implemented in M1");
    }

    @Override
    public void emitUnwind(Value operand) {
        throw GraalError.unimplemented("Exception unwinding is not implemented in M1");
    }

    @Override
    public VirtualStackSlot getLockSlot(int lockDepth) {
        throw GraalError.unimplemented("Locks are not implemented in M1");
    }

    @Override
    public boolean isReservedRegister(Register register) {
        return getProviders().getRegisters().isReservedRegister(register);
    }

    GraalHotSpotVMConfig getConfig() {
        return config;
    }
}
