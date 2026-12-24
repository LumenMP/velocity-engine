package dev.lumenmp.velocity.command.parameter;

import dev.lumenmp.client.LumenClient;
import dev.lumenmp.client.rank.type.RankType;
import dev.lumenmp.velocity.TranslationKeys;
import dev.lumenmp.velocity.command.exception.TranslatableCommandException;
import org.jspecify.annotations.NonNull;
import revxrsal.commands.autocomplete.SuggestionProvider;
import revxrsal.commands.node.ExecutionContext;
import revxrsal.commands.parameter.ParameterType;
import revxrsal.commands.stream.MutableStringStream;
import revxrsal.commands.velocity.actor.VelocityCommandActor;

import java.util.concurrent.CompletableFuture;

import static net.kyori.adventure.text.Component.text;

public final class RankTypeParameterType implements ParameterType<VelocityCommandActor, RankType> {

    private final LumenClient client;

    public RankTypeParameterType(final LumenClient client) {
        this.client = client;
    }

    @Override
    public RankType parse(
            final @NonNull MutableStringStream input, final @NonNull ExecutionContext<VelocityCommandActor> context) {
        final String id = input.readString();
        return this.client
                .rankTypeService()
                .findRankTypeById(id)
                .orElseThrow(() -> new TranslatableCommandException(
                        TranslationKeys.commandKey(context.command()).append("invalid_rank"), text(id)));
    }

    @Override
    public @NonNull SuggestionProvider<VelocityCommandActor> defaultSuggestions() {
        return SuggestionProvider.fromAsync(
                _ -> CompletableFuture.supplyAsync(() -> this.client.rankTypeService().findRankTypes().stream()
                        .map(RankType::id)
                        .toList()));
    }
}
