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

/**
 * Scalar integer operations with edge cases derived from the {@code rv64ui} and {@code rv64um}
 * instruction tests.
 */
public class RISCV64ArithmeticTest extends GraalCompilerTest {

    public static int sub(int a, int b) {
        return a - b;
    }

    public static long subLong(long a, long b) {
        return a - b;
    }

    public static int mul(int a, int b) {
        return a * b;
    }

    public static long mulLong(long a, long b) {
        return a * b;
    }

    public static int negate(int value) {
        return -value;
    }

    public static long negateLong(long value) {
        return -value;
    }

    public static int divByOdd(int dividend, int divisor) {
        return dividend / (divisor | 1);
    }

    public static int remByOdd(int dividend, int divisor) {
        return dividend % (divisor | 1);
    }

    public static long divByOddLong(long dividend, long divisor) {
        return dividend / (divisor | 1);
    }

    public static long remByOddLong(long dividend, long divisor) {
        return dividend % (divisor | 1);
    }

    public static int unsignedDivByOdd(int dividend, int divisor) {
        return Integer.divideUnsigned(dividend, divisor | 1);
    }

    public static int unsignedRemByOdd(int dividend, int divisor) {
        return Integer.remainderUnsigned(dividend, divisor | 1);
    }

    public static long unsignedDivByOddLong(long dividend, long divisor) {
        return Long.divideUnsigned(dividend, divisor | 1);
    }

    public static long unsignedRemByOddLong(long dividend, long divisor) {
        return Long.remainderUnsigned(dividend, divisor | 1);
    }

    public static int and(int a, int b) {
        return a & b;
    }

    public static int or(int a, int b) {
        return a | b;
    }

    public static int xor(int a, int b) {
        return a ^ b;
    }

    public static int not(int value) {
        return ~value;
    }

    public static long andLong(long a, long b) {
        return a & b;
    }

    public static long orLong(long a, long b) {
        return a | b;
    }

    public static long xorLong(long a, long b) {
        return a ^ b;
    }

    public static long notLong(long value) {
        return ~value;
    }

    public static int shl(int value, int distance) {
        return value << distance;
    }

    public static int shr(int value, int distance) {
        return value >> distance;
    }

    public static int ushr(int value, int distance) {
        return value >>> distance;
    }

    public static long shlLong(long value, int distance) {
        return value << distance;
    }

    public static long shrLong(long value, int distance) {
        return value >> distance;
    }

    public static long ushrLong(long value, int distance) {
        return value >>> distance;
    }

    public static long spillLongs(long a0, long a1, long a2, long a3, long a4, long a5, long a6, long a7, long a8, long a9,
                    long a10, long a11, long a12, long a13, long a14, long a15, long a16, long a17, long a18, long a19) {
        return ((a0 + a1) ^ (a2 - a3)) + ((a4 * a5) ^ (a6 & a7)) +
                        ((a8 | a9) ^ (a10 - a11)) + ((a12 + a13) ^ (a14 & a15)) +
                        ((a16 | a17) ^ (a18 - a19));
    }

    @Test
    public void testSub() {
        assumeRISCV64();
        test("sub", 20, 6);
        test("sub", -20, 6);
        test("sub", 20, -6);
        test("sub", 0x80000000, 1);
        test("subLong", 0x0011223344556677L, 0x1122334455667788L);
    }

    @Test
    public void testMul() {
        assumeRISCV64();
        test("mul", 0x12345678, 0x76543210);
        test("mul", -7, 9);
        test("mulLong", 0x0123456789ABCDEFL, -3L);
    }

    @Test
    public void testNegate() {
        assumeRISCV64();
        test("negate", 1);
        test("negate", Integer.MIN_VALUE);
        test("negateLong", 0x0123456789ABCDEFL);
        test("negateLong", Long.MIN_VALUE);
    }

    @Test
    public void testSignedDivRem() {
        assumeRISCV64();
        test("divByOdd", 20, 6);
        test("divByOdd", -20, 6);
        test("divByOdd", 20, -6);
        test("divByOdd", -20, -6);
        test("divByOdd", Integer.MIN_VALUE, -1);
        test("remByOdd", 20, 6);
        test("remByOdd", -20, 6);
        test("remByOdd", 20, -6);
        test("remByOdd", -20, -6);
        test("remByOdd", Integer.MIN_VALUE, -1);
        test("divByOddLong", 0x0123456789ABCDEFL, -7L);
        test("remByOddLong", 0x0123456789ABCDEFL, -7L);
    }

    @Test
    public void testUnsignedDivRem() {
        assumeRISCV64();
        test("unsignedDivByOdd", -1, 7);
        test("unsignedDivByOdd", Integer.MIN_VALUE, 2);
        test("unsignedRemByOdd", -1, 7);
        test("unsignedRemByOdd", Integer.MIN_VALUE, 3);
        test("unsignedDivByOddLong", -1L, 7L);
        test("unsignedRemByOddLong", -1L, 7L);
    }

    @Test
    public void testLogic() {
        assumeRISCV64();
        test("and", 0x12345678, 0xF0F0F0F0);
        test("or", 0x12345678, 0xF0F0F0F0);
        test("xor", 0x12345678, 0xF0F0F0F0);
        test("not", 0x12345678);
        test("andLong", 0x0123456789ABCDEFL, 0xF0F0F0F0F0F0F0F0L);
        test("orLong", 0x0123456789ABCDEFL, 0xF0F0F0F0F0F0F0F0L);
        test("xorLong", 0x0123456789ABCDEFL, 0xF0F0F0F0F0F0F0F0L);
        test("notLong", 0x0123456789ABCDEFL);
    }

    @Test
    public void testShifts() {
        assumeRISCV64();
        int value = 0x21212121;
        for (int distance : new int[]{0, 1, 7, 14, 31, 32, 37, -1}) {
            test("shl", value, distance);
            test("shr", -value, distance);
            test("ushr", -value, distance);
            test("shlLong", 0x0123456789ABCDEFL, distance);
            test("shrLong", -0x0123456789ABCDEFL, distance);
            test("ushrLong", -0x0123456789ABCDEFL, distance);
        }
    }

    @Test
    public void testSpills() {
        assumeRISCV64();
        test("spillLongs", 1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L,
                        11L, 12L, 13L, 14L, 15L, 16L, 17L, 18L, 19L, 20L);
        test("spillLongs", -1L, Long.MIN_VALUE, Long.MAX_VALUE, 0L, 0x0123456789ABCDEFL, -2L, 3L, -4L, 5L, -6L,
                        7L, -8L, 9L, -10L, 11L, -12L, 13L, -14L, 15L, -16L);
    }

    private void assumeRISCV64() {
        Assume.assumeTrue("skipping RISC-V specific test", getTarget().arch.getName().equals("riscv64"));
    }
}
