package petgame;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;

public class InventoryTest {

    private Inventory inventory;

    @BeforeEach
    public void setUp() {
        inventory = Inventory.getInstance();
        inventory.getInventory().clear();
    }
    @Test
    public void testSingletonInstance() {
        Inventory anotherInstance = Inventory.getInstance();
        assertSame(inventory, anotherInstance);
    }

    @Test
    public void testAddItem() {
        Item item = new Item("Apple", "food", 70, "appleIcon.png");
        inventory.addItem(item);
        assertTrue(inventory.getInventory().contains(item));
    }

    @Test
    public void testRemoveItem() {
        Item item = new Item("Apple", "food", 70, "appleIcon.png");
        inventory.addItem(item);
        boolean removed = inventory.removeItem(item);
        assertTrue(removed);
        assertFalse(inventory.getInventory().contains(item));
    }

    @Test
    public void testRemoveNonExistentItem() {
        Item item = new Item("Nonexistent", "gift", 10, "fakeIcon.png");
        assertFalse(inventory.removeItem(item));
    }

    @Test
    public void testSetAndGetOpenInventory() {
        inventory.setOpenInventory(true);
        assertTrue(inventory.getOpenInventory());
        inventory.setOpenInventory(false);
        assertFalse(inventory.getOpenInventory());
    }

    @Test
    public void testGetItemByName() {
        Item item = new Item("Grape", "food", 30, "grapeIcon.png");
        inventory.addItem(item);
        Item fetched = inventory.getItem("Grape");
        assertEquals(item, fetched);
    }

    @Test
    public void testRefillItems() {
        Item item1 = new Item("Pizza", "food", 4, "pizzaIcon.png");
        item1.setAmount(2);
        inventory.addItem(item1);
        inventory.refillItems();
        assertEquals(10, item1.getItemAmount());
    }
}
