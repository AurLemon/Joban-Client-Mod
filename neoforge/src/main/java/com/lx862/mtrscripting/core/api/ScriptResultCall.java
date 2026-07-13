package com.lx862.mtrscripting.core.api;

import com.lx862.mtrscripting.core.annotation.ApiInternal;

public interface ScriptResultCall {
    /**
     * Called when a script result is added to a render or sound queue.
     * @throws RuntimeException If the current script call is not ready to be used.
     */
    @ApiInternal
    void validate();
}
