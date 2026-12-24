package dev.lumenmp.velocity;

import dev.kurai.i18n4j.TranslationKey;
import revxrsal.commands.command.ExecutableCommand;
import revxrsal.commands.node.CommandNode;

import java.util.stream.Collectors;

public final class TranslationKeys {

    public static final TranslationKey BASE_KEY = TranslationKey.translationKey("proxy");

    public static final TranslationKey COMMAND_KEY = BASE_KEY.append("command");

    public static TranslationKey commandKey(final ExecutableCommand<?> command) {
        return COMMAND_KEY.append(command.nodes().stream()
                .filter(CommandNode::isLiteral)
                .map(CommandNode::name)
                .collect(Collectors.joining(".")));
    }
}
