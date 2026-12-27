# SmokeCurve — BBQ Pişirme Zaman Çizelgesi, Duraklama Eğrisi & Denge Tuzlama Lab

**SmokeCurve** (`com.northfield.smokecurve`), BBQ pitmaster'ları ve füme et üreticileri için donanımdan bağımsız, sıfır pil tüketen bir Android tezgahıdır. Akşam yemeği servis saatinden geriye doğru interaktif çift eksenli termal duraklama & sarma eğrisiyle plan yapın, USDA güvenli denge tuzlamalarını ayarlayın ve Bluetooth termometre kopmaları yaşamadan duman odunlarını eşleştirin.

## Temel Özellikler
- **Geriye Planlı BBQ Zaman Çizelgesi**: Et ağırlığı, smoker türü (Offset, Pellet, Kamado, Kettle/WSM), pit sıcaklığı (`225°F–300°F`), sarma yöntemi (kasap kağıdı, folyo, sarmasız) ve servis hedefi girerek ateş çukuru, et ızgarada, duraklama girişi, sarma, alma ve dinlenme milatlarını hesaplayın.
- **İnteraktif Çift Eksenli Termal Eğri Tuvali**: Pit Sıcaklığı ve Sarma Noktası tutamaçlarını doğrudan eğri üzerinde sürükleyin (dokunsal geri bildirimle) ve duraklama süresi ile ateşleme ETA'sının gerçek zamanlı kaymasını izleyin.
- **Denge Tuzlama Laboratuvarı**: Kosher tuzu %, şeker %, Cure #1 / Cure #2 (`Agirlik_g * 0.0025` USDA 156 ppm sodyum nitrit güvenlik tavanı için) ve et kalınlığına göre tuzlama süresini hesaplayın.
- **Duman Odunu Eşleştirme Matrisi**: Meşe, hickory, mesquite, pekan, kiraz, elma ve kızılağacı protein bazında yoğunluk dereceleri ve karışım oranlarıyla filtreleyin.
- **Yerel Android Süper Güçleri**: Kalıcı Pişirme Aşaması Bildirimi (`Şimdi Sar`, `Prob Kaydet`, `Dinlenmeyi Başlat` satır içi eylemleri) ve Jetpack Glance Dinner-ETA Geri Sayım Widget'ı.
- **Pro Pitmaster Lab (Google Play Billing v8)**:
  - **AI Kabuk & Duraklama Danışmanı** (`gemini-2.5-flash` via Firebase AI Logic) ile kabuk/etiket fotoğrafı + canlı sıcaklık teşhisi.
  - **Çoklu Cihaz Bulut Eşitleme** isteğe bağlı Google Credential Manager + kiracı izoleli Firebase Auth & Cloud Firestore aracılığıyla.
  - **Markalı PDF Pişirme Günlüğü Raporu** gömülü sıcaklık eğrisi ve tuzlama parti kaydı ile birlikte.

## Gizlilik & Çevrimdışı Öncelik Garantisi
Temel planlama, eğri modelleme, denge tuzlama matematiği, odun eşleştirme ve CSV/JSON dışa aktarımları **sıfır zorunlu kayıt ve sıfır reklamla %100 çevrimdışı** çalışır. Bulut eşitleme ve AI kabuk analizi kesinlikle isteğe bağlıdır. Bkz. [PRIVACY_POLICY.tr.md](PRIVACY_POLICY.tr.md).

## Kaynaktan Derleme
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleDebug
```