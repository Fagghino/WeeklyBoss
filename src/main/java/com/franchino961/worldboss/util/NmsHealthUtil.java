package com.franchino961.worldboss.util;

import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.LivingEntity;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Utility per bypassare il cap di 2048 HP imposto da Paper 1.20.5+ su GENERIC_MAX_HEALTH.
 *
 * <p>Paper (e Bukkit/CraftBukkit) definisce internamente il campo {@code maxValue} nella
 * classe NMS {@code RangedAttribute}. Questo valore limita l'attributo a 1024 cuori
 * (2048 HP in termini Bukkit) indipendentemente da qualsiasi setter Bukkit.
 * Modificare {@code maxValue} via reflection una volta sola permette di usare normalmente
 * le API Bukkit senza più restrizioni di cap.</p>
 */
public final class NmsHealthUtil {

    private NmsHealthUtil() {}

    /**
     * Aumenta il cap di GENERIC_MAX_HEALTH al valore richiesto (se superiore al cap attuale).
     * Deve essere chiamato <b>una sola volta</b> in {@code onEnable()}, prima di qualsiasi spawn.
     *
     * @param plugin    istanza del plugin (per il logger)
     * @param newCap    nuovo valore massimo da impostare come cap (es. 10_000_000.0)
     */
    public static void raiseCap(JavaPlugin plugin, double newCap) {
        try {
            // ── Step 1: ottieni la classe NMS Attributes ──────────────────────
            Class<?> attributesClass = Class.forName(
                    "net.minecraft.world.entity.ai.attributes.Attributes");

            // ── Step 2: leggi il campo statico MAX_HEALTH (Holder<Attribute>) ──
            Field maxHealthField = attributesClass.getDeclaredField("MAX_HEALTH");
            maxHealthField.setAccessible(true);
            Object holder = maxHealthField.get(null);

            // ── Step 3: estrai l'Attribute dal Holder tramite value() ─────────
            Method valueMethod = findMethod(holder.getClass(), "value");
            if (valueMethod == null) {
                throw new NoSuchMethodException("value() non trovato su Holder");
            }
            valueMethod.setAccessible(true);
            Object nmsAttribute = valueMethod.invoke(holder); // RangedAttribute

            // ── Step 4: trova il campo maxValue in RangedAttribute (o superclasse) ──
            Field maxValueField = findField(nmsAttribute.getClass(), "maxValue");
            if (maxValueField == null) {
                throw new NoSuchFieldException("maxValue non trovato in " + nmsAttribute.getClass());
            }
            maxValueField.setAccessible(true);

            double currentCap = (double) maxValueField.get(nmsAttribute);
            if (newCap > currentCap) {
                maxValueField.set(nmsAttribute, newCap);
                plugin.getLogger().info(String.format(
                        "Cap GENERIC_MAX_HEALTH aumentato: %.0f → %.0f HP", currentCap, newCap));
            }

        } catch (ClassNotFoundException e) {
            plugin.getLogger().warning(
                    "[WorldBoss] Classe NMS non trovata (" + e.getMessage()
                    + "). Il boss HP sarà limitato a 2048. Imposta la vita in MythicMobs YAML.");
        } catch (Exception e) {
            plugin.getLogger().warning(
                    "[WorldBoss] NMS reflection fallita (" + e.getClass().getSimpleName()
                    + ": " + e.getMessage()
                    + "). Il boss HP sarà limitato a 2048. Imposta la vita in MythicMobs YAML.");
        }
    }

    /**
     * Imposta max-health e health su un'entità usando le API Bukkit standard.
     * Funziona correttamente solo DOPO aver chiamato {@link #raiseCap(JavaPlugin, double)}.
     *
     * @param le     entità target
     * @param health valore di vita da applicare
     */
    public static void applyHealth(LivingEntity le, double health) {
        AttributeInstance ai = le.getAttribute(Attribute.GENERIC_MAX_HEALTH);
        if (ai != null) {
            ai.setBaseValue(health);
        }
        // Clamp per sicurezza nel caso il raiseCap non abbia funzionato
        double maxHealth = ai != null ? ai.getValue() : health;
        double clampedHealth = Math.min(health, maxHealth);
        le.setHealth(clampedHealth);
    }

    // ── Helpers reflection ────────────────────────────────────────────────────

    /** Cerca un campo per nome risalendo la gerarchia di classi. */
    private static Field findField(Class<?> cls, String name) {
        while (cls != null) {
            try {
                return cls.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        return null;
    }

    /** Cerca un metodo senza parametri risalendo la gerarchia di classi. */
    private static Method findMethod(Class<?> cls, String name) {
        while (cls != null) {
            try {
                return cls.getDeclaredMethod(name);
            } catch (NoSuchMethodException e) {
                cls = cls.getSuperclass();
            }
        }
        return null;
    }
}
