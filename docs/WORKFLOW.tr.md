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
