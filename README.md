# Duolinguo

> [!IMPORTANT]
> **APK Android v0.3.0**
>
> [Scarica Duolinguo](https://github.com/jack90420/duolinguo/releases/download/v0.3.0/app-debug.apk) · [Apri la release](https://github.com/jack90420/duolinguo/releases/tag/v0.3.0)
>
> **Novità v0.3.0**: Clone completo in stile Duolinguo con 8 lingue supportate (Inglese, Spagnolo, Francese, Tedesco, Portoghese, Giapponese, Cinese, Russo), percorso a nodi, cuori, serie (streak) e XP in tempo reale.

Duolinguo e un'app Android per esercitarsi con le lingue sullo stile di Duolinguo. Include percorsi di apprendimento, lezioni interattive, gestione dei cuori, punti XP e serie giornaliere salvate sul dispositivo.

## APK

Ogni push su `main` crea un APK debug scaricabile dagli **Artifacts** della GitHub Action. Per pubblicare un APK nella sezione **Releases**, viene creato un tag `v*` (come `v0.3.0`); la workflow compila l'app e allega il file APK alla release ufficiale.

Per compilare localmente servono JDK 17, Gradle 8.13 e Android SDK Platform 36:

```powershell
gradle assembleDebug
```

L'APK viene generato in `app/build/outputs/apk/debug/app-debug.apk`.

## Nota

Progetto dimostrativo indipendente, non affiliato a Duolingo. Nome, interfaccia e contenuti sono originali.
