package dev.lumenmp.velocity.command.exception;

import dev.lumenmp.velocity.player.LumenPlayer;
import net.kyori.adventure.text.Component;
import revxrsal.commands.velocity.actor.VelocityCommandActor;
import revxrsal.commands.velocity.exception.VelocityExceptionHandler;

public final class LumenExceptionHandler extends VelocityExceptionHandler {

    @HandleException
    public void onTranslatable(final TranslatableCommandException e, final VelocityCommandActor actor) {
        if (actor.isPlayer()) {
            LumenPlayer.player(actor.requirePlayer()).sendMessage(e.key(), e.args());
            return;
        }

        actor.source().sendMessage(Component.translatable(e.key().key()).arguments(e.args()));
    }
}
