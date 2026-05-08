package com.pool.info.domain;

import java.time.LocalTime;

public record PoolSlot(LocalTime time, int capacity, boolean enabled) {
}
