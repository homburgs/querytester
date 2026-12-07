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

package com.hsofttec.querytester;

import com.formdev.flatlaf.extras.FlatSVGUtils;
import com.hsofttec.querytester.services.ConnectionSettingsService;
import com.hsofttec.querytester.services.SettingsService;
import com.hsofttec.querytester.services.WindowStateService;
import com.hsofttec.querytester.states.WindowState;
import com.hsofttec.querytester.ui.AppTheme;
import com.hsofttec.querytester.ui.Notifier;
import com.hsofttec.querytester.ui.QueryTester;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Standalone entry point: creates the main window hosting the {@link QueryTester} panel.
 */
public class QueryTesterApp {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(QueryTesterApp::createAndShow);
    }

    private static void createAndShow() {
        AppTheme.setup();

        JLabel statusBar = new JLabel(buildInfo());
        statusBar.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        Notifier.setStatusBar(statusBar);

        JFrame frame = new JFrame("nscale Query Tester");
        frame.setIconImages(FlatSVGUtils.createWindowIconImages("/icons/appIcon.svg"));
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.getContentPane().add(new QueryTester(), BorderLayout.CENTER);
        frame.getContentPane().add(statusBar, BorderLayout.SOUTH);
        restoreBounds(frame);
        // lay out the complete window (incl. restored splitter positions) before it becomes visible
        frame.addNotify();
        frame.validate();
        trackBounds(frame);
        frame.setVisible(true);

        Runtime.getRuntime().addShutdownHook(new Thread(QueryTesterApp::saveState));
    }

    private static void saveState() {
        SettingsService.save();
        ConnectionSettingsService.getSettings().save();
        WindowStateService.save();
    }

    /**
     * restore the last window bounds, fall back to a centered default size if unknown or no longer on any screen
     */
    private static void restoreBounds(JFrame frame) {
        WindowState state = WindowStateService.getState();
        Rectangle bounds = new Rectangle(state.getX(), state.getY(), state.getWidth(), state.getHeight());
        if (!bounds.isEmpty() && isOnScreen(bounds)) {
            frame.setBounds(bounds);
        } else {
            frame.setSize(1280, 800);
            frame.setLocationRelativeTo(null);
        }
        if (state.isMaximized()) {
            frame.setExtendedState(Frame.MAXIMIZED_BOTH);
        }
    }

    /**
     * remember the normal (non-maximized) bounds and the maximized flag whenever the window changes
     */
    private static void trackBounds(JFrame frame) {
        frame.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                storeBounds(frame);
            }

            @Override
            public void componentMoved(ComponentEvent event) {
                storeBounds(frame);
            }
        });
        frame.addWindowStateListener(event -> storeBounds(frame));
    }

    private static void storeBounds(JFrame frame) {
        WindowState state = WindowStateService.getState();
        boolean maximized = (frame.getExtendedState() & Frame.MAXIMIZED_BOTH) == Frame.MAXIMIZED_BOTH;
        state.setMaximized(maximized);
        if (!maximized && (frame.getExtendedState() & Frame.ICONIFIED) == 0) {
            Rectangle bounds = frame.getBounds();
            state.setX(bounds.x);
            state.setY(bounds.y);
            state.setWidth(bounds.width);
            state.setHeight(bounds.height);
        }
    }

    private static boolean isOnScreen(Rectangle bounds) {
        for (GraphicsDevice device : GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices()) {
            if (device.getDefaultConfiguration().getBounds().intersects(bounds)) {
                return true;
            }
        }
        return false;
    }

    private static String buildInfo() {
        try (InputStream in = QueryTesterApp.class.getResourceAsStream("/querytester-build.properties")) {
            if (in == null) {
                return " ";
            }
            Properties props = new Properties();
            props.load(in);
            return String.format("QueryTester %s (built %s)", props.getProperty("version"), props.getProperty("buildDate"));
        } catch (IOException e) {
            return " ";
        }
    }
}
