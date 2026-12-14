# Copilot talimatları

## Proje özeti

Bu depo, Tank Savaşı 3D oyununu Android WebView uygulaması olarak paketleyen Gradle projesidir.

- Android uygulaması: `app/src/main/java/`
- WebView içeriği: `app/src/main/assets/index.html`
- Yerel 3D modeller: `app/src/main/assets/models/`
- Android manifest: `app/src/main/AndroidManifest.xml`
- Gradle modülü: `app/build.gradle`
- APK derleme akışı: `.github/workflows/main.yml`
- Türkçe kurulum notları: `README_TR.txt` ve `README_TELEFONDAN_APK.txt`

## Mimari kurallar

- Uygulama yatay ekran ve tam ekran modunda çalışır; `AndroidManifest.xml` içindeki ekran ayarlarını koru.
- Oyun ana mantığı büyük ölçüde `app/src/main/assets/index.html` içinde bulunur.
- Three.js, GLTFLoader ve Cannon-es CDN üzerinden yüklenebilir; HTML içinde kullanılan dış URL'leri rastgele değiştirme.
- Yerel model dosyaları `app/src/main/assets/models/` altında tutulmalı ve WebView yollarıyla tutarlı olmalıdır.
- Java tarafında yalnızca WebView kapsayıcısı ve Android entegrasyonunu güncelle; oyun mantığını gereksiz yere Java'ya taşımaktan kaçın.
- Kullanıcı Türkçe konuşuyorsa açıklamalar, commit mesajları ve dokümantasyon kısa ve doğal Türkçe olabilir.

## Kod değişiklikleri

- Mevcut Android namespace ve uygulama kimliğini (`com.ad33.tanksavasi`) koru.
- `compileSdk`, `targetSdk`, Gradle plugin sürümünü veya `versionCode/versionName` değerlerini talep edilmedikçe yükseltme.
- HTML, JavaScript, Java, XML ve Gradle dosyalarında mevcut biçimi ve kod stilini izle.
- Büyük dosya veya üçlü dosya değişikliklerini gereksiz yeniden biçimlendirme.
- APK, WebView veya oyun çalışma zamanını etkileyen değişikliklerde bağlantı, dosya yolu, izin ve JavaScript örneklemelerini birlikte gözden geçir.
- Geriye dönük uyumluluk gerektiren değişikliklerde en düşük Android sürümü (`minSdk 23`) ve GitHub Actions ile üretilen debug APK davranışını koru.

## Derleme ve doğrulama

- Android Gradle projesini Java 17 ile derle.
- Uygun ortamda en küçük doğrulama komutu: `gradle --no-daemon assembleDebug`
- GitHub Actions akışı Java 17 kurar, Android SDK 35 ve Build Tools 35.0.0 yükler.
- Başarılı derleme çıktısı `app/build/outputs/apk/debug/app-debug.apk` dosyasıdır.
- WebView içeriğini veya modelleri değiştirdiğinde, değişikliklerin APK içinde doğru yola çıktığını doğrula.
- Değişiklikler build'i etkiliyorsa önce hedef dosyaya ve derleme akışına odaklanan testler veya derleme doğrulaması yap.

## Değişiklik kapsamı

- İlgisiz dosyaları, README dosyalarını, sürüm numaralarını veya ZIP artifaktlarını değiştirme.
- Büyük ikili dosyalarda gereksiz yeniden adlandırma veya yeniden oluşturma yapma.
- Oyun içinde 3D modeller, fizik motoru veya CDN kütüphaneleriyle ilgili değişiklik yaparken hata olasılıklarını ve bağımlılık yollarını açıkça doğrula.
