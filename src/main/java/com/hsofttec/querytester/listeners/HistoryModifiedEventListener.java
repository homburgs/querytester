package com.hsofttec.querytester.listeners;

public interface HistoryModifiedEventListener {
    void notifyAdd( String query );

    void notifyRemove( String query );
}
