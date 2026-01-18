package com.courier.service.distance;

import org.springframework.stereotype.Component;

@Component("equirectangular")
public class EquirectangularDistanceCalculator implements DistanceCalculator {

    @Override
    public double calculate(double lat1, double lng1, double lat2, double lng2) {
        var lat1Rad = Math.toRadians(lat1);
        var lat2Rad = Math.toRadians(lat2);
        var deltaLat = lat2Rad - lat1Rad;
        var deltaLng = Math.toRadians(lng2 - lng1) * Math.cos((lat1Rad + lat2Rad) / 2);

        return Math.sqrt(deltaLat * deltaLat + deltaLng * deltaLng) * EARTH_RADIUS_METERS;
    }
}
