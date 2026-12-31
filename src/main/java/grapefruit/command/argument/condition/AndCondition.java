package grapefruit.command.argument.condition;

import grapefruit.command.dispatcher.CommandContext;

import java.util.List;

final class AndCondition<S> implements CommandCondition<S> {
    private final List<CommandCondition<S>> conditions;

    AndCondition(final List<CommandCondition<S>> conditions) {
        this.conditions = conditions;
    }

    @Override
    public boolean testOnSuggest() {
        return this.conditions.stream().anyMatch(CommandCondition::testOnSuggest);
    }

    @Override
    public void testEarly(final CommandContext<S> context) throws UnfulfilledConditionException {
        for (final CommandCondition<S> condition : this.conditions) condition.testEarly(context);
    }

    @Override
    public void testEarly(final CommandContext<S> context, final boolean suggest) throws UnfulfilledConditionException {
        for (final CommandCondition<S> condition : this.conditions) {
            if (!suggest || condition.testOnSuggest()) condition.testEarly(context, suggest);
        }
    }

    @Override
    public void testLate(final CommandContext<S> context) throws UnfulfilledConditionException {
        for (final CommandCondition<S> condition : this.conditions) condition.testLate(context);
    }

    @Override
    public void testLate(final CommandContext<S> context, final boolean suggest) throws UnfulfilledConditionException {
        for (final CommandCondition<S> condition : this.conditions) {
            if (!suggest || condition.testOnSuggest()) condition.testLate(context, suggest);
        }
    }
}
