/*
 * The MIT License (MIT)
 *
 * Copyright © 2022 Sven Homburg, <homburgs@gmail.com>
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the “Software”), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED “AS IS”, WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */

package com.hsofttec.querytester.utils;

import com.sun.jna.Platform;
import com.sun.jna.platform.win32.Crypt32Util;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Encrypts secrets for persistence with Windows DPAPI (bound to the current Windows user account).
 * Values without the {@value #PREFIX} prefix are treated as legacy plain text. On other platforms
 * secrets stay plain text.
 */
public final class PasswordProtector {
    private static final Logger logger = LoggerFactory.getLogger(PasswordProtector.class);
    private static final String PREFIX = "dpapi:";
    private static boolean platformWarningLogged;

    private PasswordProtector() {
    }

    public static String protect(String plain) {
        if (plain == null || plain.isEmpty()) {
            return plain;
        }
        if (!Platform.isWindows()) {
            if (!platformWarningLogged) {
                platformWarningLogged = true;
                logger.warn("DPAPI not available on this platform, passwords are stored in plain text");
            }
            return plain;
        }
        byte[] encrypted = Crypt32Util.cryptProtectData(plain.getBytes(StandardCharsets.UTF_8));
        return PREFIX + Base64.getEncoder().encodeToString(encrypted);
    }

    /**
     * @return the plain text, or null if the value cannot be decrypted (e.g. written by another user or machine)
     */
    public static String unprotect(String stored) {
        if (stored == null || !stored.startsWith(PREFIX)) {
            return stored;
        }
        try {
            byte[] decrypted = Crypt32Util.cryptUnprotectData(Base64.getDecoder().decode(stored.substring(PREFIX.length())));
            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (RuntimeException | UnsatisfiedLinkError e) {
            logger.warn("cannot decrypt stored password, it must be entered again: {}", e.getMessage());
            return null;
        }
    }
}
