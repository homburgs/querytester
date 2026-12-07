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

import com.ceyoniq.nscale.al.core.common.ObjectclassName;
import lombok.Getter;

import javax.swing.*;
import java.awt.*;

@Getter
public class CreateResourceComponent {
    private final JComboBox<ObjectclassName> inputObjectclass = new JComboBox<>();
    private final JTextField inputDisplayname = new JTextField();
    private final JTextField inputParentFolder = new JTextField();
    private final JPanel mainPanel = new JPanel(new GridBagLayout());
    private final JLabel labelObjectclass = new JLabel("Objectclass");
    private final JLabel labelDisplayname = new JLabel("Displayname");
    private final JLabel labelParentFolder = new JLabel("Parentfolder");
    private final JLabel labelContent = new JLabel("File");
    private final JTextField inputContent = new JTextField();
    private final JButton buttonBrowseContent = new JButton("...");
    /**
     * file text field and browse button, shown only on document creation
     */
    private final JPanel inputContentPanel = new JPanel(new BorderLayout(4, 0));

    public CreateResourceComponent() {
        inputParentFolder.setEditable(false);
        labelDisplayname.setLabelFor(inputDisplayname);
        labelObjectclass.setLabelFor(inputObjectclass);
        labelParentFolder.setLabelFor(inputParentFolder);
        labelContent.setLabelFor(inputContent);

        inputContentPanel.add(inputContent, BorderLayout.CENTER);
        inputContentPanel.add(buttonBrowseContent, BorderLayout.EAST);
        labelContent.setVisible(false);
        inputContentPanel.setVisible(false);

        addRow(0, labelContent, inputContentPanel);
        addRow(1, labelDisplayname, inputDisplayname);
        addRow(2, labelObjectclass, inputObjectclass);
        addRow(3, labelParentFolder, inputParentFolder);

        // vertical spacer
        GridBagConstraints spacer = new GridBagConstraints();
        spacer.gridx = 1;
        spacer.gridy = 4;
        spacer.weighty = 1.0;
        spacer.fill = GridBagConstraints.VERTICAL;
        mainPanel.add(Box.createVerticalGlue(), spacer);
    }

    private void addRow(int row, JLabel label, JComponent input) {
        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row;
        labelConstraints.anchor = GridBagConstraints.WEST;
        labelConstraints.insets = new Insets(0, 0, 6, 8);
        mainPanel.add(label, labelConstraints);

        GridBagConstraints inputConstraints = new GridBagConstraints();
        inputConstraints.gridx = 1;
        inputConstraints.gridy = row;
        inputConstraints.weightx = 1.0;
        inputConstraints.fill = GridBagConstraints.HORIZONTAL;
        inputConstraints.insets = new Insets(0, 0, 6, 0);
        input.setPreferredSize(new Dimension(150, input.getPreferredSize().height));
        mainPanel.add(input, inputConstraints);
    }
}
