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

import com.hsofttec.querytester.ui.QueryTester;
import lombok.Getter;

import javax.swing.*;
import java.awt.*;

public class QueryOptionsTabbedPane extends JTabbedPane {
    private final QueryTester queryTester;
    private final QueryTab owner;

    @Getter
    private RepositoryRootTextField inputRepositoryRoot;

    @Getter
    private JCheckBox inputAggregate;

    @Getter
    private JCheckBox inputPrincipalsAggregate;

    @Getter
    private JCheckBox inputVersion;

    @Getter
    private MasterdataScopeSelect inputMasterdataScope;

    public QueryOptionsTabbedPane( QueryTab owner ) {
        this.queryTester = owner.getQueryTester();
        this.owner = owner;
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        addTab("Repository", createRepositoryPanel());
        addTab("Masterdata", createMasterdataPanel());
        addTab("Principals", createPrincipalPanel());
        setBorder(BorderFactory.createEtchedBorder());
    }

    /**
     * create panel for all repository query options
     *
     * @return repository options panel
     */
    private JPanel createRepositoryPanel() {
        JPanel repositoryPanel = new JPanel(new GridBagLayout());
        inputRepositoryRoot = new RepositoryRootTextField();
        repositoryPanel.add(new JLabel("Root resource"), cell(0, 0));
        repositoryPanel.add(inputRepositoryRoot, cell(1, 0));

        inputAggregate = new JCheckBox("Aggregate");
        repositoryPanel.add(inputAggregate, cell(1, 1));

        inputVersion = new JCheckBox("Version");
        repositoryPanel.add(inputVersion, cell(1, 2));
        addFiller(repositoryPanel, 3);

        return repositoryPanel;
    }

    /**
     * create panel for all masterdata query options
     *
     * @return masterdata options panel
     */
    private JPanel createMasterdataPanel() {
        JPanel masterdataPanel = new JPanel(new GridBagLayout());

        inputMasterdataScope = new MasterdataScopeSelect();
        masterdataPanel.add(new JLabel("Scope"), cell(0, 0));
        masterdataPanel.add(inputMasterdataScope, cell(1, 0));
        addFiller(masterdataPanel, 1);

        return masterdataPanel;
    }

    /**
     * create panel for all principals query options
     *
     * @return principals options panel
     */
    private JPanel createPrincipalPanel() {
        JPanel principalPanel = new JPanel(new GridBagLayout());

        inputPrincipalsAggregate = new JCheckBox("Aggregate");
        principalPanel.add(inputPrincipalsAggregate, cell(1, 1));
        addFiller(principalPanel, 2);

        return principalPanel;
    }

    /**
     * grid cell: column 0 = label (left aligned), column 1 = growing input
     */
    private static GridBagConstraints cell(int column, int row) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = column;
        gbc.gridy = row;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = column == 1 ? GridBagConstraints.HORIZONTAL : GridBagConstraints.NONE;
        gbc.weightx = column == 1 ? 1 : 0;
        gbc.insets = new Insets(row == 0 ? 0 : 5, column == 0 ? 5 : 6, 0, 0);
        return gbc;
    }

    /**
     * empty component below the last row, keeps the rows at the top of the panel
     */
    private static void addFiller(JPanel panel, int row) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        panel.add(Box.createGlue(), gbc);
    }

    @Override
    public void setEnabled( boolean enabled ) {
        super.setEnabled(enabled);
        inputRepositoryRoot.setEnabled(enabled);
        inputAggregate.setEnabled(enabled);
        inputPrincipalsAggregate.setEnabled(enabled);
        inputMasterdataScope.setEnabled(enabled);
        inputVersion.setEnabled(enabled);
    }
}
