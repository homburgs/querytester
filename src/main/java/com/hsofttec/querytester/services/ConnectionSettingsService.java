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

package com.hsofttec.querytester.services;

import com.hsofttec.querytester.states.ConnectionSettings;
import com.hsofttec.querytester.states.ConnectionSettingsState;
import com.hsofttec.querytester.utils.JsonStore;

import java.util.stream.Collectors;

public class ConnectionSettingsService {
    private static final String FILE_NAME = "querytester-connections.json";
    private static final ConnectionSettingsService INSTANCE = new ConnectionSettingsService();

    public ConnectionSettingsState connectionSettingsState = JsonStore.load(FILE_NAME, ConnectionSettingsState.class, ConnectionSettingsState::new);

    private ConnectionSettingsService() {
        // rewrite immediately so that passwords from older plain text files are encrypted on disk
        if (!connectionSettingsState.connectionSettings.isEmpty()) {
            save();
        }
    }

    public static ConnectionSettingsService getSettings() {
        return INSTANCE;
    }

    public ConnectionSettingsState getState() {
        return connectionSettingsState;
    }

    public void save() {
        JsonStore.save(FILE_NAME, connectionSettingsState);
    }

    public void removeConnection( String connectionId ) {
        connectionSettingsState.connectionSettings = connectionSettingsState.connectionSettings
                .stream( )
                .filter( connectionConfiguration -> !connectionConfiguration.getId( ).equals( connectionId ) )
                .collect( Collectors.toList( ) );
    }

    public void updateConnection( ConnectionSettings connectionSettings ) {
        for ( ConnectionSettings configuration : this.connectionSettingsState.connectionSettings ) {
            if ( configuration.getId( ).equals( connectionSettings.getId( ) ) ) {
                configuration.setConnectionName( connectionSettings.getConnectionName( ) );
                configuration.setServer( connectionSettings.getServer( ) );
                configuration.setPort( connectionSettings.getPort( ) );
                configuration.setSsl( connectionSettings.isSsl( ) );
                configuration.setInstance( connectionSettings.getInstance( ) );
                configuration.setUsername( connectionSettings.getUsername( ) );
                configuration.setPassword( connectionSettings.getPassword( ) );
                return;
            }
        }
    }
}
