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

import com.hsofttec.querytester.ui.QueryTester;
import com.hsofttec.querytester.utils.QueryTabMap;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;

public class QueryTabbedPane extends JTabbedPane {
    private final QueryTabMap queryTabMap = new QueryTabMap();
    private final QueryTester queryTester;

    public QueryTabbedPane( QueryTester queryTester ) {
        this.queryTester = queryTester;
        Action action1 = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent actionEvent) {
                QueryTab queryTab = getActiveQueryTab();
                if (queryTab != null) {
                    NscaleTable queryResultTable = queryTab.getQueryResultTable();
                    queryResultTable.incrementHeaderWidth();
                }
            }
        };

        Action action2 = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent actionEvent) {
                QueryTab queryTab = getActiveQueryTab();
                if (queryTab != null) {
                    NscaleTable queryResultTable = queryTab.getQueryResultTable();
                    queryResultTable.calcHeaderWidth();
                }
            }
        };

        InputMap inputMap = getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_I, InputEvent.CTRL_DOWN_MASK), "incrementHeaderWidth");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK), "calcHeaderWidth");
        getActionMap().put("incrementHeaderWidth", action1);
        getActionMap().put("calcHeaderWidth", action2);
    }

    public void createQueryTab() {
        int tabId = getTabCount();
        String tabTitle = String.format("Query %d", tabId + 1);
        QueryTab queryTab = new QueryTab(queryTester, this, tabTitle);
        queryTabMap.put(tabId, queryTab);

        if (getTabCount() > 1) {
            for (Integer integer : queryTabMap.keySet()) {
                QueryTab queryTab1 = queryTabMap.get(integer);
                queryTab1.addCloseButton();
            }
        }

        SwingUtilities.invokeLater(() -> queryTab.getQueryTextbox().requestFocusInWindow());
    }

    public QueryTab getActiveQueryTab() {
        return queryTabMap.get(getSelectedIndex());
    }

    @Override
    public void setEnabled( boolean enabled ) {
        QueryTab activeQueryTab = getActiveQueryTab();
        if (activeQueryTab != null) {
            activeQueryTab.getQueryResultTable().setEnabled(enabled);
            activeQueryTab.getQueryTextbox().setEnabled(enabled);
        }
        super.setEnabled(enabled);
    }

    @Override
    public void removeTabAt( int index ) {
        queryTabMap.remove(index);
        super.removeTabAt(index);

        if (getTabCount() == 1) {
            for (Integer integer : queryTabMap.keySet()) {
                QueryTab queryTab1 = queryTabMap.get(integer);
                queryTab1.removeCloseButton();
            }
        }
    }
}
