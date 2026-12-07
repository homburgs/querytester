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

package com.hsofttec.querytester.ui.components;

import com.hsofttec.querytester.services.WindowStateService;

import javax.swing.*;

/**
 * Split pane that restores its divider proportion from {@link WindowStateService} during its first layout with a real
 * size (so before the window becomes visible, no visible jump) and remembers every later change under the given key
 * (shared by all split panes with the same key). The resize weight equals the proportion, so window resizing keeps it.
 */
public class PersistentSplitPane extends JSplitPane {
    private final String proportionKey;
    private final double initialProportion;
    private boolean restored;

    public PersistentSplitPane(int orientation, String proportionKey, double defaultProportion, JComponent first, JComponent second) {
        super(orientation, true, first, second);
        this.proportionKey = proportionKey;
        initialProportion = WindowStateService.getSplitterProportion(proportionKey, defaultProportion);
        setResizeWeight(initialProportion);
        setBorder(BorderFactory.createEmptyBorder());
        addPropertyChangeListener(DIVIDER_LOCATION_PROPERTY, event -> storeProportion());
    }

    @Override
    public void doLayout() {
        if (!restored && extent() > 0) {
            restored = true;
            setDividerLocation(initialProportion);
        }
        super.doLayout();
    }

    private int extent() {
        return (getOrientation() == VERTICAL_SPLIT ? getHeight() : getWidth()) - getDividerSize();
    }

    private void storeProportion() {
        int extent = extent();
        if (restored && extent > 0) {
            WindowStateService.setSplitterProportion(proportionKey, Math.clamp((double) getDividerLocation() / extent, 0.0, 1.0));
        }
    }
}
