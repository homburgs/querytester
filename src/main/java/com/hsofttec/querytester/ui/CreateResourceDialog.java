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

package com.hsofttec.querytester.ui;

import com.ceyoniq.nscale.al.core.common.ObjectclassName;
import com.hsofttec.querytester.models.BaseResource;
import com.hsofttec.querytester.models.ResourceDialogModel;
import com.hsofttec.querytester.services.ConnectionService;
import com.hsofttec.querytester.services.PermissionService;
import com.hsofttec.querytester.ui.components.CreateResourceComponent;
import com.hsofttec.querytester.ui.dialog.BaseDialog;
import com.hsofttec.querytester.ui.dialog.ValidationInfo;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class CreateResourceDialog extends BaseDialog {
    private static final ConnectionService CONNECTION_SERVICE = ConnectionService.getInstance( );
    private final CreationMode creationMode;
    private BaseResource parentFolder;
    private CreateResourceComponent dlgComponent = null;

    public CreateResourceDialog(CreationMode creationMode) {
        super();
        this.creationMode = creationMode;
        init( );
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent windowEvent) {
                getPreferredFocusedComponent().requestFocusInWindow();
            }
        });
    }

    @Override
    @Nullable
    protected JComponent createCenterPanel( ) {
        dlgComponent = new CreateResourceComponent( );
        dlgComponent.getButtonBrowseContent().addActionListener(actionEvent -> chooseContentFile());
        return dlgComponent.getMainPanel( );
    }

    private JComponent getPreferredFocusedComponent() {
        return creationMode == CreationMode.DOCUMENT ? dlgComponent.getInputContent() : dlgComponent.getInputDisplayname();
    }

    private void chooseContentFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        String current = dlgComponent.getInputContent().getText();
        if (StringUtils.isNotBlank(current)) {
            fileChooser.setSelectedFile(new File(current));
        }
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            dlgComponent.getInputContent().setText(fileChooser.getSelectedFile().getAbsolutePath());
        }
    }

    @Override
    @Nullable
    protected ValidationInfo doValidate( ) {
        if ( creationMode == CreationMode.DOCUMENT ) {
            String fileName = dlgComponent.getInputContent( ).getText( );
            if ( StringUtils.isBlank( fileName ) ) {
                return new ValidationInfo("File is mandatory", dlgComponent.getInputContent());
            }
            if (!Files.isRegularFile(Paths.get(fileName))) {
                return new ValidationInfo("File does not exist", dlgComponent.getInputContent());
            }
        }

        if (StringUtils.isBlank(dlgComponent.getInputDisplayname().getText())) {
            return new ValidationInfo("DisplayName is mandatory", dlgComponent.getInputDisplayname());
        }

        JComboBox<ObjectclassName> inputObjectclass = dlgComponent.getInputObjectclass();
        if (inputObjectclass.getItemCount() == 0) {
            return new ValidationInfo("No objectclass allowed for this folder", inputObjectclass);
        }
        if (inputObjectclass.getSelectedItem() == null) {
            return new ValidationInfo("No objectclass selected", inputObjectclass);
        }

        return null;
    }

    public ResourceDialogModel getData( ) {
        ResourceDialogModel resourceDialogModel = new ResourceDialogModel( );
        resourceDialogModel.setCreationMode( creationMode );
        resourceDialogModel.setParentResource( parentFolder );
        resourceDialogModel.setDisplayname( dlgComponent.getInputDisplayname( ).getText( ) );
        resourceDialogModel.setObjectclassName( ( ObjectclassName ) dlgComponent.getInputObjectclass( ).getSelectedItem( ) );
        if ( creationMode == CreationMode.DOCUMENT ) {
            resourceDialogModel.setSelectedFileName( dlgComponent.getInputContent( ).getText( ) );
        }
        return resourceDialogModel;
    }

    public void setData( BaseResource parentFolder ) {
        List<ObjectclassName> possibleObjectclasses = new ArrayList<>( );
        String titlePatten = "";

        this.parentFolder = parentFolder;

        switch ( creationMode ) {
            case DOCUMENT:
                titlePatten = "Create document in %s";
                if (PermissionService.canCreateDocumentIn(parentFolder.getObjectclass())) {
                    possibleObjectclasses = CONNECTION_SERVICE.getPossibleObjectclassesForDocumentCreation(parentFolder).stream()
                            .filter(PermissionService::canWriteDocument)
                            .collect(Collectors.toList());
                }
                break;
            case LINK:
                titlePatten = "Create link in %s";
                break;
            case FOLDER:
                titlePatten = "Create folder in %s";
                possibleObjectclasses = CONNECTION_SERVICE.getPossibleObjectclassesForFolderCreation( parentFolder );
                break;
        }
        setTitle( String.format( titlePatten, parentFolder.getDisplayname( ) ) );

        dlgComponent.getInputObjectclass().setModel(new DefaultComboBoxModel<>(possibleObjectclasses.toArray(new ObjectclassName[0])));
        dlgComponent.getInputObjectclass().setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                String text = value == null ? "" : ((ObjectclassName) value).getName();
                return super.getListCellRendererComponent(list, text, index, isSelected, cellHasFocus);
            }
        });

        dlgComponent.getInputParentFolder( ).setText( parentFolder.getDisplayname( ) );

        if ( creationMode == CreationMode.DOCUMENT ) {
            dlgComponent.getLabelContent( ).setVisible( true );
            dlgComponent.getInputContentPanel().setVisible(true);
        }

        // size to the content, twice as wide as needed
        pack();
        setSize(getWidth() * 2, getHeight());
        setLocationRelativeTo(getOwner());
    }

    public enum CreationMode {
        FOLDER,
        DOCUMENT,
        LINK
    }
}
