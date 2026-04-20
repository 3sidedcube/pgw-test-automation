package com.cube.qa.framework.discovery;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;

/**
 * Snapshot of a single community's live groundwater and alert state,
 * captured by {@link StateDiscoveryService} before the suite runs.
 */
public class CommunityState {

    private final int communityId;
    private final GroundwaterStatus status;
    private final Trend trend;
    private final List<EaAlertType> eaAlerts;    // empty = no EA alerts active
    private final List<MetAlertType> metAlerts;  // empty = no MET alerts active

    @JsonCreator
    public CommunityState(
            @JsonProperty("communityId")  int communityId,
            @JsonProperty("status")       GroundwaterStatus status,
            @JsonProperty("trend")        Trend trend,
            @JsonProperty("eaAlerts")     List<EaAlertType> eaAlerts,
            @JsonProperty("metAlerts")    List<MetAlertType> metAlerts) {
        this.communityId = communityId;
        this.status       = status       != null ? status       : GroundwaterStatus.UNKNOWN;
        this.trend        = trend        != null ? trend        : Trend.UNKNOWN;
        this.eaAlerts     = eaAlerts     != null ? new ArrayList<>(eaAlerts)  : new ArrayList<>();
        this.metAlerts    = metAlerts    != null ? new ArrayList<>(metAlerts) : new ArrayList<>();
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public int getCommunityId()              { return communityId; }
    public GroundwaterStatus getStatus()     { return status; }
    public Trend getTrend()                  { return trend; }
    public List<EaAlertType> getEaAlerts()   { return new ArrayList<>(eaAlerts); }
    public List<MetAlertType> getMetAlerts() { return new ArrayList<>(metAlerts); }

    // ── Factory helpers ───────────────────────────────────────────────────────

    /** Returns a new {@code CommunityState} with the MET alerts replaced. */
    public CommunityState withMetAlerts(List<MetAlertType> newMetAlerts) {
        return new CommunityState(communityId, status, trend, eaAlerts, newMetAlerts);
    }

    // ── Convenience helpers ───────────────────────────────────────────────────

    public boolean hasEaAlerts()                          { return !eaAlerts.isEmpty(); }
    public boolean hasMetAlerts()                         { return !metAlerts.isEmpty(); }
    public boolean hasEaAlertType(EaAlertType type)       { return eaAlerts.contains(type); }
    public boolean hasMetAlertType(MetAlertType type)     { return metAlerts.contains(type); }

    @Override
    public String toString() {
        return String.format("Community %-2d | status=%-13s | trend=%-10s | ea=%-40s | met=%s",
                communityId, status, trend,
                eaAlerts.isEmpty()  ? "none" : eaAlerts.toString(),
                metAlerts.isEmpty() ? "none" : metAlerts.toString());
    }
}
