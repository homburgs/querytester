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

package com.hsofttec.intellij.querytester.services;

import com.hsofttec.intellij.querytester.QueryTesterConstants;
import com.hsofttec.intellij.querytester.models.NscaleQueryInformation;
import com.hsofttec.intellij.querytester.models.NscaleResult;
import com.hsofttec.intellij.querytester.states.SettingsState;
import com.hsofttec.intellij.querytester.utils.ValueFormatter;
import com.intellij.openapi.progress.ProgressIndicator;
import org.apache.commons.beanutils.DynaBean;
import org.apache.commons.lang3.StringUtils;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * writes the complete result of a query (all pages) into a csv file
 */
public class CsvExportService {
    private static final String LINE_SEPARATOR = "\r\n";
    private static final char BOM = 0xFEFF;
    private static final List<String> EXCLUDED_COLUMNS = List.of(
            QueryTesterConstants.DBEAN_PROPERTY_NAME_LINENO,
            QueryTesterConstants.DBEAN_PROPERTY_NAME_LOCKED);

    private final QueryService queryService;

    public CsvExportService(QueryService queryService) {
        this.queryService = queryService;
    }

    /**
     * thrown if a page could not be fetched, the cause was already reported to the user by the {@link QueryService}
     */
    public static class QueryFailedException extends Exception {
    }

    /**
     * @param indicator checked for cancellation before each page
     * @return number of exported rows
     */
    public int export(NscaleQueryInformation queryInformation, Path file, ProgressIndicator indicator) throws IOException, QueryFailedException {
        SettingsState settings = SettingsService.getSettings();
        String separator = StringUtils.defaultIfEmpty(settings.getFieldSeparator(), "|");
        int pageSize = settings.getMaxResultSize();
        // without injected paging the server returns everything in one call
        boolean paged = pageSize > 0 && !queryInformation.getNqlQuery().contains("paging");

        int rows = 0;
        List<String> columns = null;
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            // BOM: Excel detects UTF-8 only with it
            writer.write(BOM);
            for (int page = 1; ; page++) {
                indicator.checkCanceled();
                NscaleResult result = queryService.processQuery(queryInformation, page);
                if (result == null) {
                    throw new QueryFailedException();
                }
                if (columns == null) {
                    columns = result.getPropertyNames().stream().filter(name -> !EXCLUDED_COLUMNS.contains(name)).toList();
                    writeLine(writer, columns, separator);
                }
                for (DynaBean dynaBean : result.getDynaBeans()) {
                    writeLine(writer, columns.stream().map(column -> toText(dynaBean.get(column))).toList(), separator);
                    rows++;
                }
                indicator.setText2(String.format("%d rows exported", rows));
                int pageRows = result.getDynaBeans().size();
                if (!paged || pageRows < pageSize || rows >= result.getItemsTotal()) {
                    break;
                }
            }
        }
        return rows;
    }

    private static String toText(Object value) {
        return value == null ? "" : ValueFormatter.format(value);
    }

    private static void writeLine(Writer writer, List<String> values, String separator) throws IOException {
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) {
                line.append(separator);
            }
            line.append(quote(values.get(i), separator));
        }
        writer.write(line.append(LINE_SEPARATOR).toString());
    }

    private static String quote(String value, String separator) {
        if (value.contains(separator) || value.contains("\"") || value.contains("\r") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
