package com.cyberrange.backend.arena.health;

import com.cyberrange.backend.arena.entity.ArenaSession;
import com.cyberrange.backend.arena.enums.ArenaComponent;

public interface ArenaHealthProbe {

    ArenaComponent component();

    ArenaComponentHealth check(ArenaSession session);
}
