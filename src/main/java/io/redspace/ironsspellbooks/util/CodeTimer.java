package io.redspace.ironsspellbooks.util;

import java.util.ArrayList;
import java.util.List;

public class CodeTimer {
    private record Timing(String name, long nanos) {}
    private final List<Timing> timing = new ArrayList<>();

    public CodeTimer() { add("START"); }

    public void add(String name) {
        timing.add(new Timing(name, System.nanoTime()));
    }

    public String getOutput(String delimiter) {
        StringBuilder sb = new StringBuilder();
        long itemDelta = 0;
        long totalDelta = 0;
        for (int i = 1; i < timing.size(); i++) {
            var last = timing.get(i - 1);
            var item = timing.get(i);
            itemDelta = item.nanos() - last.nanos();
            totalDelta += itemDelta;
            sb.append(String.format("%s%s%s%s%f%s%f\n", last.name(), delimiter, item.name(), delimiter,
                    itemDelta / 1000000d, delimiter, totalDelta / 1000000d));
        }
        return sb.toString();
    }

    @Override
    public String toString() { return getOutput("\t"); }
}
