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

import jdk.graal.compiler.asm.riscv64.RISCV64Assembler;
import jdk.graal.compiler.code.CompilationResult;
import jdk.graal.compiler.code.DataSection;
import jdk.graal.compiler.core.common.alloc.RegisterAllocationConfig;
import jdk.graal.compiler.core.gen.LIRGenerationProvider;
import jdk.graal.compiler.core.riscv64.RISCV64NodeMatchRules;
import jdk.graal.compiler.debug.GraalError;
import jdk.graal.compiler.hotspot.GraalHotSpotVMConfig;
import jdk.graal.compiler.hotspot.HotSpotDataBuilder;
import jdk.graal.compiler.hotspot.HotSpotGraalRuntimeProvider;
import jdk.graal.compiler.hotspot.HotSpotHostBackend;
import jdk.graal.compiler.hotspot.HotSpotLIRGenerationResult;
import jdk.graal.compiler.hotspot.HotSpotMarkId;
import jdk.graal.compiler.hotspot.meta.HotSpotProviders;
import jdk.graal.compiler.hotspot.stubs.Stub;
import jdk.graal.compiler.lir.LIR;
import jdk.graal.compiler.lir.asm.CompilationResultBuilder;
import jdk.graal.compiler.lir.asm.CompilationResultBuilderFactory;
import jdk.graal.compiler.lir.asm.DataBuilder;
import jdk.graal.compiler.lir.asm.EntryPointDecorator;
import jdk.graal.compiler.lir.asm.FrameContext;
import jdk.graal.compiler.lir.framemap.FrameMap;
import jdk.graal.compiler.lir.framemap.FrameMapBuilder;
import jdk.graal.compiler.lir.gen.LIRGenerationResult;
import jdk.graal.compiler.lir.gen.LIRGeneratorTool;
import jdk.graal.compiler.lir.riscv64.RISCV64FrameMap;
import jdk.graal.compiler.lir.riscv64.RISCV64FrameMapBuilder;
import jdk.graal.compiler.nodes.StructuredGraph;
import jdk.graal.compiler.nodes.spi.NodeLIRBuilderTool;
import jdk.graal.compiler.options.OptionValues;
import jdk.graal.compiler.phases.PreLIRGraphVerifier;
import jdk.vm.ci.code.Register;
import jdk.vm.ci.code.RegisterConfig;
import jdk.vm.ci.hotspot.HotSpotJVMCIRuntime;
import jdk.vm.ci.meta.ResolvedJavaMethod;
import jdk.vm.ci.riscv64.RISCV64;

/**
 * Minimal RISC-V HotSpot backend for M1. It supports leaf methods composed of scalar integer
 * arithmetic, register moves, and plain integer loads and stores. Branches and safepoints are not
 * implemented yet.
 */
public class RISCV64HotSpotBackend extends HotSpotHostBackend implements LIRGenerationProvider {

    private final GraalHotSpotVMConfig config;

    public RISCV64HotSpotBackend(GraalHotSpotVMConfig config, HotSpotGraalRuntimeProvider runtime, HotSpotProviders providers) {
        super(config, runtime, providers);
        this.config = config;
    }

    @Override
    public void completeInitialization(HotSpotJVMCIRuntime jvmciRuntime, OptionValues options) {
        // M1 deliberately avoids compiling runtime snippets and stubs.
    }

    @Override
    protected FrameMapBuilder newFrameMapBuilder(RegisterConfig registerConfig, Stub stub) {
        RegisterConfig nonNullRegisterConfig = registerConfig == null ? getCodeCache().getRegisterConfig() : registerConfig;
        FrameMap frameMap = new RISCV64FrameMap(getCodeCache(), nonNullRegisterConfig, this);
        return new RISCV64FrameMapBuilder(frameMap, getCodeCache(), nonNullRegisterConfig);
    }

    @Override
    public LIRGeneratorTool newLIRGenerator(LIRGenerationResult lirGenRes) {
        return new RISCV64HotSpotLIRGenerator(getProviders(), config, lirGenRes);
    }

    @Override
    public NodeLIRBuilderTool newNodeLIRBuilder(StructuredGraph graph, LIRGeneratorTool lirGen) {
        assert PreLIRGraphVerifier.createInstance(graph.getOptions()).verify(graph) : "Graph must verify pre LIR";
        return new RISCV64HotSpotNodeLIRBuilder(graph, lirGen, new RISCV64NodeMatchRules(lirGen));
    }

    @Override
    public RegisterAllocationConfig newRegisterAllocationConfig(RegisterConfig registerConfig, String[] allocationRestrictedTo, Object stub) {
        RegisterConfig nonNullRegisterConfig = registerConfig == null ? getCodeCache().getRegisterConfig() : registerConfig;
        return new RegisterAllocationConfig(nonNullRegisterConfig, allocationRestrictedTo);
    }

    @Override
    protected void bangStackWithOffset(CompilationResultBuilder crb, int bangOffset) {
        // Stack banging is intentionally disabled for M1.
    }

    @Override
    public CompilationResultBuilder newCompilationResultBuilder(LIRGenerationResult lirGenResult, FrameMap frameMap, CompilationResult compilationResult,
                    CompilationResultBuilderFactory factory, EntryPointDecorator entryPointDecorator) {
        HotSpotLIRGenerationResult result = (HotSpotLIRGenerationResult) lirGenResult;
        LIR lir = result.getLIR();
        RISCV64Assembler masm = new RISCV64Assembler(getTarget());
        DataBuilder dataBuilder = new HotSpotDataBuilder(getTarget());
        FrameContext frameContext = new HotSpotFrameContext();

        CompilationResultBuilder crb = factory.createBuilder(getProviders(), frameMap, masm, dataBuilder, frameContext, lir.getOptions(), lir.getDebug(), compilationResult,
                        Register.None, lir);
        crb.setTotalFrameSize(frameMap.totalFrameSize());
        crb.setMaxInterpreterFrameSize(result.getMaxInterpreterFrameSize());
        crb.setMinDataSectionItemAlignment(getMinDataSectionItemAlignment());

        Stub stub = result.getStub();
        if (stub != null) {
            updateStub(stub, result, frameMap);
        }
        return crb;
    }

    @Override
    public void emitCode(CompilationResultBuilder crb, ResolvedJavaMethod installedCodeOwner, EntryPointDecorator entryPointDecorator) {
        RISCV64Assembler masm = (RISCV64Assembler) crb.asm;
        crb.buildLabelOffsets();
        masm.align(config.codeEntryAlignment);
        crb.recordMark(crb.compilationResult.getEntryBCI() != -1 ? HotSpotMarkId.OSR_ENTRY : HotSpotMarkId.VERIFIED_ENTRY);
        crb.blockComment("[nop for method invalidation]");
        masm.nop();
        crb.emitLIR();

        crb.recordMark(HotSpotMarkId.EXCEPTION_HANDLER_ENTRY);
        masm.halt();
        crb.recordMark(HotSpotMarkId.DEOPT_HANDLER_ENTRY);
        masm.halt();
    }

    private static final class HotSpotFrameContext implements FrameContext {

        @Override
        public void enter(CompilationResultBuilder crb) {
            RISCV64Assembler masm = (RISCV64Assembler) crb.asm;
            FrameMap frameMap = crb.frameMap;
            int frameSize = frameMap.frameSize();
            int totalFrameSize = frameMap.totalFrameSize();
            GraalError.guarantee(totalFrameSize <= 2047, "M1 only supports small stack frames: %d", totalFrameSize);
            crb.blockComment("[method prologue]");
            masm.addi(RISCV64.x2, RISCV64.x2, -totalFrameSize);
            masm.sd(RISCV64.x1, frameSize, RISCV64.x2);
            masm.sd(RISCV64.x8, frameSize + 8, RISCV64.x2);
            masm.addi(RISCV64.x8, RISCV64.x2, totalFrameSize);
            crb.recordMark(HotSpotMarkId.FRAME_COMPLETE);

            crb.recordMark(HotSpotMarkId.ENTRY_BARRIER_PATCH);
            DataSection.Data guard = crb.dataBuilder.createMutableData(4, 4);
            crb.recordDataSectionReference(guard);
            masm.auipc(RISCV64.x5, 0);
            masm.lwu(RISCV64.x5, 0, RISCV64.x5);

            crb.blockComment("[code body]");
        }

        @Override
        public void leave(CompilationResultBuilder crb) {
            crb.blockComment("[method epilogue]");
        }

        @Override
        public void returned(CompilationResultBuilder crb) {
            // Nothing to do.
        }
    }
}
