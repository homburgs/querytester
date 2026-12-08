/*
 * The MIT License (MIT)
 *
 * Copyright © 2023 Sven Homburg, <homburgs@gmail.com>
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

package com.hsofttec.querytester.ui;

import java.awt.*;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * opens the bundled NQL reference (PDF) in the default PDF viewer of the system
 */
public final class NqlReference {
    private static final String RESOURCE_PATH = "/docs/nql-ref.pdf";

    // extracted once per application run, the viewer needs a real file
    private static Path extractedFile;

    private NqlReference() {
    }

    public static void open() {
        if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
            Notifier.error("opening the NQL reference is not supported on this system");
            return;
        }
        try {
            Desktop.getDesktop().open(getFile().toFile());
        } catch (IOException e) {
            Notifier.error(String.format("NQL reference could not be opened: %s", e.getLocalizedMessage()));
        }
    }

    private static synchronized Path getFile() throws IOException {
        if (extractedFile == null || !Files.exists(extractedFile)) {
            try (InputStream in = NqlReference.class.getResourceAsStream(RESOURCE_PATH)) {
                if (in == null) {
                    throw new IOException(RESOURCE_PATH + " not found");
                }
                Path file = Files.createTempFile("nql-ref-", ".pdf");
                Files.copy(in, file, StandardCopyOption.REPLACE_EXISTING);
                file.toFile().deleteOnExit();
                extractedFile = file;
            }
        }
        return extractedFile;
    }
}
