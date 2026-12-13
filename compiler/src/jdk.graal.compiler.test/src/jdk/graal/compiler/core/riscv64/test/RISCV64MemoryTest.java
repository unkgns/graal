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
package jdk.graal.compiler.core.riscv64.test;

import org.junit.Assume;
import org.junit.Test;

import jdk.graal.compiler.core.test.GraalCompilerTest;
import jdk.internal.misc.Unsafe;

/**
 * Scalar integer load/store operations. The data patterns and widths follow {@code rv64ui/ld_st.S}.
 */
public class RISCV64MemoryTest extends GraalCompilerTest {

    private static final Unsafe U = Unsafe.getUnsafe();
    private static final int BUFFER_SIZE = 256;

    public static byte loadByte(long address) {
        return U.getByte(address);
    }

    public static int loadUnsignedByte(long address) {
        return U.getByte(address) & 0xFF;
    }

    public static short loadShort(long address) {
        return U.getShort(address);
    }

    public static int loadUnsignedShort(long address) {
        return U.getShort(address) & 0xFFFF;
    }

    public static int loadInt(long address) {
        return U.getInt(address);
    }

    public static long loadUnsignedInt(long address) {
        return U.getInt(address) & 0xFFFFFFFFL;
    }

    public static long loadLong(long address) {
        return U.getLong(address);
    }

    public static long roundTripByte(long address, int value) {
        U.putByte(address, (byte) value);
        return U.getByte(address);
    }

    public static long roundTripShort(long address, int value) {
        U.putShort(address, (short) value);
        return U.getShort(address);
    }

    public static long roundTripInt(long address, int value) {
        U.putInt(address, value);
        return U.getInt(address);
    }

    public static long roundTripLong(long address, long value) {
        U.putLong(address, value);
        return U.getLong(address);
    }

    public static int loadIntPositiveOffset(long address) {
        return U.getInt(address + 32);
    }

    public static int loadIntNegativeOffset(long address) {
        return U.getInt(address - 8);
    }

    public static int loadIntIndexed(long address, int index) {
        return U.getInt(address + index);
    }

    @Test
    public void testLoads() {
        assumeRISCV64();
        long address = U.allocateMemory(BUFFER_SIZE);
        try {
            U.setMemory(address, BUFFER_SIZE, (byte) 0);
            U.putByte(address, (byte) 0x80);
            U.putShort(address + 2, (short) 0x8001);
            U.putInt(address + 4, 0x80000001);
            U.putLong(address + 8, 0x0011223344556677L);
            U.putInt(address + 32, 0x76543210);
            U.putInt(address + 64, 0x12345678);

            test("loadByte", address);
            test("loadUnsignedByte", address);
            test("loadShort", address + 2);
            test("loadUnsignedShort", address + 2);
            test("loadInt", address + 4);
            test("loadUnsignedInt", address + 4);
            test("loadLong", address + 8);
            test("loadIntPositiveOffset", address);
            test("loadIntNegativeOffset", address + 64);
            test("loadIntIndexed", address, 0);
            test("loadIntIndexed", address, 4);
            test("loadIntIndexed", address, 32);
        } finally {
            U.freeMemory(address);
        }
    }

    @Test
    public void testStores() {
        assumeRISCV64();
        long address = U.allocateMemory(BUFFER_SIZE);
        try {
            U.setMemory(address, BUFFER_SIZE, (byte) 0);
            test("roundTripByte", address, 0xFF);
            test("roundTripByte", address + 7, 0x7F);
            test("roundTripShort", address + 2, 0x8001);
            test("roundTripShort", address + 10, 0x7FFF);
            test("roundTripInt", address + 4, 0x80000001);
            test("roundTripInt", address + 12, 0x76543210);
            test("roundTripLong", address + 16, 0x0011223344556677L);
            test("roundTripLong", address + 24, -0x0011223344556677L);
        } finally {
            U.freeMemory(address);
        }
    }

    private void assumeRISCV64() {
        Assume.assumeTrue("skipping RISC-V specific test", getTarget().arch.getName().equals("riscv64"));
    }
}
