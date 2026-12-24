package dev.lumenmp.velocity.command;

import com.velocitypowered.api.proxy.ProxyServer;
import dev.lumenmp.client.LumenClient;
import dev.lumenmp.client.profile.Profile;
import dev.lumenmp.client.rank.type.RankType;
import dev.lumenmp.velocity.command.annotation.RequiredWeight;
import dev.lumenmp.velocity.command.exception.LumenExceptionHandler;
import dev.lumenmp.velocity.command.exception.LumenFailureHandler;
import dev.lumenmp.velocity.command.parameter.ComponentParameterType;
import dev.lumenmp.velocity.command.parameter.MaintenanceStateParameterType;
import dev.lumenmp.velocity.command.parameter.ProfileParameterType;
import dev.lumenmp.velocity.command.parameter.RankTypeParameterType;
import dev.lumenmp.velocity.command.permission.RankWeightResolver;
import dev.lumenmp.velocity.command.sender.LumenPlayerSenderResolver;
import dev.lumenmp.velocity.maintenance.MaintenanceState;
import net.kyori.adventure.text.Component;
import revxrsal.commands.Lamp;
import revxrsal.commands.velocity.VelocityLamp;
import revxrsal.commands.velocity.actor.VelocityCommandActor;

public final class LampFactory {

    private LampFactory() {}

    public static Lamp<VelocityCommandActor> create(
            final Object plugin, final ProxyServer server, final LumenClient client) {
        final var weightResolver = new RankWeightResolver(client);
        return VelocityLamp.builder(plugin, server)
                .senderResolver(new LumenPlayerSenderResolver())
                .permissionForAnnotation(
                        RequiredWeight.class,
                        requiredWeight -> actor -> !actor.isPlayer()
                                || weightResolver.hasWeight(actor.requirePlayer(), requiredWeight.value()))
                .parameterTypes(types -> types.addParameterType(RankType.class, new RankTypeParameterType(client))
                        .addParameterType(Profile.class, new ProfileParameterType(server, client))
                        .addParameterType(MaintenanceState.class, new MaintenanceStateParameterType())
                        .addParameterType(Component.class, new ComponentParameterType()))
                .dispatcherSettings(
                        settings -> settings.rejectTrailingInput(true).failureHandler(new LumenFailureHandler()))
                .exceptionHandler(new LumenExceptionHandler())
                .build();
    }
}
