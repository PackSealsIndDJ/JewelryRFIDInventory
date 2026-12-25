package com.packseals.jewelryrfid.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class CatalogCsvParserTest {
    @Test
    public void parsesCatalogAndWarnsThatCsvDoesNotIncludeImages() {
        CatalogCsvParser.Preview preview = CatalogCsvParser.parse(
                "\uFEFFname,sku,category,epc,photoUri\n"
                        + "\"Gold, ring\",r-1,Rings,E20001,content://photos/1\n");

        assertEquals(1, preview.validItems.size());
        assertEquals("R-1", preview.validItems.get(0).sku);
        assertEquals("E20001", preview.validItems.get(0).epc);
        assertEquals("", preview.validItems.get(0).photoPath);
        assertEquals(1, preview.warnings.size());
    }

    @Test
    public void reportsMalformedAndDuplicateRowsWithoutDiscardingGoodRows() {
        CatalogCsvParser.Preview preview = CatalogCsvParser.parse(
                "name,sku,category,epc,weightGrams\n"
                        + "Ring,SKU-1,Rings,EPC-1,2.5\n"
                        + "Duplicate,SKU-1,Rings,EPC-2,1\n"
                        + "Bad weight,SKU-2,Rings,EPC-3,-4\n");

        assertEquals(1, preview.validItems.size());
        assertEquals(2, preview.errors.size());
        assertTrue(preview.errors.get(0).contains("duplicated"));
        assertTrue(preview.errors.get(1).contains("non-negative"));
    }
}
