package com.cube.qa.framework.discovery;

import org.testng.SkipException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Suite-scoped singleton that holds all community prediction data fetched
 * from the API before the suite runs.
 *
 * <p>Test classes call the {@code require*()} methods to obtain a
 * {@link CommunityPrediction} matching their needs; if no community satisfies
 * the condition a {@link SkipException} is thrown and TestNG marks the test
 * as skipped rather than failed.
 *
 * <p>The registry is populated by {@link PredictionsDiscoveryService} inside
 * {@link StateDiscoverySetup}.
 */
public class PredictionsRegistry {

    private static final List<CommunityPrediction> PREDICTIONS = new ArrayList<>();

    private PredictionsRegistry() {}

    // ── Population ────────────────────────────────────────────────────────────

    public static void register(List<CommunityPrediction> predictions) {
        PREDICTIONS.clear();
        if (predictions != null) {
            PREDICTIONS.addAll(predictions);
        }
    }

    public static boolean isPopulated() {
        return !PREDICTIONS.isEmpty();
    }

    public static List<CommunityPrediction> all() {
        return new ArrayList<>(PREDICTIONS);
    }

    // ── Direct lookup ─────────────────────────────────────────────────────────

    /**
     * Returns the prediction for the given community + horizon pair.
     * Throws {@link SkipException} if not found.
     */
    public static CommunityPrediction getPrediction(int communityId, ForecastHorizon horizon) {
        return PREDICTIONS.stream()
                .filter(p -> p.getCommunityId() == communityId && p.getHorizon() == horizon)
                .findFirst()
                .orElseThrow(() -> new SkipException(
                        "⏭ SKIPPED: No prediction found for community=" + communityId
                                + ", horizon=" + horizon));
    }

    // ── Mean-status lookups ───────────────────────────────────────────────────

    /**
     * Returns the first prediction (any horizon) whose mean_level status matches.
     * Use {@link #requireCommunityWithMeanStatus(ForecastHorizon, GroundwaterStatus)}
     * to restrict to a specific horizon.
     */
    public static CommunityPrediction requireMeanStatus(GroundwaterStatus status) {
        return PREDICTIONS.stream()
                .filter(p -> p.getMeanStatus() == status)
                .findFirst()
                .orElseThrow(() -> new SkipException(
                        "⏭ SKIPPED: No prediction found with mean status=" + status));
    }

    /**
     * Returns the first prediction for the given horizon whose mean_level status matches.
     */
    public static CommunityPrediction requireCommunityWithMeanStatus(
            ForecastHorizon horizon, GroundwaterStatus status) {
        return PREDICTIONS.stream()
                .filter(p -> p.getHorizon() == horizon && p.getMeanStatus() == status)
                .findFirst()
                .orElseThrow(() -> new SkipException(
                        "⏭ SKIPPED: No community found with horizon=" + horizon
                                + " AND mean status=" + status));
    }

    /**
     * Returns the first prediction for the given horizon that has ALL THREE scenario
     * statuses span more than one threshold (i.e. lower != upper status).
     * Used to test that scenario badges independently reflect the correct status.
     */
    public static CommunityPrediction requireSpanningScenarios(ForecastHorizon horizon) {
        return PREDICTIONS.stream()
                .filter(p -> p.getHorizon() == horizon
                        && p.getLowerStatus() != p.getUpperStatus())
                .findFirst()
                .orElseThrow(() -> new SkipException(
                        "⏭ SKIPPED: No community found with spanning forecast scenarios "
                                + "for horizon=" + horizon));
    }

    // ── Trend-based lookups ───────────────────────────────────────────────────

    /**
     * Returns the first prediction at the given horizon whose mean_level trend
     * matches the supplied trend string (case-insensitive).
     * API trend values: "Falling", "Steadily falling", "Slowly falling", "Steady",
     * "Slowly rising", "Rapidly rising", "Rapidly falling".
     */
    public static CommunityPrediction requireMeanTrend(ForecastHorizon horizon, String trendText) {
        return PREDICTIONS.stream()
                .filter(p -> p.getHorizon() == horizon
                        && trendText.equalsIgnoreCase(p.getMeanTrend()))
                .findFirst()
                .orElseThrow(() -> new SkipException(
                        "⏭ SKIPPED: No community found with horizon=" + horizon
                                + " AND mean trend='" + trendText + "'"));
    }

    /**
     * Returns the first prediction (any horizon) whose mean_level trend contains the
     * given keyword (case-insensitive). Useful for broad matches like "rising" or "falling".
     */
    public static CommunityPrediction requireMeanTrendContaining(String keyword) {
        return PREDICTIONS.stream()
                .filter(p -> p.getMeanTrend() != null
                        && p.getMeanTrend().toLowerCase().contains(keyword.toLowerCase()))
                .findFirst()
                .orElseThrow(() -> new SkipException(
                        "⏭ SKIPPED: No prediction found with mean trend containing '"
                                + keyword + "'"));
    }

    // ── Horizon-scoped community lookup ──────────────────────────────────────

    /**
     * Returns the community ID of the first prediction matching the given horizon
     * and mean status. Convenience wrapper used by tests that only need the ID.
     */
    public static int requireCommunityId(ForecastHorizon horizon, GroundwaterStatus status) {
        return requireCommunityWithMeanStatus(horizon, status).getCommunityId();
    }
}
