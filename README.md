# Duolinguo (duolingo-clone Android Edition)

> [!IMPORTANT]
> **APK Android v0.7.0**
>
> [Scarica Duolinguo v0.7.0](https://github.com/jack90420/duolingo-clone/releases/download/v0.7.0/app-debug.apk) · [Apri la release v0.7.0](https://github.com/jack90420/duolinguo/releases/tag/v0.7.0)
>
> **Novità v0.7.0 (Clonazione Database & Sezioni di `duolingo-clone`)**:
> - **Database Seeding Integrato**: Estratte e incorporate tutte le entità del database PostgreSQL del repository di riferimento (`courses`, `units`, `lessons`, `challenges`, `challengeOptions`).
> - **Tutte le sezioni ufficiali**: Schermata Percorso, Negozio (Shop), Classifica (Leaderboard) e Missioni (Quests).
> - **Zero Limitazioni**: Cuori illimitati e accesso libero a tutte le unità e lezioni.

Duolinguo è l'app Android nativa che porta l'esperienza completa del clone open-source di Duolingo direttamente sul tuo telefono, con un peso inferiore a 4 MB.

## APK

Ogni push su `main` compila l'APK debug tramite GitHub Action. Per pubblicare un APK nella sezione **Releases**, viene inviato il tag `v0.7.0`.

Per compilare localmente:
```powershell
gradle assembleDebug
```
