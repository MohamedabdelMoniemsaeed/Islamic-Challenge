package com.example.core.learning

import android.content.Context
import android.content.SharedPreferences

enum class LearningTopic {
  WUDU,
  PRAYER
}

enum class StepMotionType {
  // Wudu steps
  NIYYAH_BISMILLAH,
  WASH_HANDS,
  RINSE_MOUTH,
  RINSE_NOSE,
  WASH_FACE,
  WASH_ARMS,
  WIPE_HEAD,
  WIPE_EARS,
  WASH_FEET,
  SEQUENCE,
  DUA_AFTER,

  // Prayer postures
  QIYAM,
  TAKBIR,
  QIYAM_HANDS_FOLDED,
  RUKU,
  ITIDAL,
  SUJUD,
  JALSA,
  TASHAHHUD,
  SALAM
}

data class LearningStep(
  val id: String,
  val topic: LearningTopic,
  val stepNumber: Int,
  val titleAr: String,
  val titleEn: String,
  val badgeAr: String,
  val badgeEn: String,
  val repeatCount: Int,
  val instructionAr: String,
  val instructionEn: String,
  val dhikrAr: String,
  val dhikrEn: String,
  val tipAr: String,
  val tipEn: String,
  val evidenceAr: String,
  val evidenceEn: String,
  val motionType: StepMotionType,
  val durationSeconds: Int = 9
)

data class RakaaRow(
  val prayerAr: String,
  val prayerEn: String,
  val fardCount: Int,
  val sunnahBefore: Int,
  val sunnahAfter: Int,
  val recitationNoteAr: String,
  val recitationNoteEn: String
)

data class VideoLessonSuggestion(
  val id: String,
  val topic: LearningTopic,
  val titleAr: String,
  val titleEn: String,
  val speakerAr: String,
  val speakerEn: String,
  val durationLabelAr: String,
  val durationLabelEn: String,
  val youtubeSearchQuery: String
)

object WuduPrayerRepository {

  private const val PREFS_NAME = "wudu_prayer_learning_prefs"
  private const val KEY_LEARNED_STEPS = "learned_step_ids"

  val WUDU_STEPS: List<LearningStep> = listOf(
    LearningStep(
      id = "wudu_1",
      topic = LearningTopic.WUDU,
      stepNumber = 1,
      titleAr = "النية والتسمية",
      titleEn = "Intention & Bismillah",
      badgeAr = "بداية الوضوء",
      badgeEn = "Opening",
      repeatCount = 1,
      instructionAr = "استحضر نية الوضوء في قلبك طاعةً لله واستعداداً للصلاة، ثم قل «بسم الله» قبل البدء.",
      instructionEn = "Make a sincere intention in your heart to purify yourself for Allah and prayer, then say 'Bismillah' before starting.",
      dhikrAr = "بِسْمِ اللَّهِ",
      dhikrEn = "Bismillah (In the name of Allah)",
      tipAr = "النية محلها القلب ولا يُشرع التلفظ بها، أما التسمية فهي باللسان.",
      tipEn = "Intention resides silently in the heart, while Bismillah is spoken softly.",
      evidenceAr = "قال ﷺ: «إنما الأعمال بالنيات» وقال: «لا وضوء لمن لم يذكر اسم الله عليه».",
      evidenceEn = "The Prophet ﷺ said: 'Actions are judged by intentions' and 'There is no Wudu for one who does not mention Allah's name.'",
      motionType = StepMotionType.NIYYAH_BISMILLAH,
      durationSeconds = 8
    ),
    LearningStep(
      id = "wudu_2",
      topic = LearningTopic.WUDU,
      stepNumber = 2,
      titleAr = "غسل الكفين ثلاثاً",
      titleEn = "Washing Both Hands 3×",
      badgeAr = "سنة مؤكدة",
      badgeEn = "Sunnah",
      repeatCount = 3,
      instructionAr = "اغسل كفيك إلى الرسغين ثلاث مرات، مع تخليل الأصابع وإيصال الماء بينها جيداً، وابدأ باليمنى.",
      instructionEn = "Wash both hands up to the wrists three times, interlacing the fingers thoroughly, beginning with the right hand.",
      dhikrAr = "تخليل ما بين الأصابع",
      dhikrEn = "Interlace fingers thoroughly",
      tipAr = "تأكد من وصول الماء تحت الخاتم أو الساعة إن وُجدت.",
      tipEn = "Ensure water reaches beneath rings or watch straps.",
      evidenceAr = "كان ﷺ إذا توضأ غسل كفيه ثلاثاً وخلل بين أصابعه.",
      evidenceEn = "The Prophet ﷺ washed his hands three times and interlaced his fingers.",
      motionType = StepMotionType.WASH_HANDS,
      durationSeconds = 9
    ),
    LearningStep(
      id = "wudu_3",
      topic = LearningTopic.WUDU,
      stepNumber = 3,
      titleAr = "المضمضة ثلاثاً",
      titleEn = "Rinsing the Mouth 3×",
      badgeAr = "سنة مؤكدة",
      badgeEn = "Sunnah",
      repeatCount = 3,
      instructionAr = "خذ غرفة من الماء بكفك الأيمن وأدخلها في فمك، ثم حرّك الماء داخل الفم جيداً ومجّه (أخرجه) ثلاث مرات.",
      instructionEn = "Take a handful of water with your right hand, swirl it thoroughly around your mouth, and spit it out three times.",
      dhikrAr = "المضمضة بماء طهور",
      dhikrEn = "Swirl water & rinse mouth 3×",
      tipAr = "إذا كنت صائماً فلا تبالغ في المضمضة والاستنشاق خشية وصول الماء إلى الحلق.",
      tipEn = "When fasting, rinse gently without exaggerating so water does not enter the throat.",
      evidenceAr = "ثبت في حديث عثمان وعبد الله بن زيد أن النبي ﷺ تمضمض واستنشق ثلاثاً.",
      evidenceEn = "Reported in Sahih al-Bukhari & Muslim that the Prophet ﷺ rinsed his mouth and nose three times.",
      motionType = StepMotionType.RINSE_MOUTH,
      durationSeconds = 9
    ),
    LearningStep(
      id = "wudu_4",
      topic = LearningTopic.WUDU,
      stepNumber = 4,
      titleAr = "الاستنشاق والاستنثار ثلاثاً",
      titleEn = "Rinsing the Nose 3×",
      badgeAr = "سنة مؤكدة",
      badgeEn = "Sunnah",
      repeatCount = 3,
      instructionAr = "اجذب الماء برفق إلى داخل الأنف باليد اليمنى (الاستنشاق)، ثم أخرجه بدفع النفس مع الاستعانة باليد اليسرى (الاستنثار) ثلاث مرات.",
      instructionEn = "Sniff water gently into the nostrils using your right hand, then blow it out cleanly using your left hand three times.",
      dhikrAr = "الاستنشاق باليمنى والاستنثار باليسرى",
      dhikrEn = "Inhale gently with right, blow with left",
      tipAr = "السنة الجمع بين المضمضة والاستنشاق من غرفة واحدة إن تيسّر أو بفصلهما.",
      tipEn = "Keep it gentle, especially during fasting.",
      evidenceAr = "قال ﷺ: «وبالغ في الاستنشاق إلا أن تكون صائماً» [أبو داود والترمذي].",
      evidenceEn = "The Prophet ﷺ said: 'Sniff water deeply into the nose unless you are fasting.'",
      motionType = StepMotionType.RINSE_NOSE,
      durationSeconds = 9
    ),
    LearningStep(
      id = "wudu_5",
      topic = LearningTopic.WUDU,
      stepNumber = 5,
      titleAr = "غسل الوجه ثلاثاً",
      titleEn = "Washing the Face 3×",
      badgeAr = "ركن أساسي",
      badgeEn = "Fard (Obligatory)",
      repeatCount = 3,
      instructionAr = "اغسل وجهك كاملاً ثلاث مرات: طولاً من منابت شعر الرأس المعتاد إلى أسفل الذقن، وعرضاً من شحمة الأذن إلى شحمة الأذن الأخرى.",
      instructionEn = "Wash the entire face three times: from the hairline to the bottom of the chin, and from earlobe to earlobe.",
      dhikrAr = "إسباغ الماء على كامل الوجه",
      dhikrEn = "Cover hairline to chin, ear to ear",
      tipAr = "لا تنسَ غسل المآقي (زوايا العين) وظاهر اللحية وتخليلها بالماء.",
      tipEn = "Make sure water touches the corners of the eyes and outer jawline/beard.",
      evidenceAr = "﴿فَاغْسِلُوا وُجُوهَكُمْ﴾ [المائدة: 6].",
      evidenceEn = "'...wash your faces...' [Quran 5:6].",
      motionType = StepMotionType.WASH_FACE,
      durationSeconds = 10
    ),
    LearningStep(
      id = "wudu_6",
      topic = LearningTopic.WUDU,
      stepNumber = 6,
      titleAr = "غسل اليدين إلى المرفقين ثلاثاً",
      titleEn = "Washing Arms to Elbows 3×",
      badgeAr = "ركن أساسي",
      badgeEn = "Fard (Obligatory)",
      repeatCount = 3,
      instructionAr = "ابدأ باليد اليمنى فاغسلها من أطراف الأصابع حتى تجاوز المرفق (الكوع) ثلاث مرات، ثم اغسل اليد اليسرى بالمثل ثلاث مرات.",
      instructionEn = "Wash the right arm from the fingertips up to and including the elbow three times, then do the same for the left arm.",
      dhikrAr = "البدء باليمنى مع تعميم المرفق",
      dhikrEn = "Right arm first, including the elbow",
      tipAr = "المرفق يدخل وجوباً في الغسل فلا تترك أسفله جافاً.",
      tipEn = "Ensure the elbow joint itself is completely washed with water.",
      evidenceAr = "﴿وَأَيْدِيَكُمْ إِلَى الْمَرَافِقِ﴾ [المائدة: 6].",
      evidenceEn = "'...and your forearms to the elbows...' [Quran 5:6].",
      motionType = StepMotionType.WASH_ARMS,
      durationSeconds = 10
    ),
    LearningStep(
      id = "wudu_7",
      topic = LearningTopic.WUDU,
      stepNumber = 7,
      titleAr = "مسح الرأس مرة واحدة",
      titleEn = "Wiping the Head Once",
      badgeAr = "ركن أساسي",
      badgeEn = "Fard (Obligatory)",
      repeatCount = 1,
      instructionAr = "بلّل يديك بالماء ثم امسح بهما جميع رأسك مرة واحدة؛ تبدأ بمقدم الرأس وتذهب بهما إلى القفا ثم تردهما إلى المكان الذي بدأت منه.",
      instructionEn = "Wet both hands and wipe the entire head once: start from the forehead, sweep back to the nape of the neck, and bring them back to the front.",
      dhikrAr = "إقبالاً وإدباراً مرة واحدة",
      dhikrEn = "Sweep front to back, then back to front",
      tipAr = "المسح يكون ببلل اليدين بعد التخلص من الماء الزائد ولا يُغسل الرأس غسلاً.",
      tipEn = "Wipe gently with damp hands once — do not pour water like washing.",
      evidenceAr = "﴿وَامْسَحُوا بِرُءُوسِكُمْ﴾ [المائدة: 6] وحديث عبد الله بن زيد في البخاري.",
      evidenceEn = "'...and wipe over your heads...' [Quran 5:6].",
      motionType = StepMotionType.WIPE_HEAD,
      durationSeconds = 9
    ),
    LearningStep(
      id = "wudu_8",
      topic = LearningTopic.WUDU,
      stepNumber = 8,
      titleAr = "مسح الأذنين مرة واحدة",
      titleEn = "Wiping Both Ears Once",
      badgeAr = "سنة مؤكدة",
      badgeEn = "Sunnah",
      repeatCount = 1,
      instructionAr = "مباشرة بنفس بلل اليدين: أدخل إصبعيك السبابتين في باطن الأذنين وامسح بالإبهامين ظاهرهما من الخلف مرة واحدة.",
      instructionEn = "With the remaining moisture on your hands, insert both index fingers inside the ear folds while thumbs wipe behind the ears once.",
      dhikrAr = "السبابتان للداخل والإبهامان للخارج",
      dhikrEn = "Index inside, thumbs behind the ears",
      tipAr = "لا يلزم أخذ ماء جديد لمسح الأذنين، بل يُمسحان ببقية ماء مسح الرأس.",
      tipEn = "No fresh water is required; use the moisture remaining from wiping the head.",
      evidenceAr = "كان ﷺ يمسح برأسه وأذنيه مسحة واحدة، باطنهما بالسباحتين وظاهرهما بالإبهامين.",
      evidenceEn = "Reported in Sunan Abi Dawud & an-Nasa'i.",
      motionType = StepMotionType.WIPE_EARS,
      durationSeconds = 8
    ),
    LearningStep(
      id = "wudu_9",
      topic = LearningTopic.WUDU,
      stepNumber = 9,
      titleAr = "غسل الرجلين إلى الكعبين ثلاثاً",
      titleEn = "Washing Feet to Ankles 3×",
      badgeAr = "ركن أساسي",
      badgeEn = "Fard (Obligatory)",
      repeatCount = 3,
      instructionAr = "اغسل رجلك اليمنى من أطراف الأصابع إلى ما فوق الكعبين (العظمين البارزين) ثلاث مرات مع تخليل الأصابع بالخنصر، ثم افعل باليسرى مثل ذلك.",
      instructionEn = "Wash your right foot up to and above the ankle bones three times, cleansing between the toes, then repeat with the left foot.",
      dhikrAr = "تخليل أصابع القدمين وإسباغ العقبين",
      dhikrEn = "Wash up to ankles & clean between toes",
      tipAr = "احرص على عدم ترك العقبين (مؤخرة القدم) جافين؛ فقد حذّر النبي ﷺ: «ويل للأعقاب من النار».",
      tipEn = "Ensure the heels are completely wet; the Prophet ﷺ warned against leaving heels dry.",
      evidenceAr = "﴿وَأَرْجُلَكُمْ إِلَى الْكَعْبَيْنِ﴾ [المائدة: 6].",
      evidenceEn = "'...and wash your feet to the ankles...' [Quran 5:6].",
      motionType = StepMotionType.WASH_FEET,
      durationSeconds = 10
    ),
    LearningStep(
      id = "wudu_10",
      topic = LearningTopic.WUDU,
      stepNumber = 10,
      titleAr = "الترتيب والموالاة",
      titleEn = "Proper Order & Continuity",
      badgeAr = "ركن أساسي",
      badgeEn = "Fard (Obligatory)",
      repeatCount = 1,
      instructionAr = "التزم بترتيب الأعضاء كما ورد في القرآن (الوجه ثم اليدان ثم الرأس ثم الرجلان) وبالموالاة؛ أي غسل العضو التالي قبل أن يجف ما قبله.",
      instructionEn = "Maintain the exact prescribed sequence (Face -> Arms -> Head -> Feet) without long pauses so the previous limb does not dry before washing the next.",
      dhikrAr = "الترتيب المتوالي دون فاصل طويل",
      dhikrEn = "Follow sequence continuously without gaps",
      tipAr = "عدم الإسراف في الماء سنة نبوية؛ فقد كان ﷺ يتوضأ بالمدّ (نحو كفين ممتلئتين).",
      tipEn = "Avoid wasting water even beside a flowing river — moderation is Sunnah.",
      evidenceAr = "بدأ الله في الآية بالوجه ثم اليدين ثم الرأس ثم الرجلين، وقال ﷺ: «ابدأوا بما بدأ الله به».",
      evidenceEn = "Consistent Prophetic practice in Wudu.",
      motionType = StepMotionType.SEQUENCE,
      durationSeconds = 8
    ),
    LearningStep(
      id = "wudu_11",
      topic = LearningTopic.WUDU,
      stepNumber = 11,
      titleAr = "الذكر والدعاء بعد الوضوء",
      titleEn = "Supplication After Wudu",
      badgeAr = "ختام الوضوء",
      badgeEn = "Rewarding Sunnah",
      repeatCount = 1,
      instructionAr = "بعد تمام الوضوء ارفع بصرك أو استقبل القبلة وقل الشهادتين والدعاء المأثور لتُفتح لك أبواب الجنة الثمانية.",
      instructionEn = "Upon finishing Wudu, recite the Shahadah and the authentic Dua to earn the reward of the eight gates of Paradise opening for you.",
      dhikrAr = "أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، وَأَشْهَدُ أَنَّ مُحَمَّداً عَبْدُهُ وَرَسُولُهُ، اللَّهُمَّ اجْعَلْنِي مِنَ التَّوَّابِينَ وَاجْعَلْنِي مِنَ الْمُتَطَهِّرِينَ",
      dhikrEn = "Ashhadu an la ilaha illallahu wahdahu la sharika lah, wa ashhadu anna Muhammadan 'abduhu wa rasuluh. Allahummaj'alni minat-tawwabina waj'alni minal-mutatahhirin.",
      tipAr = "يُستحب صلاة ركعتين سنة الوضوء بعد الفراغ منه.",
      tipEn = "Praying two short voluntary Rak'ahs after Wudu carries immense reward.",
      evidenceAr = "قال ﷺ: «ما منكم من أحد يتوضأ فيسبغ الوضوء ثم يقول: أشهد أن لا إله إلا الله... إلا فُتحت له أبواب الجنة الثمانية يدخل من أيها شاء» [مسلم].",
      evidenceEn = "Sahih Muslim — whoever completes Wudu and recites this Dua has the eight gates of Paradise opened for them.",
      motionType = StepMotionType.DUA_AFTER,
      durationSeconds = 11
    )
  )

  val PRAYER_STEPS: List<LearningStep> = listOf(
    LearningStep(
      id = "prayer_1",
      topic = LearningTopic.PRAYER,
      stepNumber = 1,
      titleAr = "الطهارة واستقبال القبلة والنية",
      titleEn = "Purification, Qiblah & Intention",
      badgeAr = "شروط الصلاة",
      badgeEn = "Prerequisites",
      repeatCount = 1,
      instructionAr = "تأكّد من الطهارة وستر العورة ودخول وقت الصلاة، ثم قف بخشوع متجهاً ببدنك إلى القبلة وانوِ في قلبك الصلاة التي تؤديها، واجعل نظرك إلى موضع سجودك.",
      instructionEn = "Ensure Wudu, modest clean attire, and that the prayer time has begun. Stand calmly facing the Qiblah with heart intention and gaze downward toward the place of prostration.",
      dhikrAr = "نية القلب واستقبال القبلة بخشوع",
      dhikrEn = "Stand calmly facing Qiblah • Gaze at Sujud spot",
      tipAr = "يمكنك استخدام بوصلة القبلة في شاشة «الصلاة» داخل التطبيق لتحديد الاتجاه بدقة.",
      tipEn = "Use the built-in Qiblah Compass inside the Prayer tab to orient accurately.",
      evidenceAr = "قال ﷺ للمسيء صلاته: «إذا قمت إلى الصلاة فأسبغ الوضوء ثم استقبل القبلة فكبّر» [البخاري ومسلم].",
      evidenceEn = "The Prophet ﷺ instructed: 'When you stand for prayer, perfect Wudu, face the Qiblah, and say Takbir.' [Bukhari & Muslim].",
      motionType = StepMotionType.QIYAM,
      durationSeconds = 9
    ),
    LearningStep(
      id = "prayer_2",
      topic = LearningTopic.PRAYER,
      stepNumber = 2,
      titleAr = "تكبيرة الإحرام",
      titleEn = "Opening Takbir",
      badgeAr = "ركن أساسي",
      badgeEn = "Pillar (Rukn)",
      repeatCount = 1,
      instructionAr = "ارفع يديك حذو منكبيك أو أذنيك وأصابعك مضمومة موجهة للقبلة، وقل: «الله أكبر»، ثم ضع يدك اليمنى على كف ورسغ يدك اليسرى على صدرك.",
      instructionEn = "Raise both hands to shoulder or ear level with palms facing the Qiblah and say 'Allahu Akbar', then place your right hand over your left hand/wrist on your chest.",
      dhikrAr = "اللَّهُ أَكْبَرُ",
      dhikrEn = "Allahu Akbar (Allah is the Greatest)",
      tipAr = "يجب النطق بتكبيرة الإحرام مسموعاً لنفسك؛ فهي التي تدخل بها في الصلاة.",
      tipEn = "Say 'Allahu Akbar' audibly to yourself; it formally begins the prayer.",
      evidenceAr = "قال ﷺ: «مفتاح الصلاة الطهور، وتحريمها التكبير، وتحليلها التسليم».",
      evidenceEn = "Reported by Abu Dawud & at-Tirmidhi.",
      motionType = StepMotionType.TAKBIR,
      durationSeconds = 9
    ),
    LearningStep(
      id = "prayer_3",
      topic = LearningTopic.PRAYER,
      stepNumber = 3,
      titleAr = "دعاء الاستفتاح والفاتحة والسورة",
      titleEn = "Opening Dua, Al-Fatihah & Surah",
      badgeAr = "ركن: الفاتحة",
      badgeEn = "Pillar: Al-Fatihah",
      repeatCount = 1,
      instructionAr = "في الركعة الأولى فقط اقرأ دعاء الاستفتاح سراً، ثم استعذ بالله وبسمل، واقرأ سورة الفاتحة آية آية بتدبّر (فهي ركن في كل ركعة)، ثم اقرأ ما تيسّر من القرآن في الركعتين الأولى والثانية.",
      instructionEn = "In the 1st Rak'ah silently recite the Opening Dua, seek refuge, say Bismillah, recite Surah Al-Fatihah carefully (obligatory in every Rak'ah), followed by another short Surah in the first two Rak'ahs.",
      dhikrAr = "سُبْحَانَكَ اللَّهُمَّ وَبِحَمْدِكَ، وَتَبَارَكَ اسْمُكَ، وَتَعَالَى جَدُّكَ، وَلَا إِلَهَ غَيْرُكَ",
      dhikrEn = "Subhanakallahumma wa bihamdika wa tabarakasmuka wa ta'ala jadduka wa la ilaha ghayruk — then Surah Al-Fatihah.",
      tipAr = "قراءة الفاتحة ركن لا تصح الركعة بدونها للإمام والمنفرد، أما المأموم فيستمع لها في الجهرية عند الجمهور.",
      tipEn = "Recite Al-Fatihah clearly without rushing; pause slightly at the end of each verse.",
      evidenceAr = "قال ﷺ: «لا صلاة لمن لم يقرأ بفاتحة الكتاب» [متفق عليه].",
      evidenceEn = "Sahih al-Bukhari & Muslim: 'There is no prayer for whoever does not recite Al-Fatihah.'",
      motionType = StepMotionType.QIYAM_HANDS_FOLDED,
      durationSeconds = 11
    ),
    LearningStep(
      id = "prayer_4",
      topic = LearningTopic.PRAYER,
      stepNumber = 4,
      titleAr = "الركوع والطمأنينة",
      titleEn = "Ruku (Bowing) with Tranquility",
      badgeAr = "ركن أساسي",
      badgeEn = "Pillar (Rukn)",
      repeatCount = 3,
      instructionAr = "كبّر «الله أكبر» مع رفع اليدين، ثم انحنِ حتى يستوي ظهرك أفقياً تماماً بموازاة الأرض، وأمسك ركبتيك بكفيك مفرجتي الأصابع، وسبّح ثلاثاً على الأقل بطمأنينة.",
      instructionEn = "Say 'Allahu Akbar', bow until your back is straight and horizontal, grip both knees with spread fingers, keep your head aligned with your back, and repeat the Tasbih calmly 3 times.",
      dhikrAr = "سُبْحَانَ رَبِّيَ الْعَظِيمِ (٣ مرات)",
      dhikrEn = "Subhana Rabbiyal-Azim (3×) — Glory be to my Lord, the Most Great",
      tipAr = "الطمأنينة ركن أساسي: اثبت في ركوعك حتى تستقر كل عظمة في موضعها ولا تستعجل.",
      tipEn = "Pause completely in stillness; do not rush up before your spine is fully settled.",
      evidenceAr = "قال ﷺ: «فأما الركوع فعظّموا فيه الرب» [رواه مسلم].",
      evidenceEn = "Sahih Muslim: 'As for Ruku, glorify the Lord therein.'",
      motionType = StepMotionType.RUKU,
      durationSeconds = 10
    ),
    LearningStep(
      id = "prayer_5",
      topic = LearningTopic.PRAYER,
      stepNumber = 5,
      titleAr = "الاعتدال والرفع من الركوع",
      titleEn = "I'tidal (Standing Upright)",
      badgeAr = "ركن أساسي",
      badgeEn = "Pillar (Rukn)",
      repeatCount = 1,
      instructionAr = "ارفع رأسك وظهرك من الركوع حتى تعتدل قائماً تماماً مع رفع اليدين قائلاً «سمع الله لمن حمده» (للإمام والمنفرد)، وبعد استواء القيام قل «ربنا ولك الحمد».",
      instructionEn = "Rise smoothly from Ruku until standing completely upright, raising hands and saying 'Sami'Allahu liman hamidah', then once fully upright say 'Rabbana wa lakal-hamd'.",
      dhikrAr = "سَمِعَ اللَّهُ لِمَنْ حَمِدَهُ — رَبَّنَا وَلَكَ الْحَمْدُ حَمْداً كَثِيراً طَيِّباً مُبَارَكاً فِيهِ",
      dhikrEn = "Sami'Allahu liman hamidah — Rabbana wa lakal-hamd, hamdan kathiran tayyiban mubarakan fih.",
      tipAr = "يجب الاعتدال التام والطمأنينة في هذا الوقوف قبل النزول للسجود.",
      tipEn = "Stand fully upright and pause briefly before bending down for Sujud.",
      evidenceAr = "قال ﷺ: «ثم ارفع حتى تعتدل قائماً» [متفق عليه].",
      evidenceEn = "Sahih al-Bukhari & Muslim.",
      motionType = StepMotionType.ITIDAL,
      durationSeconds = 9
    ),
    LearningStep(
      id = "prayer_6",
      topic = LearningTopic.PRAYER,
      stepNumber = 6,
      titleAr = "السجود الأول على الأعضاء السبعة",
      titleEn = "First Sujud (Prostration)",
      badgeAr = "ركن أساسي",
      badgeEn = "Pillar (Rukn)",
      repeatCount = 3,
      instructionAr = "كبّر «الله أكبر» دون رفع اليدين وانزل للسجود على الأعضاء السبعة: الجبهة مع الأنف، والكفين بمحاذاة المنكبين، والركبتين، وأطراف أصابع القدمين، مع مجافاة الذراعين عن الجنبين ورفع الساعدين عن الأرض.",
      instructionEn = "Say 'Allahu Akbar' and prostrate on seven points: forehead with nose, both palms beside shoulders, both knees, and toes pointing toward Qiblah. Keep forearms lifted off the ground.",
      dhikrAr = "سُبْحَانَ رَبِّيَ الْأَعْلَى (٣ مرات)",
      dhikrEn = "Subhana Rabbiyal-A'la (3×) — Glory be to my Lord, the Most High",
      tipAr = "السجود أقرب ما يكون العبد من ربه، فأكثر فيه من الدعاء بعد التسبيح.",
      tipEn = "A believer is closest to Allah in Sujud, so increase your personal Dua after the Tasbih.",
      evidenceAr = "قال ﷺ: «أقرب ما يكون العبد من ربه وهو ساجد فأكثروا الدعاء» [مسلم].",
      evidenceEn = "Sahih Muslim.",
      motionType = StepMotionType.SUJUD,
      durationSeconds = 11
    ),
    LearningStep(
      id = "prayer_7",
      topic = LearningTopic.PRAYER,
      stepNumber = 7,
      titleAr = "الجلسة بين السجدتين",
      titleEn = "Sitting Between Two Prostrations",
      badgeAr = "ركن أساسي",
      badgeEn = "Pillar (Rukn)",
      repeatCount = 1,
      instructionAr = "كبّر «الله أكبر» وارفع من السجود واجلس مفترشاً رجلك اليسرى ناصباً اليمنى، وضع يديك على فخذيك أو ركبتيك وادعُ الله بالمغفرة والرحمة باطمئنان.",
      instructionEn = "Say 'Allahu Akbar' and sit upright calmly resting on your left foot with the right foot upright, hands resting on thighs/knees, and supplicate for forgiveness.",
      dhikrAr = "رَبِّ اغْفِرْ لِي، رَبِّ اغْفِرْ لِي (وَارْحَمْنِي وَاهْدِنِي وَارْزُقْنِي)",
      dhikrEn = "Rabbighfir li, Rabbighfir li (My Lord, forgive me, have mercy on me, guide me, and provide for me).",
      tipAr = "كثير من الناس يستعجلون في هذه الجلسة، فاحرص على استقرار ظهرك وخشوعك فيها.",
      tipEn = "Do not rush this sitting posture; settle your back completely upright before the second Sujud.",
      evidenceAr = "قال ﷺ: «ثم ارفع حتى تطمئن جالساً» [البخاري].",
      evidenceEn = "Sahih al-Bukhari.",
      motionType = StepMotionType.JALSA,
      durationSeconds = 9
    ),
    LearningStep(
      id = "prayer_8",
      topic = LearningTopic.PRAYER,
      stepNumber = 8,
      titleAr = "السجود الثاني والقيام للركعة التالية",
      titleEn = "Second Sujud & Next Rak'ah",
      badgeAr = "ركن أساسي",
      badgeEn = "Pillar (Rukn)",
      repeatCount = 3,
      instructionAr = "كبّر واسجد السجدة الثانية مثل الأولى قائلاً «سبحان ربي الأعلى» ثلاثاً، ثم كبّر وانهض للركعة الثانية وكرر الفاتحة والسورة والركوع والسجود.",
      instructionEn = "Say 'Allahu Akbar' and perform the second Sujud identically, saying 'Subhana Rabbiyal-A'la' 3×. Then say 'Allahu Akbar' and stand up to begin the next Rak'ah.",
      dhikrAr = "سُبْحَانَ رَبِّيَ الْأَعْلَى (٣ مرات) ← اللَّهُ أَكْبَرُ للقيام",
      dhikrEn = "Subhana Rabbiyal-A'la (3×) -> Allahu Akbar to rise",
      tipAr = "في الركعة الثالثة والرابعة من الظهر والعصر والعشاء والمغرب تكتفي بقراءة الفاتحة سراً فقط.",
      tipEn = "In the 3rd and 4th Rak'ahs, recite Surah Al-Fatihah only (silently).",
      evidenceAr = "هكذا صفة كل ركعة من صلاته ﷺ في الصحيحين.",
      evidenceEn = "Reported in Sahih al-Bukhari & Muslim.",
      motionType = StepMotionType.SUJUD,
      durationSeconds = 9
    ),
    LearningStep(
      id = "prayer_9",
      topic = LearningTopic.PRAYER,
      stepNumber = 9,
      titleAr = "التشهد والصلاة الإبراهيمية",
      titleEn = "Tashahhud & Salawat on the Prophet ﷺ",
      badgeAr = "واجب / ركن أخير",
      badgeEn = "Tashahhud",
      repeatCount = 1,
      instructionAr = "في نهاية الركعة الثانية (التشهد الأول) والأخيرة (التشهد الأخير) اجلس وضع يدك اليسرى على فخذك الأيسر، واقبض أصابع اليمنى مع الإشارة بالسبابة تجاه القبلة عند الدعاء والتشهد.",
      instructionEn = "After the 2nd Rak'ah and final Rak'ah, sit with your left palm on your left thigh, form a ring or fist with your right hand pointing the index finger toward Qiblah, and recite Tashahhud (plus Salawat & Dua in the final sitting).",
      dhikrAr = "التَّحِيَّاتُ لِلَّهِ وَالصَّلَوَاتُ وَالطَّيِّبَاتُ، السَّلَامُ عَلَيْكَ أَيُّهَا النَّبِيُّ وَرَحْمَةُ اللَّهِ وَبَرَكَاتُهُ، السَّلَامُ عَلَيْنَا وَعَلَى عِبَادِ اللَّهِ الصَّالِحِينَ، أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ وَأَشْهَدُ أَنَّ مُحَمَّداً عَبْدُهُ وَرَسُولُهُ",
      dhikrEn = "At-tahiyyatu lillahi was-salawatu wat-tayyibat... followed by Allahumma salli 'ala Muhammad (Salawat Ibrahimiyyah) in the final sitting.",
      tipAr = "في التشهد الأخير تُكمل بالصلاة الإبراهيمية ثم تستعيذ بالله من أربع قبل السلام.",
      tipEn = "In the final sitting, follow Tashahhud with Salawat Ibrahimiyyah and seek refuge from four trials before Salam.",
      evidenceAr = "حديث ابن مسعود وكعب بن عجرة في الصحيحين.",
      evidenceEn = "Reported in Sahih al-Bukhari & Muslim.",
      motionType = StepMotionType.TASHAHHUD,
      durationSeconds = 12
    ),
    LearningStep(
      id = "prayer_10",
      topic = LearningTopic.PRAYER,
      stepNumber = 10,
      titleAr = "التسليم وختام الصلاة",
      titleEn = "Taslim (Concluding Prayer)",
      badgeAr = "ركن ختامي",
      badgeEn = "Final Pillar",
      repeatCount = 2,
      instructionAr = "بعد الانتهاء من التشهد والدعاء، التفت برأسك يميناً قائلاً: «السلام عليكم ورحمة الله»، ثم التفت يساراً قائلاً: «السلام عليكم ورحمة الله». وبذلك تتم صلاتك وتبدأ أذكار ما بعد الصلاة.",
      instructionEn = "Turn your head gently to the right saying 'Assalamu 'alaykum wa rahmatullah', then turn to the left saying 'Assalamu 'alaykum wa rahmatullah'. Follow immediately with post-prayer Adhkar.",
      dhikrAr = "السَّلَامُ عَلَيْكُمْ وَرَحْمَةُ اللَّهِ (يميناً ثم يساراً)",
      dhikrEn = "Assalamu 'alaykum wa rahmatullah (Right, then Left)",
      tipAr = "لا تنسَ أستغفر الله (٣ مرات)، اللهم أنت السلام ومنك السلام، والتسبيح ٣٣ مرة بعد السلام.",
      tipEn = "After Salam, say Astaghfirullah 3× and use the app's Adhkar tab for post-Salah Dhikr.",
      evidenceAr = "قال ﷺ: «وتحليلها التسليم» وكان يسلم عن يمينه وعن يساره حتى يُرى بياض خده.",
      evidenceEn = "Sahih Muslim — the Prophet ﷺ turned right and left saying Taslim.",
      motionType = StepMotionType.SALAM,
      durationSeconds = 9
    )
  )

  val PRAYER_RAKAA_TABLE: List<RakaaRow> = listOf(
    RakaaRow("الفجر", "Fajr", 2, 2, 0, "جهرية", "Aloud"),
    RakaaRow("الظهر", "Dhuhr", 4, 4, 2, "سرية", "Silent"),
    RakaaRow("العصر", "Asr", 4, 0, 0, "سرية", "Silent"),
    RakaaRow("المغرب", "Maghrib", 3, 0, 2, "أول ٢ جهرية", "First 2 Aloud"),
    RakaaRow("العشاء", "Isha", 4, 0, 2, "أول ٢ جهرية", "First 2 Aloud")
  )

  val WUDU_CONDITIONS_AR: List<String> = listOf(
    "الإسلام والعقل والتمييز والنية.",
    "طهارة الماء وعدم وجود حائل يمنع وصول الماء للبشرة (كطلاء الأظافر أو الشمع).",
    "الاستنجاء أو الاستجمار قبل البدء عند الحاجة."
  )

  val WUDU_NULLIFIERS_AR: List<String> = listOf(
    "الخارج من السبيلين (البول أو الغائط أو الريح).",
    "النوم المستغرق الثقيل أو زوال العقل بالإغماء.",
    "مسّ الفرج باليد مباشرة بغير حائل (عند الجمهور) أو أكل لحم الإبل."
  )

  val WUDU_CONDITIONS_EN: List<String> = listOf(
    "Sincere intention in the heart.",
    "Clean, pure water and removing barriers like waterproof nail polish or grease.",
    "Cleansing after using the restroom beforehand."
  )

  val WUDU_NULLIFIERS_EN: List<String> = listOf(
    "Anything discharged from the private passages (urine, stool, or passing wind).",
    "Deep sleep where awareness is lost, or fainting/unconsciousness.",
    "Eating camel meat or touching private parts directly without a barrier."
  )

  val VIDEO_LESSONS: List<VideoLessonSuggestion> = listOf(
    VideoLessonSuggestion(
      id = "vid_wudu_1",
      topic = LearningTopic.WUDU,
      titleAr = "صفة وضوء النبي ﷺ عملياً بالتفصيل",
      titleEn = "How the Prophet ﷺ Performed Wudu Step-by-Step",
      speakerAr = "دروس عملية موثوقة على يوتيوب",
      speakerEn = "Trusted Practical Demonstration on YouTube",
      durationLabelAr = "شرح مرئي عملي",
      durationLabelEn = "Practical Video",
      youtubeSearchQuery = "تعليم الوضوء الصحيح عمليا صفة وضوء النبي"
    ),
    VideoLessonSuggestion(
      id = "vid_wudu_2",
      topic = LearningTopic.WUDU,
      titleAr = "أخطاء شائعة في الوضوء وكيفية تجنبها",
      titleEn = "Common Wudu Mistakes & How to Correct Them",
      speakerAr = "شروحات فقهية مصوّرة",
      speakerEn = "Illustrated Fiqh Guide",
      durationLabelAr = "تصحيح الأخطاء",
      durationLabelEn = "Mistake Check",
      youtubeSearchQuery = "أخطاء الوضوء والوضوء الصحيح خطوة بخطوة"
    ),
    VideoLessonSuggestion(
      id = "vid_prayer_1",
      topic = LearningTopic.PRAYER,
      titleAr = "تعلم صفة صلاة النبي ﷺ عملياً من التكبير إلى التسليم",
      titleEn = "Complete Practical Prayer Guide from Takbir to Salam",
      speakerAr = "دروس عملية موثوقة على يوتيوب",
      speakerEn = "Trusted Practical Demonstration on YouTube",
      durationLabelAr = "فيديو تطبيقي كامل",
      durationLabelEn = "Full Video Guide",
      youtubeSearchQuery = "تعليم الصلاة الصحيحة عمليا صفة صلاة النبي"
    ),
    VideoLessonSuggestion(
      id = "vid_prayer_2",
      topic = LearningTopic.PRAYER,
      titleAr = "تعليم الصلاة والوضوء خطوة بخطوة للمبتدئين والأطفال",
      titleEn = "Step-by-Step Prayer & Wudu for Beginners & Kids",
      speakerAr = "سلسلة التعليم الميسّر",
      speakerEn = "Simplified Visual Series",
      durationLabelAr = "شرح مبسّط بالصوت والصورة",
      durationLabelEn = "Easy Audio-Visual",
      youtubeSearchQuery = "تعليم الوضوء والصلاة للأطفال والمبتدئين خطوة بخطوة"
    )
  )

  fun getSteps(topic: LearningTopic): List<LearningStep> {
    return when (topic) {
      LearningTopic.WUDU -> WUDU_STEPS
      LearningTopic.PRAYER -> PRAYER_STEPS
    }
  }

  fun getVideoLessons(topic: LearningTopic): List<VideoLessonSuggestion> {
    return VIDEO_LESSONS.filter { it.topic == topic }
  }

  private fun prefs(context: Context): SharedPreferences {
    return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
  }

  fun getLearnedStepIds(context: Context): Set<String> {
    return prefs(context).getStringSet(KEY_LEARNED_STEPS, emptySet())?.toSet() ?: emptySet()
  }

  fun toggleStepLearned(context: Context, stepId: String): Set<String> {
    val current = getLearnedStepIds(context).toMutableSet()
    if (stepId in current) current.remove(stepId) else current.add(stepId)
    prefs(context).edit().putStringSet(KEY_LEARNED_STEPS, current).apply()
    return current
  }

  fun markStepLearned(context: Context, stepId: String): Set<String> {
    val current = getLearnedStepIds(context).toMutableSet()
    current.add(stepId)
    prefs(context).edit().putStringSet(KEY_LEARNED_STEPS, current).apply()
    return current
  }

  fun getTopicCompletionCount(learnedIds: Set<String>, topic: LearningTopic): Int {
    val steps = getSteps(topic)
    return steps.count { it.id in learnedIds }
  }
}
