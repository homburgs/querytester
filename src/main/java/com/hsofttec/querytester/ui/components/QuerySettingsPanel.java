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

import com.hsofttec.querytester.ui.QueryTester;
import lombok.Getter;

import javax.swing.*;
import java.awt.*;

public class QuerySettingsPanel extends JPanel {
    private final QueryTester queryTester;
    private final QueryTab owner;

    @Getter
    private ConnectionSelect inputSelectedConnection;

    @Getter
    private JComboBox<String> inputHistory;

    @Getter
    private ReconnectIcon iconReconnect;

    @Getter
    private DocumentAreaSelect inputDocumentArea;

    public QuerySettingsPanel( QueryTab owner ) {
        this.owner = owner;
        this.queryTester = owner.getQueryTester( );

        int formRow;
        int[] formColNums = {0, 1, 2};

        setLayout(new GridBagLayout());
        setBorder( BorderFactory.createEtchedBorder( ) );

        formRow = 0;
        inputSelectedConnection = new ConnectionSelect( owner );
        iconReconnect = new ReconnectIcon( inputSelectedConnection );

        add(new JLabel("Connection"), cell(formColNums[0], formRow, 1));
        add(inputSelectedConnection, cell(formColNums[1], formRow, 1));
        add(iconReconnect, cell(formColNums[2], formRow, 1));

        formRow++;
        inputDocumentArea = new DocumentAreaSelect( owner );
        add(new JLabel("Document area"), cell(formColNums[0], formRow, 1));
        add(inputDocumentArea, cell(formColNums[1], formRow, 2));

        formRow++;
        inputHistory = new HistorySelect( owner );
        inputHistory.setPrototypeDisplayValue( "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX" );
        add(new JLabel("History"), cell(formColNums[0], formRow, 1));
        add(inputHistory, cell(formColNums[1], formRow, 2));
    }

    /**
     * grid cell: column 0 = label (left aligned), column 1 = growing input, column 2 = icon
     */
    private static GridBagConstraints cell(int column, int row, int width) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = column;
        gbc.gridy = row;
        gbc.gridwidth = width;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = column == 1 ? GridBagConstraints.HORIZONTAL : GridBagConstraints.NONE;
        gbc.weightx = column == 1 ? 1 : 0;
        gbc.insets = new Insets(row == 0 ? 0 : 5, column == 0 ? 5 : 6, 0, column + width == 3 ? 5 : 0);
        return gbc;
    }


    @Override
    public void setEnabled( boolean enabled ) {
        super.setEnabled( enabled );
        getIconReconnect( ).setEnabled( enabled );
        getInputHistory( ).setEnabled( enabled );
        getInputDocumentArea( ).setEnabled( enabled );
        getInputSelectedConnection( ).setEnabled( enabled );
    }
}
