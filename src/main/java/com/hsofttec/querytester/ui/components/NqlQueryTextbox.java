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
import com.hsofttec.querytester.completion.NqlCompletionProvider;
import com.hsofttec.querytester.services.SettingsService;
import com.hsofttec.querytester.states.SettingsState;
import com.hsofttec.querytester.ui.AppTheme;
import com.hsofttec.querytester.ui.NqlReference;
import com.hsofttec.querytester.ui.notifiers.ExportQueryToCsvNotifier;
import com.hsofttec.querytester.ui.notifiers.PrepareQueryExecutionNotifier;
import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;
import org.fife.ui.rsyntaxtextarea.SyntaxConstants;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;

public class NqlQueryTextbox extends RSyntaxTextArea {
    private static final SettingsState SETTINGS_STATE = SettingsService.getSettings( );
    private static final String PLACEHOLDER = "... type your query and press Ctrl-Enter to execute, dude!";
    private static final String EXECUTE_QUERY_ACTION_KEY = "nql.executeQuery";
    private static final String SHOW_NQL_REFERENCE_ACTION_KEY = "nql.showReference";

    // false while the super constructor calls updateUI()
    private boolean initialized;

    public NqlQueryTextbox( QueryTab owner ) {
        setSyntaxEditingStyle(SyntaxConstants.SYNTAX_STYLE_SQL);
        setBorder( BorderFactory.createEmptyBorder( ) );
        AppTheme.applyEditorTheme(this);
        setFont( new Font( SETTINGS_STATE.getFontFace( ), Font.PLAIN, SETTINGS_STATE.getFontSize( ) ) );
        initialized = true;
        Dimension preferredSize = getPreferredSize( );
        preferredSize.height = 200;
        setMaximumSize( preferredSize );

        new NqlCompletionProvider().install(this);

        getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, InputEvent.CTRL_DOWN_MASK), EXECUTE_QUERY_ACTION_KEY);
        getActionMap().put(EXECUTE_QUERY_ACTION_KEY, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent actionEvent) {
                PrepareQueryExecutionNotifier notifier = AppContext.eventBus().publisher(PrepareQueryExecutionNotifier.class);
                notifier.doAction( );
            }
        });

        getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0), SHOW_NQL_REFERENCE_ACTION_KEY);
        getActionMap().put(SHOW_NQL_REFERENCE_ACTION_KEY, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent actionEvent) {
                NqlReference.open();
            }
        });
    }

    public void fontSettingsChanged( ) {
        setFont( new Font( SETTINGS_STATE.getFontFace( ), Font.PLAIN, SETTINGS_STATE.getFontSize( ) ) );
    }

    /**
     * default editor menu plus the csv export of the complete query result
     */
    @Override
    protected JPopupMenu createPopupMenu() {
        JPopupMenu popupMenu = super.createPopupMenu();
        popupMenu.addSeparator();
        JMenuItem exportMenuItem = new JMenuItem("Export result to CSV...");
        exportMenuItem.addActionListener(actionEvent -> {
            ExportQueryToCsvNotifier notifier = AppContext.eventBus().publisher(ExportQueryToCsvNotifier.class);
            notifier.doAction();
        });
        popupMenu.add(exportMenuItem);
        return popupMenu;
    }

    /**
     * re-apply the editor color scheme after a light/dark switch
     */
    @Override
    public void updateUI() {
        super.updateUI();
        if (initialized) {
            AppTheme.applyEditorTheme(this);
            fontSettingsChanged();
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (getDocument().getLength() == 0) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Color placeholderColor = UIManager.getColor("TextField.placeholderForeground");
            g2.setColor(placeholderColor != null ? placeholderColor : Color.GRAY);
            g2.setFont(getFont());
            Insets insets = getInsets();
            g2.drawString(PLACEHOLDER, insets.left + 2, insets.top + g2.getFontMetrics().getAscent());
            g2.dispose();
        }
    }
}
