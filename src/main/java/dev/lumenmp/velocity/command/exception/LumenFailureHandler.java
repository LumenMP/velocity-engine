package dev.lumenmp.velocity.command.exception;

import org.jspecify.annotations.NonNull;
import revxrsal.commands.command.Potential;
import revxrsal.commands.exception.context.ErrorContext;
import revxrsal.commands.node.DispatcherSettings;
import revxrsal.commands.node.FailureHandler;
import revxrsal.commands.stream.StringStream;
import revxrsal.commands.velocity.actor.VelocityCommandActor;

import java.util.List;

public final class LumenFailureHandler implements FailureHandler<VelocityCommandActor> {

    private final FailureHandler<VelocityCommandActor> delegate =
            DispatcherSettings.<VelocityCommandActor>builder().build().failureHandler();

    @Override
    public void handleFailedAttempts(
            final @NonNull VelocityCommandActor actor,
            final @NonNull List<Potential<VelocityCommandActor>> failedAttempts,
            final @NonNull StringStream input) {
        final List<Potential<VelocityCommandActor>> invalidArguments = failedAttempts.stream()
                .filter(attempt -> attempt.errorContext() instanceof ErrorContext.ParsingParameter<?>)
                .toList();
        this.delegate.handleFailedAttempts(
                actor, invalidArguments.isEmpty() ? failedAttempts : invalidArguments, input);
    }
}
