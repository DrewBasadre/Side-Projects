#!/bin/bash
adb shell su root -c "sqlite3 /data/data/com.floapp.agriflo/databases/flo_database.db \"SELECT COUNT(*) FROM weather_cache WHERE forecastType='DAILY_FORECAST';\""
