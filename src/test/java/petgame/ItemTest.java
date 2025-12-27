package petgame;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ItemTest {

    private Item item;

    @BeforeEach
    public void setUp() {
        item = new Item("Apple", "food", 70, "appleIcon.png");
    }

    @Test
    public void testGetItemName() {
        assertEquals("Apple", item.getItemName());
    }

    @Test
    public void testGetItemType() {
        assertEquals("food", item.getItemType());
    }

    @Test
    public void testGetItemStat() {
        assertEquals(70, item.getItemStat());
    }

    @Test
    public void testDefaultItemAmount() {
        assertEquals(10, item.getItemAmount());
    }

    @Test
    public void testDecreaseAmount() {
        item.decreaseAmount(3);
        assertEquals(7, item.getItemAmount());
    }

    @Test
    public void testSetAmount() {
        item.setAmount(5);
        assertEquals(5, item.getItemAmount());
    }

    @Test
    public void testGetItemIcon() {
        assertEquals("appleIcon.png", item.getItemIcon());
    }
}
