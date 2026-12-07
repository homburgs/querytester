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

import com.hsofttec.querytester.ui.actions.ExecuteActiveQueryAction;
import lombok.Getter;
import org.fife.ui.rtextarea.RTextScrollPane;

import javax.swing.*;
import java.awt.*;

public class QueryTextboxPanel extends JPanel {
    private final QueryTab queryTab;

    @Getter
    private NqlQueryTextbox queryTextbox;

    public QueryTextboxPanel( QueryTab queryTab ) {
        super(new BorderLayout());
        this.queryTab = queryTab;
        queryTextbox = new NqlQueryTextbox(queryTab);
        add(new RTextScrollPane(queryTextbox, false), BorderLayout.CENTER);
        add(createToolbar(), BorderLayout.EAST);
    }

    private JComponent createToolbar() {
        JToolBar toolBar = new JToolBar(JToolBar.VERTICAL);
        toolBar.setFloatable(false);
        toolBar.add(new ExecuteActiveQueryAction(queryTab.getQueryTester()));
        return toolBar;
    }

    @Override
    public void setEnabled( boolean enabled ) {
        super.setEnabled(enabled);
        queryTextbox.setEnabled(enabled);
    }
}
