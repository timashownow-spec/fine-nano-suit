package com.example.nanosuit.client;

import com.example.nanosuit.NanoSuit;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;

/** Поток наночастиц вокруг игрока во время сборки (внутрь) и разборки (наружу) костюма. */
public final class NanoEffects {
    /** За сколько тиков частица пролетает свой путь (примерно её время жизни). */
    private static final double TRAVEL_TICKS = 18.0;

    private NanoEffects() {}

    /**
     * @param assembling true - частицы слетаются к телу; false - разлетаются от тела
     * @param progress   0..1, насколько костюм собран; по нему «волна» частиц идёт снизу вверх
     */
    public static void spawn(ClientLevel level, Player p, boolean assembling, float progress) {
        RandomSource r = level.getRandom();
        double height = p.getBbHeight();

        // яркий всплеск в самом начале сборки / разборки
        boolean burst = assembling ? progress < 0.08F : progress > 0.92F;
        int count = burst ? 20 : 6;

        for (int i = 0; i < count; i++) {
            double angle = r.nextDouble() * (Math.PI * 2.0);
            double radius = 0.9 + r.nextDouble() * 1.3;

            // высота «волны»: следует за прогрессом (ноги -> тело -> руки -> голова)
            double wave = progress * 1.2 - 0.1 + (r.nextDouble() - 0.5) * 0.6;
            double fy = Math.max(0.0, Math.min(1.0, wave));

            double outX = p.getX() + Math.cos(angle) * radius;
            double outY = p.getY() + fy * height;
            double outZ = p.getZ() + Math.sin(angle) * radius;

            double bodyX = p.getX() + (r.nextDouble() - 0.5) * 0.5;
            double bodyY = p.getY() + Math.max(0.0, Math.min(1.0, fy + (r.nextDouble() - 0.5) * 0.3)) * height;
            double bodyZ = p.getZ() + (r.nextDouble() - 0.5) * 0.5;

            if (assembling) {
                level.addParticle(NanoSuit.NANO_PARTICLE.get(), outX, outY, outZ,
                        (bodyX - outX) / TRAVEL_TICKS, (bodyY - outY) / TRAVEL_TICKS, (bodyZ - outZ) / TRAVEL_TICKS);
            } else {
                level.addParticle(NanoSuit.NANO_PARTICLE.get(), bodyX, bodyY, bodyZ,
                        (outX - bodyX) / TRAVEL_TICKS, (outY - bodyY) / TRAVEL_TICKS, (outZ - bodyZ) / TRAVEL_TICKS);
            }
        }
    }
}
