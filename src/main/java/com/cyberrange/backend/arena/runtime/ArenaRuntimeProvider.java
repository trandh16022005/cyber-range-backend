package com.cyberrange.backend.arena.runtime;

import com.cyberrange.backend.arena.entity.ArenaSession;
import com.cyberrange.backend.arena.enums.ArenaType;
import com.cyberrange.backend.arena.health.ArenaComponentHealth;

import java.util.List;

public interface ArenaRuntimeProvider {

    ArenaType type();

    void prepare(ArenaSession session);

    List<ArenaComponentHealth> inspect(
            ArenaSession session);

    void release(ArenaSession session);

    boolean isReleased(ArenaSession session);
}
