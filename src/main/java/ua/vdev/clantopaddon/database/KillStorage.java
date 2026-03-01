package ua.vdev.clantopaddon.database;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class KillStorage {

    private final KillDatabase db;
    private final Map<String, AtomicLong> cache = new ConcurrentHashMap<>();

    public KillStorage(KillDatabase db) {
        this.db = db;
        db.loadAll().forEach((name, kills) -> cache.put(name, new AtomicLong(kills)));
    }

    public void increment(String clanName) {
        String lower = clanName.toLowerCase();
        cache.computeIfAbsent(lower, k -> new AtomicLong(0L)).incrementAndGet();
        db.increment(lower);
    }

    public long getKills(String clanName) {
        AtomicLong count = cache.get(clanName.toLowerCase());
        return count != null ? count.get() : 0L;
    }

    public void deleteClan(String clanName) {
        String lower = clanName.toLowerCase();
        cache.remove(lower);
        db.delete(lower);
    }

    public Map<String, AtomicLong> getAll() {
        return cache;
    }
}