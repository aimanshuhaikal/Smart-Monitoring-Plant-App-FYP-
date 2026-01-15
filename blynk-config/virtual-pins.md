# Green+ Hydroponic System - Virtual Pins Documentation

This file documents all the virtual pins used in the Green+ IoT hydroponic monitoring system in the Blynk app.  
It is based directly on the ESP32 firmware (`greenplus.ino`).

---

## **Virtual Pin Mapping**

| Virtual Pin | Purpose                | Description / Function                                      |
|------------|-----------------------|-------------------------------------------------------------|
| V0         | Temperature           | Sends temperature reading from DHT11 (°C) to Blynk app.    |
| V1         | Humidity              | Sends humidity reading from DHT11 (%) to Blynk app.        |
| V2         | Soil Moisture         | Sends soil moisture % (calculated from ADC) to Blynk app. |
| V4         | Manual Watering       | Switch/Button in Blynk to turn pump ON/OFF manually.       |

> Note: V3 is not used in this code — you can add it if you want to display Pump Status separately in the app.

---

## **How it works**
1. **V0-V2**: Sensor values are automatically updated to the app every 2 seconds (`SAMPLE_MS = 2000`).  
2. **V4**: Manual control:
   - Turning it ON (`1`) will immediately activate the pump regardless of soil moisture.
   - Turning it OFF (`0`) will stop the pump and resume automatic control.  
3. **Automatic Pump Control**:
   - Pump turns ON automatically if soil moisture < 20% and not in manual mode.
   - Pump turns OFF automatically if soil moisture > 21%.

---

## **References**
- `greenplus.ino` → ESP32 firmware handling sensors and pump logic.  
- `blynk-setup.md` → Blynk Template ID, datastreams, and any automation rules.  

