package com.cube.qa.framework.discovery;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Fetches prediction data from the Groundwater API for all communities
 * and returns a flat list of {@link CommunityPrediction} records.
 *
 * <p>No browser is required — this is a pure HTTP call.
 * Called from {@link StateDiscoverySetup} before any test runs.
 *
 * <p>Endpoint: {@code GET {apiBaseUrl}/api/v1/communities/{id}/predictions}
 */
public class PredictionsDiscoveryService {

    private static final int[]      COMMUNITY_IDS = {1, 2, 3, 4, 5, 6, 7};
    private static final ObjectMapper MAPPER       = new ObjectMapper();

    private final HttpClient httpClient;
    private final String     apiBaseUrl;

    public PredictionsDiscoveryService(String apiBaseUrl) {
        this.apiBaseUrl = apiBaseUrl.endsWith("/")
                ? apiBaseUrl.substring(0, apiBaseUrl.length() - 1)
                : apiBaseUrl;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    /**
     * Fetches predictions for all communities and returns a flat list.
     * Communities or horizons that fail to parse are logged and skipped.
     */
    public List<CommunityPrediction> discoverAll() {
        List<CommunityPrediction> results = new ArrayList<>();

        for (int communityId : COMMUNITY_IDS) {
            try {
                List<CommunityPrediction> preds = fetchForCommunity(communityId);
                results.addAll(preds);
                System.out.printf("[PREDICTIONS] Community %d: %d horizons loaded%n",
                        communityId, preds.size());
            } catch (Exception e) {
                System.err.printf("[PREDICTIONS] ⚠ Community %d: failed to fetch — %s%n",
                        communityId, e.getMessage());
            }
        }

        printSummary(results);
        return results;
    }

    private List<CommunityPrediction> fetchForCommunity(int communityId) throws Exception {
        String url = apiBaseUrl + "/api/v1/communities/" + communityId + "/predictions";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("HTTP " + response.statusCode() + " for " + url);
        }

        JsonNode root = MAPPER.readTree(response.body());
        List<CommunityPrediction> predictions = new ArrayList<>();

        if (root.isArray()) {
            for (JsonNode horizonNode : root) {
                try {
                    predictions.add(parsePrediction(communityId, horizonNode));
                } catch (Exception e) {
                    System.err.printf("[PREDICTIONS] ⚠ Community %d: could not parse horizon — %s%n",
                            communityId, e.getMessage());
                }
            }
        }

        return predictions;
    }

    private CommunityPrediction parsePrediction(int communityId, JsonNode node) {
        ForecastHorizon horizon = ForecastHorizon.fromApiKey(node.path("horizon").asText());

        JsonNode predicted = node.path("predicted");

        JsonNode lower = predicted.path("lower_level");
        JsonNode mean  = predicted.path("mean_level");
        JsonNode upper = predicted.path("upper_level");

        return new CommunityPrediction(
                communityId,
                horizon,
                lower.path("value").asDouble(),
                lower.path("trend").asText(""),
                statusFromApi(lower.path("alert_status").asText()),
                mean.path("value").asDouble(),
                mean.path("trend").asText(""),
                statusFromApi(mean.path("alert_status").asText()),
                upper.path("value").asDouble(),
                upper.path("trend").asText(""),
                statusFromApi(upper.path("alert_status").asText())
        );
    }

    /**
     * Maps API status strings (CLEAR / ALERT / WARNING) to {@link GroundwaterStatus}.
     */
    private static GroundwaterStatus statusFromApi(String apiStatus) {
        if (apiStatus == null) return GroundwaterStatus.UNKNOWN;
        switch (apiStatus.toUpperCase()) {
            case "ALERT":   return GroundwaterStatus.FLOOD_ALERT;
            case "WARNING": return GroundwaterStatus.FLOOD_WARNING;
            case "CLEAR":   return GroundwaterStatus.ALL_CLEAR;
            default:        return GroundwaterStatus.UNKNOWN;
        }
    }

    private void printSummary(List<CommunityPrediction> predictions) {
        System.out.println("[PREDICTIONS] ─────────────────────────────────────────────");
        System.out.printf("[PREDICTIONS]  %-10s  %-12s  %-14s  %-14s  %-14s%n",
                "Community", "Horizon", "Lower", "Mean", "Upper");
        System.out.println("[PREDICTIONS] ─────────────────────────────────────────────");
        for (CommunityPrediction p : predictions) {
            System.out.printf("[PREDICTIONS]  %-10d  %-12s  %-14s  %-14s  %-14s%n",
                    p.getCommunityId(),
                    p.getHorizon(),
                    p.getLowerStatus(),
                    p.getMeanStatus(),
                    p.getUpperStatus());
        }
        System.out.println("[PREDICTIONS] ─────────────────────────────────────────────");
    }
}
