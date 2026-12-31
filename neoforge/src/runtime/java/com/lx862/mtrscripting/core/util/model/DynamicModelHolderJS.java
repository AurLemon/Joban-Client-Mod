package com.lx862.mtrscripting.core.util.model;

public final class DynamicModelHolderJS implements AutoCloseable {
    private volatile ModelJS uploaded;
    private RawModelJS pending;

    public synchronized void uploadLater(RawModelJS model) { pending = model.copy(); }

    public synchronized ModelJS getUploadedModel() {
        if (pending != null) {
            ModelJS next = ModelJS.uploadRawModel(pending);
            pending = null;
            if (uploaded != null) uploaded.close();
            uploaded = next;
        }
        return uploaded;
    }

    @Override
    public synchronized void close() {
        pending = null;
        if (uploaded != null) uploaded.close();
        uploaded = null;
    }
}
