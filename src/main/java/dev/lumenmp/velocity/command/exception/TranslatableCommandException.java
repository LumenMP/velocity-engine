package dev.lumenmp.velocity.command.exception;

import dev.kurai.i18n4j.TranslationKey;
import net.kyori.adventure.text.ComponentLike;
import revxrsal.commands.exception.ThrowableFromCommand;

@ThrowableFromCommand
public final class TranslatableCommandException extends RuntimeException {

    private final transient TranslationKey key;
    private final transient ComponentLike[] args;

    public TranslatableCommandException(final TranslationKey key, final ComponentLike... args) {
        super(key.key(), null, false, false);
        this.key = key;
        this.args = args;
    }

    public TranslationKey key() {
        return this.key;
    }

    public ComponentLike[] args() {
        return this.args;
    }
}
