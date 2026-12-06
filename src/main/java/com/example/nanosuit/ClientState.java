package com.example.nanosuit;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Клиентское состояние костюмов: кто в костюме и на каком этапе анимации сборки/разборки.
 * Класс без клиентских зависимостей, поэтому безопасен и на сервере.
 */
public final class ClientState {
    /** Длительность сборки/разборки, мс. */
    public static final long DURATION_MS = 2200L;

    private static final Set<UUID> ACTIVE = ConcurrentHashMap.newKeySet();
    /** Момент «условного» начала текущей анимации (с учётом уже пройденной части). */
    private static final Map<UUID, Long> CHANGED = new ConcurrentHashMap<>();

    private ClientState() {}

    /**
     * @param animate true - сменить состояние с анимацией (нажатие G); false - мгновенно
     *                (вход в мир, появление игрока в зоне видимости, смена измерения)
     */
    public static void set(UUID player, boolean active, boolean animate) {
        boolean was = ACTIVE.contains(player);
        if (animate && was != active) {
            // если нажали посреди анимации - продолжаем с того же места, без скачка
            float cur = progress(player);
            float done = active ? cur : 1.0F - cur;
            CHANGED.put(player, System.currentTimeMillis() - (long) (done * DURATION_MS));
        } else if (!animate) {
            CHANGED.remove(player);
        }
        if (active) ACTIVE.add(player);
        else ACTIVE.remove(player);
    }

    /** Костюм включён (целевое состояние, без учёта анимации). */
    public static boolean isActive(UUID player) {
        return ACTIVE.contains(player);
    }

    /**
     * Насколько костюм «собран»: 0 - нет, 1 - полностью. При снятии идёт от 1 к 0.
     */
    public static float progress(UUID player) {
        boolean on = ACTIVE.contains(player);
        Long start = CHANGED.get(player);
        if (start == null) return on ? 1.0F : 0.0F;
        float t = (System.currentTimeMillis() - start) / (float) DURATION_MS;
        if (t >= 1.0F) {
            CHANGED.remove(player, start);
            return on ? 1.0F : 0.0F;
        }
        if (t < 0.0F) t = 0.0F;
        return on ? t : 1.0F - t;
    }

    /** Идёт ли сейчас анимация сборки или разборки. */
    public static boolean isAnimating(UUID player) {
        progress(player); // заодно убирает завершившуюся анимацию
        return CHANGED.containsKey(player);
    }

    public static void clear() {
        ACTIVE.clear();
        CHANGED.clear();
    }
}
