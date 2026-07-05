# Proyek Akhir Pemrograman Berbasis Objek 1 - Sistem Chat Backend Real-Time

Proyek ini adalah sistem backend chat real-time yang dibangun menggunakan **Java** dan framework **Javalin (WebSocket)** sebagai tugas akhir (UAS) dari mata kuliah Pemrograman Berbasis Objek 1. Sistem ini memfasilitasi pertukaran pesan instan secara real-time (siaran, privat, dan grup), manajemen konfigurasi dinamis (.env), penyaringan kata-kata sensitif, pencatatan log riwayat chat, serta konsol CLI interaktif untuk administrator.

## Deskripsi Sistem

Backend chat ini menerima koneksi WebSocket dari aplikasi frontend, mengidentifikasi pengguna berdasarkan parameter kueri, dan memproses serta mendistribusikan pesan sesuai tipe chat:

1. **Broadcast (Siaran)**: Mengirim pesan ke seluruh pengguna yang sedang online.
2. **Private (Privat)**: Mengirim pesan langsung kepada satu penerima tertentu secara privat.
3. **Group (Grup)**: Mengirim pesan ke anggota grup tertentu yang sedang online.
4. **System Action**: Perintah sistem internal untuk memperbarui status antarmuka pengguna.

Selain itu, arsitektur server ini dilengkapi dengan:

- **Externalized Configuration (.env)**: Konfigurasi keamanan (CORS *Allowed Origins*) dan kamus kata kasar dikelola secara dinamis melalui file `.env` di server untuk kemudahan pemeliharaan tanpa perlu *recompile*.
- **Penyaringan Kata Kasar (Bad Word Filter)**: Memblokir pesan yang mengandung kata sensitif secara otomatis.
- **Pencatatan Log Riwayat (Chat Logger)**: Menyimpan riwayat pesan secara persisten ke dalam berkas `chat_history.txt` menggunakan log level.
- **Konsol Kontrol Admin (CLI)**: Administrator dapat mengendalikan server langsung dari terminal menggunakan command `users` untuk daftar pengguna online, dan `exit` untuk mematikan server dengan aman.
- **Cloud Deployment & CI/CD**: Backend di-hosting menggunakan VPS Google Cloud (GCP) dengan manajemen skrip *background process* (Bash), yang melayani trafik WebSocket aman dari Frontend (Svelte) di Vercel.

---

## Analisis & Implementasi Konsep Pemrograman Berorientasi Objek (OOP)

Berikut adalah pembuktian dan penjelasan detail mengenai penerapan seluruh **14 materi OOP wajib** pada backend chat Java ini:

### 1. Class

**Class** adalah template, cetak biru (blueprint), atau rancangan dari sebuah objek.
Dalam proyek ini, model data pesan direpresentasikan melalui class abstrak `Message` serta sub-class konkrit `TextMessage` dan `SystemMessage`.

```java
public abstract class Message {
    // ...
}

public class TextMessage extends Message {
    // ...
}

public class SystemMessage extends Message {
    // ...
}

```

### 2. Object

**Object** adalah instance atau wujud nyata dari sebuah class yang dialokasikan di dalam memori komputer dan memiliki state serta behavior.
Objek dibuat menggunakan kata kunci `new` pada runtime di `BackendChatSystem.java`:

```java
// Instansiasi objek layanan (Service) secara permanen
private static final FilterService filterService = new FilterService();
private static final LogService logService = new LogService();

// Instansiasi objek pesan secara dinamis saat pesan diterima
Message textMessage = new TextMessage(senderName, payload.getContent(), getCurrentTime());
Message joinMessage = new SystemMessage(username + " bergabung ke obrolan", getCurrentTime());

```

### 3. Atribut

**Atribut** (atau field/variabel anggota) adalah variabel yang dideklarasikan di dalam kelas untuk menyimpan data atau keadaan (state) dari objek kelas tersebut.
Contoh atribut pada class `Message` dan sub-class-nya:

```java
public abstract class Message {
    private String sender;      // Menyimpan nama pengirim
    private String timestamp;   // Menyimpan waktu pengiriman
}

public class TextMessage extends Message {
    private final String content; // Menyimpan isi pesan teks
}

```

### 4. Constructor

**Constructor** adalah method khusus yang memiliki nama sama dengan nama kelasnya dan otomatis dijalankan pertama kali saat objek dibuat untuk menginisialisasi atribut awal.
Contoh inisialisasi pada `FilterService.java`:

```java
public class FilterService {
    private final List<String> badWords;

    // Constructor memanggil fungsi I/O saat objek dibuat
    public FilterService() {
        this.badWords = new ArrayList<>();
        loadBadWordsFromEnv(); 
    }
}

```

### 5. Mutator (Setter)

**Mutator** atau *setter* adalah method yang digunakan untuk mengubah atau mengatur ulang nilai dari suatu atribut yang dienkapsulasi (private).
Contoh pada kelas `Message`:

```java
public void setSender(String sender) {
    this.sender = sender;
}

public void setTimestamp(String timestamp) {
    this.timestamp = timestamp;
}

```

### 6. Accessor (Getter)

**Accessor** atau *getter* adalah method yang digunakan untuk membaca atau mengambil nilai dari atribut kelas yang dienkapsulasi.
Contoh accessor di kelas `Message` dan `TextMessage`:

```java
// Accessor pada kelas Message
public String getSender() {
    return sender;
}

// Accessor pada kelas TextMessage
public String getContent() {
    return content;
}

```

### 7. Encapsulation (Enkapsulasi)

**Encapsulation** adalah konsep membungkus data (atribut) dan method yang mengoperasikannya ke dalam satu unit tunggal, serta menyembunyikan detail implementasi dari akses luar dengan modifier `private`, yang hanya bisa dimanipulasi melalui accessor dan mutator.

```java
public abstract class Message {
    private String sender;       // Tidak dapat diakses langsung dari luar kelas
    
    public String getSender() { return sender; } // Diakses melalui getter resmi
}

```

### 8. Inheritance (Pewarisan)

**Inheritance** adalah konsep di mana sebuah class (subclass) dapat mewarisi struktur data dan perilaku dari kelas lain (superclass) menggunakan kata kunci `extends`.

```java
// TextMessage dan SystemMessage mewarisi seluruh atribut & method dari Message
public class TextMessage extends Message {
    // ...
}

```

### 9. Polymorphism (Polimorfisme)

Polimorfisme memungkinkan suatu method memiliki banyak bentuk. Proyek ini mengimplementasikan kedua jenis polimorfisme:

* **Overriding** (Dynamic Polymorphism): Subclass menulis ulang method milik superclass.
```java
// Pada TextMessage.java
@Override
public String getFormattedMessage() {
    return "[" + getTimestamp() + "] " + getSender() + ": " + content;
}

```


* **Overloading** (Static Polymorphism): Membuat beberapa method dengan nama sama tetapi memiliki parameter (signature) berbeda dalam satu kelas.
```java
// Pada LogService.java (Polymorphism dengan 1 Parameter)
public void writeLog(String message) {
    writeLog(message, "INFO"); // Memanggil fungsi overload di bawahnya
}

// Polymorphism dengan 2 Parameter
public void writeLog(String message, String level) {
    String logEntry = "[" + level + "] " + message;
    // ... proses I/O tulis file ...
}

```



### 10. Seleksi

**Seleksi** adalah struktur keputusan untuk menentukan alur eksekusi berdasarkan kondisi boolean tertentu. Sistem menggunakan `switch-case` dan `if-else`:

```java
// Seleksi tipe chat menggunakan switch-case
switch (payload.getChatType()) {
    case "private" -> sendPrivate(senderId, payload.getReceiverId(), textMessage);
    case "broadcast" -> broadcastToAll(ctx, textMessage);
    case "group" -> sendToGroup(payload.getReceiverId(), payload.getMemberIds(), ctx, textMessage);
}

```

### 11. Perulangan

**Perulangan** adalah kontrol program yang digunakan untuk mengeksekusi blok instruksi secara berulang. Proyek ini mengimplementasikan `for` dan `while`:

```java
// Loop 'for' untuk membaca dan memasukkan array data dari file .env
for (String word : wordsArray) {
    badWords.add(word.trim().toLowerCase());
}

// Loop 'while(true)' untuk terus membaca command CLI Admin
while (true) {
    if (scanner.hasNextLine()) {
        // ...
    }
}

```

### 12. Input Output (I/O) Sederhana

**IO Sederhana** mencakup proses membaca masukan dan menulis luaran. Proyek ini sangat kaya akan I/O:

* **Membaca File Konfigurasi**: Menggunakan `BufferedReader` dan `FileReader` untuk mengekstrak pengaturan dari `.env`.
```java
BufferedReader reader = new BufferedReader(new FileReader(".env"));
String line = reader.readLine();

```


* **Membaca Konsol**: Menggunakan `java.util.Scanner(System.in)` untuk command admin.
* **Menulis Log File**: Menggunakan `FileWriter` untuk menyimpan riwayat *chat* ke `chat_history.txt`.

### 13. Array

**Array** adalah struktur data yang menyimpan sekumpulan elemen sejenis. Di dalam proyek ini, pemrosesan String menjadi tipe data Array digunakan secara dinamis untuk mengelola aturan filter dan CORS.

```java
// Memecah format string "jelek,bodoh,kasar" menjadi tipe data Array
String[] wordsArray = val.split(","); 
                    
for (String word : wordsArray) {
    badWords.add(word.trim().toLowerCase());
}

```

### 14. Error Handling (Exception Handling)

**Error Handling** menjaga agar program tidak *crash* ketika terjadi kegagalan operasi menggunakan blok `try-catch`.

```java
// Mencegah aplikasi crash jika gagal membaca file .env, 
// sistem otomatis menggunakan filter array bawaan sebagai Fallback.
try (BufferedReader reader = new BufferedReader(new FileReader(".env"))) {
    // ...
} catch (IOException e) {
    System.err.println("[WARN] File .env gagal dibaca. Menggunakan filter bawaan.");
    String[] defaultWords = {"jelek", "bodoh", "kasar", "toxic"};
    // ...
}

```

---

## Usulan Nilai Akademik

Berdasarkan kelengkapan implementasi seluruh konsep pemrograman berorientasi objek di atas, berikut adalah usulan bobot penilaian:

| No | Materi Pemrograman Berorientasi Objek | Status Implementasi | Usulan Nilai |
| --- | --- | --- | --- |
| 1 | **Class** | Terpenuhi (Lengkap) | 5 |
| 2 | **Object** | Terpenuhi (Lengkap) | 5 |
| 3 | **Atribut** | Terpenuhi (Lengkap) | 5 |
| 4 | **Constructor** | Terpenuhi (Lengkap) | 5 |
| 5 | **Mutator (Setter)** | Terpenuhi (Lengkap) | 5 |
| 6 | **Accessor (Getter)** | Terpenuhi (Lengkap) | 5 |
| 7 | **Encapsulation** | Terpenuhi (Lengkap) | 5 |
| 8 | **Inheritance** | Terpenuhi (Lengkap) | 5 |
| 9 | **Polymorphism (Overriding & Overloading)** | Terpenuhi (Lengkap) | 10 |
| 10 | **Seleksi** | Terpenuhi (Lengkap) | 5 |
| 11 | **Perulangan** | Terpenuhi (Lengkap) | 5 |
| 12 | **IO Sederhana (File & Console)** | Terpenuhi (Lengkap) | 10 |
| 13 | **Array** | Terpenuhi (Lengkap) | 15 |
| 14 | **Error Handling (Try-Catch)** | Terpenuhi (Lengkap) | 15 |
|  | **TOTAL SKOR AKHIR** | **100% TERPENUHI** | **100** |

---

## Pembuat Proyek

- **Nama**: Apriadi Salim
- **NPM**: 2410010605
- **Mata Kuliah**: Pemrograman Berbasis Objek 1

## Specifications

- Frontend : [Svelte](https://svelte.dev) + [Vite](https://vite.dev) ([Check Here](https://github.com/ApriadiS/frontend-chat-system.git))
- Backend : [Java](https://www.java.com) + [Javelin](https://javalin.io)
- Database : [Supabase](https://supabase.com)
- Deployment Frontend : [Vercel](https://vercel.com)
- Deployment Backend : [Google Cloud Platform](https://cloud.google.com)
