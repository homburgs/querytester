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

package com.hsofttec.querytester.services;

import com.hsofttec.querytester.listeners.HistoryModifiedEventListener;
import com.hsofttec.querytester.states.SettingsState;
import com.hsofttec.querytester.utils.JsonStore;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.zip.CRC32;
import java.util.zip.Checksum;

public final class HistoryService {
    private static final String FILE_NAME = "querytester-history.json";
    private static final HistoryService INSTANCE = new HistoryService();

    private static final List<HistoryModifiedEventListener> listeners = new ArrayList<>();
    private final SettingsState SETTINGS_STATE = SettingsService.getSettings();
    private final HistoryState historyState = JsonStore.load(FILE_NAME, HistoryState.class, HistoryState::new);

    private HistoryService() {
    }

    public static HistoryService getInstance() {
        return INSTANCE;
    }

    public HistoryState getState() {
        return historyState;
    }

    public List<String> getQueryList() {
        return historyState.historyList;
    }

    public void addListener(HistoryModifiedEventListener listener) {
        listeners.add(listener);
    }

    public void addQuery(@NotNull String nqlQuery) {
        if (nqlQuery.trim().isEmpty()) {
            return;
        }

        nqlQuery = nqlQuery.replaceAll("\\t\\n\\r", " ");

        for (String query : historyState.historyList) {
            if (query.equals(nqlQuery)) {
                return;
            }
        }

        if (historyState.historyList.size() >= SETTINGS_STATE.getMaxHistorySize()) {
            historyState.historyList.removeFirst();
        }
        historyState.historyList.add(nqlQuery);
        JsonStore.save(FILE_NAME, historyState);

        for (HistoryModifiedEventListener listener : listeners) {
            listener.notifyAdd(nqlQuery);
        }
    }

    private long getCRC32Checksum(byte[] bytes) {
        Checksum crc32 = new CRC32();
        crc32.update(bytes, 0, bytes.length);
        return crc32.getValue();
    }

    public static class HistoryState {
        public List<String> historyList = new ArrayList<>();
    }
}
