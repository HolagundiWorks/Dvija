# Sandhyavandana guide: source and conversion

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
