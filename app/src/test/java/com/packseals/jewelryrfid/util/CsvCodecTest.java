package com.packseals.jewelryrfid.util;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import java.util.List;
import org.junit.Test;

public class CsvCodecTest {
    @Test
    public void parseHandlesEscapedQuotesCommasAndNewlines() {
        List<List<String>> rows = CsvCodec.parse(
                "name,notes\r\n\"Gold, ring\",\"Size \"\"7\"\"\nsecond line\"\r\n");

        assertEquals(Arrays.asList("name", "notes"), rows.get(0));
        assertEquals(Arrays.asList("Gold, ring", "Size \"7\"\nsecond line"), rows.get(1));
    }

    @Test
    public void encodeCellQuotesValuesAndNeutralizesSpreadsheetFormulas() {
        assertEquals("\"'=@SUM(A1:A2)\"", CsvCodec.encodeCell("=@SUM(A1:A2)"));
        assertEquals("\"Gold, ring\"", CsvCodec.encodeCell("Gold, ring"));
    }
}
