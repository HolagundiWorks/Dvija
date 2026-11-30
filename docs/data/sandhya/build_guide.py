"""Builds the Sandhyavandana guide asset from the source text below.

Source: "Yajurveda Kaalai Sandhyaavandanam" (Sanskrit, Tamil and English, with instructions in English), compiled and
edited by S Sushil Narayanan, MV Subramanian and M Viswanathan, Bangalore, July 2020. Krishna Yajurveda, Taittiriya
shakha, Apastamba sutra. Morning (pratah) sandhya only.

The Devanagari below was retyped from the page images (the PDF's Devanagari font does not extract) and checked line by
line against the PDF's English transliteration. Svara marks are omitted. Where the Devanagari and the English line of
the PDF disagree on an obvious slip, the reading of the English line is used; each case is listed in CORRECTIONS.
The app shows the mantras in Kannada script, converted from this Devanagari by a fixed character mapping (to_kannada).

Run from the repository root:  python docs/data/sandhya/build_guide.py
Writes dvija/src/main/assets/sandhya/krishna_yajurveda_apastamba.json, and the Rigveda (Ashvalayana) guide from
rigveda_ashvalayana.py to dvija/src/main/assets/sandhya/rigveda_ashvalayana.json.
"""

import json
from pathlib import Path

OUTPUT = Path("dvija/src/main/assets/sandhya/krishna_yajurveda_apastamba.json")

SOURCE = {
    "title": "Yajurveda Kaalai Sandhyaavandanam (In Sanskrit, Tamil and English, with instructions in English)",
    "compilers": "S Sushil Narayanan, MV Subramanian, M Viswanathan (compiled and edited)",
    "published": "July 2020, Bangalore",
    "tradition": "Krishna Yajurveda, Taittiriya shakha, Apastamba sutra",
}

# Readings changed from the printed Devanagari, with the reason. Shown in the review document.
CORRECTIONS = [
    ("31", "स्मरण", "स्मरन्", "the English line reads 'smaran'"),
    ("31", "अस्तीक सत्यसन्धो", "आस्तीकः सत्यसन्धो", "the English line reads 'Asthika'"),
]


def to_kannada(text: str) -> str:
    """Devanagari to Kannada by Unicode block offset; Om, danda and double danda are handled separately."""
    out = []
    for ch in text:
        code = ord(ch)
        if ch == "ॐ":
            out.append("ಓಂ")
        elif ch in "।॥":
            out.append(ch)  # Kannada text uses the Devanagari dandas.
        elif 0x0901 <= code <= 0x094D or 0x0960 <= code <= 0x0963 or 0x0966 <= code <= 0x096F:
            out.append(chr(code + 0x0380))
        elif 0x0900 <= code <= 0x097F:
            raise ValueError(f"No Kannada mapping for {ch!r} (U+{code:04X}) in {text!r}")
        else:
            out.append(ch)
    return "".join(out)


# Block helpers. "procedure" and "note" are English as printed; "mantra" and "nyasa" are Devanagari lines;
# "repeat" points at an earlier step that is performed here.
def procedure(text): return {"type": "procedure", "text": text}
def note(text): return {"type": "note", "text": text}
def repeat(step, times=None): return {"type": "repeat", "step": step, **({"times": times} if times else {})}
def mantra(*lines): return {"type": "mantra", "lines": list(lines)}
def nyasa(*lines): return {"type": "nyasa", "lines": list(lines)}


GAYATRI = (
    "ॐ भूर्भुवस्सुवः॥ तत्सवितुर्वरेण्यं। भर्गो देवस्य धीमहि।",
    "धियो यो नः प्रचोदयात्॥",
)

STEPS = [
    # Section I: Poorvangam (Sandhyavandanam)
    (1, "poorvangam", "Aachamanam (External cleansing)", "आचमनम्", [
        procedure("For “Om achyutaaya … govindaaya namah” pour a small amount of water in your right palm and swallow "
                  "without sipping for every mantram. For “Keshava … daamodara” perform these in order: (keshava) touch "
                  "right cheek with right thumb, (naaraayana) touch left cheek with right thumb, (maadhava) touch right "
                  "eye with right ring finger, (govinda) touch left eye with right ring finger, (vishno) touch right side "
                  "of nose with right index finger, (madhusuudana) touch left side of nose with right index finger, "
                  "(trivikrama) touch right ear with right little finger, (vaamana) touch left ear with right little "
                  "finger, (shriidhara) touch right shoulder with right middle finger, (hriishikesha) touch left shoulder "
                  "with right middle finger, (padmanaabha) touch navel with all right fingers, (daamodara) touch top of "
                  "the head with all right fingers."),
        mantra("ॐ अच्युताय नमः। ॐ अनन्ताय नमः। ॐ गोविन्दाय नमः।",
               "केशव, नारायण, माधव, गोविन्द, विष्णो, मधुसूदन, त्रिविक्रम, वामन,",
               "श्रीधर, हृषीकेश, पद्मनाभ, दामोदर।"),
    ]),
    (2, "poorvangam", "Ganapati Dhyaanam (Prayer to Lord Vinaayaka)", "गणपतिध्यानम्", [
        procedure("Tap on both sides of the head with your knuckles five times."),
        mantra("ॐ शुक्लाम्बरधरं विष्णुं शशिवर्णं चतुर्भुजम्।",
               "प्रसन्नवदनं ध्यायेत् सर्वविघ्नोपशान्तये॥"),
    ]),
    (3, "poorvangam", "Praanaayaamam (Internal cleansing)", "प्राणायामः", [
        procedure("Close your right nostril with your thumb and breathe in through your left nostril. Then close your "
                  "left nostril with your ring finger and breathe out through your right nostril."),
        mantra("ॐ भूः। ॐ भुवः। ओगं सुवः।",
               "ॐ महः। ॐ जनः। ॐ तपः। ओगं सत्यम्।",
               "ॐ तत्सवितुर्वरेण्यं। भर्गो देवस्य धीमहि। धियो यो नः प्रचोदयात्।",
               "ओमापो ज्योती रसोऽमृतं ब्रह्म भूर्भुवस्सुवरोम्॥"),
    ]),
    (4, "poorvangam", "Sankalpam (Statement of purpose)", "सङ्कल्पः", [
        procedure("Close your right palm on your left palm and place it on your right thigh while reciting. Then write "
                  "on the water “Om Kesavaaya Namah” with ring finger and put tilakam on your forehead with the water."),
        mantra("ममोपात्त समस्त दुरित क्षयद्वारा श्री परमेश्वर प्रीत्यर्थं।",
               "प्रातः सन्ध्याम् उपासिष्ये।"),
    ]),
    (5, "poorvangam", "Prokshanam (External purification)", "प्रोक्षणम्", [
        procedure("For “Om sri keshavaaya … arangamaama vah” sprinkle water on your head with your ring finger. For "
                  "“Yasya kshayaaya jinvatha” sprinkle on both the feet by reciting. For “Aapo janayathaa chanah” "
                  "sprinkle water on your head with your ring finger. For “Om bhuurbhuvassuvah” sprinkle some water "
                  "around your head after reciting."),
        mantra("ॐ श्री केशवाय नमः।",
               "आपो हि ष्ठा मयोभुवः। ता न ऊर्जे दधातन।",
               "महेरणाय चक्षसे। यो वः शिवतमो रसः।",
               "तस्य भाजयतेह नः। उशतीरिव मातरः।",
               "तस्मा अरङ्गमाम वः। यस्य क्षयाय जिन्वथ।",
               "आपो जनयथा च नः। ॐ भूर्भुवस्सुवः॥"),
    ]),
    (6, "poorvangam", "Praashanam (Internal purification)", "प्राशनम्", [
        procedure("Pour a small amount of water in your right palm and swallow without sipping after chanting."),
        mantra("सूर्यश्च मा मन्युश्च मन्युपतयश्च मन्युकृतेभ्यः।",
               "पापेभ्यो रक्षन्ताम्। यद्रात्रिया पापमकार्षम्।",
               "मनसा वाचा हस्ताभ्याम्। पद्भ्यामुदरेण शिश्ना।",
               "रात्रिस्तदवलुम्पतु। यत्किञ्च दुरितं मयि।",
               "इदमहं माममृतयोनौ। सूर्ये ज्योतिषि जुहोमि स्वाहा॥"),
    ]),
    (7, "poorvangam", "Punarmaarjanam (External purification again)", "पुनर्मार्जनम्", [
        repeat(1),
        procedure("Sprinkle water on your head with your ring finger."),
        mantra("दधिक्राव्णो अकारिषम्। जिष्णोरश्वस्य वाजिनः।",
               "सुरभि नो मुखा करत्। प्र ण आयूगंषि तारिषत्॥"),
        repeat(5),
    ]),
    (8, "poorvangam", "Arghyapradhaanam (Offering of water to Sun)", "अर्घ्यप्रदानम्", [
        procedure("Let water in offering to the sun."),
        mantra(*GAYATRI),
        note("Perform three times."),
    ]),
    (9, "poorvangam", "Sandhyopaasanam (Prayer to Sun)", "सन्ध्योपासनम्", [
        repeat(3),
        procedure("Meditate while reciting."),
        mantra("असावादित्यो ब्रह्म। ब्रह्मैवाहमस्मि।"),
    ]),
    (10, "poorvangam", "Keshavaadi Tarpanam (Offering to Gods)", "केशवादितर्पणम्", [
        repeat(1),
        procedure("For every “tarpayaami” and for “Om tatsat brahmaarpanamastu” let water from your hand onto the "
                  "plate."),
        mantra("आदित्यं तर्पयामि, सोमं तर्पयामि, अङ्गारकं तर्पयामि,",
               "बुधं तर्पयामि, बृहस्पतिं तर्पयामि, शुक्रं तर्पयामि,",
               "शनैश्चरं तर्पयामि, राहुं तर्पयामि, केतुं तर्पयामि,",
               "केशवं तर्पयामि, नारायणं तर्पयामि, माधवं तर्पयामि, गोविन्दं तर्पयामि,",
               "विष्णुं तर्पयामि, मधुसूदनं तर्पयामि, त्रिविक्रमं तर्पयामि, वामनं तर्पयामि,",
               "श्रीधरं तर्पयामि, हृषीकेशं तर्पयामि, पद्मनाभं तर्पयामि, दामोदरं तर्पयामि।"),
        repeat(1),
        mantra("ॐ तत् सत् ब्रह्मार्पणमस्तु।"),
    ]),
    # Section II: Uttaraangam (Gayatri Japam)
    (11, "uttarangam", "Praarthanai (Prayer)", "प्रार्थना", [
        procedure("Meditate while reciting."),
        mantra("नमो ब्रह्मण्यदेवाय गोब्राह्मणहिताय च।",
               "जगद्धिताय कृष्णाय गोविन्दाय नमो नमः॥"),
    ]),
    (12, "uttarangam", "Bhumi Praarthanai (Prayer to Earth)", "भूमिप्रार्थना", [
        procedure("Meditate while reciting."),
        mantra("अपसर्पन्तु ते भूता ये भूता भूमिसंस्थिताः।",
               "ये भूता विघ्नकर्तारस्ते गच्छन्तु शिवाज्ञया॥"),
    ]),
    (13, "uttarangam", "Aasana Mahaamantram (Meditation prayer)", "आसनमहामन्त्रः", [
        procedure("(Nyaasam) Perform by touching head-nose-chest in that order. (Mantram) Meditate while reciting."),
        nyasa("आसन महामन्त्रस्य पृथिव्या मेरुपृष्ठ ऋषिः। सुतलं छन्दः।",
              "कूर्मो देवता। आसने विनियोगः॥"),
        mantra("पृथ्वि त्वया धृता लोका देवि त्वं विष्णुना धृता।",
               "त्वं च धारय मां देवि पवित्रं कुरु चासनम्॥"),
    ]),
    (14, "uttarangam", "Aachamanam (External cleansing)", "आचमनम्", [repeat(1)]),
    (15, "uttarangam", "Ganapati Dhyaanam (Prayer to Lord Vinaayaka)", "गणपतिध्यानम्", [repeat(2)]),
    (16, "uttarangam", "Praanaayaamam (Internal cleansing)", "प्राणायामः", [repeat(3)]),
    (17, "uttarangam", "Gaayatri Japa Sankalpam (Statement of purpose)", "गायत्रीजपसङ्कल्पः", [
        procedure("Close your right palm on your left palm and place it on your right thigh while reciting."),
        mantra("ममोपात्त समस्त दुरित क्षयद्वारा श्री परमेश्वर प्रीत्यर्थं।",
               "प्रातः सन्ध्याम् गायत्री महामन्त्र जपं करिष्ये॥"),
    ]),
    (18, "uttarangam", "Praanaayaamam Japa Nyaasam (Cleansing preparation)", "प्राणायामजपन्यासः", [
        procedure("(Nyaasam) Perform by touching head-nose-chest in that order."),
        nyasa("प्रणवस्य ऋषिर्ब्रह्मा। देवी गायत्री छन्दः। परमात्मा देवता।"),
        nyasa("भूरादि सप्त व्याहृतीनां अत्रि, भृगु, कुत्स, वसिष्ठ, गौतम,",
              "काश्यप, आङ्गिरस ऋषयः। गायत्री, उष्णिक्, अनुष्टुप्, बृहती, पङ्क्ति,",
              "त्रिष्टुप्, जगत्यः छन्दांसि। अग्नि, वायु, अर्क, वागीश, वरुण, इन्द्र, विश्वे",
              "देवा देवताः।"),
    ]),
    (19, "uttarangam", "Praanaayaamam (Internal cleansing)", "प्राणायामः", [repeat(3, times=10)]),
    (20, "uttarangam", "Gaayatri Aavaahanam (Invoking Gaayatri)", "गायत्र्यावाहनम्", [
        procedure("(Nyaasam) Perform by touching head-nose-chest in that order. (Mantram) Meditate while reciting with "
                  "hands in namaskaaram. For every “aavaahayaami” rotate the palms inwards and return to the "
                  "namaskaaram."),
        nyasa("आयात्विति अनुवाकस्य वामदेव ऋषिः।",
              "अनुष्टुप् छन्दः। गायत्री देवता।"),
        mantra("आयातु वरदा देवी अक्षरं ब्रह्मसम्मितम्।",
               "गायत्रीं छन्दसां मातेदं ब्रह्म जुषस्व नः।",
               "ओजोऽसि सहोऽसि बलमसि भ्राजोऽसि देवानां धामनामासि",
               "विश्वमसि विश्वायुः सर्वमसि सर्वायुः अभिभूरोम्।",
               "गायत्रीं आवाहयामि। सावित्रीं आवाहयामि। सरस्वतीं आवाहयामि।"),
    ]),
    (21, "uttarangam", "Gaayatri Japa Nyaasam (Gaayatri preparation)", "गायत्रीजपन्यासः", [
        procedure("(Nyaasam) Perform by touching head-nose-chest in that order."),
        nyasa("सावित्र्या ऋषिः विश्वामित्रः। निचृद्गायत्री छन्दः। सविता देवता।"),
    ]),
    (22, "uttarangam", "Gaayatri Dhyaanam (Gaayatri meditation prayer)", "गायत्रीध्यानम्", [
        procedure("Meditate while reciting."),
        mantra("मुक्ता विद्रुम हेमनील धवलच्छायैर्मुखैस्त्रीक्षणैः।",
               "युक्तामिन्दु कला निबद्ध मुकुटां तत्त्वार्थ वर्णात्मिकाम्॥",
               "गायत्रीं वरदाभयाङ्कुशकशां शुभ्रं कपालं गुणम्।",
               "शङ्खं चक्रमथारविन्दयुगलं हस्तैर्वहन्तीं भजे॥"),
    ]),
    (23, "uttarangam", "Gaayatri Mantram (Gaayatri hymn)", "गायत्रीमन्त्रः", [
        procedure("Hold the poonal knot between the thumb and the palm, and cover hands with cloth while reciting."),
        mantra(*GAYATRI),
        note("Perform one hundred and eight times."),
    ]),
    (24, "uttarangam", "Gaayatri Upastaanam (Gaayatri realization prayer)", "गायत्र्युपस्थानम्", [
        procedure("After “Praatah … karishhye” stand up and touch the ground with the ring finger while reciting the "
                  "rest of the upastaanam."),
        mantra("प्रातः सन्ध्या गायत्री उपस्थानं करिष्ये।",
               "उत्तमे शिखरे देवी भूम्यां पर्वतमूर्धनि।",
               "ब्राह्मणेभ्यो ह्यनुज्ञानं गच्छ देवि यथासुखम्॥"),
    ]),
    (25, "uttarangam", "Surya Upastaanam (Sun realization prayer)", "सूर्योपस्थानम्", [
        procedure("Meditate while reciting."),
        mantra("मित्रस्य चर्षणीधृतः श्रवो देवस्य सानसिम्।",
               "सत्यं चित्रश्रवस्तमम्॥",
               "मित्रो जनान् यातयति प्रजानन् मित्रो दाधार पृथिवीमुत द्याम्।",
               "मित्रः कृष्टीरनिमिषाभिचष्टे सत्याय हव्यं घृतवद्विधेम॥",
               "प्र स मित्र मर्तो अस्तु प्रयस्वान् यस्त आदित्य शिक्षति व्रतेन।",
               "न हन्यते न जीयते त्वोतो नैनमंहो अश्नोत्यन्तितो न दूरात्॥"),
    ]),
    (26, "uttarangam", "Sandhyaadevataa Vandanam (Salutations to Sandhyaa Gods)", "सन्ध्यादेवतावन्दनम्", [
        procedure("Face the respective directions and recite."),
        mantra("(पूर्व) सन्ध्यायै नमः। (दक्षिण) सावित्र्यै नमः।",
               "(पश्चिम) गायत्र्यै नमः। (उत्तर) सरस्वत्यै नमः।",
               "(पूर्व) सर्वाभ्यो देवताभ्यो नमः। कामोकार्षीन्मन्युरकार्षीन् नमो नमः॥"),
    ]),
    (27, "uttarangam", "Abhivaadanam (Expression of lineage)", "अभिवादनम्", [
        procedure("Cover ears with hands, bow down and recite. Follow up by a full namaskaaram on the ground."),
        mantra("अभिवादये {प्रवर ऋषयः} त्रयार्षेय प्रवरान्वित",
               "{गोत्र} गोत्रः {सूत्र} सूत्रः यजुश्शाखाध्यायी",
               "श्री {नाम} शर्मा नामाहम् अस्मि भोः॥"),
        note("Fill the parts in braces with your own pravara rishis, gotra, sutra and name (see the gotra and pravara "
             "table). The printed template is for a pravara of three rishis."),
    ]),
    (28, "uttarangam", "Dikdevataa Vandanam (Salutations to the Directional Gods)", "दिग्देवतावन्दनम्", [
        procedure("Face the respective directions and recite. For up and down, face the hands in namaskaaram in the "
                  "respective direction."),
        mantra("(पूर्व) प्राच्यै दिशे नमः। (दक्षिण) दक्षिणायै दिशे नमः।",
               "(पश्चिम) प्रतीच्यै दिशे नमः। (उत्तर) उदीच्यै दिशे नमः।",
               "(उपरि) ऊर्ध्वाय नमः। (नीचैः) अधराय नमः।",
               "(उपरि) अन्तरिक्षाय नमः। (नीचैः) भूम्यै नमः।",
               "(उपरि) ब्रह्मणे नमः। (नीचैः) विष्णवे नमः।",
               "(उपरि) रुद्राय नमः। (नीचैः) यमाय नमः।"),
    ]),
    (29, "uttarangam", "Yama Vandanam (Salutation to Lord Yamaa)", "यमवन्दनम्", [
        procedure("Face South and recite."),
        mantra("यमाय धर्मराजाय मृत्यवे चान्तकाय च।",
               "वैवस्वताय कालाय सर्वभूतक्षयाय च॥",
               "औदुम्बराय दध्नाय नीलाय परमेष्ठिने।",
               "वृकोदराय चित्राय चित्रगुप्ताय वै नमः॥",
               "चित्रगुप्ताय वै नम ओं नम इति॥"),
    ]),
    (30, "uttarangam", "Harihara Vandanam (Salutation to Lord Harihara)", "हरिहरवन्दनम्", [
        procedure("Face North and recite."),
        mantra("ऋतगं सत्यं परं ब्रह्म पुरुषं कृष्णपिङ्गलम्।",
               "ऊर्ध्वरेतं विरूपाक्षं विश्वरूपाय वै नमो नमः॥",
               "विश्वरूपाय वै नम ओं नम इति॥"),
    ]),
    (31, "uttarangam", "Narmadaa Sarpa Vandanam (Salutation to Narmadaa and the Snake)", "नर्मदासर्पवन्दनम्", [
        procedure("Face East and recite."),
        mantra("नर्मदायै नमः प्रातः नर्मदायै नमो निशि।",
               "नमोऽस्तु नर्मदे तुभ्यं त्राहि मां विषसर्पतः॥",
               "अपसर्प सर्प भद्रं ते दूरं गच्छ महायशाः।",
               "जनमेजयस्य यज्ञान्ते आस्तीक वचनं स्मरन्॥",
               "जरत्कारोर्जरत्कार्वां समुत्पन्नो महायशाः।",
               "आस्तीकः सत्यसन्धो मां पन्नगेभ्यो अभिरक्षतु॥",
               "पन्नगेभ्यो अभिरक्षतु ओं नम इति॥"),
    ]),
    (32, "uttarangam", "Sooryanaaraayana Vandanam (Salutation to Lord Surya)", "सूर्यनारायणवन्दनम्", [
        procedure("Face East and meditate while reciting."),
        mantra("नमः सवित्रे जगदेक चक्षुषे जगत् प्रसूति स्थिति नाशहेतवे।",
               "त्रयीमयाय त्रिगुणात्मधारिणे विरिञ्चि नारायण शङ्करात्मने॥",
               "ध्येयः सदा सवितृमण्डल मध्यवर्ती नारायणः सरसिजासन सन्निविष्टः।",
               "केयूरवान् मकरकुण्डलवान् किरीटी हारी हिरण्मयवपुः धृतशङ्खचक्रः॥",
               "शङ्ख चक्र गदा पाणे द्वारका निलयाच्युत।",
               "गोविन्द पुण्डरीकाक्ष रक्ष मां शरणागतम्॥",
               "आकाशात् पतितं तोयं यथा गच्छति सागरम्।",
               "सर्वदेव नमस्कारः केशवं प्रतिगच्छति॥",
               "केशवं प्रतिगच्छति ओं नम इति॥"),
        repeat(27),
    ]),
    (33, "uttarangam", "Samarpanam (Dedication)", "समर्पणम्", [
        repeat(1),
        procedure("While seated, perform and let water on the ground."),
        mantra("कायेन वाचा मनसेन्द्रियैर्वा बुद्ध्याऽऽत्मना वा प्रकृतेः स्वभावात्।",
               "करोमि यद्यत् सकलं परस्मै नारायणायेति समर्पयामि॥",
               "ओं तत् सत् ब्रह्मार्पणमस्तु॥"),
    ]),
    (34, "uttarangam", "Japasthaana Prokshanam (Purification of place of meditation)", "जपस्थानप्रोक्षणम्", [
        procedure("Sprinkle water on the place of sandhyaavandanam and put tilakam on forehead from the sprinkled "
                  "water."),
        mantra("अद्या नो देव सवितः प्रजावत् सावीः सौभगम्।",
               "परा दुःष्वप्नियं सुव विश्वानि देव सवितर्दुरितानि परा सुव।",
               "यद्भद्रं तन्म आसुव॥"),
    ]),
]

# Appendix I: Gotram and Pravaram. Sutras under this Yajurveda are typically Apastamba or Baudhayana.
SUTRAS = ["आपस्तम्ब", "बोधायन"]
SUTRAS_EN = ["Aapasthamba", "Baudhaayana"]
GOTRAS = [
    ("भारद्वाज", "Bhaaradvaaja", "आङ्गिरस, बार्हस्पत्य, भारद्वाज"),
    ("आत्रेय", "Aatreya", "आत्रेय, आर्चनानस, श्यावाश्व"),
    ("वाधुल", "Vaadhula", "भार्गव, वीतहव्य, सावेतस"),
    ("श्रीवत्स", "Shrivatsa", "भार्गव, च्यावन, आप्नवान, और्व, जामदग्न्य"),
    ("कौशिक", "Kaushika", "वैश्वामित्र, आघमर्षण, कौशिक"),
    ("विश्वामित्र", "Vishvaamitra", "वैश्वामित्र, देवरात, औदल"),
    ("कौण्डिन्य", "Kaudinya", "वासिष्ठ, मैत्रावरुण, कौण्डिन्य"),
    ("हरित", "Harita", "आङ्गिरस, अम्बरीष, यौवनाश्व"),
    ("कण्व", "Kanva", "आङ्गिरस, आजमीढ/कौर, काण्व"),
    ("पराशर", "Paraashara", "वासिष्ठ, शाक्त्य, पाराशर्य"),
    ("शाण्डिल्य", "Shaandilya", "काश्यप, आवत्सार, शाण्डिल्य/दैवल"),
    ("काश्यप", "Kaashyapa", "काश्यप, आवत्सार, दैवल"),
    ("मौद्गल्य", "Maudgalya", "आङ्गिरस/तार्क्ष्य, पारम्यश्व/धाव्य, मौद्गल्य"),
    ("नैध्रुव काश्यप", "Naidruva Kaashyapa", "काश्यप, आवत्सार, नैध्रुव"),
    ("सङ्कृति", "Sankruti", "आङ्गिरस/शाद्य, साङ्कृत्य, कौरवीत"),
    ("कुत्स", "Kutsa", "आङ्गिरस, मान्धात्र, कौत्स"),
    ("शठमर्षण", "Shattamarshana", "आङ्गिरस, पौरुकुत्स, त्रासतस्य"),
    ("आगस्त्य", "Aagastya", "आगस्त्य, तार्ढ्यच्युत, सौमवाह"),
    ("बादरायण", "Baadharaayana", "आङ्गिरस, पार्षदश्व, राथीतर"),
    ("गार्ग्य", "Gaargya", "आङ्गिरस, (बार्हस्पत्य), (भारद्वाज), शैन्य, गार्ग्य"),
]


def kannada_block(block):
    if "lines" in block:
        return {**block, "lines": [to_kannada(line) for line in block["lines"]]}
    return block


def build():
    numbers = [number for number, *_ in STEPS]
    assert numbers == list(range(1, len(STEPS) + 1)), "steps must be numbered 1..n in order"
    for number, _, _, _, blocks in STEPS:
        for block in blocks:
            if block["type"] == "repeat":
                assert block["step"] < number, f"step {number} repeats a later step"
    guide = {
        "id": "krishna_yajurveda_apastamba",
        "paddhati_id": "krishna_yajurveda_apastamba",
        "title": "Krishna Yajurveda (Apastamba) Sandhyavandanam",
        "title_kn": to_kannada("कृष्णयजुर्वेद (आपस्तम्ब) सन्ध्यावन्दनम्"),
        "source": SOURCE,
        "review_status": "not_reviewed",
        "script": "kn",
        "notes": [
            "Mantras are shown in Kannada script, converted from Devanagari retyped from the source; svara marks are "
            "omitted.",
            "Procedures are in English as printed in the source.",
        ],
        "periods": {
            "pratah": {
                "status": "available",
                "steps": [
                    {"number": number, "section": section, "title": title, "title_kn": to_kannada(title_dev),
                     "blocks": [kannada_block(block) for block in blocks]}
                    for number, section, title, title_dev, blocks in STEPS
                ],
            },
            "madhyahna": {"status": "source_needed"},
            "sayam": {"status": "source_needed"},
        },
        "gotra_pravara": {
            "sutras": [{"kn": to_kannada(kn), "en": en} for kn, en in zip(SUTRAS, SUTRAS_EN)],
            "rows": [{"gotra_kn": to_kannada(gotra), "gotra_en": en, "pravara_kn": to_kannada(pravara)}
                     for gotra, en, pravara in GOTRAS],
        },
    }
    write(OUTPUT, guide)
    return guide


# Left-overs of OCR that must not reach the app: wrong letters for ಋ and ಸ್ವಾ, digits or Latin letters used as
# dandas, and the replacement character.
OCR_ARTIFACTS = ("ಯಷಿ", "ಖುಷಿ", "ಸಾಹಾ", " 1 ", " I ", "\ufffd")


def check_text(guide):
    for key, period in guide["periods"].items():
        for step in period.get("steps", []):
            for block in step["blocks"]:
                texts = list(block.get("lines", [])) + [block.get("text", "")]
                texts += [part for item in block.get("items", []) for part in (item["mantra"], item["action"])]
                for text in texts:
                    for bad in OCR_ARTIFACTS:
                        assert bad not in text, f"{guide['id']} {key} step {step['number']}: {bad!r} in {text!r}"
                    if block["type"] in ("mantra", "viniyoga", "nyasa"):
                        assert not any("a" <= c.lower() <= "z" or c.isdigit() and c < "\u0100" for c in text), \
                            f"{guide['id']} {key} step {step['number']}: Latin letter or digit in {text!r}"


def write(path, guide):
    check_text(guide)
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(guide, ensure_ascii=False, indent=1) + "\n", encoding="utf-8")


if __name__ == "__main__":
    import rigveda_ashvalayana

    built = build()
    print(f"Wrote {OUTPUT}: {len(built['periods']['pratah']['steps'])} steps")
    rigveda = rigveda_ashvalayana.guide()
    rigveda_path = OUTPUT.with_name("rigveda_ashvalayana.json")
    write(rigveda_path, rigveda)
    counts = {key: len(period["steps"]) for key, period in rigveda["periods"].items()}
    print(f"Wrote {rigveda_path}: {counts}")
