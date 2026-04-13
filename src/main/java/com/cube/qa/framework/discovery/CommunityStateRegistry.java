package com.cube.qa.framework.discovery;

import org.testng.SkipException;

import java.util.ArrayList;
import java.util.List;

/**
 * Suite-scoped singleton holding all community states discovered before
 * the test suite runs.
 *
 * Test classes call the {@code require*()} methods to obtain the right community
 * ID; if the required state doesn't exist in any community a {@link SkipException}
 * is thrown and TestNG marks the test as skipped rather than failed.
 */
public class CommunityStateRegistry {

    private static final List<CommunityState> STATES = new ArrayList<>();

    private CommunityStateRegistry() {}

    // ── Population ────────────────────────────────────────────────────────────

    public static void register(List<CommunityState> discovered) {
        STATES.clear();
        if (discovered != null) {
            STATES.addAll(discovered);
        }
    }

    public static boolean isPopulated() {
        return !STATES.isEmpty();
    }

    public static List<CommunityState> all() {
        return new ArrayList<>(STATES);
    }

    // ── Status-based lookups ──────────────────────────────────────────────────

    /**
     * Returns the first community whose groundwater status matches.
     * Throws {@link SkipException} if none found.
     */
    public static CommunityState requireStatus(GroundwaterStatus status) {
        return STATES.stream()
                .filter(s -> s.getStatus() == status)
                .findFirst()
                .orElseThrow(() -> new SkipException(
                        "⏭ SKIPPED: No community found with status=" + status));
    }

    /**
     * Returns the first community matching both status AND trend.
     * Throws {@link SkipException} if no such combination is available.
     */
    public static CommunityState requireStatusAndTrend(GroundwaterStatus status, Trend trend) {
        return STATES.stream()
                .filter(s -> s.getStatus() == status && s.getTrend() == trend)
                .findFirst()
                .orElseThrow(() -> new SkipException(
                        "⏭ SKIPPED: No community found with status=" + status
                                + " AND trend=" + trend));
    }

    // ── Trend-based lookups ───────────────────────────────────────────────────

    /** Returns the first community with the given trend. */
    public static CommunityState requireTrend(Trend trend) {
        return STATES.stream()
                .filter(s -> s.getTrend() == trend)
                .findFirst()
                .orElseThrow(() -> new SkipException(
                        "⏭ SKIPPED: No community found with trend=" + trend));
    }

    // ── EA alerts ─────────────────────────────────────────────────────────────

    /** Returns the first community that has one or more active EA alerts. */
    public static CommunityState requireEaAlerts() {
        return STATES.stream()
                .filter(CommunityState::hasEaAlerts)
                .findFirst()
                .orElseThrow(() -> new SkipException(
                        "⏭ SKIPPED: No community found with any EA alerts"));
    }

    /** Returns the first community that has NO active EA alerts (for empty-state testing). */
    public static CommunityState requireNoEaAlerts() {
        return STATES.stream()
                .filter(s -> !s.hasEaAlerts())
                .findFirst()
                .orElseThrow(() -> new SkipException(
                        "⏭ SKIPPED: All communities have EA alerts – cannot test empty state"));
    }

    /** Returns the first community with a specific EA alert type. */
    public static CommunityState requireEaAlertType(EaAlertType type) {
        return STATES.stream()
                .filter(s -> s.hasEaAlertType(type))
                .findFirst()
                .orElseThrow(() -> new SkipException(
                        "⏭ SKIPPED: No community found with EA alert type=" + type));
    }

    // ── MET alerts ────────────────────────────────────────────────────────────

    /** Returns the first community that has one or more active MET warnings. */
    public static CommunityState requireMetAlerts() {
        return STATES.stream()
                .filter(CommunityState::hasMetAlerts)
                .findFirst()
                .orElseThrow(() -> new SkipException(
                        "⏭ SKIPPED: No community found with any MET alerts"));
    }

    /** Returns the first community that has NO active MET warnings (for empty-state testing). */
    public static CommunityState requireNoMetAlerts() {
        return STATES.stream()
                .filter(s -> !s.hasMetAlerts())
                .findFirst()
                .orElseThrow(() -> new SkipException(
                        "⏭ SKIPPED: All communities have MET alerts – cannot test empty state"));
    }

    /** Returns the first community with a specific MET alert type. */
    public static CommunityState requireMetAlertType(MetAlertType type) {
        return STATES.stream()
                .filter(s -> s.hasMetAlertType(type))
                .findFirst()
                .orElseThrow(() -> new SkipException(
                        "⏭ SKIPPED: No community found with MET alert type=" + type));
    }
}
