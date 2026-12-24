package dev.lumenmp.velocity.command.sender;

import dev.lumenmp.velocity.player.LumenPlayer;
import org.jspecify.annotations.NonNull;
import revxrsal.commands.command.CommandParameter;
import revxrsal.commands.command.ExecutableCommand;
import revxrsal.commands.process.SenderResolver;
import revxrsal.commands.velocity.actor.VelocityCommandActor;

public final class LumenPlayerSenderResolver implements SenderResolver<VelocityCommandActor> {

    @Override
    public boolean isSenderType(final @NonNull CommandParameter parameter) {
        return parameter.type() == LumenPlayer.class;
    }

    @Override
    public @NonNull Object getSender(
            final @NonNull Class<?> customSenderType,
            final @NonNull VelocityCommandActor actor,
            final @NonNull ExecutableCommand<VelocityCommandActor> command) {
        return LumenPlayer.player(actor.requirePlayer());
    }
}
