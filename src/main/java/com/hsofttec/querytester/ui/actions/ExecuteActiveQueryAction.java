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

package com.hsofttec.querytester.ui.actions;

import com.hsofttec.querytester.AppContext;
import com.hsofttec.querytester.icons.PluginIcons;
import com.hsofttec.querytester.ui.QueryTester;
import com.hsofttec.querytester.ui.notifiers.PrepareQueryExecutionNotifier;

import javax.swing.*;
import java.awt.event.ActionEvent;

public class ExecuteActiveQueryAction extends AbstractAction {
    private final QueryTester queryTester;

    public ExecuteActiveQueryAction( QueryTester queryTester ) {
        super("Execute Active Query", PluginIcons.RUN);
        putValue(SHORT_DESCRIPTION, "The active query execution");
        this.queryTester = queryTester;
    }

    @Override
    public void actionPerformed(ActionEvent actionEvent) {
        PrepareQueryExecutionNotifier notifier = AppContext.eventBus().publisher(PrepareQueryExecutionNotifier.class);
        notifier.doAction( );
    }
}
