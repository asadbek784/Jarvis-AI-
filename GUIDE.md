# ⚡ JARVIS AI - To'liq Qo'llanma

## 📋 Loyiha haqida

JARVIS AI - bu Android telefoningizni ovozli boshqarish, SMS yuborish, qo'ng'iroq qilish, 
eslatmalar o'rnatish va veb-saytlar yaratish imkonini beruvchi sun'iy intellekt yordamchi.

---

## 🗂 Loyiha strukturasi

```
JARVIS-AI/
├── android-app/              # Android ilova (Java)
│   └── app/src/main/
│       ├── java/com/jarvis/ai/
│       │   ├── MainActivity.java          # Asosiy ekran
│       │   ├── SettingsActivity.java      # Sozlamalar ekrani
│       │   ├── core/ApiService.java       # Server bilan HTTP aloqa
│       │   ├── voice/VoiceManager.java    # Ovoz aniqlash + TTS
│       │   ├── phone/PhoneController.java # Qo'ng'iroq, SMS, kontaktlar
│       │   ├── phone/NotificationService.java # Fon xizmati
│       │   ├── automation/AutomationScheduler.java # Alarmlar
│       │   └── generator/WebGenerator.java # Sayt yaratish
│       ├── res/
│       │   ├── layout/activity_main.xml   # Asosiy ekran dizayni
│       │   ├── layout/activity_settings.xml
│       │   ├── drawable/                  # Tugmalar, ikonalar
│       │   └── values/                    # Ranglar, matnlar, temalar
│       └── AndroidManifest.xml
│
├── backend/                  # Node.js server
│   ├── server.js             # Express server
│   ├── package.json
│   ├── .env.example          # Muhit o'zgaruvchilari namunasi
│   └── routes/
│       ├── chat.js           # AI suhbat API
│       ├── command.js        # Buyruq tahlil API
│       ├── website.js        # Sayt yaratish API
│       └── automation.js     # Vazifalar API
│
└── GUIDE.md                  # Ushbu qo'llanma
```

---

## 🖥️ BACKEND O'RNATISH

### 1. Talablar
- **Node.js** 18+ (https://nodejs.org)
- **Anthropic API kaliti** (https://console.anthropic.com)
- Kompyuter (Windows/Mac/Linux) yoki VPS server

### 2. O'rnatish

```bash
# Backend papkasiga kiring
cd JARVIS-AI/backend

# Kutubxonalarni o'rnatish
npm install

# .env faylini yaratish
cp .env.example .env
```

### 3. .env faylini tahrirlash

`.env` faylini matn muharririda oching va to'ldiring:

```env
PORT=3000
ANTHROPIC_API_KEY=sk-ant-api03-SIZNING_KALITINGIZ
CLAUDE_MODEL=claude-3-haiku-20240307
API_KEY=
```

> 💡 **Anthropic API kalitini olish:**
> 1. https://console.anthropic.com saytiga kiring
> 2. "API Keys" bo'limiga o'ting
> 3. "Create Key" tugmasini bosing
> 4. Kalitni nusxalab .env ga qo'ying

### 4. Serverni ishga tushirish

```bash
# Oddiy ishga tushirish
node server.js

# Yoki development rejimida (avtomatik qayta yuklash)
npm run dev
```

Muvaffaqiyatli bo'lsa quyidagini ko'rasiz:
```
⚡ JARVIS AI Server ishga tushdi!
📡 Manzil: http://0.0.0.0:3000
```

### 5. Serverni tekshirish

Brauzerda oching: `http://localhost:3000`

```json
{
  "name": "JARVIS AI Server",
  "status": "ishlayapti"
}
```

---

## 📱 ANDROID ILOVA - AIDE PRO DA O'RNATISH

### AIDE Pro nima?
AIDE Pro - Android telefonning o'zida Java/Android ilovalarini yozish va qurishga imkon beruvchi IDE.

### 1. AIDE Pro o'rnatish
1. Play Store dan **AIDE Pro** yuklab oling
2. Ilovani oching va litsenziyani faollashtiring

### 2. Yangi loyiha yaratish

1. AIDE Pro ni oching
2. **"New Project"** → **"Android App"** tanlang
3. Loyiha nomi: `JARVIS-AI`
4. Package name: `com.jarvis.ai`
5. **"Create"** tugmasini bosing

### 3. Fayllarni AIDE ga ko'chirish

**Usul 1 - Qo'lda nusxalash:**

Har bir Java faylni AIDE da ochib, bizning kod bilan almashtiring:

| AIDE fayli | Bizning fayl |
|-----------|-------------|
| `src/com/jarvis/ai/MainActivity.java` | `android-app/.../MainActivity.java` |
| (yangi fayl) `core/ApiService.java` | `android-app/.../core/ApiService.java` |
| (yangi fayl) `voice/VoiceManager.java` | `android-app/.../voice/VoiceManager.java` |
| (yangi fayl) `phone/PhoneController.java` | `android-app/.../phone/PhoneController.java` |
| (yangi fayl) `phone/NotificationService.java` | `android-app/.../phone/NotificationService.java` |
| (yangi fayl) `automation/AutomationScheduler.java` | `android-app/.../AutomationScheduler.java` |
| (yangi fayl) `generator/WebGenerator.java` | `android-app/.../generator/WebGenerator.java` |
| `res/layout/activity_main.xml` | `res/layout/activity_main.xml` |
| `AndroidManifest.xml` | `android-app/.../AndroidManifest.xml` |

**Usul 2 - File Manager orqali:**

1. Telefonning **File Manager** ni oching
2. `Android/data/com.aide.free/files/projects/` papkasiga o'ting
3. `JARVIS-AI` papkasi yarating
4. Barcha fayllarni shu papkaga ko'chiring
5. AIDE da **"Open Project"** → `JARVIS-AI` ni tanlang

### 4. build.gradle sozlash

AIDE da `build.gradle` ni oching va dependencies qo'shing:

```gradle
dependencies {
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'com.google.android.material:material:1.11.0'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
}
```

### 5. AndroidManifest.xml

`AndroidManifest.xml` faylini to'liq almashtirib qo'ying (loyihadagi fayl tayyor).

### 6. Ilovani build qilish

AIDE da:
1. Yuqoridagi **▶ (Play)** tugmasini bosing
2. Birinchi marta build qilish 5-10 daqiqa ketadi
3. Xatolar bo'lsa, AIDE log da ko'rsatadi

---

## ⚙️ ILOVA SOZLASH

### Server manzilini o'rnatish

Ilovani ishga tushirgandan so'ng:

1. **⚙ (Sozlamalar)** tugmasini bosing
2. **Server manzili** ga kompyuter IP sini kiriting:
   - **Uy tarmog'i:** `http://192.168.1.XXX:3000`
   - **USB debugging:** `http://10.0.2.2:3000`
   - **Internet orqali:** `http://SIZNING_SERVER_IP:3000`

### IP manzilini topish

**Windows:**
```cmd
ipconfig
# IPv4 Address qatorini qarang
```

**Mac/Linux:**
```bash
ifconfig | grep "inet "
# yoki
ip addr show
```

### Muhim: Bir xil Wi-Fi

Telefon va kompyuter **bir xil Wi-Fi tarmoqida** bo'lishi kerak!

---

## 🎯 ISHLATISH

### Ovozli buyruqlar

| Buyruq | Natija |
|--------|--------|
| `Akaga qo'ng'iroq qil` | Kontaktdan Akani topib qo'ng'iroq qiladi |
| `Mamaga salom de` | SMS yuboradi |
| `Eslatma qo'y 8:00da sport` | Alarm o'rnatadi |
| `Sayt yaratish do'kon uchun` | HTML sayt yaratadi |
| `Havo qandaya` | Javob beradi |
| `Och YouTube` | YouTube ilovasini ochadi |
| `Och google.com` | Brauzerda ochadi |

### API sinab ko'rish

Terminalda:

```bash
# Chat
curl -X POST http://localhost:3000/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "Salom JARVIS!"}'

# Sayt yaratish
curl -X POST http://localhost:3000/api/generate-website \
  -H "Content-Type: application/json" \
  -d '{"description": "Pitseria uchun zamonaviy sayt"}'

# Buyruq tahlil
curl -X POST http://localhost:3000/api/command \
  -H "Content-Type: application/json" \
  -d '{"command": "Akaga qo ng iroq qil"}'
```

---

## 🔒 XAVFSIZLIK

### API kalitini o'rnatish (tavsiya etiladi)

`.env` da:
```env
API_KEY=mening_maxfiy_kalitim_12345
```

Android ilovada sozlamalar → API kalit → `mening_maxfiy_kalitim_12345`

### Internet orqali ulashish

Agar serverga internetdan kirmoqchi bo'lsangiz:
1. Router da **port forwarding** o'rnating (port 3000)
2. Yoki **ngrok** ishlatib vaqtinchalik URL oling:
   ```bash
   ngrok http 3000
   ```

---

## 🐛 MUAMMOLAR VA YECHIMLAR

| Muammo | Yechim |
|--------|--------|
| `Server bilan bog'lanishda xatolik` | IP manzil to'g'riligini tekshiring, bir xil Wi-Fi da ekanlligingizni tekshiring |
| `Ruxsat berilmagan` | AndroidManifest.xml da ruxsatlar borligini tekshiring |
| `Ovoz aniqlanmadi` | Mikrofon ruxsatini bering, internet bor-yo'qligini tekshiring |
| `Build xatosi AIDE da` | dependencies to'g'ri yozilganini tekshiring |
| `TTS ishlamayapti` | Qurilma sozlamalarida TTS engine o'rnatilganini tekshiring |
| `SMS ketmayapti` | SEND_SMS ruxsati berilganini tekshiring |

---

## 🚀 KEYINGI QADAMLAR

- [ ] Ma'lumotlar bazasi (SQLite) qo'shish
- [ ] Oflayn rejim (internet bo'lmaganda ishlash)
- [ ] Widget qo'shish
- [ ] WhatsApp integratsiyasi
- [ ] Kamera boshqarish
- [ ] Smart uy qurilmalari integratsiyasi

---

## 📞 YORDAM

Muammolar uchun loyiha fayllarini va server loglarini tekshiring.

**Server loglari:** Terminal da server ishlab turgan oyna
**Android loglari:** AIDE da "Logcat" bo'limi

---

*JARVIS AI - O'zbek tilida aqlli yordamchi* ⚡
