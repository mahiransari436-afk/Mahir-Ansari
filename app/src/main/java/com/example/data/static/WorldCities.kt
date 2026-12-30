package com.example.data.static

import com.example.data.model.CityLocation

object WorldCities {
    val ALL = listOf(
        CityLocation("Makkah", "Saudi Arabia", 21.4225, 39.8262, "Asia/Riyadh"),
        CityLocation("Madinah", "Saudi Arabia", 24.4672, 39.6111, "Asia/Riyadh"),
        CityLocation("Riyadh", "Saudi Arabia", 24.7136, 46.6753, "Asia/Riyadh"),
        CityLocation("Dubai", "UAE", 25.2048, 55.2708, "Asia/Dubai"),
        CityLocation("Doha", "Qatar", 25.2854, 51.5310, "Asia/Qatar"),
        CityLocation("Cairo", "Egypt", 30.0444, 31.2357, "Africa/Cairo"),
        CityLocation("Istanbul", "Türkiye", 41.0082, 28.9784, "Europe/Istanbul"),
        CityLocation("Delhi", "India", 28.6139, 77.2090, "Asia/Kolkata"),
        CityLocation("Mumbai", "India", 19.0760, 72.8777, "Asia/Kolkata"),
        CityLocation("Hyderabad", "India", 17.3850, 78.4867, "Asia/Kolkata"),
        CityLocation("Lucknow", "India", 26.8467, 80.9462, "Asia/Kolkata"),
        CityLocation("Kolkata", "India", 22.5726, 88.3639, "Asia/Kolkata"),
        CityLocation("Bengaluru", "India", 12.9716, 77.5946, "Asia/Kolkata"),
        CityLocation("Karachi", "Pakistan", 24.8607, 67.0011, "Asia/Karachi"),
        CityLocation("Lahore", "Pakistan", 31.5497, 74.3436, "Asia/Karachi"),
        CityLocation("Islamabad", "Pakistan", 33.6844, 73.0479, "Asia/Karachi"),
        CityLocation("Dhaka", "Bangladesh", 23.8103, 90.4125, "Asia/Dhaka"),
        CityLocation("Kuala Lumpur", "Malaysia", 3.1390, 101.6869, "Asia/Kuala_Lumpur"),
        CityLocation("Jakarta", "Indonesia", -6.2088, 106.8456, "Asia/Jakarta"),
        CityLocation("Singapore", "Singapore", 1.3521, 103.8198, "Asia/Singapore"),
        CityLocation("London", "United Kingdom", 51.5072, -0.1276, "Europe/London"),
        CityLocation("Paris", "France", 48.8566, 2.3522, "Europe/Paris"),
        CityLocation("Berlin", "Germany", 52.5200, 13.4050, "Europe/Berlin"),
        CityLocation("New York", "USA", 40.7128, -74.0060, "America/New_York"),
        CityLocation("Chicago", "USA", 41.8781, -87.6298, "America/Chicago"),
        CityLocation("Los Angeles", "USA", 34.0522, -118.2437, "America/Los_Angeles"),
        CityLocation("Houston", "USA", 29.7604, -95.3698, "America/Houston"),
        CityLocation("Toronto", "Canada", 43.6532, -79.3832, "America/Toronto"),
        CityLocation("Sydney", "Australia", -33.8688, 151.2093, "Australia/Sydney"),
        CityLocation("Cape Town", "South Africa", -33.9249, 18.4241, "Africa/Johannesburg"),
        CityLocation("Casablanca", "Morocco", 33.5731, -7.5898, "Africa/Casablanca"),
        CityLocation("Lagos", "Nigeria", 6.5244, 3.3792, "Africa/Lagos"),
    )

    val DEFAULT = ALL.first() // Makkah Al-Mukarramah
}
