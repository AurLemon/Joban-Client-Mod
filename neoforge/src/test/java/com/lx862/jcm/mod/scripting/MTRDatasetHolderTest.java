package com.lx862.jcm.mod.scripting;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class MTRDatasetHolderTest {

    @Test
    void mergeByIdReplacesExistingEntriesAndAvoidsDuplicateGrowth() {
        List<SampleEntry> base = new ArrayList<>(List.of(
                new SampleEntry(11L, "old-11"),
                new SampleEntry(21L, "old-21")));
        List<SampleEntry> incoming = List.of(
                new SampleEntry(11L, "new-11"),
                new SampleEntry(31L, "new-31"));

        MTRDatasetHolder.mergeById(base, incoming, SampleEntry::id);
        MTRDatasetHolder.mergeById(base, incoming, SampleEntry::id);

        assertEquals(3, base.size());
        assertEquals("new-11", base.get(0).value());
        assertEquals("old-21", base.get(1).value());
        assertEquals("new-31", base.get(2).value());
    }

    private record SampleEntry(long id, String value) {
    }
}
