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

package com.hsofttec.intellij.querytester.renderer;

import com.hsofttec.intellij.querytester.QueryTesterConstants;
import com.hsofttec.intellij.querytester.utils.ValueFormatter;
import com.intellij.icons.AllIcons;
import org.apache.commons.beanutils.DynaBean;
import org.apache.commons.beanutils.DynaProperty;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

public class DynaPropertyTableCellRenderer extends DefaultTableCellRenderer {
    @Override
    public Component getTableCellRendererComponent( JTable table,
                                                    Object value,
                                                    boolean isSelected,
                                                    boolean hasFocus,
                                                    int row,
                                                    int column ) {

        Icon lockIcon = null;

        if (value instanceof DynaBean dynaBean) {
            DynaProperty dynaProperty = dynaBean.getDynaClass().getDynaProperties()[table.convertColumnIndexToModel(column)];
            String name = dynaProperty.getName();

            if (QueryTesterConstants.DBEAN_PROPERTY_NAME_LOCKED.equals(name)) {
                if (Boolean.TRUE.equals(dynaBean.get(name))) {
                    lockIcon = AllIcons.Nodes.Locked;
                }
                value = "";
            } else {
                value = ValueFormatter.format(dynaBean.get(name));
            }
        }

        Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        setIcon(lockIcon);
        setHorizontalAlignment(lockIcon != null ? CENTER : LEADING);
        return component;
    }

}
