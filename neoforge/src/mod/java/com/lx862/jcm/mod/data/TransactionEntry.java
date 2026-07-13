package com.lx862.jcm.mod.data;

public record TransactionEntry(String source, long amount, long time) {
    public static TransactionEntry createNow(String source, long amount) {
        return new TransactionEntry(source, amount, System.currentTimeMillis());
    }
}
