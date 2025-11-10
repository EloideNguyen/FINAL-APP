package com.FinalProject.core.util;

import com.FinalProject.core.util.TicketS_Infor_API.TicketInventoryUpdateResult;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class TicketS_Infor_APITest {

    @Test
    public void calculateInventoryUpdate_returnsUpdatedValues() {
        TicketInventoryUpdateResult result = TicketS_Infor_API.calculateInventoryUpdate(100, 20, 5, 200);

        assertEquals(200, result.getPriceEach());
        assertEquals(95, result.getRemainingQuantity());
        assertEquals(25, result.getUpdatedSold());
    }

    @Test
    public void calculateInventoryUpdate_throwsWhenInsufficientTickets() {
        assertThrows(
                IllegalArgumentException.class,
                () -> TicketS_Infor_API.calculateInventoryUpdate(2, 0, 3, 150)
        );
    }

    @Test
    public void calculateInventoryUpdate_throwsWhenQuantityNotPositive() {
        assertThrows(
                IllegalArgumentException.class,
                () -> TicketS_Infor_API.calculateInventoryUpdate(10, 5, 0, 150)
        );
    }
}
