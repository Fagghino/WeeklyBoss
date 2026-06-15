package com.franchino961.worldboss.damage;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Tiene traccia del danno inflitto al boss da ciascun giocatore nella sessione corrente.
 * Thread-safe: usa synchronized su tutti i metodi di modifica.
 */
public class DamageTracker {

    // UUID giocatore → danno totale accumulato
    private final Map<UUID, Double> damageMap = new HashMap<>();

    /**
     * Aggiunge danno al totale del giocatore specificato.
     *
     * @param playerUUID UUID del giocatore
     * @param amount     quantità di danno da aggiungere (getFinalDamage())
     */
    public synchronized void addDamage(UUID playerUUID, double amount) {
        damageMap.merge(playerUUID, amount, Double::sum);
    }

    /**
     * Azzera tutti i danni accumulati (chiamato al reset settimanale).
     */
    public synchronized void clear() {
        damageMap.clear();
    }

    /**
     * Restituisce la mappa danno in sola lettura (snapshot).
     */
    public synchronized Map<UUID, Double> getDamageMap() {
        return Collections.unmodifiableMap(new HashMap<>(damageMap));
    }

    /**
     * Restituisce le prime {@code n} entry ordinate per danno decrescente.
     *
     * @param n numero massimo di entry da restituire
     * @return lista ordinata di Entry<UUID, Double>
     */
    public synchronized List<Map.Entry<UUID, Double>> getTopN(int n) {
        return damageMap.entrySet()
                .stream()
                .sorted(Map.Entry.<UUID, Double>comparingByValue().reversed())
                .limit(n)
                .collect(Collectors.toList());
    }

    /**
     * Danno totale del giocatore specificato nella sessione corrente.
     *
     * @param playerUUID UUID del giocatore
     * @return danno totale, 0.0 se non ha ancora colpito
     */
    public synchronized double getDamage(UUID playerUUID) {
        return damageMap.getOrDefault(playerUUID, 0.0);
    }

    /**
     * Numero di giocatori che hanno inflitto almeno un danno.
     */
    public synchronized int getParticipantsCount() {
        return damageMap.size();
    }
}
