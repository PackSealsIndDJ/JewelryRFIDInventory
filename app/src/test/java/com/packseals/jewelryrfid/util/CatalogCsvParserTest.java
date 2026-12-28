package com.packseals.jewelryrfid.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class CatalogCsvParserTest {
    @Test
    public void parsesAccessiblePhotoUriAsImportReference() {
        CatalogCsvParser.Preview preview = CatalogCsvParser.parse(
                "\uFEFFname,sku,category,epc,photoUri\n"
                        + "\"Gold, ring\",r-1,Rings,E20001,content://photos/1\n");

        assertEquals(1, preview.validItems.size());
        assertEquals("R-1", preview.validItems.get(0).sku);
        assertEquals("E20001", preview.validItems.get(0).epc);
        assertEquals("", preview.validItems.get(0).photoPath);
        assertEquals("content://photos/1", preview.photoUrisBySku.get("R-1"));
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

    @Test
    public void parsesJewelleryCatalogueHeadersAndKeepsExtendedProductDetails() {
        CatalogCsvParser.Preview preview = CatalogCsvParser.parse(
                "Jewellery_ID,Jewellery_Name,SKU,Category,Metal_Type,Purity,Gross_Weight,"
                        + "Net_Weight,Stone_Weight,Price,EPC,TID,Photo_File_Name,Photo_URI,"
                        + "Location,Description\n"
                        + "J-100,Gold ring,R-100,Rings,Gold,22K,5.2,4.8,0.4,1250,"
                        + "e20001,tid01,ring.jpg,content://unavailable,Vault,Engraved\n");

        assertEquals(1, preview.validItems.size());
        assertEquals("J-100", preview.validItems.get(0).jewelleryId);
        assertEquals("Gold", preview.validItems.get(0).metalType);
        assertEquals(5.2, preview.validItems.get(0).grossWeightGrams, 0.001);
        assertEquals(4.8, preview.validItems.get(0).netWeightGrams, 0.001);
        assertEquals(0.4, preview.validItems.get(0).stoneWeightGrams, 0.001);
        assertEquals("TID01", preview.validItems.get(0).tid);
        assertEquals("ring.jpg", preview.validItems.get(0).photoFileName);
        assertEquals("content://unavailable",
                preview.photoUrisBySku.get(preview.validItems.get(0).sku));
        assertEquals("Engraved", preview.validItems.get(0).description);
        assertEquals(1, preview.warnings.size());
    }

    @Test
    public void rejectsDuplicateJewelleryIdsWithinCsv() {
        CatalogCsvParser.Preview preview = CatalogCsvParser.parse(
                "Jewellery_ID,Jewellery_Name,SKU,Category\n"
                        + "J-1,Ring,R-1,Rings\n"
                        + "J-1,Chain,C-1,Chains\n");

        assertEquals(1, preview.validItems.size());
        assertEquals(1, preview.errors.size());
        assertTrue(preview.errors.get(0).contains("Jewellery ID is duplicated"));
    }
}
