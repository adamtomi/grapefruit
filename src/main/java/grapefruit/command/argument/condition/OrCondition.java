package grapefruit.command.argument.condition;

import grapefruit.command.dispatcher.CommandContext;
import grapefruit.command.util.function.CheckedConsumer;

import java.util.List;

import static java.util.Objects.requireNonNull;

final class OrCondition<S> implements CommandCondition<S> {
    private final List<CommandCondition<S>> conditions;

    OrCondition(final List<CommandCondition<S>> conditions) {
        this.conditions = requireNonNull(conditions, "conditions cannot be null");
    }

    @Override
    public boolean testOnSuggest() {
        return this.conditions.stream().anyMatch(CommandCondition::testOnSuggest);
    }

    @Override
    public void testEarly(final CommandContext<S> context) throws UnfulfilledConditionException {
        doTest(false, x -> x.testEarly(context));
    }

    @Override
    public void testEarly(final CommandContext<S> context, final boolean suggest) throws UnfulfilledConditionException {
        doTest(suggest, x -> x.testEarly(context, suggest));
    }

    @Override
    public void testLate(final CommandContext<S> context) throws UnfulfilledConditionException {
        doTest(false, x -> x.testLate(context));
    }

    @Override
    public void testLate(final CommandContext<S> context, final boolean suggest) throws UnfulfilledConditionException {
        doTest(suggest, x -> x.testLate(context, suggest));
    }

    private void doTest(
            final boolean suggest,
            final CheckedConsumer<CommandCondition<S>, UnfulfilledConditionException> action
    ) throws UnfulfilledConditionException {
        UnfulfilledConditionException captured = null;
        boolean success = false;
        for (final CommandCondition<S> condition : this.conditions) {
            if (suggest && !condition.testOnSuggest()) continue;
            try {
                action.accept(condition);
                success = true;
            } catch (final UnfulfilledConditionException ex) {
                captured = ex;
            }
        }

        if (!success && captured != null) throw captured;
    }
}
