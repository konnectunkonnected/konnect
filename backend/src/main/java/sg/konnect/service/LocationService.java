package sg.konnect.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Service for location-based calculations
 * Critical for blue-collar job matching where distance matters
 */
@Service
@Slf4j
public class LocationService {
    
    private static final double EARTH_RADIUS_KM = 6371.0;
    
    /**
     * Calculate distance between two points using Haversine formula
     * @param lat1 Latitude of point 1
     * @param lon1 Longitude of point 1
     * @param lat2 Latitude of point 2
     * @param lon2 Longitude of point 2
     * @return Distance in kilometers
     */
    public double calculateDistance(BigDecimal lat1, BigDecimal lon1, BigDecimal lat2, BigDecimal lon2) {
        if (lat1 == null || lon1 == null || lat2 == null || lon2 == null) {
            return Double.MAX_VALUE;
        }
        
        double dLat = Math.toRadians(lat2.doubleValue() - lat1.doubleValue());
        double dLon = Math.toRadians(lon2.doubleValue() - lon1.doubleValue());
        
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(Math.toRadians(lat1.doubleValue())) * 
                   Math.cos(Math.toRadians(lat2.doubleValue())) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return EARTH_RADIUS_KM * c;
    }
    
    /**
     * Calculate estimated commute time in minutes
     * Assumes average speed based on Singapore context
     * @param distanceKm Distance in kilometers
     * @return Estimated time in minutes
     */
    public int estimateCommuteTime(double distanceKm) {
        // Singapore average:
        // - Within 5km: Public transport ~20 min, Car ~15 min
        // - 5-15km: Public transport ~40 min, Car ~25 min
        // - 15+ km: Public transport ~60 min, Car ~40 min
        
        if (distanceKm <= 5) {
            return (int) (distanceKm * 4); // ~20 min for 5km
        } else if (distanceKm <= 15) {
            return (int) (20 + (distanceKm - 5) * 3); // ~40 min for 10km
        } else {
            return (int) (50 + (distanceKm - 15) * 2); // ~60 min for 15km+
        }
    }
    
    /**
     * Check if location is within acceptable distance
     * @param distance Distance in kilometers
     * @param maxDistance Maximum acceptable distance
     * @return true if within range
     */
    public boolean isWithinRange(double distance, int maxDistance) {
        return distance <= maxDistance;
    }
    
    /**
     * Get distance category for display
     * @param distanceKm Distance in kilometers
     * @return Human-readable distance category
     */
    public String getDistanceCategory(double distanceKm) {
        if (distanceKm < 2) {
            return "Very Close";
        } else if (distanceKm < 5) {
            return "Nearby";
        } else if (distanceKm < 10) {
            return "Moderate Distance";
        } else if (distanceKm < 20) {
            return "Far";
        } else {
            return "Very Far";
        }
    }
    
    /**
     * Format distance for display
     * @param distanceKm Distance in kilometers
     * @return Formatted string
     */
    public String formatDistance(double distanceKm) {
        if (distanceKm < 1) {
            return String.format("%.0fm", distanceKm * 1000);
        } else {
            return String.format("%.1fkm", distanceKm);
        }
    }
}

