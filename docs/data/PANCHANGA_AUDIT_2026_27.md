# Panchanga 2026-27 (Sringeri): audit of the JSON against the original PDF

Source: `39199106-2026-27_Paraabhava_Kannada_Panchanga.pdf` (56 PDF pages; printed page numbers are PDF page minus 2).
Bundled data: `dvija/src/main/assets/panchanga/sringeri_panchanga_2026_27.json` (385 days).

## Covered
- All 385 daily rows, PDF pages 29-54 (printed 27-52), 19 Mar 2026 to 7 Apr 2027. Weekdays, dates and masa/paksha are consistent.
- Tithi, nakshatra, yoga and karana numbers (ghati and vighati) for the rows printed on those pages.

## Missing or incomplete
| Item | Where in the PDF | State in JSON |
|---|---|---|
| Yoga names (27 names) | Daily rows, pages 29-54 | Numbers only, for all 385 days |
| Karana names (11 names) | Daily rows, pages 29-54 | Numbers only, for all 385 days |
| Tithi missing | 2026-11-17 (p45), 2027-02-23 (p52), 2027-04-07 (p54) | Empty list |
| Yoga missing | 2026-04-21 (p31) | null |
| Karana missing | 2026-03-19 (p29), 2026-04-21 (p31), 2026-06-16 (p35), 2026-10-27 (p44), 2027-01-24 (p50), 2027-03-16 (p53) | null |
| Nakshatra name missing | 2026-04-30 (p31), 2026-05-12 (p32), 2026-07-09 (p36), 2026-09-11 (p40) | null name |
| Day notes: festivals, ekadashi/pradosha, amavasya/purnima, sankranti, yoga and special-day remarks | Text under each row, all calendar pages | Not included |
| Monthly sunrise and sunset footer | Footer of each calendar page | Not included |
| Festival and event list (about 60 entries) | Printed page 2 (PDF page 2) | Not included |
| Samvatsara phala, rashi predictions, dasha and nakshatra tables, muhurta tables (Vivaha, Upanayana, Griha pravesha, Akshara arambha and others), Rahu kaala tables, Ayavyaya tables | PDF pages 3-28 and 55-56 | Not included |

## Notes
- The PDF has a text layer in a legacy Kannada font. The names and notes can be recovered from it, but the font needs decoding first.
- Several rows were read from the text layer in an earlier extraction. The 9 gaps above are the only ones I could see from the JSON alone.

## Update: what was decoded and what was not

- **Yoga names: applied to 381 rows.** The source labels form one clean 27-step cycle. It is anchored on 19 Mar 2026 (Shukla, which matches the printed row) and checked on 21 Mar 2026 (Aindra, which matches the printed row). 10 transitions do not follow the cycle, and 4 rows have no core label, so those names need review. Each yoga item has `name` and the file notes the source (`yoga_name_source`).
- **Karana names: not set.** The movable karanas also form a 7-step cycle, but the two verified rows disagree about which label is which karana (20 Mar: Balava; 21 Mar: Taitila). The fixed karanas (Shakuni, Chatushpada, Naga, Kimstughna) are rare and noisy in the labels. Names need a visual reading of the rows.
- **Gap rows: not filled.** 19 Mar karana is Naga in the printed row (0 ghati 34 vighati, matching the amavasya end). The other gaps need page reading: 21 Apr yoga and karana, karana on 16 Jun, 27 Oct, 24 Jan and 16 Mar, tithi on 17 Nov, 23 Feb and 7 Apr, and nakshatra names on 30 Apr, 12 May, 9 Jul and 11 Sep.

## Update: cross-checked against the publisher's digital panchanga

Source: panchangam.sringeri.net, dataset `2026_2027.json` (Unicode Kannada, 384 days, 19 Mar 2026 to 6 Apr 2027).

- **Karana order confirmed.** The printed rows advance two karanas per day in the standard order (20 to 23 Mar: Balava, Taitila, Vanija, Bava). The decoded PDF labels agree with the digital karana names on all 352 days where both exist (0 disagreements).
- **Karana names:** set on 382 days. 21 karana values were corrected: the earlier extraction had taken a yoga time (about 52-57 ghati) from the wrong column. 22 Mar and 25 Mar are left unnamed, because both sources print a yoga name in the karana field (22 Mar: ವಜ್ರ; the order implies Vanija).
- **Yoga names:** confirmed. All 381 decoded names agree with the digital data, and 1 Feb and 8 Mar 2027 were filled from it.
- **Gap rows filled from the digital data:** 19 Mar karana (Naga), 21 Apr yoga (Shobhana) and karana (Vishti), the karana on 16 Jun, 27 Oct, 24 Jan and 16 Mar, the tithi on 17 Nov (Ashtami) and 23 Feb (Tritiya), and the nakshatra names on 30 Apr, 12 May, 9 Jul and 11 Sep.
- **Day offset rule confirmed by arithmetic.** Ghati count from sunrise (1 ghati = 24 min). Sunrise plus ghati reproduces the printed clock time within 3 minutes for 747 of 768 entries; `day_offset` is now computed this way for every entry. The 21 rows where printed and computed times differ keep both values (`clock_check`).
- **Not used:** the digital data's end-time timestamps, which are 24 hours off on some rows.
- **22 Mar karana:** assigned Vanija by owner decision (printed as ವಜ್ರ; the standard order requires Vanija).
- **Still open:** 2027-04-07 (not in the digital data), the karana name on 25 Mar, and the meaning of `ವಿಷಂ` in the printed rows.

## Update: sequence check

Every tithi, nakshatra and yoga name was checked against the one before it in its cycle. A name may repeat only after a 60-ghati row, and a yoga may skip one step, because each row lists a single yoga. Ten names broke the order. Each correction was also checked against an independent Drik calculation (Panchanga API Engine, Lahiri, Sringeri coordinates); the anga in effect before each printed end time agrees with the corrected name. Ghati values were not changed.

| Date | Field | Was | Now |
|---|---|---|---|
| 2026-03-31 | tithi (2nd) | ಚತುರ್ಥೀ chaturthi | ಚತುರ್ದಶೀ chaturdashi |
| 2026-05-15 | tithi (2nd) | ಚತುರ್ಥೀ chaturthi | ಚತುರ್ದಶೀ chaturdashi |
| 2026-08-15 | tithi | ತ್ರಯೋದಶೀ trayodashi | ತೃತೀಯಾ tritiya |
| 2026-08-16 | tithi | ಚತುರ್ದಶೀ chaturdashi | ಚತುರ್ಥೀ chaturthi |
| 2026-09-11 | nakshatra | ಮಘಾ magha | ಪೂರ್ವಫಲ್ಗುನೀ purva_phalguni |
| 2026-05-01 | yoga | ಸಿದ್ಧಃ siddha | ಸಿದ್ಧಿಃ siddhi |
| 2026-11-21 | yoga | ಸಿದ್ಧಃ siddha | ಸಿದ್ಧಿಃ siddhi |
| 2027-04-02 | yoga | ಸಿದ್ಧಿಃ siddhi | ಸಿದ್ಧಃ siddha |
| 2026-09-25 | yoga | ಶುಭಃ shubha | ಶೂಲಃ shula |
| 2026-12-10 | yoga | ಶುಭಃ shubha | ಶೂಲಃ shula |

Corrected items carry `name_source: "sequence_check"` and a `review_note` with the old value. The 11 Sep nakshatra had been filled from the digital data, and the yoga names were earlier reported to agree with it, so some of these errors may be in the publisher's digital data as well as in the decoding. All ten rows stay `review_required` until they are read against the printed page.

## Where the data is shown

The Resources tab shows the bundled file one day at a time, in Kannada (the publisher's spelling, `name_kn`, `masa_kn`, `paksha_kn`), with its source and a review notice (owner decision). The year stays marked as not verified until it is checked against the printed panchanga.
