/*
 * The MIT License (MIT)
 *
 * Copyright © 2026 Sven Homburg, <homburgs@gmail.com>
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

import com.formdev.flatlaf.FlatDarculaLaf;
import com.formdev.flatlaf.FlatIntelliJLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.extras.FlatAnimatedLafChange;
import com.hsofttec.querytester.services.SettingsService;
import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;
import org.fife.ui.rsyntaxtextarea.Theme;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

/**
 * switches between light (IntelliJ) and dark (Darcula) look and feel, persisted in the settings.
 */
public final class AppTheme {
    private static final String EDITOR_THEME_PATH = "/org/fife/ui/rsyntaxtextarea/themes/";

    private AppTheme() {
    }

    /**
     * install the look and feel stored in the settings, call before any component is created
     */
    public static void setup() {
        install(SettingsService.getSettings().isDarkMode());
    }

    public static boolean isDark() {
        return FlatLaf.isLafDark();
    }

    public static void toggle() {
        switchTo(!isDark());
    }

    /**
     * store the mode and update all open windows
     */
    public static void switchTo(boolean dark) {
        SettingsService.getSettings().setDarkMode(dark);
        SettingsService.save();
        if (dark == isDark()) {
            return;
        }
        FlatAnimatedLafChange.showSnapshot();
        install(dark);
        FlatLaf.updateUI();
        FlatAnimatedLafChange.hideSnapshotWithAnimation();
    }

    /**
     * apply the RSyntaxTextArea color scheme matching the current look and feel
     */
    public static void applyEditorTheme(RSyntaxTextArea textArea) {
        String name = isDark() ? "dark.xml" : "default.xml";
        try (InputStream in = AppTheme.class.getResourceAsStream(EDITOR_THEME_PATH + name)) {
            Theme.load(in).apply(textArea);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void install(boolean dark) {
        if (dark) {
            FlatDarculaLaf.setup();
        } else {
            FlatIntelliJLaf.setup();
        }
    }
}
