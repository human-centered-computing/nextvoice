# NextVoice bağımsız inceleme: başvuru ve merkez kuyruğu

Bağımsız inceleme, mevcut itiraz, yeniden açma ve kapanış akışlarına dokunmaz. Kayıt sahibi, yalnız merkezce çözülmüş dosyanın güncel sürümüyle gerekçeli bir bağımsız inceleme başvurusu açar. Başvuru geçici dosya durumuna değil, son merkez çözüm olayının değişmeyen kimliğine bağlanır. Her çözüm için yalnız bir başvuru kabul edilir. Aynı anahtar ve içerikle tekrar aynı başvuruyu döndürür; farklı işlem veya eski sürüm çakışma hatası verir.

| İşlem | Yol | Yetki |
| --- | --- | --- |
| Bağımsız inceleme iste | `POST /api/nextvoice/feedback/{id}/independent-reviews` | Yalnız geri bildirim sahibi; `Idempotency-Key` ve `{ "version": 1, "reason": "..." }` |
| Kendi başvurularım | `GET /api/nextvoice/feedback/{id}/independent-reviews` | Yalnız geri bildirim sahibi; son 50 kayıt |
| Bağımsız inceleme kuyruğu | `GET /api/nextvoice/center/independent-reviews?page=0&size=20` | `nextvoice.center.view` ve `nextvoice.center.independent-review`, doğrulanmış kurum kapsamı |

Kuyruk geri bildirim sahibini, kaydı onun adına oluşturanı ve daha önce merkez veya birim olarak yanıt ya da çözüm kaydı düşen kişileri dışlar. Bu kişilerin başka bir merkez yetkisi olsa da inceleme kuyruğundaki çakışan kayıt gösterilmez. Kuyruk, normal merkez dosya listesini veya temsilci yetkilerini değiştirmez. Başvuru yanıtında kişinin kimliği, birim içi notları veya geri bildirimin ham içeriği taşınmaz; yalnız başvuru numarası, bağlı dosya ve çözüm sürümü, tarih ve sahibinin inceleme gerekçesi yer alır.

Bu ilk dilim başvuru, ayrı kuyruk ve kapalı gelen pilot ekranlarıdır. Arka uçta `nextvoice.independent-review.enabled=true` ve NextDesign çalışma zamanı ayarında `features.nextVoiceIndependentReviewPilot: true` açıkça tanımlanmadıkça başvuru ve kuyruk etkin değildir. İnceleyen atama, bağımsız karar, gerekçenin kişiye gösterilmesi, bildirimler ve gerçek NextID rol atamaları bu değişiklikle etkinleşmez. Pilotunuza bu eksikler giderilmeden gerçek başvuru almayın. Karar verme yetkisi ve davranışı ilk merkez çözümüne gömülmez. Canlı kurum ortamına çıkmadan önce gerçek PostgreSQL geçişi ve kurumun yetki tanımları doğrulanmalıdır; geliştirme testleri yalnız sentetik kayıt kullanır. Bu işlev NextVoice’un mevcut tek kuruma bağlı servis/veri tabanı kapsamını kullanır; farklı bir ortak çok-kurumlu veri tabanı tasarımı için ayrı veri ayrımı gerekir.
