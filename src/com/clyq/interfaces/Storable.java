package com.clyq.interfaces;

public interface Storable {
    String toCSV();
    void fromCSV(String csv);
}
