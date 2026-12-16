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

package com.hsofttec.intellij.querytester.ui.components;

import com.hsofttec.intellij.querytester.models.NscaleQueryInformation;
import com.hsofttec.intellij.querytester.services.CsvExportService;
import com.hsofttec.intellij.querytester.services.QueryService;
import com.hsofttec.intellij.querytester.ui.Notifier;
import com.intellij.openapi.fileChooser.FileChooserFactory;
import com.intellij.openapi.fileChooser.FileSaverDescriptor;
import com.intellij.openapi.progress.ProgressIndicator;
import com.intellij.openapi.progress.Task;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFileWrapper;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * asks for the target file and exports the complete query result in the background
 */
public class CsvExportTask {
    private static final Logger LOG = LoggerFactory.getLogger(CsvExportTask.class);
    private static final String TITLE = "Export Query Result to CSV";

    private final Project project;
    private final NscaleQueryInformation queryInformation;

    public CsvExportTask(Project project, NscaleQueryInformation queryInformation) {
        this.project = project;
        this.queryInformation = queryInformation;
    }

    public void start() {
        Path file = chooseFile();
        if (file == null) {
            return;
        }

        new Task.Backgroundable(project, "Exporting query result", true) {
            private int rows;

            @Override
            public void run(@NotNull ProgressIndicator indicator) {
                indicator.setText("Export query result to " + file.getFileName() + " ...");
                try {
                    rows = new CsvExportService(project.getService(QueryService.class)).export(queryInformation, file, indicator);
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                } catch (CsvExportService.QueryFailedException e) {
                    throw new QueryFailedRuntimeException(e);
                }
            }

            @Override
            public void onSuccess() {
                Notifier.information(String.format("%d rows exported to %s", rows, file));
            }

            @Override
            public void onCancel() {
                deleteFile(file);
                Notifier.information("csv export cancelled");
            }

            @Override
            public void onThrowable(@NotNull Throwable error) {
                deleteFile(file);
                // query errors are already reported by the QueryService
                if (!(error instanceof QueryFailedRuntimeException)) {
                    LOG.error("csv export failed", error);
                    Notifier.error(String.format("csv export failed: %s", error.getMessage()));
                }
            }
        }.queue();
    }

    /**
     * @return selected file, null if cancelled; overwrite confirmation and ".csv" extension are handled by the dialog
     */
    private Path chooseFile() {
        FileSaverDescriptor descriptor = new FileSaverDescriptor(TITLE, "Choose the target file", "csv");
        VirtualFileWrapper wrapper = FileChooserFactory.getInstance().createSaveFileDialog(descriptor, project).save("query.csv");
        return wrapper == null ? null : wrapper.getFile().toPath();
    }

    private static void deleteFile(Path file) {
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            LOG.warn("could not delete {}", file, e);
        }
    }

    /**
     * transports {@link CsvExportService.QueryFailedException} out of {@link Task.Backgroundable#run}
     */
    private static class QueryFailedRuntimeException extends RuntimeException {
        QueryFailedRuntimeException(Throwable cause) {
            super(cause);
        }
    }
}
