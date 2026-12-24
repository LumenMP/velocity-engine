package dev.lumenmp.velocity.command.parameter;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.jspecify.annotations.NonNull;
import revxrsal.commands.node.ExecutionContext;
import revxrsal.commands.parameter.ParameterType;
import revxrsal.commands.stream.MutableStringStream;
import revxrsal.commands.velocity.actor.VelocityCommandActor;

public final class ComponentParameterType implements ParameterType<VelocityCommandActor, Component> {

    @Override
    public Component parse(
            final @NonNull MutableStringStream input, final @NonNull ExecutionContext<VelocityCommandActor> context) {
        return MiniMessage.miniMessage().deserialize(input.consumeRemaining());
    }

    @Override
    public boolean isGreedy() {
        return true;
    }
}
