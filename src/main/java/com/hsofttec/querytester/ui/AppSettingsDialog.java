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

package com.hsofttec.querytester.ui;

import com.hsofttec.querytester.AppContext;
import com.hsofttec.querytester.services.SettingsService;
import com.hsofttec.querytester.states.SettingsState;
import com.hsofttec.querytester.ui.components.AppSettingsComponent;
import com.hsofttec.querytester.ui.dialog.BaseDialog;
import com.hsofttec.querytester.ui.notifiers.FontSettingsChangedNotifier;

import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class AppSettingsDialog extends BaseDialog {
    private AppSettingsComponent appSettingsComponent;

    public AppSettingsDialog() {
        setTitle("QueryTester Settings");
        init();
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                appSettingsComponent.getPreferredFocusedComponent().requestFocusInWindow();
            }
        });
    }

    @Override
    protected JComponent createCenterPanel() {
        appSettingsComponent = new AppSettingsComponent();
        reset();
        return appSettingsComponent.getPanel( );
    }

    @Override
    protected void doOKAction() {
        if (isModified()) {
            apply();
        }
        super.doOKAction();
    }

    private boolean isModified() {
        SettingsState settings = SettingsService.getSettings( );
        boolean modified = appSettingsComponent.getShowIdColumnValue( ) != settings.isShowIdColumn( );
        modified |= appSettingsComponent.getShowKeyColumnValue() != settings.isShowKeyColumn();
        modified |= appSettingsComponent.getDisplayLockIcon() != settings.isDisplayLockItem();
        modified |= appSettingsComponent.getFixedColumnsValue() != settings.isFixedColumns();
        modified |= appSettingsComponent.getMaxHistorySizeValue( ) != settings.getMaxHistorySize( );
        modified |= appSettingsComponent.getMaxResultSizeValue( ) != settings.getMaxResultSize( );
        modified |= appSettingsComponent.getFontSizeValue( ) != settings.getFontSize( );
        modified |= !appSettingsComponent.getFontFaceValue().equals(settings.getFontFace());
        modified |= !appSettingsComponent.getFieldSeparator().equals(settings.getFieldSeparator());
        modified |= appSettingsComponent.getDarkModeValue() != settings.isDarkMode();
        return modified;
    }

    private void apply() {
        SettingsState settings = SettingsService.getSettings( );
        settings.setShowIdColumn( appSettingsComponent.getShowIdColumnValue( ) );
        settings.setShowKeyColumn(appSettingsComponent.getShowKeyColumnValue());
        settings.setDisplayLockItem(appSettingsComponent.getDisplayLockIcon());
        settings.setFixedColumns(appSettingsComponent.getFixedColumnsValue());
        settings.setMaxHistorySize( appSettingsComponent.getMaxHistorySizeValue( ) );
        settings.setMaxResultSize( appSettingsComponent.getMaxResultSizeValue( ) );
        settings.setFontFace( appSettingsComponent.getFontFaceValue( ) );
        settings.setFontSize(appSettingsComponent.getFontSizeValue());
        settings.setFieldSeparator(appSettingsComponent.getFieldSeparator());
        SettingsService.save();
        FontSettingsChangedNotifier notifier = AppContext.eventBus().publisher(FontSettingsChangedNotifier.class);
        notifier.doAction( );
        AppTheme.switchTo(appSettingsComponent.getDarkModeValue());
    }

    private void reset() {
        SettingsState settings = SettingsService.getSettings( );
        appSettingsComponent.setShowIdColumnValue( settings.isShowIdColumn( ) );
        appSettingsComponent.setShowKeyColumnValue( settings.isShowKeyColumn( ) );
        appSettingsComponent.setDisplayLockIcon(settings.isDisplayLockItem());
        appSettingsComponent.setFixedColumnsValue(settings.isFixedColumns());
        appSettingsComponent.setMaxHistorySizeValue(settings.getMaxHistorySize());
        appSettingsComponent.setMaxResultSizeValue( settings.getMaxResultSize( ) );
        appSettingsComponent.setFontSizeValue( settings.getFontSize( ) );
        appSettingsComponent.setFontFaceValue(settings.getFontFace());
        appSettingsComponent.setFieldSeparator(settings.getFieldSeparator());
        appSettingsComponent.setDarkModeValue(settings.isDarkMode());
    }
}
