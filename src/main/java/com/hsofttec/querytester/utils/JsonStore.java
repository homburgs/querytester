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

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.function.Supplier;

/**
 * Loads and saves state objects as JSON files in the user's configuration directory
 * ({@code %APPDATA%\QueryTester} on Windows, {@code ~/.querytester} elsewhere).
 */
public final class JsonStore {
    private static final Logger logger = LoggerFactory.getLogger(JsonStore.class);
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    private JsonStore() {
    }

    public static Path configDirectory() {
        String appData = System.getenv("APPDATA");
        return appData != null ? Path.of(appData, "QueryTester") : Path.of(System.getProperty("user.home"), ".querytester");
    }

    public static <T> T load(String fileName, Class<T> type, Supplier<T> defaultValue) {
        Path file = configDirectory().resolve(fileName);
        if (!Files.exists(file)) {
            return defaultValue.get();
        }
        try {
            return MAPPER.readValue(file.toFile(), type);
        } catch (IOException e) {
            logger.error("cannot read {}", file, e);
            return defaultValue.get();
        }
    }

    public static void save(String fileName, Object state) {
        Path file = configDirectory().resolve(fileName);
        try {
            Files.createDirectories(file.getParent());
            Path tmp = file.resolveSibling(fileName + ".tmp");
            MAPPER.writeValue(tmp.toFile(), state);
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            logger.error("cannot write {}", file, e);
        }
    }
}
