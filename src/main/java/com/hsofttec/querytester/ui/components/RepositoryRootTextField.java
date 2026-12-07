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

import com.formdev.flatlaf.FlatClientProperties;
import com.hsofttec.querytester.AppContext;
import com.hsofttec.querytester.icons.PluginIcons;
import com.hsofttec.querytester.ui.notifiers.PrepareQueryExecutionNotifier;

import javax.swing.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class RepositoryRootTextField extends JTextField implements KeyListener {
    public RepositoryRootTextField() {
        addKeyListener( this );
        JButton clearButton = new JButton(PluginIcons.CLOSE);
        clearButton.setToolTipText("Clear input");
        clearButton.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
        clearButton.setFocusable(false);
        clearButton.addActionListener(actionEvent -> {
            setText("");
            PrepareQueryExecutionNotifier notifier = AppContext.eventBus().publisher(PrepareQueryExecutionNotifier.class);
            notifier.doAction();
        });
        putClientProperty(FlatClientProperties.TEXT_FIELD_TRAILING_COMPONENT, clearButton);
    }

    @Override
    public void keyTyped( KeyEvent e ) {

    }

    @Override
    public void keyPressed( KeyEvent keyEvent ) {
        if ( keyEvent.getKeyCode( ) == KeyEvent.VK_ENTER ) {
            PrepareQueryExecutionNotifier notifier = AppContext.eventBus().publisher(PrepareQueryExecutionNotifier.class);
            notifier.doAction( );
        }
    }

    @Override
    public void keyReleased( KeyEvent e ) {

    }
}
