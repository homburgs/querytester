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

import com.hsofttec.querytester.services.ConnectionService;
import com.hsofttec.querytester.states.ConnectionSettings;
import com.hsofttec.querytester.states.ConnectionSettingsState;
import com.hsofttec.querytester.ui.Notifier;
import org.apache.commons.lang3.StringUtils;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.ExecutionException;

public class ConnectionSetupComponent {
    private final ConnectionService CONNECTION_SERVICE = ConnectionService.getInstance();

    private ConnectionSettings settings;
    private final JTextField inputConnectionName = new JTextField();
    private final JPanel mainPanel = new JPanel(new GridBagLayout());
    private final JLabel labelConnectionName = new JLabel("connection name");
    private final JLabel labelServer = new JLabel("Server");
    private final JLabel labelPort = new JLabel("Port");
    private final JCheckBox inputUseSSL = new JCheckBox("use SSL");
    private final JTextField inputServer = new JTextField();
    private final JTextField inputPort = new JTextField();
    private final JLabel labelInstance = new JLabel("Instance");
    private final JTextField inputInstance = new JTextField();
    private final JLabel labelUser = new JLabel("Username");
    private final JTextField inputUsername = new JTextField();
    private final JPasswordField inputPassword = new JPasswordField();
    private final JLabel labelPassword = new JLabel("Password");
    private final JTextField inputTimeout = new JTextField();
    private final JTextField inputConnectTimeout = new JTextField();
    private final JLabel labelTimeout = new JLabel("Timeout (sec.)");
    private final JCheckBox inputConnectionActivated = new JCheckBox("Connection activated");
    private final JLabel labelConnectTimeout = new JLabel("connect timeout (sec.)");
    private final JButton linkTestConnection = new JButton("Test connection");
    private final JProgressBar progressTestConnection = new JProgressBar();

    public ConnectionSetupComponent() {
        buildLayout();
        linkTestConnection.addActionListener(event -> {
            progressTestConnection.setVisible(true);
            linkTestConnection.setEnabled(false);

            ConnectionSettings data = getData();

            new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() {
                    return CONNECTION_SERVICE.isConnectionUsable(data);
                }

                @Override
                protected void done() {
                    boolean connectionUsable = false;
                    try {
                        connectionUsable = get();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } catch (ExecutionException ignored) {
                        // treated as not usable
                    }
                    if (connectionUsable) {
                        Notifier.information("Connection tested successfully");
                    } else {
                        Notifier.warning("Connection not successfully");
                    }
                    linkTestConnection.setEnabled(true);
                    progressTestConnection.setVisible(false);
                }
            }.execute();
        });
    }

    private void buildLayout() {
        inputPassword.setEchoChar('*');
        linkTestConnection.putClientProperty("JButton.buttonType", "toolBarButton");
        progressTestConnection.setIndeterminate(true);
        progressTestConnection.setVisible(false);
        progressTestConnection.setPreferredSize(new Dimension(60, progressTestConnection.getPreferredSize().height));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(2, 2, 2, 2);
        c.anchor = GridBagConstraints.WEST;

        addCell(labelConnectionName, c, 0, 0, 1, false);
        addCell(inputConnectionName, c, 1, 0, 5, true);

        addCell(labelServer, c, 0, 1, 1, false);
        addCell(inputServer, c, 1, 1, 1, true);
        addCell(labelTimeout, c, 2, 1, 1, false);
        addCell(inputTimeout, c, 3, 1, 1, true);
        addCell(labelConnectTimeout, c, 4, 1, 1, false);
        addCell(inputConnectTimeout, c, 5, 1, 1, true);

        addCell(labelPort, c, 0, 2, 1, false);
        addCell(inputPort, c, 1, 2, 2, true);
        c.anchor = GridBagConstraints.CENTER;
        addCell(inputUseSSL, c, 3, 2, 1, false);
        c.anchor = GridBagConstraints.WEST;

        addCell(labelInstance, c, 0, 3, 1, false);
        addCell(inputInstance, c, 1, 3, 5, true);

        addCell(labelUser, c, 0, 4, 1, false);
        addCell(inputUsername, c, 1, 4, 5, true);

        addCell(labelPassword, c, 0, 5, 1, false);
        addCell(inputPassword, c, 1, 5, 5, true);

        addCell(inputConnectionActivated, c, 1, 6, 1, false);
        JPanel testConnectionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        testConnectionPanel.add(linkTestConnection);
        testConnectionPanel.add(progressTestConnection);
        addCell(testConnectionPanel, c, 2, 6, 2, false);

        // vertical spacer
        c.weighty = 1;
        addCell(new JPanel(), c, 0, 7, 1, false);
    }

    private void addCell(JComponent component, GridBagConstraints c, int x, int y, int width, boolean fillHorizontal) {
        c.gridx = x;
        c.gridy = y;
        c.gridwidth = width;
        c.fill = fillHorizontal ? GridBagConstraints.HORIZONTAL : GridBagConstraints.NONE;
        c.weightx = fillHorizontal ? 1 : 0;
        if (fillHorizontal) {
            component.setPreferredSize(new Dimension(150, component.getPreferredSize().height));
        }
        mainPanel.add(component, c);
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }

    public JTextField getInputConnectioName() {
        return inputConnectionName;
    }

    public JTextField getInputTimeout() {
        return inputTimeout;
    }

    public JTextField getInputConnectTimeout() {
        return inputConnectTimeout;
    }

    public JCheckBox getInputUseSSL() {
        return inputUseSSL;
    }

    public JTextField getInputServer() {
        return inputServer;
    }

    public JTextField getInputPort() {
        return inputPort;
    }

    public JTextField getInputInstance() {
        return inputInstance;
    }

    public JTextField getInputUsername() {
        return inputUsername;
    }

    public JPasswordField getInputPassword() {
        return inputPassword;
    }

    public JCheckBox getInputConnectionActivated() {
        return inputConnectionActivated;
    }

    public void setData( ConnectionSettings data ) {
        settings = data;
        if (settings == null || StringUtils.isBlank(settings.getConnectionName())) {
            settings.setActive(true);
            settings.setConnectionName("New connection");
            settings.setServer("127.0.0.1");
            settings.setPort(8080);
            settings.setSsl(false);
            settings.setInstance("nscalealinst1");
            settings.setUsername("admin@nscale");
            settings.setTimeout(10);
            settings.setConnectTimeout(3000);
            settings.setActive(true);
        }

        inputConnectionActivated.setSelected(settings.isActive());
        inputConnectionName.setText(settings.getConnectionName());
        inputUseSSL.setSelected(settings.isSsl());
        inputServer.setText(settings.getServer());
        inputPort.setText(String.valueOf(settings.getPort()));
        inputTimeout.setText(String.valueOf(settings.getTimeout()));
        inputConnectTimeout.setText(String.valueOf(settings.getConnectTimeout() / 1000));
        inputInstance.setText(settings.getInstance());
        inputUsername.setText(settings.getUsername());
        inputPassword.setText(settings.getPassword());
    }

    public ConnectionSettings getData() {
        settings.setActive(inputConnectionActivated.isSelected());
        settings.setConnectionName(inputConnectionName.getText());
        settings.setSsl(inputUseSSL.isSelected());
        settings.setServer(inputServer.getText());
        settings.setPort(Integer.parseInt(inputPort.getText()));
        settings.setTimeout(Integer.parseInt(inputTimeout.getText()));
        settings.setConnectTimeout(Integer.parseInt(inputConnectTimeout.getText()) * 1000);
        settings.setInstance(inputInstance.getText());
        settings.setUsername(inputUsername.getText());
        settings.setPassword(new String(inputPassword.getPassword()));
        return settings;
    }

    public boolean isModified( ConnectionSettingsState data ) {
        return true;
    }
}
