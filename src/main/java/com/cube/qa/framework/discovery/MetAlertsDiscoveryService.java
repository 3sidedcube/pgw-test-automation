package com.cube.qa.framework.discovery;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Fetches MET Office alert data from the Groundwater API for all communities.
 *
 * <p>No browser required — pure HTTP call.
 * Called from {@link StateDiscoverySetup} before any test runs.
 *
 * <p>Endpoint: {@code GET {apiBaseUrl}/api/v1/communities/{id}/met-office-alerts}
 */
public class MetAlertsDiscoveryService {

    private static final int[]        COMMUNITY_IDS = {1, 2, 3, 4, 5, 6, 7};
    private static final ObjectMapper MAPPER        = new ObjectMapper();

    private final HttpClient httpClient;
    private final String     apiBaseUrl;

    public MetAlertsDiscoveryService(String apiBaseUrl) {
        this.apiBaseUrl = apiBaseUrl.endsWith("/")
                ? apiBaseUrl.substring(0, apiBaseUrl.length() - 1)
                : apiBaseUrl;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    /**
     * Fetches MET Office alerts for all communities via the REST API.
     *
     * @return map from community ID to list of active {@link MetAlertType} values;
     *         empty list means no active alerts for that community
     */
    public Map<Integer, List<MetAlertType>> discoverAll() {
        Map<Integer, List<MetAlertType>> results = new HashMap<>();

        for (int communityId : COMMUNITY_IDS) {
            try {
                List<MetAlertType> alerts = fetchForCommunity(communityId);
                results.put(communityId, alerts);
                System.out.printf("[MET-ALERTS] Community %d: %s%n",
                        communityId,
                        alerts.isEmpty() ? "no alerts" : alerts.toString());
            } catch (Exception e) {
                System.err.printf("[MET-ALERTS] ⚠ Community %d: failed to fetch — %s%n",
                        communityId, e.getMessage());
                results.put(communityId, List.of());
            }
        }

        return results;
    }

    private List<MetAlertType> fetchForCommunity(int communityId) throws Exception {
        String url = apiBaseUrl + "/api/v1/communities/" + communityId + "/met-office-alerts";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("HTTP " + response.statusCode() + " for " + url);
        }

        JsonNode root       = MAPPER.readTree(response.body());
        JsonNode alertsNode = root.path("alerts");

        List<MetAlertType> types = new ArrayList<>();
        if (alertsNode.isArray()) {
            for (JsonNode alert : alertsNode) {
                String typeStr = alert.path("type").asText();
                try {
                    types.add(MetAlertType.valueOf(typeStr));
                } catch (IllegalArgumentException e) {
                    System.err.printf("[MET-ALERTS] ⚠ Community %d: unknown alert type '%s' — skipped%n",
                            communityId, typeStr);
                }
            }
        }

        return types;
    }
}
