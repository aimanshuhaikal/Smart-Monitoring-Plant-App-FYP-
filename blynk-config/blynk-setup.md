# Green+ Hydroponic System - Blynk Setup

This file documents the Blynk template, datastreams, and automation rules used in the Green+ IoT hydroponic monitoring system.

---

## **Blynk Template Info**

| Parameter              | Value                        |
|------------------------|------------------------------|
| Template Name           | GREENPlus                    |
| Template ID             | TMPL6BTOCkZiu               |
| Auth Token (example)    | GTsxChKDhFv6Wy0V2pHN-GnoAeKWed5T |
| Device Type             | ESP32                        |

> **Note:** Do not share your real Auth Token publicly. Use `config.h` to store it securely.  

---

## **Datastreams (Virtual Pins)**

| Virtual Pin | Data Type | Unit       | Purpose / Description                                |
|------------|-----------|-----------|-----------------------------------------------------|
| V0         | Float     | °C        | Temperature reading from DHT11 sensor              |
| V1         | Float     | %         | Humidity reading from DHT11 sensor                 |
| V2         | Integer   | %         | Soil moisture percentage (calculated from ADC)     |
| V4         | Boolean   | ON/OFF    | Manual watering switch to turn pump ON/OFF         |

> Note: V3 is optional if you want to display pump status.

---

## **Automation Rules**

- **Automatic Watering** (handled in ESP32 code):
  1. Pump turns **ON** automatically if soil moisture < 20% and **manual watering is OFF**.
  2. Pump turns **OFF** automatically if soil moisture > 21%.
- **Manual Mode**:
  - Activated by switching **V4 ON** in Blynk app.
  - Overrides automatic watering.
  - Switching **V4 OFF** resumes automatic control.

---

## **Device Configuration Steps**

1. Create a new template in the Blynk app called `GREENPlus`.
2. Add a device type **ESP32**.
3. Add **datastreams** corresponding to the virtual pins:
   - V0 → Temperature (float, °C)
   - V1 → Humidity (float, %)
   - V2 → Soil Moisture (int, %)
   - V4 → Manual Watering (bool, ON/OFF)
4. Use the template ID `TMPL6BTOCkZiu` in your ESP32 code.
5. Assign Blynk widgets in the app to match the datastreams:
   - **Value Display** → V0, V1, V2
   - **Button / Switch** → V4
6. Test the system by running the ESP32 code. Sensor data should appear in the app, and pump control should work according to the rules above.

---

## **Notes / Best Practices**

- Keep **WiFi credentials** and **Auth Token** in `config.h` (do **not** push to GitHub).  
- Use Blynk **web or app dashboard** for monitoring and manual control.  
- You can add optional **V3** to display pump status if desired.

