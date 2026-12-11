[English](README.md) · [Türkçe](README.tr.md) · [Deutsch](README.de.md) · [العربية](README.ar.md) · [Kurmancî](README.ku.md) · [Español](README.es.md) · [简体中文](README.zh-CN.md) · [日本語](README.ja.md)

# NextVoice — Bireysel Katılım ve İnsan Merkezli Ölçüm Verileri

[İş akışı ve algoritma](docs/WORKFLOW.tr.md)

**NextLife modülü.**

![NextVoice: Geri bildirimi toplar ve izler](assets/module-cover.webp)

## NextLife’taki görevi

Bireysel geri bildirim ve deneyimleri toplar, sonrasında ne yapıldığının takibini sağlar.

### Kapsam ve güvenceler

İnsanlar sorun bildirebilir, iyileştirme önerebilir veya deneyimlerini anlatabilir. Bireysel geri bildirim ile sonuçları değerlendiren ölçümler birbirinden ayrı tutulur.

## İlgili modüller

- [NextResult](https://github.com/human-centered-computing/nextresult/blob/main/README.tr.md) · Geri bildirim ve diğer kanıtlarla insanlara sağlanan faydayı ve olası zararları değerlendirir.
- [NextAgora](https://github.com/human-centered-computing/nextagora/blob/main/README.tr.md) · Fikirlerin planlama öncesinde tartışıldığı, sınandığı ve geliştirildiği açık bir alandır.

## Mevcut dokümantasyon

> Bu özel depo Framework tanımından başlatılmıştır. Geliştirme, sürüm ve işletim hazırlığı ayrı inceleme gerektirir. Asıl Framework malzemesi ve geçmişi korunur.
>
> [Kaynak tanım](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextVoice/README.tr.md) · [Planlama ve analiz](https://github.com/human-centered-computing/nextroadmap/tree/main/NextVoice)

> **Yerelleştirme standardı:** İngilizce esas, varsayılan ve yedek dildir; Almanca, Türkçe ve Arapça zorunlu seçilebilir çevirilerdir. Mevcut ek diller korunabilir. Bkz. [HCC politikası](https://github.com/human-centered-computing/.github/blob/main/POLICIES.md#10-multilingual-and-universal-design).

**Amaç:** NextVoice, bireylerin yalnızca sorun, şikâyet, fikir, itiraz ve çözüm önerilerini değil, **kurumsal müdahalelerin insan yaşamını ne ölçüde değiştirdiğini araştırmaya yarayan verileri** de iletebileceği NextLife uygulaması olarak planlanır.

**Uygulama durumu:** İlk pilot; giriş sonrası geri bildirim gönderme ve yalnızca kendi kayıtlarını takip etme işlevlerini içerir. Aşağıdaki üç etki akışı ve sonuç ölçümleri sonraki aşamalardır. Üretim yayını öncesi bağımsız inceleme gerekir.

## Modül ilişkileri

![NextVoice: Geri bildirimi toplar ve izler. Yetkili etki ölçümleri.](assets/module-relationships.tr.svg)

## Depo ve modül bağımlılıkları

- **Bağımsız ürün deposu:** [NextVoice](https://github.com/human-centered-computing/nextvoice)
- [Framework depo kataloğu](https://github.com/human-centered-computing/nextlife-framework/blob/main/README.tr.md)

**İlgili modüller ve depolar (tasarım bağlantılarıdır; çalışan entegrasyon kanıtı değildir):**

- [NextForm](https://github.com/human-centered-computing/nextform) · [Framework tanımı](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextForm/README.tr.md)
- [NextTask](https://github.com/human-centered-computing/nexttask) · [Framework tanımı](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextTask/README.tr.md)
- [NextProject](https://github.com/human-centered-computing/nextproject) · [Framework tanımı](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextProject/README.tr.md)
- [NextResult](https://github.com/human-centered-computing/nextresult) · [Framework tanımı](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextResult/README.tr.md)

## NextVoice'un iki temel işlevi

1. **Geri bildirim ve yönetime katılım:** Bireyin sorununu, ihtiyacını, önerisini, çözüm fikrini, talebini veya itirazını bildirmesi ve süreci izlemesi.
2. **Bireysel insan merkezli etki ölçümü:** Gerektiğinde ve hukukî/etik koşullarla, müdahaleden **önce, süreç içinde ve sonra** deneyimlenen sorun yoğunluğu, harcanan zaman, maddi yük, erişilebilirlik, güvenlik, yaşam kalitesi, adalet, memnuniyet, beklenmeyen zararlar ve sorunun tekrarlaması hakkında yapılandırılmış ve açık uçlu veri toplanması.

**Önemli ayrım:** Etki ölçümü için verilen her cevap yeni bir şikâyet değildir. `feedback` ve `outcome_measurement` amaçlarını ayrı kaydederiz; ilgili müdahaleye ancak uygun yetki ve hukukî dayanakla bağlarız.

## NextVoice ve NextVote iş bölümü

| Amaç | Uygulama |
| --- | --- |
| Bireyin sorun, öneri veya kendi deneyimini iletmesi | **NextVoice** |
| Bir kişinin görev/proje sonrası deneyimini ve yaşamına etkisini bildirmesi | **NextVoice** |
| Belirlenen kişilere/gruba aynı soruları sorarak **toplu bilgi** alınması | [NextVote](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextVote/README.tr.md) — toplu anket/danışma |
| Belirli yetkili kişi veya grubun tercih ve **kararının oylanması** | [NextVote](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextVote/README.tr.md) — oylama/karar |
| İki kaynağın ve uygulama kanıtlarının birlikte değerlendirilmesi | [NextResult](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextResult/README.tr.md) |

NextVote'un toplu bilgi toplaması, her sorunun bağlayıcı oy olduğu anlamına gelmez. Gizli oylar ile tanımlanabilir NextVoice kayıtları birleştirilemez.

<a name="feedback-outcomes"></a>

## Geri bildirimin üç sonucu ve takibi

NextVoice’a gelen geri bildirim için sorumlu birim üç yolu değerlendirir ve gerekçesini kaydeder:

1. **Bilgilendirme:** Soruyu yanıtla, mevcut bilgiyi paylaş veya kişiyi doğru kaynağa yönlendir.
2. **Süreç:** Yanıt tek başına yeterli değilse sorumluyu ve izlenecek adımları belirle. Gerekiyorsa [NextTask](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextTask/README.tr.md) üzerinden işi görevlendir ve takip et.
3. **Dönüşüm projesi:** Kalıcı değişiklik gerekiyorsa ihtiyacı [NextProject](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextProject/README.tr.md) üzerinden ön proje olarak çerçevele ve belirsizlikleri NextAgora’da tartışmaya aç. Tam proje ancak gerekli yetkili onayıyla başlar.

Her geri bildirim otomatik olarak görev veya proje oluşturmaz. Üçüncü yolun akışını [Geri bildirimden insan faydasına](https://github.com/human-centered-computing/nextlife/blob/main/README.tr.md#feedback-outcomes) bölümünde görebilirsin.

Bu süreçlerin sonuçları insanların hayatını etkilediğinde NextVoice üzerinden yeniden ölçüm alınabilir. Hukuka uygun biçimde elde edilen bireysel gözlemler, NextVote'dan gelen toplu yanıtlar ve kurumsal uygulama kanıtlarıyla beraber NextResult'a değerlendirme girdisi olur.

## Önerilen kayıt ve hak güvenceleri

- **Başvuru:** `input_id`, `input_type` (geri bildirim / etki ölçümü), konu, tarih, dil/erişilebilirlik, sorumlu kurum ve görünürlük.
- **Geri bildirim:** Sorun, öneri, kaynak kanıt, üç etki kararı, bildirim, durum ve itiraz.
- **Ölçüm:** `measurement_id`, ilgili vaka/müdahale, ölçek veya soru sürümü, başlangıç/izlem dönemi, göstergeler, bireysel yanıtlar, belirsizlik ve ölçüm koşulları.
- **Koruma:** Belirli amaç ve hukuki dayanak, gerektiğinde gönüllü katılım ve bilgilendirme, asgari veri, rol bazlı erişim, saklama süresi, hassas verileri koruma ve itiraz.

Kişilere gereksiz kimlik bilgisi vermeleri dayatılamaz. Eksik ve olumsuz yanıtlar korunur. Tek kişinin deneyimi bütün nüfus için ölçülmüş etki sayılmaz.

## İnsan ve yapay zekâ ortaklığı

Yapay zekâ dil desteği, sınıflandırma, özetleme, benzer sorunları birleştirme ve ölçümde tutarlılık kontrolü yapabilir. İnsanlar soru ve göstergeleri belirler, olası zararları inceler, sınıflandırma hatalarını düzeltir ve kararları onaylar. Algoritma değişiklikleri test, sürüm, denetim ve geri alma mekanizmasına bağlıdır.

[NextResult değerlendirme algoritması](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextResult/EVALUATION_ALGORITHM.tr.md) · [Katılımcı Yönetişim](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextAgora/discussions/participatory-governance/README.tr.md) · [NextLife](https://github.com/human-centered-computing/nextlife-framework/blob/main/README.tr.md)

## İlk geri bildirim pilotu

Java 21 / Spring Boot 3.5.16 servis, PostgreSQL 16 ve sürümlü veritabanı geçişi. NextID oturumunun imzası, kaynağı, süresi, kullanıcı kimliği ve `nextvoice-api` hedefi doğrulanır. Giriş yapan herkes başvurabilir; liste ve detay sorguları yalnızca kayıt sahibine açıktır. Girişsiz istek reddedilir; başka kişinin kaydı 404 döner. Aynı kullanıcının tekrar gönderimi aynı anahtarla tek kayıt oluşturur; farklı içerikle anahtar tekrar kullanımı reddedilir. Boyut, sayfalama ve önbellek kısıtları uygulanır; metin ve oturum anahtarları günlüğe yazılmaz.

Ortak NextLife ekranında form, gerçek takip numarası, kişisel liste ve detay EN/TR/DE/AR dillerindedir; Arapça sağdan sola çalışır. Eski uzun ana sayfa metninde Almanca için İngilizce yedek kullanılır. Yalnız ALINDI durumu uygulanmıştır; yanıt, görevlendirme, proje, dosya ve yapay zekâ entegrasyonu henüz yoktur. Gerçek veriler Git/imaja eklenmez. Geliştirici testleri bağımsız kabul veya üretim güvenliği kanıtı değildir.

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

## NV-P02 — olumlu geri bildirim ve kurum hedefleri

Takdir ve teşekkür ayrı türlerdir. Giriş yapan kullanıcı aktif birim/program seçebilir; seçim yapılmazsa kurumun merkezi havuzu kullanılır. Kaydedilen hedef bilgisi onay ve kişisel takip ekranında korunur. Bu veri nitel geri bildirimdir; memnuniyet puanı değildir.

Birim sorgusu yalnız `nextorg.routing.read` ve kurum kapsamı olan servis kimliğiyle yapılır; kullanıcı belirteci başka servise iletilmez. Servis kimliğine kimlik yönetimi ya da birim değiştirme yetkisi verilmez. Seçilen hedef sorgulanamıyorsa merkeze sessiz yönlendirme yapılmaz; merkezi gönderim birim servisi arızasında da çalışır.

Kurum ayarları ve özel servis parolası NextConfig tarafından hazırlanır. V2 geçişinden önce özel veritabanı yedeği alın; uygulanmış V1 dosyasını değiştirmeyin. 18 servis testi ve ortak arayüzün 47 testi geçti. Güncel dağıtım kanıtı NextRoadmap NV-P02 kaydındadır. Yanıt/görev/proje süreçleri sonraki ayrı aşamalardır.

## NextVoiceCenter

`/nextvoicecenter`, NextVoice içindeki yetkili merkez ekranıdır. Görüntüleme, başkası adına kayıt, birime atama, yanıt ve çözme için ayrı `nextvoice.center.*` izinleri ve kurum kapsamı gerekir. Kayıtlı NextID kullanıcısı doğrulanır; sistem otomatik `NEXTVOICE_CENTER` kaynağını ve gerçek yetkiliyi kaydeder. Kaydı kişi kendi takibinde görür; gönderen merkez işaretini değiştiremez. Aktör kimliği denetim için içeride tutulur.

İlk hedef ve atama geçmişi korunur. Sürüm ve işlem anahtarı eşzamanlı kaybı/tekrarı engeller. Çözülen kayıt yeniden açılmadan değiştirilemez; yeniden açma sonraki aşamadır. V3/V4 öncesinde özel yedek alınır. NextTask ve proje entegrasyonları bu kayıt yönlendirmesinden ayrıdır.

### Center message recipients (2026-12-01)

The responsible selector prefers the current assignment, then the original submitted unit/program. Center may change it to an active NextOrg target. Direct response/resolution uses the user-visible message; forwarding uses a separate UNIT-addressed message. Owner history exposes routing status and target but redacts the unit-only body. Existing historical messages remain submitter-visible through migration V5. Unit messages are stored with the case/recipient snapshot; this does not send email or grant unit staff access.

### NextVoiceResponse / unit representatives

`/nextvoiceresponse` is a representative workspace of the NextVoice domain. Center manages registered NextID users under the exact `nextvoice.center.representatives` permission, plus Center view/institution scope. Active unit membership is a scoped resource authorization: it grants only that unit's currently assigned cases and support notes to Center, never institution-wide Center or identity-administrator access. Deactivation and reassignment are checked on each request. Support notes are CENTER-addressed and omitted from owner APIs. Other units' internal notes are not shown. Center retains user replies, assignment and final closure. V6 preserves membership state/version/audit and earlier case history. No email delivery is implied.

Run the existing NextVoice API/UI and NextLife portal Docker services; this workspace does not require a separate database or identity service. Reproducible local acceptance is provided by NextConfig `scripts/check-nextvoice-response.py`.
