# My Travel Planner

City break-uri (2–4 nopți) și sejururi (6–8 nopți) în familie, la date memorabile: zboruri (toate companiile, cu Wizz Discount Club), cazare cu hartă și trasee hop-on hop-off, transfer și program la destinație.

- **Instalare pe Android:** `MyTravelPlanner.apk` din [Releases](../../releases/latest). Aplicația verifică singură actualizările la pornire și propune versiunea nouă.
- Aplicația deschide versiunea din cloud: https://mycitybreak.infinitytravel.workers.dev (aceeași pe PC, telefon și tabletă; favoritele sunt comune).
- Fiecare push în `main` construiește un APK semnat (GitHub Actions) și publică release-ul `v<număr>`.
- Cheia de semnare nu e în repo: vine din secretele `MYCB_KEYSTORE` (base64) și `MYCB_KS_PASS`.
