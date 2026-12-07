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

import com.hsofttec.querytester.AppContext;
import com.hsofttec.querytester.renderer.ConnectionListCellRenderer;
import com.hsofttec.querytester.services.ConnectionService;
import com.hsofttec.querytester.services.ConnectionSettingsService;
import com.hsofttec.querytester.states.ConnectionSettings;
import com.hsofttec.querytester.ui.notifiers.CheckServerConnectionNotifier;
import com.hsofttec.querytester.ui.notifiers.ConnectionsModifiedNotifier;

import javax.swing.*;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.util.List;
import java.util.stream.Collectors;

public class ConnectionSelect extends JComboBox<ConnectionSettings> implements ItemListener {
    private static final ConnectionService CONNECTION_SERVICE = ConnectionService.getInstance();
    private final DefaultComboBoxModel<ConnectionSettings> connections = new DefaultComboBoxModel<>();
    private final QueryTab owner;

    public ConnectionSelect( QueryTab owner ) {
        this.owner = owner;
        this.addItemListener(this);
        setModel(connections);
        setRenderer(new ConnectionListCellRenderer());
    }

    public void reloadItems() {
        List<ConnectionSettings> connectionSettings = ConnectionSettingsService.getSettings().connectionSettingsState.connectionSettings.stream()
                .filter(ConnectionSettings::isActive).collect(Collectors.toList());

        connections.removeAllElements();
        if (!connectionSettings.isEmpty()) {
            connections.addAll(connectionSettings);
            setSelectedIndex(0);
            ConnectionSettings settings = (ConnectionSettings) getSelectedItem();
            if (settings != null) {
                checkOnlineState(settings);
            }
        }
    }

    @Override
    public void itemStateChanged( ItemEvent itemEvent ) {
        if (itemEvent.getStateChange() == ItemEvent.SELECTED) {
            ConnectionSettings settings = (ConnectionSettings) getSelectedItem();
            if (settings != null) {
                checkOnlineState(settings);
            }
        }
    }

    public void checkOnlineState( ConnectionSettings settings ) {
        CheckServerConnectionNotifier checkServerConnectionNotifier = AppContext.eventBus().publisher(CheckServerConnectionNotifier.class);
        checkServerConnectionNotifier.beforeAction(settings);

        SwingUtilities.invokeLater(() -> {
            boolean connectionUsable = CONNECTION_SERVICE.isConnectionUsable(settings);
            checkServerConnectionNotifier.afterAction(settings, connectionUsable);
        });
    }

    public void modifyConnection( ConnectionSettings settings ) {
        for (int index = 0; index < connections.getSize(); index++) {
            ConnectionSettings item = connections.getElementAt(index);
            if (item.getId().equals(settings.getId())) {
                item.setUsername(settings.getUsername());
                item.setPassword(settings.getPassword());
                item.setSsl(settings.isSsl());
                item.setServer(settings.getServer());
                item.setInstance(settings.getInstance());
                item.setPort(settings.getPort());
                item.setConnectionName(settings.getConnectionName());
                item.setTimeout(settings.getTimeout());
                item.setTimeout(settings.getTimeout());
            }
        }
    }

    public void addConnection( ConnectionSettings settings ) {
        // addAll instead of addElement, addElement would auto select the first item
        connections.addAll(List.of(settings));
        if (getItemCount() == 1) {
            setSelectedIndex(0);
            ConnectionsModifiedNotifier notifier = AppContext.eventBus().publisher(ConnectionsModifiedNotifier.class);
            notifier.connectionAdded((ConnectionSettings) getSelectedItem());
        }
    }

    public void removeConnection( ConnectionSettings settings ) {
        connections.removeElement(settings);
    }
}
