package com.reveltechnologies.revel_lib.api.event;

import java.util.List;
import java.util.Objects;
import java.util.ServiceLoader;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public interface EventBus {
    EventBus INSTANCE = ServiceLoader.load(EventBus.class)
            .findFirst()
            .orElseGet(InMemoryEventBus::new);

    <T> EventSubscription subscribe(Class<T> eventType, Consumer<T> listener);

    <T> T post(T event);

    final class InMemoryEventBus implements EventBus {
        private final ConcurrentHashMap<Class<?>, CopyOnWriteArrayList<Consumer<?>>> listeners = new ConcurrentHashMap<>();

        @Override
        public <T> EventSubscription subscribe(Class<T> eventType, Consumer<T> listener) {
            Objects.requireNonNull(eventType, "eventType");
            Objects.requireNonNull(listener, "listener");
            CopyOnWriteArrayList<Consumer<?>> list = listeners.computeIfAbsent(eventType, ignored -> new CopyOnWriteArrayList<>());
            list.add(listener);
            return () -> list.remove(listener);
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> T post(T event) {
            Objects.requireNonNull(event, "event");
            List<Consumer<?>> direct = listeners.get(event.getClass());
            if (direct != null) {
                for (Consumer<?> listener : direct) {
                    ((Consumer<T>) listener).accept(event);
                }
            }
            return event;
        }
    }
}
