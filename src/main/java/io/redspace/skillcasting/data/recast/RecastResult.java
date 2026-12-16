package io.redspace.skillcasting.data.recast;

public enum RecastResult {
    TIMEOUT,
    USED_ALL_RECASTS,
    DEATH,
    INTERRUPTED;

    public boolean isInterruption() {
        return this == INTERRUPTED || this == DEATH;
    }
}
