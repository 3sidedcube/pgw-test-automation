package com.cube.qa.framework.discovery;

/**
 * Represents the prediction data for a single community + horizon combination,
 * as returned by:
 * {@code GET /api/v1/communities/{id}/predictions}
 *
 * <p>Lower = best case (lower_level), mean = most likely, upper = worst case.
 */
public class CommunityPrediction {

    private final int              communityId;
    private final ForecastHorizon  horizon;

    private final double           lowerValue;
    private final String           lowerTrend;
    private final GroundwaterStatus lowerStatus;

    private final double           meanValue;
    private final String           meanTrend;
    private final GroundwaterStatus meanStatus;

    private final double           upperValue;
    private final String           upperTrend;
    private final GroundwaterStatus upperStatus;

    public CommunityPrediction(
            int communityId, ForecastHorizon horizon,
            double lowerValue, String lowerTrend, GroundwaterStatus lowerStatus,
            double meanValue,  String meanTrend,  GroundwaterStatus meanStatus,
            double upperValue, String upperTrend, GroundwaterStatus upperStatus) {

        this.communityId  = communityId;
        this.horizon      = horizon;
        this.lowerValue   = lowerValue;
        this.lowerTrend   = lowerTrend;
        this.lowerStatus  = lowerStatus;
        this.meanValue    = meanValue;
        this.meanTrend    = meanTrend;
        this.meanStatus   = meanStatus;
        this.upperValue   = upperValue;
        this.upperTrend   = upperTrend;
        this.upperStatus  = upperStatus;
    }

    public int              getCommunityId()  { return communityId; }
    public ForecastHorizon  getHorizon()      { return horizon; }

    public double           getLowerValue()   { return lowerValue; }
    public String           getLowerTrend()   { return lowerTrend; }
    public GroundwaterStatus getLowerStatus() { return lowerStatus; }

    public double           getMeanValue()    { return meanValue; }
    public String           getMeanTrend()    { return meanTrend; }
    public GroundwaterStatus getMeanStatus()  { return meanStatus; }

    public double           getUpperValue()   { return upperValue; }
    public String           getUpperTrend()   { return upperTrend; }
    public GroundwaterStatus getUpperStatus() { return upperStatus; }

    @Override
    public String toString() {
        return String.format("CommunityPrediction{community=%d, horizon=%s, mean=%.3f(%s, %s)}",
                communityId, horizon, meanValue, meanStatus, meanTrend);
    }
}
