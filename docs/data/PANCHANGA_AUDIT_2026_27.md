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
