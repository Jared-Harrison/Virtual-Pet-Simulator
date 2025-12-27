package petgame;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CommandsTest {

    private Commands commands;

    @BeforeEach
    public void setUp() {
        commands = Commands.getCommandInstance();
        commands.setisRunning(false);
        commands.setisOpen(false);
        commands.setOnCooldown(false);
    }

    @Test
    public void testSingletonInstance() {
        Commands anotherInstance = Commands.getCommandInstance();
        assertSame(commands, anotherInstance);
    }

    @Test
    public void testInitialState() {
        assertFalse(commands.getisRunning());
        assertFalse(commands.getisOpen());
        assertFalse(commands.getOnCooldown());
    }

    @Test
    public void testSetIsRunning() {
        commands.setisRunning(true);
        assertTrue(commands.getisRunning());

        commands.setisRunning(false);
        assertFalse(commands.getisRunning());
    }

    @Test
    public void testSetIsOpen() {
        commands.setisOpen(true);
        assertTrue(commands.getisOpen());

        commands.setisOpen(false);
        assertFalse(commands.getisOpen());
    }

    @Test
    public void testSetOnCooldown() {
        commands.setOnCooldown(true);
        assertTrue(commands.getOnCooldown());

        commands.setOnCooldown(false);
        assertFalse(commands.getOnCooldown());
    }
}
