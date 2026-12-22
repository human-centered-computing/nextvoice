# NextVoice · Bireysel geri bildirim ve sahip takibi

[English](WORKFLOW.md) · [Türkçe](WORKFLOW.tr.md) · [Modül sayfası](../README.tr.md)

**Doğrulanmış yerel pilot · diğer aşamalar öneri.** Bu dokümantasyon değişikliği yeni bir çalışma zamanı testi veya dağıtım kanıtı değildir.

![İş akışı ve durma koşulu](../assets/workflow.tr.svg)

## Algoritma

1. **Kendi geri bildirimini gönder ve izle.** Kimlik doğrulanmış `/nextvoice` üzerinden gerçek takip kodunu göster. Kayıt sahibini ayrı tut; tekrar istek ikinci bir kayıt oluşturmasın.
2. **Sorumlu çalışma alanına yönlendir.** `/nextvoicecenter` ve `/nextvoiceresponse` için kapsam ile etkin birim atamasını kullan. Kişiye açık mesajları birim veya merkez notlarından ayır.
3. **Bilgi, süreç ve proje yollarını değerlendir.** Üç yolu değerlendir; görev ya da projeyi otomatik oluşturma. Yetkilendirme ve yürütme bu pilottan ayrıdır.
4. **Kapanışı kayıt sahibine sor.** Merkez çözüm önerir; kayıt sahibi onaylar veya inceleme ister. Kişi faydalılık değerlendirmesini reddedebilir, düzeltebilir ya da geri çekebilir. Merkez onun adına yanıt vermez.
5. **Geçmişi koru ve güvenle değerlendir.** Ek takip ve izinli kanıt sürümlerini koru. NextResult sürümlü faydalılık kanıtı alır; öz bildirim bağımsız insan etkisi kanıtı değildir.

## Ekranların sorumluluğu

- **NextVoice:** Kişinin kendi geri bildirimini göndermesi, takip etmesi ve yanıta itiraz edebilmesi. Buradan proje ilişkisi kurulmaz veya ekip adına kanıt kaydı eklenmez.
- **NextVoiceCenter:** Yetkili ekip kayıt üzerinden proje ilişkisi kurar. Kanıt ekleme de bu çalışma alanına aittir; özgün geri bildirim değiştirilmez. Proje bağlantısı mevcut yetkilerle kullanılabilir. Ayrı kanıt ekleme işleminin kaydı ve erişim kuralları henüz uygulamada yoktur.
- **NextVoiceResponse:** Yetkili temsilci yanıt ve yeniden inceleme işlerini yürütür; projeye bağlama ve kanıt yönetimi NextVoiceCenter’dadır.

## Otomatik geri bildirim · karekod akışı

Yetkili merkez görevlisi sorun ve konuma bağlı bir karekod hazırlar. Karekod yalnız formu açar, özel kayıtları veya kişileri göstermez. Gönderim için NextID doğrulaması gerekir; form ayrı bir “Hesap aç” adımı göstermez. Desteklenen e-posta veya kimlik sağlayıcısının ilk doğrulanmış girişinde kişisel verilerin korunması metni gösterilir. İlk doğrulanmış girişte NextID’de pasif bir hesap arka planda oluşur. Bu hesap için, onay adımıyla sınırlı oturum dışında modül oturumu açılmaz. Metin kabul edilince hesap normal kullanıcı olarak etkinleşir; metin sürümü ve onay zamanı kaydedilir. Aynı metin sonraki girişlerde yeniden gösterilmez. Onay verilmeden NextID kaydı tamamlanmaz, oturum gerektiren NextLife modüllerine erişim açılmaz ve geri bildirim gönderilmez. Giriş ekranı ve onaya sunulan metin erişilebilir kalır. Bu erişim kuralının uygulama noktası NextID ve modüllerin yetki kontrolüdür; bu tasarım notu mevcut erişim davranışını değiştirmez. Kullanıcı geldiği forma döner. Bir dış sağlayıcı ancak entegrasyonu doğrulandıysa gösterilir. Eşleşmeyi yalnız doğrulanmış sağlayıcı kimliğinden yap; doğrulanmamış e-postayla hesap birleştirme veya yetki verme. Her bildirim aynı sorunla ilişkili ayrı bir kayıt olur. Bu paragraftaki ilk hesap/kişisel veri kabulü, karekod ekranının açılmasıyla etkinleşmez.

## Durma koşulu

**Sahibi inceleme istedi veya reddetti.** Onay veya puan uydurma.

## Önerilen kabul kontrolleri

- Başka bir kurgusal hesap kaydı veya gizli notu okuyamasın.
- Tekrar istek ve ek takip özgün kaydı değiştirmesin.
- Geri çekilen faydalılık puanı kapanışı değiştirmesin ve sayısal değere dönüşmesin.

## Kaynak ve kapsam

- İncelenen `main` commit’i: `290b1edf796d4bff5a7781fdc4987856b0ab5789`.
- [Ürün README’si](../README.md)
- [Yerel tamamlama ve kanıt](https://github.com/human-centered-computing/nextroadmap/blob/main/NextVoice/COMPLETION.md)

### Yerel pilot: form tasarımı, PDF ve karekod

1. **NextVoiceCenter → Karekod Tasarımı** altında türü, konuyu, konumu, ilk gönderim hedefini ve hazır metni ayrı ayrı isteğe bağlı olarak belirleyin. Şablona kişisel veri, kayıt numarası veya gizli bilgi koymayın.
2. Afişi önizleyip kaydedin. NextVoice form ayarları ile NextStorage’daki PDF’nin sürüm referansını saklar. PDF NextStorage’da mevcut hesabın yetkileriyle saklanır. **Hazır Karekodlar** menüsünde aynı PDF seçilir, önizlenir ve indirilir.
3. Karekod yalnızca aynı NextLife alan adındaki `/nextvoice?qr=<özel-anahtar>` bağlantısını taşır. Oturum yoksa NextID girişinden sonra aynı adrese dönülür. NextVoice anahtarla hazır alanları veritabanından getirir; gönderim normal kullanıcı onayıyla gerçekleşir. Anahtar, önceki geri bildirimlere veya depodaki dosyaya erişim vermez.
4. Boş alanlar formda doldurulabilir; hazır açıklama düzenlenebilir. Önceden seçilmiş birim doğrulanamazsa gönderim durur; hedef sessizce değişmez. `nextlife.localhost` yalnız aynı bilgisayarda çalışır; telefonla kullanım için erişilebilir HTTPS ortamında karekod üretin.
5. Yeni hesapta pasif başlangıç ve kişisel veri metni kabulü ayrı NextID çalışmasıdır. Bu pilot o akışı etkinleştirmez.

### Birim yanıtları

**NextVoice → NextVoiceResponse** yalnız yetkili temsilcinin birim kayıtlarını gösterir. Temsilcinin destek notu merkez ve mevcut birim temsilcileri içindir, geri bildirim sahibine gönderilmez. Kullanıcıya yanıt verme ve çözüm işlemleri NextVoiceCenter’da kalır.

### NextVoiceResponse: üç farklı işlem

- **Temsilci notu:** Atanmış birim temsilcisi merkeze dahili not gönderir; resmî yanıt ve çözüm merkezi işlemleridir.
- **Düzeltme / Geri çekme (tasarım):** Yalnız kayıt sahibi, özgün metni değiştirmeyen bir düzeltme ekleyebilmeli. Geri çekme ayrı bir kayıt durumu olmalı; silme veya sonuç değerlendirmesini geri çekmeyle karışmamalı.
- **Bağımsız inceleme (tasarım):** Yeniden açmadan farklı bir kuyruk ve atama gerekir. İlk yanıtı veren görevli incelemeyi karara bağlamamalı; karar ve gerekçe kayıt sahibine gösterilmeli.
- **Projeye kanıt bağlama:** NextVoiceResponse’da açık kayıt için yalnız önceden bağlanmış, yetkili projeler seçilir. NextProject, NextVoice’tan kurum ve erişimi yeniden doğrular; kaynak sürümünü ve işlem kaydını saklar. Başvuru metni, kimlik ve ekler kopyalanmaz. Referans, bildirimin varlığını ve sürümünü gösterir; projenin başarı kanıtı sayılmaz.

### Karekoddan projeye bağlama

Yetkili merkez temsilcisi isterse bir NextProject seçer. NextVoice, hazır form kaydedilirken kişinin NextProject görüntüleme ve değiştirme yetkisini, kurum kapsamını ve projenin varlığını NextProject'in `GET /api/nextproject/projects/{projectId}/qr-target` sözleşmesinden doğrular. İstemci geri bildirim gönderirken yalnız karekod anahtarını iletir; proje seçimi sunucuda kayıtlı formdan çözülür ve yeni geri bildirimle aynı işlemde kaydedilir. Boş seçim normal akışı değiştirmez. Proje adı/kimliği dışarıya gösterilen QR formuna veya PDF'ye yazılmaz. NextProject yalnız asgari kayıt referanslarını, sürümü ve tarihi listeler. Bu ilişki kendi başına doğrulanmış kanıt üretmez.

`NEXTVOICE_QR_PROJECT_URL` tanımlanmamışsa proje bağlanan yeni form kaydedilmez; projeye bağlanmayan formlar çalışır. Proje servisi kesilse bile önceden kaydedilmiş ve yetkilendirilmiş proje bağlarıyla yeni geri bildirim kabul edilebilir. NextProject bu kayıtlara erişemediğinde projeyi açmaya devam eder ve bağlantıların okunamadığını ayrı gösterir.
