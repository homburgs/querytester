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

import com.hsofttec.querytester.icons.PluginIcons;
import com.hsofttec.querytester.models.NscaleQueryInformation;
import com.hsofttec.querytester.services.SettingsService;
import com.hsofttec.querytester.states.SettingsState;
import lombok.Getter;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.function.Consumer;

public class QueryResultTablePanel extends JPanel {
    private static final SettingsState SETTINGS = SettingsService.getSettings();
    private final QueryTab queryTab;

    @Getter
    private NscaleTable queryResultTable;

    @Getter
    private Component actionToolbarComponent;

    private final JLabel lblTotalItems = new JLabel();
    private final JLabel lblPages = new JLabel();
    private Action gotoFirstPageAction;
    private Action gotoPrevPageAction;
    private Action gotoNextPageAction;
    private Action gotoLastPageAction;
    private Action reloadAction;

    public QueryResultTablePanel( QueryTab queryTab ) {
        super(new BorderLayout());
        this.queryTab = queryTab;
        queryResultTable = new NscaleTable(queryTab.getQueryTester());

        actionToolbarComponent = createToolbar();
        updateToolbarState();

        add(actionToolbarComponent, BorderLayout.NORTH);
        JScrollPane scrollPane = new JScrollPane(queryResultTable);
        queryResultTable.installFixedColumns(scrollPane);
        add(scrollPane, BorderLayout.CENTER);
    }

    private JToolBar createToolbar() {
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);

        gotoFirstPageAction = createAction("First Page", PluginIcons.FIRST, tab -> tab.setResultPageNumber(1));
        gotoPrevPageAction = createAction("Prev. Page", PluginIcons.BACK, tab -> tab.setResultPageNumber(tab.getResultPageNumber() - 1));
        gotoNextPageAction = createAction("Next Page", PluginIcons.FORWARD, tab -> tab.setResultPageNumber(tab.getResultPageNumber() + 1));
        gotoLastPageAction = createAction("Last Page", PluginIcons.LAST, tab -> tab.setResultPageNumber((int) calcPages(tab.getQueryInformation())));
        reloadAction = createAction("Reload", PluginIcons.REFRESH, tab -> {
        });

        toolBar.add(lblTotalItems);
        toolBar.addSeparator();
        toolBar.add(gotoFirstPageAction);
        toolBar.add(gotoPrevPageAction);
        toolBar.add(lblPages);
        toolBar.add(gotoNextPageAction);
        toolBar.add(gotoLastPageAction);
        toolBar.addSeparator();
        toolBar.add(reloadAction);
        return toolBar;
    }

    /**
     * creates a toolbar action which adjusts the result page (via pageChanger) and re-executes the query
     */
    private Action createAction(String name, Icon icon, Consumer<QueryTab> pageChanger) {
        Action action = new AbstractAction(null, icon) {
            @Override
            public void actionPerformed(ActionEvent actionEvent) {
                pageChanger.accept(queryTab);
                queryTab.startQueryExecution();
            }
        };
        action.putValue(Action.SHORT_DESCRIPTION, name);
        return action;
    }

    /**
     * refresh labels and enabled state of the toolbar actions, call after query execution
     */
    public void updateToolbarState() {
        NscaleQueryInformation queryInformation = queryTab.getQueryInformation();
        int totalSelectedItems = queryInformation != null ? queryInformation.getTotalSelectedItems() : 0;
        lblTotalItems.setText(String.format("overall %d items found", totalSelectedItems));

        if (queryInformation != null) {
            lblPages.setText(String.format("%d of %d page/s", queryTab.getResultPageNumber(), calcPages(queryInformation)));
        }

        boolean canGoBack = queryInformation != null && queryTab.getResultPageNumber() != 1 && totalSelectedItems >= 0;
        gotoFirstPageAction.setEnabled(canGoBack);
        gotoPrevPageAction.setEnabled(canGoBack);

        boolean canGoForward = queryInformation != null && totalSelectedItems >= 1 && queryTab.getResultPageNumber() < calcPages(queryInformation);
        gotoNextPageAction.setEnabled(canGoForward);
        gotoLastPageAction.setEnabled(canGoForward);

        reloadAction.setEnabled(queryInformation != null && totalSelectedItems >= 1);
    }

    private static long calcPages(NscaleQueryInformation queryInformation) {
        return (queryInformation.getTotalSelectedItems() % SETTINGS.getMaxResultSize()) == 0 ? (queryInformation.getTotalSelectedItems() / SETTINGS.getMaxResultSize()) : (queryInformation.getTotalSelectedItems() / SETTINGS.getMaxResultSize()) + 1;
    }

    @Override
    public void setEnabled( boolean enabled ) {
        super.setEnabled(enabled);
        queryResultTable.setEnabled(enabled);
    }
}
