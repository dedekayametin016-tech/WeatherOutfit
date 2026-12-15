# WeatherOutfit

Hava durumuna ve **kendi gardırobuna** bakarak ne giyeceğini öneren kişisel bir stil asistanı Android uygulaması.

## Nasıl çalışır?

1. İlk açılışta adınla kayıt olursun. Uygulama sana hep adınla hitap eder.
2. **Kıyafetlerim** ekranında kategorileri (tişört, pantolon, kazak, etek, ayakkabı...) seçip sahip olduğun renkleri işaretlersin.
3. Ana ekranda güncel hava durumunu görürsün. Uygulama, havaya ve elindeki parçalara göre bir kombin önerir. Örnek: *"Siyah pantolon, üstüne kahverengi kazak, üstüne siyah ceket giyebilirsin."*

## Özellikler

- Adınla kayıt olma ve kişiye özel karşılama
- Kıyafetlerim ekranı: kategorilere göre renk seçme, istediğin zaman düzenleme
- Gardırobuna ve sıcaklığa göre kombin önerisi, **Başka kombin öner** tuşu
- Güncel sıcaklık ve hava durumu
- Şehir arama: istediğin şehrin hava durumuna bak
- Önümüzdeki 5 günün tahmini
- Hava durumuna göre renk değiştiren arka plan ve hava durumu emojileri
- Profil menüsü: adını değiştirme ve çıkış yapma
- Yükleniyor ve hata durumları için ayrı ekranlar, **Tekrar dene** tuşu

## Kombin önerisi nasıl hesaplanıyor?

Yapay zeka kullanılmıyor, basit kurallarla çalışıyor:

- **Sıcaklığa göre katmanlar:** Çok soğukta pantolon + kazak ya da sweatshirt + mont. Serin havada ceket ya da hırka. Sıcakta tişört ile şort ya da etek.
- **Elindeki parçalardan seçim:** Sadece Kıyafetlerim ekranında işaretlediğin parçalardan öneri çıkar. Eksik bir parça varsa uygulama bunu söyler.
- **Renk uyumu:** Siyah, beyaz, gri, lacivert, bej ve kahverengi her renkle uyumlu sayılır. İki farklı canlı renk (örneğin kırmızı ve mavi) aynı kombinde önerilmez.

## Kullanılan Teknolojiler

- **Kotlin**
- **Jetpack Compose** (arayüz)
- **Navigation Compose** (ekranlar arası geçiş)
- **Retrofit + Gson** (internetten veri çekme)
- **ViewModel** (ekran durumunu yönetme)
- **SharedPreferences** (adı ve kıyafet listesini telefonda saklama)
- **Open-Meteo API** (ücretsiz hava durumu ve şehir arama servisi, API anahtarı gerektirmez)

## Nasıl Çalıştırılır?

1. Projeyi indir: `git clone https://github.com/dedekayametin016-tech/WeatherOutfit.git`
2. Android Studio ile aç.
3. Gradle senkronizasyonunun bitmesini bekle.
4. Emülatörde ya da gerçek telefonda **Run** tuşuna bas.

Hava durumu için cihazın internete bağlı olması gerekir. Minimum Android sürümü: Android 7.0 (API 24).

## Gizlilik

Gerçek bir hesap oluşturulmaz. Adın ve kıyafet listen sadece telefonunda saklanır, hiçbir sunucuya gönderilmez. Çıkış yapınca hepsi silinir.

## Proje Yapısı

| Dosya | Görevi |
|---|---|
| `MainActivity.kt` | Ana ekran ve arayüz parçaları |
| `AppNavigation.kt` | Ekranlar arası geçiş ve açılış ekranı seçimi |
| `RegisterScreen.kt` | Kayıt ekranı |
| `WardrobeScreen.kt` | Kıyafetlerim ekranı ve renk seçimi |
| `Wardrobe.kt` | Kategori ve renk listesi, kıyafet kaydı |
| `OutfitEngine.kt` | Gardıroba ve havaya göre kombin hesaplama |
| `ComboCard.kt` | Kombin öneri kutusu |
| `ProfileMenu.kt` | Ad değiştirme ve çıkış menüsü |
| `UserPrefs.kt` | Kullanıcı adının saklanması |
| `WeatherViewModel.kt` | Hava durumu verisini getirme ve ekran durumu |
| `WeatherApi.kt` | İnternet servisleriyle bağlantı |
| `OutfitAdvisor.kt` | Hava durumuna göre kısa kıyafet önerisi |