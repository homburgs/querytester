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

package com.hsofttec.querytester.ui.actions;

import com.hsofttec.querytester.icons.PluginIcons;
import com.hsofttec.querytester.ui.AppTheme;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.beans.PropertyChangeEvent;

/**
 * toggles between light and dark mode, the icon shows the mode a click switches to
 */
public class ToggleThemeAction extends AbstractAction {

    public ToggleThemeAction() {
        updateAppearance();
        // also follow switches made in the settings dialog
        UIManager.addPropertyChangeListener(this::lookAndFeelChanged);
    }

    @Override
    public void actionPerformed(ActionEvent actionEvent) {
        AppTheme.toggle();
    }

    private void lookAndFeelChanged(PropertyChangeEvent event) {
        if ("lookAndFeel".equals(event.getPropertyName())) {
            updateAppearance();
        }
    }

    private void updateAppearance() {
        boolean dark = AppTheme.isDark();
        putValue(SMALL_ICON, dark ? PluginIcons.LIGHT_MODE : PluginIcons.DARK_MODE);
        putValue(SHORT_DESCRIPTION, dark ? "Switch to light mode" : "Switch to dark mode");
    }
}
