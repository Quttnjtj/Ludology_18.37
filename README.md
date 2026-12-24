# Ludology – versione di prova aggiornata

Questa è una build di prova aggiornata per diagnosticare l'avvio su OPPO Reno8 Pro 5G (ColorOS 14).

## Modifiche
- Sostituita la griglia iniziale dei giochi con un elenco verticale scorrevole, più semplice da misurare sui diversi schermi.
- Impostato `targetSdk` 34 per questa build di compatibilità.
- Aggiornata la versione app a 0.1.1 (versionCode 2), così può essere installata come aggiornamento della 0.1.0 con la stessa firma; se Android rifiuta l'aggiornamento, disinstalla prima la vecchia demo.
- Workflow GitHub Actions semplificato: usa Gradle 8.9 e Java 17, poi pubblica l'APK come artifact.

## Come ottenere l'APK
1. Carica il contenuto di questa cartella nella radice del repository GitHub `Ludology`, mantenendo la cartella `.github`.
2. Apri la scheda **Actions** e scegli **Build Ludology APK (OPPO safe test)**.
3. Premi **Run workflow** e attendi il segno verde.
4. Apri la build completata, vai in **Artifacts** e scarica `Ludology-OPPO-test-APK`.
5. Estrai lo ZIP dell'artifact e installa `app-debug.apk` sul telefono.

## Importante
Questa è ancora una demo: monete e video premiati sono simulati; non ci sono annunci reali, account, server o pagamenti.

La modifica riduce una possibile fonte di problemi di layout, ma non dimostra da sola la causa dell'arresto precedente. Non è stato possibile eseguire questa app su un OPPO reale in questo ambiente. Se anche questa versione si chiude, serve il messaggio dell'errore Android (logcat) per identificare la causa precisa.
