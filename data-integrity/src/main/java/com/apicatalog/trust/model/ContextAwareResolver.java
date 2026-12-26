package com.apicatalog.trust.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.SequencedCollection;
import java.util.function.Predicate;

public class ContextAwareResolver {

    private final Predicate<Collection<?>>[] predicates;
    private final Model[] models;

    private ContextAwareResolver(
            Predicate<Collection<?>>[] predicates,
            Model[] models) {
        this.predicates = predicates;
        this.models = models;
    }

    // TODO must not be static, the resolver should have been configured with
    // "@context" key, or context extractos? -> getJsonLdContext(...)
    public static SequencedCollection<?> getContexts(Map<String, ?> document) {
        return switch (document.get("@context")) {
        case Collection<?> col -> col.stream()
                .map(item -> {
                    if (item instanceof String s) {
                        return s;
                    }
                    throw new IllegalArgumentException(
                            "The @context collection contains one or more non-string elements");
                })
                .toList();
        case Object context -> List.of(context);
        case null -> List.of();
//        default ->
//            throw new IllegalArgumentException("Invalid @context type: expected a string or a collection of strings");
        };
    }

    public Model resolve(Collection<?> contexts, Map<String, ?> document) {
        for (int i = 0; i < models.length; i++) {
            if (predicates[i].test(contexts)) {
                return models[i];
            }
        }
        return null;
    }

    public static final Builder newBuilder() {
        return new Builder();
    }

    public static class Builder {

        private final List<Predicate<SequencedCollection<?>>> contextPredicates;
        private final List<Model> models;

        Builder() {
            this.contextPredicates = new ArrayList<>();
            this.models = new ArrayList<>();
        }
        
        public Builder model(
                Predicate<SequencedCollection<?>> contextPredicate,
                Model... models) {

            if (models.length == 1) {
                this.contextPredicates.add(contextPredicate);
                this.models.add(models[0]);
                return this;
            }

            this.contextPredicates.add(contextPredicate);
            this.models.add(new HybridModel(models));
            return this;
        }

        @SuppressWarnings("unchecked")
        public ContextAwareResolver build() {
            return new ContextAwareResolver(
                    contextPredicates.toArray(Predicate[]::new),
                    models.toArray(Model[]::new));
        }
    }

}
