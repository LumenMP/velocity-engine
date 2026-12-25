package dev.lumenmp.velocity;

import dev.kurai.i18n4j.TranslationKey;
import revxrsal.commands.command.CommandFunction;
import revxrsal.commands.command.ExecutableCommand;
import revxrsal.commands.util.CommandPaths;

import java.util.Arrays;
import java.util.stream.Collectors;

public final class TranslationKeys {

    public static final TranslationKey BASE_KEY = TranslationKey.translationKey("proxy");

    public static final TranslationKey COMMAND_KEY = BASE_KEY.append("command");

    public static TranslationKey commandKey(final ExecutableCommand<?> command) {
        final CommandFunction function = command.function();
        final String primaryPath = CommandPaths.parseCommandAnnotations(
                        function.method().getDeclaringClass(), function)
                .getFirst();
        return COMMAND_KEY.append(Arrays.stream(primaryPath.split(" "))
                .filter(TranslationKeys::isLiteral)
                .collect(Collectors.joining(".")));
    }

    private static boolean isLiteral(final String pathSegment) {
        return !pathSegment.startsWith("<") && !pathSegment.startsWith("[");
    }
}
