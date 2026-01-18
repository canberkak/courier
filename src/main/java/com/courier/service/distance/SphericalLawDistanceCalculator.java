package com.courier.service.distance;

import org.springframework.stereotype.Component;

@Component("spherical")
public class SphericalLawDistanceCalculator implements DistanceCalculator {

    @Override
    public double calculate(double lat1, double lng1, double lat2, double lng2) {
        var phi1 = Math.toRadians(lat1);
        var phi2 = Math.toRadians(lat2);
        var deltaLng = Math.toRadians(lng2 - lng1);

        var distance = Math.acos(
                Math.sin(phi1) * Math.sin(phi2) +
                Math.cos(phi1) * Math.cos(phi2) * Math.cos(deltaLng)
        ) * EARTH_RADIUS_METERS;

        return Double.isNaN(distance) ? 0 : distance;
    }
}
