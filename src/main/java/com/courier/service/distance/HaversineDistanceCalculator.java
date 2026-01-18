package com.courier.service.distance;

import org.springframework.stereotype.Component;

@Component("haversine")
public class HaversineDistanceCalculator implements DistanceCalculator {

    @Override
    public double calculate(double lat1, double lng1, double lat2, double lng2) {
        var lat1Rad = Math.toRadians(lat1);
        var lat2Rad = Math.toRadians(lat2);
        var deltaLat = Math.toRadians(lat2 - lat1);
        var deltaLng = Math.toRadians(lng2 - lng1);

        var a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2)
                + Math.cos(lat1Rad) * Math.cos(lat2Rad)
                * Math.sin(deltaLng / 2) * Math.sin(deltaLng / 2);

        var c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_METERS * c;
    }
}
