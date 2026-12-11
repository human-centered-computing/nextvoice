[English](README.md) · [Türkçe](README.tr.md) · [Deutsch](README.de.md) · [العربية](README.ar.md) · [Kurmancî](README.ku.md) · [Español](README.es.md) · [简体中文](README.zh-CN.md) · [日本語](README.ja.md)

# NextVoice — التغذية الراجعة الفردية والأدلة المتمحورة حول الإنسان

[سير العمل والخوارزمية (بالإنجليزية)](docs/WORKFLOW.md)

**وحدة NextLife.**

![NextVoice · وحدة NextLife](assets/module-cover.webp)

## الدور في NextLife

يجمع الملاحظات الفردية والتجارب المعيشة ويتابعها.

### النطاق وتدابير الحماية

يمكن للناس الإبلاغ عن مشكلة أو اقتراح تحسين أو وصف تجربة. وتُفصل الملاحظات الفردية عن المقاييس المستخدمة لتقييم النتائج.

![NextVoice · مخطط علاقات الوحدة](assets/module-relationships.shared.svg)

*يعرض المخطط علاقات التصميم، ولا يثبت وجود تكامل تشغيلي.*

## الوحدات ذات الصلة

- [NextResult](https://github.com/human-centered-computing/nextresult/blob/main/README.ar.md) · يقيّم المنافع والأضرار التي تلحق بالناس استنادًا إلى الملاحظات والأدلة الأخرى.
- [NextAgora](https://github.com/human-centered-computing/nextagora/blob/main/README.ar.md) · مساحة مفتوحة لمناقشة الأفكار واختبارها وتحسينها قبل التخطيط.

## الوثائق الحالية

> تم إعداد هذا المستودع الخاص استنادًا إلى مواصفات إطار العمل. يتطلب التنفيذ والإصدار والجاهزية التشغيلية مراجعة مستقلة. وتُحفظ المواد الأصلية وسجلها في إطار العمل.
>
> [المواصفات المصدرية](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextVoice/README.ar.md) · [التخطيط والتحليل](https://github.com/human-centered-computing/nextroadmap/tree/main/NextVoice)

> **معيار التوطين:** الإنجليزية هي اللغة المرجعية والافتراضية والاحتياطية؛ والألمانية والتركية والعربية ترجمات إلزامية قابلة للاختيار. يجوز الاحتفاظ باللغات الإضافية الموجودة. راجع [سياسة HCC](https://github.com/human-centered-computing/.github/blob/main/POLICIES.md#10-multilingual-and-universal-design).

**الغرض:** NextVoice هو تطبيق NextLife المقترح لجمع **مدخلات على مستوى الفرد**، لا المشكلات والشكاوى والأفكار والاعتراضات والحلول المقترحة فقط، بل أيضًا **بيانات القياس المتمحورة حول الإنسان** اللازمة لتقييم ما إذا كانت الإجراءات المؤسسية تحسن حياة الناس بالفعل.

**حالة التنفيذ:** يتيح الإصدار التجريبي الأول إرسال الملاحظات بعد تسجيل الدخول ومتابعة سجلات المستخدم نفسه فقط. تبقى مسارات التأثير الثلاثة وقياس النتائج أدناه مخططة. تلزم مراجعة مستقلة قبل إصدار الإنتاج.

## المستودع واعتماديات الوحدات

- **مستودع المنتج المستقل:** [NextVoice](https://github.com/human-centered-computing/nextvoice)
- [دليل مستودعات إطار العمل](https://github.com/human-centered-computing/nextlife-framework/blob/main/README.ar.md)

**الوحدات والمستودعات المرتبطة (مراجع تصميمية وليست دليلًا على تكامل عامل):**

- [NextForm](https://github.com/human-centered-computing/nextform) · [مواصفات إطار العمل](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextForm/README.ar.md)
- [NextTask](https://github.com/human-centered-computing/nexttask) · [مواصفات إطار العمل](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextTask/README.ar.md)
- [NextProject](https://github.com/human-centered-computing/nextproject) · [مواصفات إطار العمل](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextProject/README.ar.md)
- [NextResult](https://github.com/human-centered-computing/nextresult) · [مواصفات إطار العمل](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextResult/README.ar.md)

## استخدامان متكاملان لـ NextVoice

1. **المشاركة والتغذية الراجعة:** أتح للشخص وصف مشكلة وتقديم اقتراح أو حل وطلب معلومات والإبلاغ عن حاجة غير ملباة أو الاعتراض على رد مؤسسي.
2. **القياس والمتابعة المتمحوران حول الإنسان:** عند الملاءمة والقانونية اجمع تجربة الفرد **قبل الإجراء المؤسسي وأثناءه وبعده**: شدة المشكلة وعبء الوقت/المال والوصول والسلامة وقابلية الاستخدام والإنصاف والتغيير المتصور والضرر غير المقصود والرضا عن العملية وتكرار المشكلة. ادعم المؤشرات المنظمة والأدلة السردية الطوعية.

لا تشكل إجابة الشخص على الاستبيان **دائمًا شكوى جديدة**. افصل سجلات `feedback` و`outcome_measurement` بأغراض وحقوق وصول منفصلة وروابط بالحالة ذات الصلة عند السماح.

## أي قناة تجمع ماذا؟

| السؤال | القناة المناسبة |
| --- | --- |
| فرد يصف مشكلة أو حلًا أو تجربة شخصية | **NextVoice** |
| شخص يبلغ عما إذا كانت مهمة أو مشروع مكتمل قد ساعده | **NextVoice** |
| طرح الأسئلة المنظمة نفسها على مجموعة محددة لجمع معلومات جماعية | [NextVote](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextVote/README.ar.md) — وضع التشاور/الاستبيان الجماعي |
| دعوة مجموعة مؤهلة محددة للتصويت على خيار مخول | [NextVote](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextVote/README.ar.md) — وضع القرار/التصويت |
| تحليل الأدلة من هذه المصادر للنتائج الإنسانية الفعلية | [NextResult](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextResult/README.ar.md) |

يمكن لاستبيانات NextVote الجماعية جمع إجابات فردية ضمن مجموعة، لكن **غرضها الاستطلاع والتحليل الجماعيان**؛ ليست كل مسألة من هذا النوع اقتراعًا ملزمًا قانونيًا. قد تتطلب قواعد سرية الاقتراع الفصل التام عن سجلات NextVoice القابلة للتعرف.

<a name="feedback-outcomes"></a>

## النتائج الثلاث للتغذية الراجعة ومتابعتها

تقيّم الجهة المسؤولة هذه المسارات الثلاثة لكل ملاحظة ترد عبر NextVoice، وتوثّق أسباب اختيار المسار المناسب:

1. **تقديم المعلومات:** الإجابة عن السؤال، أو مشاركة المعلومات المتاحة، أو توجيه الشخص إلى المصدر المناسب.
2. **إجراء متابعة:** إذا لم تكفِ الإجابة وحدها، يُحال الأمر إلى الجهة المختصة، ويُحدّد المسؤول والخطوات التالية.
3. **مشروع تحوّل:** إذا لزم تغيير دائم، تُصاغ الحاجة في NextProject على شكل مشروع أولي، وتُطرح المسائل المفتوحة للنقاش في NextAgora.

المسار الثالث وحده يدخل دورة حياة المشروع. ولا يبدأ المشروع الكامل إلا بموافقة الأشخاص المخوّلين.

[اطّلع على دورة حياة المشروع في NextLife](https://github.com/human-centered-computing/nextlife/blob/main/README.ar.md#feedback-outcomes)

عندما يحتمل أن يكون لرد أو مهمة أو قرار أو مشروع أثر على الناس، يمكن لـ NextVoice جمع قياسات وشهادات متابعة إضافية. مع السلطة والضمانات المناسبة، تتدفق تلك البيانات إلى NextResult مع بيانات NextVote الجماعية والسجلات المؤسسية المتحقق منها للتقييم القائم على الأدلة. ثم يعيد NextResult نتائج مخولة ومفهومة للمراجعة والمتابعة.

## فئات البيانات والضمانات المقترحة

- **التقديم:** `input_id` و`input_type` (تغذية راجعة / قياس)، الموضوع واللغة/الصيغة المتاحة ووقت التقديم والوحدة المسؤولة وظهور المشارك.
- **التغذية الراجعة:** الوصف والأدلة والعلاج المقترح والفرز وتقييمات الآثار الثلاثة والحالة والإخطارات والاعتراض.
- **القياس:** `measurement_id` و`case_or_intervention_ref` وإصدار أداة القياس وفترة خط الأساس/المتابعة وتعريف المؤشر والإجابة وعدم اليقين والسياق ومصدر أخذ العينات/الموافقة.
- **الحماية:** غرض صريح وأساس قانوني مطبق ومشاركة طوعية عند الاقتضاء وتقليل البيانات وضوابط الوصول والاحتفاظ وضمانات البيانات الحساسة وإمكانية الاعتراض على السجلات غير الدقيقة وفصل هوية المشارك عن التحليلات كلما أمكن.

**يجب ألا يتوقف القياس المتمحور حول الإنسان على كشف معلومات هوية غير ضرورية**، وألا يُستخدم للضغط على الناس لتقديم تقارير إيجابية. سجّل البيانات الناقصة وعدم الاستجابة. لا تخلط التجربة الفردية بإثبات سببي على مستوى السكان.

## التعاون البشري مع الذكاء الاصطناعي

قد يساعد الذكاء الاصطناعي في الوصول اللغوي والنسخ والتصنيف وتجميع الاقتراحات وفحوص جودة القياس الأولية تحت الإشراف. يحدد البشر الأسئلة والحدود الأخلاقية ويصححون التصنيفات الخاطئة ويراجعون إشارات الضرر ويظلون مسؤولين عن القرارات. تتطلب إصدارات الذكاء الاصطناعي أو الخوارزمية الجديدة اختبارًا موثقًا وموافقة بشرية وإمكانية التراجع.

[بروتوكول خوارزمية تقييم NextResult](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextResult/EVALUATION_ALGORITHM.md) · [الحوكمة التشاركية في NextAgora](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextAgora/discussions/participatory-governance/README.ar.md) · [NextLife](https://github.com/human-centered-computing/nextlife-framework/blob/main/README.ar.md)

## الإصدار التجريبي الأول للملاحظات

خدمة Java 21 وSpring Boot 3.5.16 وقاعدة PostgreSQL 16 مع ترحيل ذي إصدار. يتم التحقق من توقيع NextID والمُصدر والانتهاء وهوية المستخدم والجمهور `nextvoice-api`. يمكن لأي مستخدم مسجل الإرسال؛ تقتصر القوائم والتفاصيل على المالك. تُرفض الطلبات المجهولة وتُرجع السجلات الخاصة بالآخرين 404. يمنع مفتاح التكرار إنشاء سجلات مكررة ويُرفض استخدامه بمحتوى مختلف. تُطبق حدود الإدخال والصفحات وعدم التخزين المؤقت، ولا تُسجل النصوص أو رموز الدخول.

توفر واجهة NextLife المشتركة نموذجًا ورقم متابعة حقيقيًا وقائمة شخصية وتفاصيل بلغات EN/TR/DE/AR مع اتجاه عربي من اليمين. تستخدم النصوص القديمة الطويلة الإنجليزية بديلًا للألمانية. نُفذت حالة الاستلام فقط؛ الردود والمهام والمشروعات والمرفقات والذكاء الاصطناعي ليست مدمجة بعد. تبقى البيانات الحقيقية خارج Git والصور. لا تحل اختبارات المطور محل القبول المستقل أو فحص الإنتاج.

```bash
# Product tests / artifact
mvn -B -f backend/pom.xml verify
# Reproducible Java 21 build, including tests
docker build -t hcc/nextvoice:local .
# Harran institution configuration
cd ../nextconfig/harran.edu.tr/NextVoice
./run.sh up -d --build
# Prepared direct Docker command
docker compose --env-file .runtime/deployment.env -f docker-compose.yml up -d --build
```

## NV-P02

التقدير والشكر نوعان مستقلان. يمكن اختيار وحدة أو برنامج؛ بدون اختيار تستخدم الوجهة المركزية. تُحفظ معلومات الهدف للمتابعة.

تستخدم القائمة هوية خدمة بصلاحية `nextorg.routing.read` فقط، دون تمرير رمز المستخدم. تبقى الإرسالات المركزية ممكنة عند تعطل القائمة. الإعدادات في NextConfig. 18 backend tests and 47 shared UI tests pass. الردود والمهام والمشاريع مراحل لاحقة.

## NextVoiceCenter

NextVoiceCenter uses exact scoped view/create/assign/respond/resolve permissions. Registered-user creation records server-set NEXTVOICE_CENTER provenance, separates verified creator and owner, and preserves private audit identity. User-visible history includes replies, assignment and resolution. V3/V4 are forward-only; private backup required. NextTask/project integration remains later work.

### Center message recipients (2026-12-01)

The responsible selector prefers the current assignment, then the original submitted unit/program. Center may change it to an active NextOrg target. Direct response/resolution uses the user-visible message; forwarding uses a separate UNIT-addressed message. Owner history exposes routing status and target but redacts the unit-only body. Existing historical messages remain submitter-visible through migration V5. Unit messages are stored with the case/recipient snapshot; this does not send email or grant unit staff access.

### NextVoiceResponse / unit representatives

`/nextvoiceresponse` is a representative workspace of the NextVoice domain. Center manages registered NextID users under the exact `nextvoice.center.representatives` permission, plus Center view/institution scope. Active unit membership is a scoped resource authorization: it grants only that unit's currently assigned cases and support notes to Center, never institution-wide Center or identity-administrator access. Deactivation and reassignment are checked on each request. Support notes are CENTER-addressed and omitted from owner APIs. Other units' internal notes are not shown. Center retains user replies, assignment and final closure. V6 preserves membership state/version/audit and earlier case history. No email delivery is implied.

Run the existing NextVoice API/UI and NextLife portal Docker services; this workspace does not require a separate database or identity service. Reproducible local acceptance is provided by NextConfig `scripts/check-nextvoice-response.py`.
