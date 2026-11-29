# Sandhyavandana guides: sources and conversion

There are two guides, one per paddhati. Each is shown only after its paddhati is chosen in onboarding or in
Settings > Ritual paddhati.

- Krishna Yajurveda (Apastamba): morning only, from an English/Sanskrit/Tamil PDF. Sections below.
- Rigveda (Ashvalayana, Madhva): all three Sandhyas, from a Kannada booklet. See "Rigveda (Ashvalayana) guide" at the
  end.


The app's Sandhyavandana guide (`dvija/src/main/assets/sandhya/krishna_yajurveda_apastamba.json`) is built by
`docs/data/sandhya/build_guide.py` from the text in that script. This note says where the text comes from, what was
changed, and what still needs review.

## Source

"Yajurveda Kaalai Sandhyaavandanam", in Sanskrit, Tamil and English with instructions in English. Compiled and edited
by S Sushil Narayanan, MV Subramanian and M Viswanathan; Bangalore, July 2020. 22 pages and an appendix (gotra and
pravara). Tradition: Krishna Yajurveda, Taittiriya shakha, Apastamba sutra. It covers the morning (pratah) sandhya only.

Supplied by the owner on 29 Nov 2026. Redistribution permission from the compilers is not yet recorded.

## What the app shows

- 34 steps in the source's order: Poorvangam (1-10, sandhyavandanam proper) and Uttarangam (11-34, Gayatri japa and
  the closing vandanas).
- Each step: the source's English title, a Sanskrit title in Kannada script, the procedure in English as printed, and
  the mantra lines. A step the source says to repeat ("perform Aachamanam (step 1)") is shown as a pointer to that
  step, with a count where the source gives one (step 19: Praanaayaamam ten times; step 8: three times; step 23: 108).
- Nyasa lines are labelled separately from mantra lines.
- Abhivadanam (step 27) is a template with placeholders ({ಪ್ರವರ ಋಷಯಃ}, {ಗೋತ್ರ}, {ಸೂತ್ರ}, {ನಾಮ}); the source's
  filled-in example with a person's name is not copied. The printed template is for a pravara of three rishis.
- The appendix: sutras (Apastamba, Baudhayana) and 20 gotras with their pravara rishis.
- Midday (Madhyahnika) and evening (Sayam) show "source needed". Their sankalpa, prashana and upasthana mantras differ
  from the morning ones and are added only from a cited source (owner decision, 29 Nov 2026).

## Conversion

1. The PDF's Devanagari uses a font whose text does not extract (it comes out as broken conjuncts), so the Devanagari
   was retyped from the page images. Each line was checked against the PDF's English transliteration.
2. Svara marks (udatta and anudatta strokes) are omitted.
3. Devanagari is converted to Kannada by Unicode block offset (`to_kannada` in the script). ॐ becomes ಓಂ; the dandas
   stay. The script fails on any Devanagari character outside the mapped range, so nothing is silently dropped.
4. Readings kept as printed where they differ from some other editions: ಓಗಂ (ओगं) for the Om before suvah and
   satyam; ಆಯೂಗಂಷಿ; ಋತಗಂ; ಕಾಮೋಕಾರ್ಷೀನ್ಮನ್ಯುರಕಾರ್ಷೀನ್; ತ್ರಾಸತಸ್ಯ in the Shattamarshana pravara.
5. Corrections, where the printed Devanagari has an evident slip and the English line agrees with the corrected
   reading:

   | Step | Printed | Used | Why |
   | --- | --- | --- | --- |
   | 31 | स्मरण | स्मरन् | English line: "smaran" |
   | 31 | अस्तीक सत्यसन्धो | आस्तीकः सत्यसन्धो | English line: "Asthika" |

## Open

- A reviewer who knows this paddhati should check the retyped text, the Kannada spelling, and the step order against
  the source, then set `review_status` to `reviewed` in the script and rebuild.
- Sources for the midday and evening sandhya.
- Redistribution permission from the compilers before a public release.

## Rigveda (Ashvalayana) guide

Asset: `dvija/src/main/assets/sandhya/rigveda_ashvalayana.json`, built from `docs/data/sandhya/rigveda_ashvalayana.py`
by `build_guide.py`.

### Source

A Kannada booklet, "ಋಗ್ವೇದೀಯಂ ... ಸಂಧ್ಯಾವಂದನಮ್", pages 5-54: pratah, madhyahnika and sayam sandhyavandana, with
viniyoga lines and instructions in Sanskrit and Kannada. Rigveda, Ashvalayana sutra; Madhva (the sankalpa and
samarpana name Mukhyaprana, Bharatiramana and Sri Krishna). The owner supplied it as OCR text on 29 Nov 2026. The title
page, editor and publisher are not in the supplied text, and the scan itself was not supplied.

### What the app shows

- Pratah 31 steps, madhyahnika 21, sayam 30, in the booklet's order for each Sandhya. Passages printed in full in
  every Sandhya (achamana, pranayama, marjana, nyasa, dhyana) are shown in full in each; where the booklet says to
  repeat an act ("ಆಚಮ್ಯ, ಪ್ರಾಣಾನಾಯಮ್ಯ"), the step points back to it.
- What differs by Sandhya follows the booklet: the sankalpa word; mantrachamana (ಸೂರ್ಯಶ್ಚ, ಆಪಃ ಪುನಂತು, ಅಗ್ನಿಶ್ಚ);
  the midday arghya with three mantras (ಹಂಸಃ ಶುಚಿಷತ್, ಆಕೃಷ್ಣೇನ, Gayatri) and the midday suryopasthana; the hand
  at the navel, heart or face for japa; the morning tarpana (Shukla and Krishna paksha lists, navagraha); the
  directions starting east in the morning and west in the evening; and the parts the midday text leaves out.
- Viniyoga lines (rishi, devata, chandas) are labelled separately from the mantras. Achamana, nyasa and the
  dignamaskara show each mantra with its action or meaning under it.
- Sankalpa blanks (....) are kept, with a note to fill them from the day's panchanga. Abhivadana uses {ಗೋತ್ರ} and
  {ಹೆಸರು} placeholders.

### Reading the OCR

The OCR text had recognition errors throughout. Only those were corrected:

- ಯಷಿ and ಖುಷಿ to ಋಷಿ; ಸಾಹಾ to ಸ್ವಾಹಾ; "1", "I" and "॥1" to the dandas; the avagraha, read as ರ, ತ, 5 or S, to ಽ;
  broken conjuncts (ತತ್ತವಿತು to ತತ್ಸವಿತು, ಜಿನ್ನಥ to ಜಿನ್ವಥ, ಕ್ಸ to ಕ್ಷ, ಅರ್ಥ to ಅರ್ಘ್ಯ, ಸ್ಥರಿಸ to ಸ್ಮರಿಸ, and so on);
  stray fragments ("ವಶ ಖ್‌ ವಲ", "೭೬ 2೬") removed.
- Repeated passages were read against their other copies (the booklet prints most of the text three times).
- Kept as printed although some editions differ: ಸನ್ನಿಧಾ ಭವ; ಯದ್ವಾ ಶೇಷ ಉತಾನೃತಮ್; ರಕ್ತೋ ವರ್ಣ … ರುದ್ರೋ ಲಲಾಟ;
  ಕಾಮೋಕಾರ್ಷೀನ್ ….
- The builder rejects any text that still contains ಯಷಿ, ಖುಷಿ, ಸಾಹಾ, a digit used as a danda, or Latin letters in a
  mantra, and the unit tests check the same.

Readings that are more than a letter-level fix:

| Where | OCR | Used | Why |
| --- | --- | --- | --- |
| madhyahna 9 | ಪ್ರಾತಸ್ಸಂಧ್ಯಾಕಾಲಾತಿಕ್ರಮ… | ಮಾಧ್ಯಾಹ್ನಿಕಸಂಧ್ಯಾಕಾಲಾತಿಕ್ರಮ… | the midday fourth-arghya sankalpa (and its Kannada note) is printed with the morning word; the evening text uses ಸಾಯಂ, so the midday one is made to match |
| madhyahna 5 | ಪುನಂತು ಬ್ರಹ್ಮ ಇಸ್ಟ ತಿರ್ರಹ್ಮ ಹ: ಪುನಾತು ಮಾಮ್ | ಪುನಂತು ಬ್ರಹ್ಮಣಸ್ಪತಿರ್ಬ್ರಹ್ಮಪೂತಾ ಪುನಾತು ಮಾಮ್ | OCR garbled; the line is read from its recognisable parts |
| madhyahna 5 | ಈ ಮಸಡ ಜಲವನ್ನು Seo ಆ ಜಲವನ್ನು … | ಈ ಮಂತ್ರದಿಂದ ಜಲವನ್ನು ಅಭಿಮಂತ್ರಿಸಿ ಆ ಜಲವನ್ನು … | OCR garbled; wording follows the morning note for the same act |
| pratah 10, sayam 10 | ಹೃದಯಸ್ಸಾತು … ಹತ್ತಾ ಹ್ಮಾದಿತ್ಸಶತ್ರೂಂಶ್ಲ ವಿಶಸ್ನ್ವ | ಹೃದಯಸ್ಥಾ ತು … ಹತ್ವಾ ಹ್ಯಾದಿತ್ಯಶತ್ರೂಂಶ್ಚ ವಿಶಸ್ವ | both copies garbled; reading uncertain, needs the print |
| pratah 19 | ಭುವ ರ್ತನಾದ | ಭುವಃ – […]ರ್ತನಾದ | the meaning of ಭುವಃ is not legible in the OCR |
| all, upasthana | ತಚ್ಛ್ಚಂಯೋಶ್ವಂಯುರ್ವಿಶ್ಲೇದೇವಾಶಕ್ಷರೀ | ತಚ್ಛಂಯೋಃ ಶಂಯುರ್ವಿಶ್ವೇದೇವಾಃ ಶಕ್ವರೀ | viniyoga line: rishi Shamyu, devata Vishvedevas, metre Shakvari |
| japa sankalpa | ಷಟ್ಯುಕ್ತಿ … ಪಂಚಶೀರ್ಣೋಪನಯನೇ | ಷಟ್ಕುಕ್ಷಿಃ … ಪಂಚಶೀರ್ಷೋಪನಯನೇ | OCR of ಕ್ಷ and ರ್ಷ |
| dignamaskara | ಶ್ರೀನಿಯತಿದೇವರಿಗೆ | ಶ್ರೀನಿರೃತಿದೇವರಿಗೆ | the deity of the south-west (ನೈರೃತ್ಯ) is Nirriti |
| abhivadana | … ಗೋತ್ರೋತ್ಪನ್ನಃ… ಶರ್ಮಾ ಅಹಂ ಆಶ್ವಲಾಯನ ಸೂತ್ರಾನುಯಾಯೀ ಅಮುಕಶರ್ಮಾ … | {ಗೋತ್ರ} ಗೋತ್ರೋತ್ಪನ್ನಃ ಆಶ್ವಲಾಯನಸೂತ್ರಾನುಯಾಯೀ {ಹೆಸರು} ಶರ್ಮಾ ಅಹಂ ಭೋಃ ಅಭಿವಾದಯೇ | the morning copy repeats ಶರ್ಮಾ ಅಹಂ; the midday and evening copies give this form |
| japa | (ಜಪಮಾಡುವ ಕ್ರಮವನ್ನು ಪೇಜ್‌4ರಲ್ಲಿ ಗಮನಿಸಬೇಕು) | (omitted) | refers to page 4 of the booklet, which is not in the supplied text |

### Open

- Check against the printed booklet, above all the corrections table and the two lines of ಗಾಯತ್ರೀಪ್ರಾರ್ಥನಾ.
- The booklet's title page, editor and publisher, for the citation; and redistribution permission.
- A reviewer from the tradition to set `review_status` to `reviewed`.

