package com.courier.service.distance;

public interface DistanceCalculator {

    double EARTH_RADIUS_METERS = 6_371_000;

    double calculate(double lat1, double lng1, double lat2, double lng2);
}
