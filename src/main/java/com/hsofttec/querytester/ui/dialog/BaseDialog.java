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

package com.hsofttec.querytester.ui.dialog;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;

/**
 * Small replacement for IntelliJ's {@code DialogWrapper}: modal dialog with OK/Cancel buttons,
 * a center panel supplied by {@link #createCenterPanel()} and validation via {@link #doValidate()}.
 */
public abstract class BaseDialog extends JDialog {
    private final JButton okButton = new JButton("OK");
    private final JButton cancelButton = new JButton("Cancel");
    private final JLabel validationLabel = new JLabel(" ");
    private boolean okPressed;

    protected BaseDialog() {
        super(KeyboardFocusManager.getCurrentKeyboardFocusManager().getActiveWindow(), ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    /**
     * build the dialog content, must be called by subclasses at the end of their constructor
     */
    protected void init() {
        JPanel content = new JPanel(new BorderLayout(0, 8));
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JComponent center = createCenterPanel();
        if (center != null) {
            content.add(center, BorderLayout.CENTER);
        }

        validationLabel.setForeground(UIManager.getColor("Component.error.focusedBorderColor"));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        buttons.add(okButton);
        buttons.add(cancelButton);
        JPanel south = new JPanel(new BorderLayout());
        south.add(validationLabel, BorderLayout.CENTER);
        south.add(buttons, BorderLayout.EAST);
        content.add(south, BorderLayout.SOUTH);
        setContentPane(content);

        okButton.addActionListener(e -> doOKAction());
        cancelButton.addActionListener(e -> doCancelAction());
        getRootPane().setDefaultButton(okButton);
        getRootPane().registerKeyboardAction(e -> doCancelAction(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pack();
        setLocationRelativeTo(getOwner());
    }

    protected abstract JComponent createCenterPanel();

    /**
     * @return null if the input is valid, otherwise the validation problem
     */
    protected ValidationInfo doValidate() {
        return null;
    }

    protected void doOKAction() {
        ValidationInfo info = doValidate();
        if (info != null) {
            validationLabel.setText(info.message());
            if (info.component() != null) {
                info.component().putClientProperty("JComponent.outline", "error");
                info.component().requestFocusInWindow();
            }
            return;
        }
        okPressed = true;
        dispose();
    }

    protected void doCancelAction() {
        okPressed = false;
        dispose();
    }

    public void setOKButtonText(String text) {
        okButton.setText(text);
    }

    /**
     * show the modal dialog
     *
     * @return true if the dialog was closed with OK
     */
    public boolean showAndGet() {
        setVisible(true);
        return okPressed;
    }
}
