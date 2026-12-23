# Duolinguo

> [!IMPORTANT]
> **APK Android v0.1.0**
>
> [Scarica Duolinguo](https://github.com/jack90420/duolinguo/releases/download/v0.1.0/app-debug.apk) · [Apri la release](https://github.com/jack90420/duolinguo/releases/tag/v0.1.0)

Duolinguo e una piccola app Android indipendente per esercitarsi con l'inglese e l'italiano. Include una lezione interattiva, ripasso di vocaboli, punti XP e una serie giornaliera salvata sul dispositivo.

## APK

Ogni push su `main` crea un APK debug scaricabile dagli **Artifacts** della GitHub Action. Per pubblicare un APK nella sezione **Releases**, crea e invia un tag `v*` (per esempio `v0.1.0`); la workflow compila l'app e allega il file APK alla release.

Per compilare localmente servono JDK 17, Gradle 8.13 e Android SDK Platform 36:

```powershell
gradle assembleDebug
```

L'APK viene generato in `app/build/outputs/apk/debug/app-debug.apk`.

## Nota

Progetto dimostrativo indipendente, non affiliato a Duolingo. Nome, interfaccia e contenuti sono originali.