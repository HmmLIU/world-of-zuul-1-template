package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

/**
 * 验证命令分派器的注册、查找、拒绝非法注册以及返回值传递。
 */
class CommandDispatcherTest
{
    @Test
    void dispatchesCommandToItsRegisteredHandler()
    {
        CommandDispatcher dispatcher = new CommandDispatcher();
        AtomicReference<Command> received = new AtomicReference<>();
        dispatcher.register(CommandWord.GO, command -> {
            received.set(command);
            return true;
        });
        Command command = new Command(CommandWord.GO, "east");

        boolean finished = dispatcher.dispatch(command);

        assertTrue(finished);
        assertSame(command, received.get());
        assertTrue(dispatcher.supports(CommandWord.GO));
        assertFalse(dispatcher.supports(CommandWord.HELP));
        assertFalse(dispatcher.supports(null));
    }

    @Test
    void continuesWhenHandlerReturnsFalse()
    {
        CommandDispatcher dispatcher = new CommandDispatcher();
        dispatcher.register(CommandWord.HELP, command -> false);

        assertFalse(dispatcher.dispatch(new Command(CommandWord.HELP, null)));
    }

    @Test
    void rejectsUnknownCommand()
    {
        CommandDispatcher dispatcher = new CommandDispatcher();

        assertThrows(IllegalArgumentException.class,
                () -> dispatcher.dispatch(new Command(CommandWord.UNKNOWN, "east")));
    }

    @Test
    void rejectsKnownCommandWithoutHandler()
    {
        CommandDispatcher dispatcher = new CommandDispatcher();

        assertThrows(IllegalArgumentException.class,
                () -> dispatcher.dispatch(new Command(CommandWord.QUIT, null)));
    }

    @Test
    void rejectsDuplicateAndUnknownRegistrations()
    {
        CommandDispatcher dispatcher = new CommandDispatcher();
        dispatcher.register(CommandWord.GO, command -> false);

        assertThrows(IllegalArgumentException.class, () -> dispatcher.register(CommandWord.GO, command -> true));
        assertThrows(IllegalArgumentException.class,
                () -> dispatcher.register(CommandWord.UNKNOWN, command -> false));
        assertThrows(NullPointerException.class, () -> dispatcher.register(CommandWord.HELP, null));
        assertThrows(NullPointerException.class, () -> dispatcher.register(null, command -> false));
    }
}
