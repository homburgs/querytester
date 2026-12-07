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

package com.hsofttec.querytester.ui.components;

import com.hsofttec.querytester.AppContext;
import com.hsofttec.querytester.QueryTesterConstants;
import com.hsofttec.querytester.icons.PluginIcons;
import com.hsofttec.querytester.listeners.HistoryModifiedEventListener;
import com.hsofttec.querytester.models.DynaClassTableModel;
import com.hsofttec.querytester.models.HistoryComboBoxModel;
import com.hsofttec.querytester.models.NscaleQueryInformation;
import com.hsofttec.querytester.models.NscaleResult;
import com.hsofttec.querytester.services.ConnectionService;
import com.hsofttec.querytester.services.HistoryService;
import com.hsofttec.querytester.services.QueryService;
import com.hsofttec.querytester.services.SettingsService;
import com.hsofttec.querytester.states.SettingsState;
import com.hsofttec.querytester.ui.Notifier;
import com.hsofttec.querytester.ui.QueryTester;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.ExecutionException;

public class QueryTab {
    private static final Logger LOG = LoggerFactory.getLogger(QueryTab.class);
    private static SettingsState SETTINGS;

    private final HistoryService historyService;
    private final ConnectionService connectionService;
    private final QueryService queryService;

    @Getter
    private final QueryTester queryTester;

    private final JTabbedPane parent;

    private String tabTitle;

    @Getter
    private QueryTextboxPanel queryTextboxPanel;

    @Getter
    private QueryOptionsTabbedPane queryOptionsTabbedPane;

    @Getter
    private QuerySettingsPanel querySettingsPanel;

    @Getter
    private QueryResultTablePanel queryResultTablePanel;

    @Setter
    @Getter
    private NscaleQueryInformation queryInformation;

    @Setter
    @Getter
    private int resultPageNumber;

    private JButton btnClose;

    private GridBagConstraints gbc;

    private JPanel pnlTab;

    public QueryTab(QueryTester queryTester, JTabbedPane parent, String tabTitle) {
        this.queryTester = queryTester;
        this.parent = parent;
        this.tabTitle = tabTitle;

        resultPageNumber = 1;
        queryService = AppContext.queryService();
        historyService = HistoryService.getInstance();
        connectionService = ConnectionService.getInstance();
        SETTINGS = SettingsService.getSettings();

        createUI();

        loadComponentsData();
    }

    public NqlQueryTextbox getQueryTextbox() {
        return queryTextboxPanel.getQueryTextbox();
    }

    public NscaleTable getQueryResultTable() {
        return queryResultTablePanel.getQueryResultTable();
    }


    public void startQueryExecution() {
        JDialog progressDialog = createProgressDialog();
        SwingWorker<NscaleResult, Void> worker = new SwingWorker<>() {
            @Override
            protected NscaleResult doInBackground() {
                return queryService.processQuery(queryInformation, resultPageNumber);
            }

            @Override
            protected void done() {
                progressDialog.dispose();
                if (isCancelled()) {
                    return;
                }

                NscaleResult nscaleResult;
                try {
                    nscaleResult = get();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                } catch (ExecutionException e) {
                    LOG.error("query execution failed", e.getCause());
                    Notifier.error(String.format("query execution failed: %s", e.getCause().getMessage()));
                    return;
                }

                if (nscaleResult != null) {
                    queryInformation.setTotalSelectedItems(nscaleResult.getItemsTotal());

                    getQueryResultTable().setModel(new DynaClassTableModel(SETTINGS, nscaleResult, queryInformation));
                    getQueryResultTable().calcHeaderWidth();
                    if (!SETTINGS.isShowIdColumn()) {
                        getQueryResultTable().hideColumn(QueryTesterConstants.DBEAN_PROPERTY_NAME_LINENO);
                    }
                    if (!SETTINGS.isShowKeyColumn()) {
                        getQueryResultTable().hideColumn(QueryTesterConstants.DBEAN_PROPERTY_NAME_KEY);
                    }

                    if (!SETTINGS.isDisplayLockItem()) {
                        getQueryResultTable().hideColumn(QueryTesterConstants.DBEAN_PROPERTY_NAME_LOCKED);
                    }

                    historyService.addQuery(queryInformation.getNqlQuery());
                }
                queryResultTablePanel.updateToolbarState();
            }
        };

        JButton btnCancel = new JButton("Cancel");
        btnCancel.addActionListener(actionEvent -> {
            worker.cancel(true);
            progressDialog.dispose();
        });
        progressDialog.getContentPane().add(btnCancel, BorderLayout.SOUTH);
        progressDialog.pack();
        progressDialog.setLocationRelativeTo(parent);

        worker.execute();
        // modal: blocks until the worker is done or cancelled
        progressDialog.setVisible(true);
    }

    /**
     * modal dialog with an indeterminate progress bar, shown while a query is executed
     */
    private JDialog createProgressDialog() {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(parent), "Executing query", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        JProgressBar progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        JPanel content = new JPanel(new BorderLayout(0, 8));
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        content.add(new JLabel("Execute query ..."), BorderLayout.NORTH);
        content.add(progressBar, BorderLayout.CENTER);
        dialog.setContentPane(content);
        return dialog;
    }

    /**
     * create all GUI components
     */
    private void createUI() {
        parent.addTab(tabTitle, PluginIcons.CLOSE, createSplitters());

        int index = parent.indexOfTab(tabTitle);
        pnlTab = new JPanel(new GridBagLayout());
        pnlTab.setOpaque(false);
        JLabel lblTitle = new JLabel(tabTitle);

        gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;

        pnlTab.add(lblTitle, gbc);

        parent.setTabComponentAt(index, pnlTab);
        parent.setSelectedIndex(index);

        historyService.addListener(new HistoryModifiedEventListener() {
            @Override
            public void notifyAdd( String query ) {
                querySettingsPanel.getInputHistory().addItem(query);
            }

            @Override
            public void notifyRemove( String query ) {
            }
        });

    }

    public void addCloseButton() {
        if (btnClose == null) {
            btnClose = new JButton(PluginIcons.CLOSE);
            btnClose.setToolTipText("Close query tab");
            btnClose.putClientProperty("JButton.buttonType", "toolBarButton");
            btnClose.addActionListener(actionEvent -> {
                int index1 = parent.indexOfTab(tabTitle);
                if (index1 >= 0) {
                    parent.removeTabAt(index1);
                }
            });
            gbc.gridx = 1;
            gbc.gridy = 0;
            gbc.weightx = 0;
            pnlTab.add(btnClose, gbc);
        }
    }

    public void removeCloseButton() {
        pnlTab.remove(btnClose);
        btnClose = null;
    }

    /**
     * after all components created, we load settings and update data
     */
    private void loadComponentsData() {
        querySettingsPanel.getInputSelectedConnection().reloadItems();
        querySettingsPanel.getInputHistory().setModel(new HistoryComboBoxModel(historyService.getQueryList()));
        querySettingsPanel.getInputHistory().setMaximumSize(querySettingsPanel.getInputHistory().getPreferredSize());
        querySettingsPanel.getInputHistory().addActionListener(actionEvent -> {
            String selectedItem = (String) querySettingsPanel.getInputHistory().getSelectedItem();
            if (StringUtils.isNotBlank(selectedItem)) {
                queryTextboxPanel.getQueryTextbox().setText(selectedItem);
            }
        });
    }

    /**
     * top: query editor left, connection settings + query options right; bottom: result table over the full width
     */
    private JSplitPane createSplitters() {
        queryTextboxPanel = new QueryTextboxPanel(this);
        queryResultTablePanel = new QueryResultTablePanel(this);
        querySettingsPanel = new QuerySettingsPanel(this);
        queryOptionsTabbedPane = new QueryOptionsTabbedPane(this);

        JPanel settingsAndOptions = new JPanel(new BorderLayout());
        settingsAndOptions.add(querySettingsPanel, BorderLayout.NORTH);
        settingsAndOptions.add(queryOptionsTabbedPane, BorderLayout.CENTER);

        JSplitPane editorSplitter = new PersistentSplitPane(JSplitPane.HORIZONTAL_SPLIT, "editor.splitter.key", 0.6, queryTextboxPanel, settingsAndOptions);
        return new PersistentSplitPane(JSplitPane.VERTICAL_SPLIT, "result.splitter.key", 0.3, editorSplitter, queryResultTablePanel);
    }
}
