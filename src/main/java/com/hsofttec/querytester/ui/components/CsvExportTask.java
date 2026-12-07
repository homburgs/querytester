/*
 * The MIT License (MIT)
 *
 * Copyright © 2026 Sven Homburg, <homburgs@gmail.com>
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

import com.hsofttec.querytester.models.NscaleQueryInformation;
import com.hsofttec.querytester.services.CsvExportService;
import com.hsofttec.querytester.ui.Notifier;
import com.hsofttec.querytester.ui.dialog.ProgressDialog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.ExecutionException;

/**
 * asks for the target file and exports the complete query result in the background
 */
public class CsvExportTask {
    private static final Logger LOG = LoggerFactory.getLogger(CsvExportTask.class);

    private final Component parent;
    private final NscaleQueryInformation queryInformation;

    public CsvExportTask(Component parent, NscaleQueryInformation queryInformation) {
        this.parent = parent;
        this.queryInformation = queryInformation;
    }

    public void start() {
        Path file = chooseFile();
        if (file == null) {
            return;
        }

        JDialog progressDialog = ProgressDialog.create(parent, "Exporting query result", "Export query result to " + file.getFileName() + " ...");
        SwingWorker<Integer, Void> worker = new SwingWorker<>() {
            @Override
            protected Integer doInBackground() throws Exception {
                try {
                    int rows = new CsvExportService().export(queryInformation, file, this::isCancelled);
                    if (isCancelled()) {
                        Files.deleteIfExists(file);
                    }
                    return rows;
                } catch (Exception e) {
                    Files.deleteIfExists(file);
                    throw e;
                }
            }

            @Override
            protected void done() {
                progressDialog.dispose();
                if (isCancelled()) {
                    Notifier.information("csv export cancelled");
                    return;
                }
                try {
                    Notifier.information(String.format("%d rows exported to %s", get(), file));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    // query errors are already reported by the QueryService
                    if (!(e.getCause() instanceof CsvExportService.QueryFailedException)) {
                        LOG.error("csv export failed", e.getCause());
                        Notifier.error(String.format("csv export failed: %s", e.getCause().getMessage()));
                    }
                }
            }
        };

        JButton btnCancel = new JButton("Cancel");
        btnCancel.addActionListener(actionEvent -> {
            worker.cancel(true);
            progressDialog.dispose();
        });
        progressDialog.getContentPane().add(btnCancel, BorderLayout.SOUTH);
        progressDialog.pack();
        progressDialog.setLocationRelativeTo(parent);

        worker.execute();
        // modal: blocks until the worker is done or cancelled
        progressDialog.setVisible(true);
    }

    /**
     * @return selected file with ".csv" extension, null if cancelled or overwrite declined
     */
    private Path chooseFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export query result to CSV");
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV files (*.csv)", "csv"));
        fileChooser.setSelectedFile(new File("query.csv"));
        if (fileChooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return null;
        }

        File file = fileChooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getParentFile(), file.getName() + ".csv");
        }
        if (file.exists()) {
            int answer = JOptionPane.showConfirmDialog(parent, String.format("%s already exists. Overwrite?", file.getName()),
                    "Export query result to CSV", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (answer != JOptionPane.YES_OPTION) {
                return null;
            }
        }
        return file.toPath();
    }
}
