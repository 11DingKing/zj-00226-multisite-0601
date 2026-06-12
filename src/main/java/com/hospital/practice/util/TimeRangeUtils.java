package com.hospital.practice.util;

import java.time.LocalDateTime;

public final class TimeRangeUtils {

    private TimeRangeUtils() {
    }

    public static void validateTimeRange(LocalDateTime startTime, LocalDateTime endTime, String context) {
        if (startTime == null) {
            throw new RuntimeException(context + "：开始时间不能为空");
        }
        if (endTime == null) {
            throw new RuntimeException(context + "：结束时间不能为空");
        }
        if (!startTime.isBefore(endTime)) {
            throw new RuntimeException(context + "：开始时间必须早于结束时间（"
                    + startTime + " ~ " + endTime + "），跨午夜时段请将结束时间设为次日");
        }
    }

    public static boolean overlaps(LocalDateTime startA, LocalDateTime endA,
                                   LocalDateTime startB, LocalDateTime endB) {
        validateTimeRange(startA, endA, "时段A");
        validateTimeRange(startB, endB, "时段B");
        return startA.isBefore(endB) && startB.isBefore(endA);
    }

    public static boolean isStrictlyAdjacent(LocalDateTime startA, LocalDateTime endA,
                                             LocalDateTime startB, LocalDateTime endB) {
        validateTimeRange(startA, endA, "时段A");
        validateTimeRange(startB, endB, "时段B");
        return endA.equals(startB) || endB.equals(startA);
    }
}
