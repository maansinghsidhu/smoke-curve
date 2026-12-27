# Gizlilik Politikası — SmokeCurve

**Yürürlük Tarihi:** 27 Aralık 2026  
**Yayıncı:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Destek İletişim:** maanindersinghsidhu@gmail.com  
**Çevrimiçi Politika URL\'si:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#smoke-curve

## 1. Yerel Öncelikli Temel Mimari
SmokeCurve varsayılan olarak çevrimdışı çalışır. Pişirme planlarınız, prob kontrol noktalarınız, tuzlama partileriniz ve smoker profilleriniz cihazınızda Android Room ve DataStore Preferences kullanılarak yerel olarak saklanır. Temel BBQ zaman çizelgesi, termal eğri, odun eşleştirme veya tuzlama hesaplama özelliklerini kullanmak için hiçbir hesap veya internet bağlantısı gerekmez.

## 2. İsteğe bağlı Bulut Eşitleme & Kimlik Doğrulama (Pro)
Pro çoklu cihaz eşitlemesini etkinleştirmek için Ayarlar\'da Google ile oturum açmayı seçerseniz:
- Kimlik doğrulama, Google Credential Manager ve kiracı izoleli bir Firebase Authentication örneği (`smoke-curve-ainer`) kullanır.
- Eşitlenen pişirme günlükleriniz, tuzlama partileriniz ve smoker profilleriniz Cloud Firestore\'da (`smoke-curve`) özel kullanıcı kimliğiniz altında (`/users/{uid}/...`) saklanır ve diğer kullanıcılar tarafından okunamaz.
- İstediğiniz zaman oturumu kapatabilir veya yayınlanan silme sayfamız (`https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html`) aracılığıyla hesap/veri silme talebinde bulunabilirsiniz.

## 3. İsteğe bağlı AI Kabuk & Duraklama Analizi (Pro)
OpenAİ/Gemini özelliklerine erişmek için **Duraklama & Kabuğu Analiz Et** seçeneğine açıkça dokunduğunuzda, SmokeCurve girdiğiniz sıcaklık/zaman telemetrisini ve Android Photo Picker aracılığıyla manuel olarak seçtiğiniz herhangi bir fotoğrafı, yalnızca pişirme önerinizi döndürmek amacıyla Firebase AI Logic aracılığıyla Google Gemini\'ye (`gemini-2.5-flash`) gönderir. Fotoğraflar asla arka planda taranmaz.

## 4. İzinler ve Faturalandırma
- `POST_NOTIFICATIONS`: Yalnızca kalıcı canlı pişirme aşaması bildirimini etkinleştirdiğinizde istenir.
- `INTERNET`: Yalnızca isteğe bağlı Google Play Billing, isteğe bağlı Bulut Eşitleme ve isteğe bağlı AI Kabuk analizi için kullanılır.
- Ödemeler Google Play Billing tarafından güvenli bir şekilde işlenir; Northfield Software LTD kredi kartı numaralarını asla almaz veya saklamaz.

## 5. İletişim
Sorular veya veri silme talepleri: **maanindersinghsidhu@gmail.com**