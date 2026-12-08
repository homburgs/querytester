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
import com.hsofttec.querytester.icons.PluginIcons;
import com.hsofttec.querytester.models.FontFaceComboBoxModel;
import com.hsofttec.querytester.services.ConnectionSettingsService;
import com.hsofttec.querytester.states.ConnectionSettings;
import com.hsofttec.querytester.ui.ConnectionSetupDialog;
import com.hsofttec.querytester.ui.notifiers.ConnectionsModifiedNotifier;
import org.apache.commons.lang3.StringUtils;

import javax.swing.*;
import java.awt.*;

public class AppSettingsComponent {
    private final ConnectionSettingsService connectionSettingsService = ConnectionSettingsService.getSettings();

    private final JCheckBox inputShowIdColumn = new JCheckBox("show id column");
    private final JCheckBox inputShowKeyColumn = new JCheckBox("show key column");
    private final JPanel settingsPanel = new JPanel(new GridBagLayout());
    private final NumericTextField inputMaxResultSize = new NumericTextField();
    private final JLabel labelMaxResultSize = new JLabel("max. result page size");
    private final JLabel labelMaxHistorySize = new JLabel("max. history size");
    private final NumericTextField inputMaxHistorySize = new NumericTextField();
    private final JComboBox<String> inputFontFace = new JComboBox<>();
    private final JLabel labelFontFace = new JLabel("Font");
    private final NumericTextField inputFontSize = new NumericTextField();
    private final JLabel labelFontSize = new JLabel("Size");
    private final ConnectionList listConnections = new ConnectionList();
    private final JPanel panelConnections = new JPanel(new BorderLayout());
    private final JTextField inputFieldSeparator = new JTextField();
    private final JCheckBox inputDisplayLockIcon = new JCheckBox("display lock icon (drastically reduces query performance)");
    private final JCheckBox inputFixedColumns = new JCheckBox("fix id and key column on horizontal scrolling");
    private final JCheckBox inputDarkMode = new JCheckBox("dark mode");

    public AppSettingsComponent() {
        inputFontFace.setModel(new FontFaceComboBoxModel());
        buildLayout();
        createConnectionsToolbar();
    }

    private void buildLayout() {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(2, 2, 2, 2);
        c.anchor = GridBagConstraints.WEST;

        addCell(inputShowIdColumn, c, 0, 0, 2, GridBagConstraints.NONE, 0);
        addCell(inputShowKeyColumn, c, 0, 1, 2, GridBagConstraints.NONE, 0);
        addCell(inputFixedColumns, c, 0, 2, 2, GridBagConstraints.NONE, 0);
        addCell(inputDisplayLockIcon, c, 0, 3, 2, GridBagConstraints.NONE, 0);

        addCell(labelMaxResultSize, c, 0, 4, 1, GridBagConstraints.NONE, 0);
        addCell(inputMaxResultSize, c, 1, 4, 3, GridBagConstraints.HORIZONTAL, 1);
        addCell(labelMaxHistorySize, c, 0, 5, 1, GridBagConstraints.NONE, 0);
        addCell(inputMaxHistorySize, c, 1, 5, 3, GridBagConstraints.HORIZONTAL, 1);

        addCell(labelFontFace, c, 0, 6, 1, GridBagConstraints.NONE, 0);
        addCell(inputFontFace, c, 1, 6, 1, GridBagConstraints.HORIZONTAL, 1);
        addCell(labelFontSize, c, 2, 6, 1, GridBagConstraints.NONE, 0);
        addCell(inputFontSize, c, 3, 6, 1, GridBagConstraints.HORIZONTAL, 0);

        addCell(new JLabel("Separator"), c, 0, 7, 1, GridBagConstraints.NONE, 0);
        addCell(inputFieldSeparator, c, 1, 7, 1, GridBagConstraints.HORIZONTAL, 1);

        addCell(inputDarkMode, c, 0, 8, 2, GridBagConstraints.NONE, 0);

        panelConnections.add(new JScrollPane(listConnections), BorderLayout.CENTER);
        c.weighty = 1;
        addCell(panelConnections, c, 0, 9, 4, GridBagConstraints.BOTH, 1);
    }

    private void addCell(JComponent component, GridBagConstraints c, int x, int y, int width, int fill, double weightx) {
        c.gridx = x;
        c.gridy = y;
        c.gridwidth = width;
        c.fill = fill;
        c.weightx = weightx;
        settingsPanel.add(component, c);
    }

    public JPanel getPanel() {
        return settingsPanel;
    }

    public JComponent getPreferredFocusedComponent() {
        return inputShowIdColumn;
    }

    public boolean getShowIdColumnValue() {
        return inputShowIdColumn.isSelected();
    }

    public void setShowIdColumnValue(boolean value) {
        inputShowIdColumn.setSelected(value);
    }

    public boolean getShowKeyColumnValue() {
        return inputShowKeyColumn.isSelected();
    }

    public void setShowKeyColumnValue(boolean value) {
        inputShowKeyColumn.setSelected(value);
    }

    public String getFieldSeparator() {
        return inputFieldSeparator.getText();
    }

    public void setFieldSeparator(String value) {
        inputFieldSeparator.setText(value);
    }

    public String getFontFaceValue() {
        return (String) inputFontFace.getSelectedItem();
    }

    public void setFontFaceValue(String value) {
        ComboBoxModel<String> model = inputFontFace.getModel();
        for (int i = 0; i < model.getSize(); i++) {
            if (model.getElementAt(i).equals(value)) {
                inputFontFace.setSelectedIndex(i);
                return;
            }
        }
        inputFontFace.setSelectedIndex(0);
    }

    public int getFontSizeValue() {
        String text = inputFontSize.getText();
        if (StringUtils.isBlank(text)) {
            text = "10";
        }
        return Integer.parseInt(text);
    }

    public void setFontSizeValue(int value) {
        inputFontSize.setText(Integer.toString(value));
    }

    public int getMaxHistorySizeValue() {
        String text = inputMaxHistorySize.getText();
        if (StringUtils.isBlank(text)) {
            text = "0";
        }
        return Integer.parseInt(text);
    }

    public void setMaxHistorySizeValue(int value) {
        inputMaxHistorySize.setText(Integer.toString(value));
    }

    public int getMaxResultSizeValue() {
        String text = inputMaxResultSize.getText();
        if (StringUtils.isBlank(text)) {
            text = "0";
        }
        return Integer.parseInt(text);
    }

    public void setMaxResultSizeValue(int value) {
        inputMaxResultSize.setText(Integer.toString(value));
    }

    public boolean getDisplayLockIcon() {
        return inputDisplayLockIcon.isSelected();
    }

    public void setDisplayLockIcon(boolean displayLockIcon) {
        this.inputDisplayLockIcon.setSelected(displayLockIcon);
    }

    public boolean getFixedColumnsValue() {
        return inputFixedColumns.isSelected();
    }

    public void setFixedColumnsValue(boolean value) {
        inputFixedColumns.setSelected(value);
    }

    public boolean getDarkModeValue() {
        return inputDarkMode.isSelected();
    }

    public void setDarkModeValue(boolean value) {
        inputDarkMode.setSelected(value);
    }

    private void createConnectionsToolbar() {
        JButton addButton = createToolbarButton("+", "Add", PluginIcons.ADD);
        JButton removeButton = createToolbarButton("−", "Remove", null);
        JButton editButton = createToolbarButton("Edit", "Edit", null);
        addButton.addActionListener(event -> {
            ConnectionSettings connectionSettings = new ConnectionSettings();
            ConnectionSetupDialog connectionSetupDialog = new ConnectionSetupDialog();
            connectionSetupDialog.setData(connectionSettings);
            if (connectionSetupDialog.showAndGet()) {
                connectionSettings = connectionSetupDialog.getData();
                listConnections.addElement(connectionSettings);
                connectionSettingsService.connectionSettingsState.connectionSettings.add(connectionSettings);
                connectionSettingsService.save();
                ConnectionsModifiedNotifier notifier = AppContext.eventBus().publisher(ConnectionsModifiedNotifier.class);
                notifier.connectionAdded(connectionSettings);
            }
        });
        removeButton.addActionListener(event -> {
            ConnectionSettings selectedValue = listConnections.getSelectedValue();
            listConnections.removeElement(selectedValue);
            connectionSettingsService.removeConnection(selectedValue.getId());
            connectionSettingsService.save();
            ConnectionsModifiedNotifier notifier = AppContext.eventBus().publisher(ConnectionsModifiedNotifier.class);
            notifier.connectionRemoved(selectedValue);
        });
        editButton.addActionListener(event -> {
            ConnectionSettings selectedValue = listConnections.getSelectedValue();
            ConnectionSetupDialog connectionSetupDialog = new ConnectionSetupDialog();
            connectionSetupDialog.setData(selectedValue);
            if (connectionSetupDialog.showAndGet()) {
                selectedValue = connectionSetupDialog.getData();
                listConnections.repaint();
                connectionSettingsService.save();
                if (selectedValue.isActive()) {
                    ConnectionsModifiedNotifier notifier = AppContext.eventBus().publisher(ConnectionsModifiedNotifier.class);
                    notifier.connectionModified(selectedValue);
                } else {
                    ConnectionsModifiedNotifier notifier = AppContext.eventBus().publisher(ConnectionsModifiedNotifier.class);
                    notifier.connectionRemoved(selectedValue);
                }
            }
        });

        // like ToolbarDecorator: remove/edit only enabled with a selection
        Runnable updateButtons = () -> {
            boolean selected = listConnections.getSelectedValue() != null;
            removeButton.setEnabled(selected);
            editButton.setEnabled(selected);
        };
        listConnections.addListSelectionListener(event -> updateButtons.run());
        updateButtons.run();

        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        toolBar.add(addButton);
        toolBar.add(removeButton);
        toolBar.add(editButton);
        panelConnections.add(toolBar, BorderLayout.NORTH);
        panelConnections.setBorder(BorderFactory.createTitledBorder("Connections"));
    }

    private static JButton createToolbarButton(String text, String toolTip, Icon icon) {
        JButton button = icon != null ? new JButton(icon) : new JButton(text);
        button.setToolTipText(toolTip);
        button.putClientProperty("JButton.buttonType", "toolBarButton");
        button.setFocusable(false);
        return button;
    }
}
