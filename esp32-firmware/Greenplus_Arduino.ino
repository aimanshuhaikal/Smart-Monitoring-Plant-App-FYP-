#define BLYNK_TEMPLATE_ID   "TMPL6BTOCkZiu"
#define BLYNK_TEMPLATE_NAME "GREENPlus"
#define BLYNK_AUTH_TOKEN    "GTsxChKDhFv6Wy0V2pHN-GnoAeKWed5T"

#define BLYNK_PRINT Serial

#include <WiFi.h>
#include <BlynkSimpleEsp32.h>
#include <DHT.h>

/* ---------- Wi-Fi ---------- */
char ssid[] = "Manshu's";
char pass[] = "12345678";   // 2.4 GHz only

/* ---------- Pins ---------- */
const uint8_t PIN_DHT   = 4;    // DHT11 data
const uint8_t PIN_SOIL  = 35;   // Soil sensor analog input
const uint8_t PIN_RELAY = 5;    // Relay

#define DHTTYPE DHT11
DHT dht(PIN_DHT, DHTTYPE);

/* ---------- Soil calibration ---------- */
int SOIL_ADC_DRY = 4095;
int SOIL_ADC_WET = 1200;   // Wet value, adjust as needed

/* ---------- Relay polarity ---------- */
const bool RELAY_ACTIVE_LOW = true;

BlynkTimer timer;
const unsigned long SAMPLE_MS = 2000;

/* ---------- Helpers ---------- */
int soilPercentFromADC(int adc) {
  int pct = map(adc, SOIL_ADC_DRY, SOIL_ADC_WET, 0, 100);
  if (pct < 0) pct = 0;
  if (pct > 100) pct = 100;
  return pct;
}

/* ---------- Watering / Mode State ---------- */
bool pumpOn = false;
bool manualWatering = false;        // manual mode active flag

#define VPIN_MANUAL_WATERING V4     // Use a Switch/Button on V4 in your app

/* ---------- Manual Control via Blynk ---------- */
BLYNK_WRITE(VPIN_MANUAL_WATERING) {
  int state = param.asInt();
  manualWatering = (state == 1);
  if (manualWatering) {
    // Manual mode - turn water ON
    if (RELAY_ACTIVE_LOW) digitalWrite(PIN_RELAY, HIGH);
    else                  digitalWrite(PIN_RELAY, LOW);
    pumpOn = true;
  } else {
    // Exiting manual mode - always turn water OFF
    if (RELAY_ACTIVE_LOW) digitalWrite(PIN_RELAY, LOW);
    else                  digitalWrite(PIN_RELAY, HIGH);
    pumpOn = false;
  }
}

/* ---------- Read & push sensors, auto relay control ---------- */
void readAndSend() {
  float h  = dht.readHumidity();
  float tC = dht.readTemperature();
  int soilADC = analogRead(PIN_SOIL);  // 0..4095
  int soilPct = soilPercentFromADC(soilADC);

  // Automatic relay control, only when not in manual mode
  if (!manualWatering) {
    if (soilPct < 20 && !pumpOn) {
      if (RELAY_ACTIVE_LOW) digitalWrite(PIN_RELAY, HIGH);
      else                  digitalWrite(PIN_RELAY, LOW);
      pumpOn = true;
    } else if (soilPct > 21 && pumpOn) {
      if (RELAY_ACTIVE_LOW) digitalWrite(PIN_RELAY, LOW);
      else                  digitalWrite(PIN_RELAY, HIGH);
      pumpOn = false;
    }
  }

  // Send sensor status to app
  Blynk.virtualWrite(V0, isnan(tC) ? -999 : tC);
  Blynk.virtualWrite(V1, isnan(h)  ? -999 : h);
  Blynk.virtualWrite(V2, soilPct);

#if defined(BLYNK_PRINT)
  Serial.print(F("[Blynk] T=")); Serial.print(isnan(tC) ? -999 : tC, 1);
  Serial.print(F("C  H="));      Serial.print(isnan(h) ? -999 : h, 1);
  Serial.print(F("%%  SoilADC="));Serial.print(soilADC);
  Serial.print(F("  Soil%%="));   Serial.print(soilPct);
  Serial.print(F("  Pump="));    Serial.println(pumpOn ? "ON" : "OFF");
#endif
}

/* ---------- Setup ---------- */
void setup() {
  Serial.begin(115200);
  delay(200);

  pinMode(PIN_RELAY, OUTPUT);
  digitalWrite(PIN_RELAY, HIGH); // ON if active-LOW (optional: startup blink)
  delay(2000);
  digitalWrite(PIN_RELAY, LOW);  // OFF

  dht.begin();
  Blynk.begin(BLYNK_AUTH_TOKEN, ssid, pass);

  timer.setInterval(SAMPLE_MS, readAndSend);

  Serial.println(F("\nESP32 Blynk Sensors Start"));
}

/* ---------- Loop ---------- */
void loop() {
  Blynk.run();
  timer.run();
}
