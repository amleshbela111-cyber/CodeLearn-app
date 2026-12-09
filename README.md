# CodeLearn — Duolingo jaisa coding learning app

Offline Android app. Koi API key nahi chahiye. Har lesson mein 4 tarah ke exercise hote hain:

1. **Choice** — sahi option chuno
2. **Fill** — code ke blank bharo (word bank se)
3. **Order** — code ki lines ko sahi order mein lagao
4. **Yaad se likho (Type)** — example chhupa hota hai, khud se code likhna hota hai

Yahi tarika bina dekhe coding karna sikhata hai: pehle dekho, phir blank bharo, phir khud likho.

## Features
- Duolingo jaisa path (lessons ke circles, unit-wise), lock/unlock
- XP, streak, hearts (galat jawab par heart jaata hai, 30 min mein 1 wapas)
- Spaced review: galat ya "Dekh lo" wale exercise 1, 2, 4, 8... din baad dobara aate hain
- Languages: `app/src/main/assets/languages.json` mein list hai. Abhi Python aur JavaScript ka content hai.

## Naya language ya lesson add karna
- `assets/courses/<id>.json` banao (python.json jaisa format)
- `assets/languages.json` mein `"available": true` karo
- Kotlin code badalne ki zaroorat nahi

## Build
GitHub par push karne ke baad Actions tab mein "Build APK" chalega.
Artifact `CodeLearn-debug-apk` se APK download karo.
