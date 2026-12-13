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

import static jdk.graal.compiler.lir.LIRValueUtil.asConstant;
import static jdk.graal.compiler.lir.LIRValueUtil.isConstantValue;

import jdk.graal.compiler.debug.GraalError;
import jdk.graal.compiler.lir.LIRInstruction;
import jdk.graal.compiler.lir.gen.MoveFactory;
import jdk.graal.compiler.lir.riscv64.RISCV64Move;
import jdk.vm.ci.meta.AllocatableValue;
import jdk.vm.ci.meta.Constant;
import jdk.vm.ci.meta.JavaConstant;
import jdk.vm.ci.meta.Value;

public class RISCV64MoveFactory extends MoveFactory {

    @Override
    public boolean canInlineConstant(Constant constant) {
        return false;
    }

    @Override
    public boolean allowConstantToStackMove(Constant constant) {
        return false;
    }

    @Override
    public LIRInstruction createMove(AllocatableValue result, Value input) {
        if (isConstantValue(input)) {
            return createLoad(result, asConstant(input));
        }
        GraalError.guarantee(input instanceof AllocatableValue, "Unexpected move input: %s", input);
        return new RISCV64Move.Move(result, (AllocatableValue) input);
    }

    @Override
    public LIRInstruction createStackMove(AllocatableValue result, AllocatableValue input) {
        return new RISCV64Move.Move(result, input);
    }

    @Override
    public LIRInstruction createLoad(AllocatableValue result, Constant input) {
        if (input instanceof JavaConstant javaConstant) {
            return new RISCV64Move.LoadInlineConstant(javaConstant, result);
        }
        throw GraalError.shouldNotReachHere("Unsupported constant: " + input);
    }

    @Override
    public LIRInstruction createStackLoad(AllocatableValue result, Constant input) {
        return createLoad(result, input);
    }
}
