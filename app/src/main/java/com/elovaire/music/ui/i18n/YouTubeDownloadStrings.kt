package elovaire.music.droidbeauty.app.ui.i18n

import elovaire.music.droidbeauty.app.domain.model.AppLanguage

internal data class YouTubeDownloadUiCopy(
    val downloadsTitle: String,
    val downloadsInProgress: String,
    val noActiveDownloads: String,
    val noDownloadedSongs: String,
    val downloadAction: String,
    val downloadedAction: String,
    val downloadingAction: String,
    val removeDownloadAction: String,
)

@Suppress("CyclomaticComplexMethod")
internal fun youtubeDownloadCopy(language: AppLanguage): YouTubeDownloadUiCopy = when (language) {
    AppLanguage.English -> YouTubeDownloadUiCopy(
        downloadsTitle = "Downloads",
        downloadsInProgress = "Downloads in progress",
        noActiveDownloads = "No downloads in progress",
        noDownloadedSongs = "No downloaded songs yet",
        downloadAction = "Download",
        downloadedAction = "Downloaded",
        downloadingAction = "Downloading...",
        removeDownloadAction = "Remove download",
    )
    AppLanguage.Portuguese -> YouTubeDownloadUiCopy(
        downloadsTitle = "Downloads",
        downloadsInProgress = "Downloads em progresso",
        noActiveDownloads = "Nenhum download em andamento",
        noDownloadedSongs = "Nenhuma música baixada ainda",
        downloadAction = "Baixar",
        downloadedAction = "Baixada",
        downloadingAction = "Baixando...",
        removeDownloadAction = "Remover download",
    )
    AppLanguage.Spanish -> YouTubeDownloadUiCopy(
        downloadsTitle = "Descargas",
        downloadsInProgress = "Descargas en curso",
        noActiveDownloads = "No hay descargas en curso",
        noDownloadedSongs = "Aún no hay canciones descargadas",
        downloadAction = "Descargar",
        downloadedAction = "Descargada",
        downloadingAction = "Descargando...",
        removeDownloadAction = "Eliminar descarga",
    )
    AppLanguage.French -> YouTubeDownloadUiCopy(
        downloadsTitle = "Téléchargements",
        downloadsInProgress = "Téléchargements en cours",
        noActiveDownloads = "Aucun téléchargement en cours",
        noDownloadedSongs = "Aucun titre téléchargé pour l'instant",
        downloadAction = "Télécharger",
        downloadedAction = "Téléchargé",
        downloadingAction = "Téléchargement...",
        removeDownloadAction = "Supprimer le téléchargement",
    )
    AppLanguage.German -> YouTubeDownloadUiCopy(
        downloadsTitle = "Downloads",
        downloadsInProgress = "Laufende Downloads",
        noActiveDownloads = "Keine laufenden Downloads",
        noDownloadedSongs = "Noch keine heruntergeladenen Songs",
        downloadAction = "Herunterladen",
        downloadedAction = "Heruntergeladen",
        downloadingAction = "Wird heruntergeladen...",
        removeDownloadAction = "Download entfernen",
    )
    AppLanguage.Italian -> YouTubeDownloadUiCopy(
        downloadsTitle = "Download",
        downloadsInProgress = "Download in corso",
        noActiveDownloads = "Nessun download in corso",
        noDownloadedSongs = "Nessun brano scaricato",
        downloadAction = "Scarica",
        downloadedAction = "Scaricato",
        downloadingAction = "Download in corso...",
        removeDownloadAction = "Rimuovi download",
    )
    AppLanguage.Japanese -> YouTubeDownloadUiCopy(
        downloadsTitle = "ダウンロード",
        downloadsInProgress = "進行中のダウンロード",
        noActiveDownloads = "進行中のダウンロードはありません",
        noDownloadedSongs = "ダウンロード済みの曲はまだありません",
        downloadAction = "ダウンロード",
        downloadedAction = "ダウンロード済み",
        downloadingAction = "ダウンロード中...",
        removeDownloadAction = "ダウンロードを削除",
    )
    AppLanguage.Korean -> YouTubeDownloadUiCopy(
        downloadsTitle = "오프라인 저장",
        downloadsInProgress = "진행 중인 다운로드",
        noActiveDownloads = "진행 중인 다운로드가 없습니다",
        noDownloadedSongs = "저장된 곡이 아직 없습니다",
        downloadAction = "다운로드",
        downloadedAction = "저장됨",
        downloadingAction = "다운로드 중...",
        removeDownloadAction = "다운로드 삭제",
    )
    AppLanguage.ChineseSimplified -> YouTubeDownloadUiCopy(
        downloadsTitle = "下载",
        downloadsInProgress = "正在下载",
        noActiveDownloads = "没有正在进行的下载",
        noDownloadedSongs = "还没有已下载的歌曲",
        downloadAction = "下载",
        downloadedAction = "已下载",
        downloadingAction = "正在下载...",
        removeDownloadAction = "移除下载",
    )
    AppLanguage.Russian -> YouTubeDownloadUiCopy(
        downloadsTitle = "Загрузки",
        downloadsInProgress = "Активные загрузки",
        noActiveDownloads = "Нет активных загрузок",
        noDownloadedSongs = "Пока нет загруженных треков",
        downloadAction = "Скачать",
        downloadedAction = "Скачано",
        downloadingAction = "Загрузка...",
        removeDownloadAction = "Удалить загрузку",
    )
    AppLanguage.Ukrainian -> YouTubeDownloadUiCopy(
        downloadsTitle = "Завантаження",
        downloadsInProgress = "Тривають завантаження",
        noActiveDownloads = "Немає активних завантажень",
        noDownloadedSongs = "Ще немає завантажених треків",
        downloadAction = "Завантажити",
        downloadedAction = "Завантажено",
        downloadingAction = "Завантаження...",
        removeDownloadAction = "Видалити завантаження",
    )
    AppLanguage.Polish -> YouTubeDownloadUiCopy(
        downloadsTitle = "Pobrane",
        downloadsInProgress = "Trwające pobierania",
        noActiveDownloads = "Brak trwających pobrań",
        noDownloadedSongs = "Brak pobranych utworów",
        downloadAction = "Pobierz",
        downloadedAction = "Pobrano",
        downloadingAction = "Pobieranie...",
        removeDownloadAction = "Usuń pobrane",
    )
    AppLanguage.Dutch -> YouTubeDownloadUiCopy(
        downloadsTitle = "Downloads",
        downloadsInProgress = "Actieve downloads",
        noActiveDownloads = "Geen actieve downloads",
        noDownloadedSongs = "Nog geen gedownloade nummers",
        downloadAction = "Downloaden",
        downloadedAction = "Gedownload",
        downloadingAction = "Downloaden...",
        removeDownloadAction = "Download verwijderen",
    )
    AppLanguage.Albanian -> YouTubeDownloadUiCopy(
        downloadsTitle = "Shkarkimet",
        downloadsInProgress = "Shkarkime në proces",
        noActiveDownloads = "Nuk ka shkarkime në proces",
        noDownloadedSongs = "Ende nuk ka këngë të shkarkuara",
        downloadAction = "Shkarko",
        downloadedAction = "Shkarkuar",
        downloadingAction = "Duke shkarkuar...",
        removeDownloadAction = "Hiq shkarkimin",
    )
    AppLanguage.Bosnian -> YouTubeDownloadUiCopy(
        downloadsTitle = "Preuzimanja",
        downloadsInProgress = "Preuzimanja u toku",
        noActiveDownloads = "Nema preuzimanja u toku",
        noDownloadedSongs = "Još nema preuzetih pjesama",
        downloadAction = "Preuzmi",
        downloadedAction = "Preuzeto",
        downloadingAction = "Preuzimanje...",
        removeDownloadAction = "Ukloni preuzimanje",
    )
    AppLanguage.Bulgarian -> YouTubeDownloadUiCopy(
        downloadsTitle = "Изтегляния",
        downloadsInProgress = "Текущи изтегляния",
        noActiveDownloads = "Няма текущи изтегляния",
        noDownloadedSongs = "Все още няма изтеглени песни",
        downloadAction = "Изтегли",
        downloadedAction = "Изтеглено",
        downloadingAction = "Изтегляне...",
        removeDownloadAction = "Премахни изтеглянето",
    )
    AppLanguage.Catalan -> YouTubeDownloadUiCopy(
        downloadsTitle = "Baixades",
        downloadsInProgress = "Baixades en curs",
        noActiveDownloads = "No hi ha baixades en curs",
        noDownloadedSongs = "Encara no hi ha cançons baixades",
        downloadAction = "Baixa",
        downloadedAction = "Baixada",
        downloadingAction = "Baixant...",
        removeDownloadAction = "Elimina la baixada",
    )
    AppLanguage.Finnish -> YouTubeDownloadUiCopy(
        downloadsTitle = "Lataukset",
        downloadsInProgress = "Käynnissä olevat lataukset",
        noActiveDownloads = "Ei käynnissä olevia latauksia",
        noDownloadedSongs = "Ei vielä ladattuja kappaleita",
        downloadAction = "Lataa",
        downloadedAction = "Ladattu",
        downloadingAction = "Ladataan...",
        removeDownloadAction = "Poista lataus",
    )
    AppLanguage.Romanian -> YouTubeDownloadUiCopy(
        downloadsTitle = "Descărcări",
        downloadsInProgress = "Descărcări în curs",
        noActiveDownloads = "Nicio descărcare în curs",
        noDownloadedSongs = "Nicio piesă descărcată încă",
        downloadAction = "Descarcă",
        downloadedAction = "Descărcată",
        downloadingAction = "Se descarcă...",
        removeDownloadAction = "Elimină descărcarea",
    )
    AppLanguage.Slovenian -> YouTubeDownloadUiCopy(
        downloadsTitle = "Prenosi",
        downloadsInProgress = "Prenosi v teku",
        noActiveDownloads = "Ni prenosov v teku",
        noDownloadedSongs = "Še ni prenesenih skladb",
        downloadAction = "Prenesi",
        downloadedAction = "Preneseno",
        downloadingAction = "Prenašanje...",
        removeDownloadAction = "Odstrani prenos",
    )
    AppLanguage.Indonesian -> YouTubeDownloadUiCopy(
        downloadsTitle = "Unduhan",
        downloadsInProgress = "Unduhan berlangsung",
        noActiveDownloads = "Tidak ada unduhan berlangsung",
        noDownloadedSongs = "Belum ada lagu yang diunduh",
        downloadAction = "Unduh",
        downloadedAction = "Diunduh",
        downloadingAction = "Mengunduh...",
        removeDownloadAction = "Hapus unduhan",
    )
    AppLanguage.Punjabi -> YouTubeDownloadUiCopy(
        downloadsTitle = "ਡਾਊਨਲੋਡ",
        downloadsInProgress = "ਚੱਲ ਰਹੇ ਡਾਊਨਲੋਡ",
        noActiveDownloads = "ਕੋਈ ਡਾਊਨਲੋਡ ਜਾਰੀ ਨਹੀਂ ਹੈ",
        noDownloadedSongs = "ਅਜੇ ਕੋਈ ਡਾਊਨਲੋਡ ਕੀਤਾ ਗੀਤ نہیں",
        downloadAction = "ਡਾਊਨਲੋਡ",
        downloadedAction = "ਡਾਊਨਲੋਡ ਕੀਤਾ",
        downloadingAction = "ਡਾਊਨਲੋਡ ਹੋ ਰਿਹਾ ਹੈ...",
        removeDownloadAction = "ਡਾਊਨਲੋਡ ਹਟਾਓ",
    )
    AppLanguage.Croatian -> YouTubeDownloadUiCopy(
        downloadsTitle = "Preuzimanja",
        downloadsInProgress = "Preuzimanja u tijeku",
        noActiveDownloads = "Nema preuzimanja u tijeku",
        noDownloadedSongs = "Još nema preuzetih pjesama",
        downloadAction = "Preuzmi",
        downloadedAction = "Preuzeto",
        downloadingAction = "Preuzimanje...",
        removeDownloadAction = "Ukloni preuzimanje",
    )
    AppLanguage.Czech -> YouTubeDownloadUiCopy(
        downloadsTitle = "Stažené",
        downloadsInProgress = "Probíhající stahování",
        noActiveDownloads = "Žádné probíhající stahování",
        noDownloadedSongs = "Zatím žádné stažené skladby",
        downloadAction = "Stáhnout",
        downloadedAction = "Staženo",
        downloadingAction = "Stahování...",
        removeDownloadAction = "Odebrat stažení",
    )
    AppLanguage.Danish -> YouTubeDownloadUiCopy(
        downloadsTitle = "Downloads",
        downloadsInProgress = "Igangværende downloads",
        noActiveDownloads = "Ingen igangværende downloads",
        noDownloadedSongs = "Ingen downloadede sange endnu",
        downloadAction = "Download",
        downloadedAction = "Downloadet",
        downloadingAction = "Downloader...",
        removeDownloadAction = "Fjern download",
    )
    AppLanguage.Bengali -> YouTubeDownloadUiCopy(
        downloadsTitle = "ডাউনলোড",
        downloadsInProgress = "চলমান ডাউনলোড",
        noActiveDownloads = "কোনো ডাউনলোড চলছে না",
        noDownloadedSongs = "এখনো কোনো গান ডাউনলোড করা হয়নি",
        downloadAction = "ডাউনলোড",
        downloadedAction = "ডাউনলোড হয়েছে",
        downloadingAction = "ডাউনলোড হচ্ছে...",
        removeDownloadAction = "ডাউনলোড সরান",
    )
    AppLanguage.Estonian -> YouTubeDownloadUiCopy(
        downloadsTitle = "Allalaadimised",
        downloadsInProgress = "Pooleliolevad allalaadimised",
        noActiveDownloads = "Pooleliolevaid allalaadimisi pole",
        noDownloadedSongs = "Allalaaditud lugusid veel pole",
        downloadAction = "Laadi alla",
        downloadedAction = "Alla laaditud",
        downloadingAction = "Allalaadimine...",
        removeDownloadAction = "Eemalda allalaadimine",
    )
    AppLanguage.Greek -> YouTubeDownloadUiCopy(
        downloadsTitle = "Λήψεις",
        downloadsInProgress = "Λήψεις σε εξέλιξη",
        noActiveDownloads = "Δεν υπάρχουν λήψεις σε εξέλιξη",
        noDownloadedSongs = "Δεν υπάρχουν ακόμη ληφθέντα τραγούδια",
        downloadAction = "Λήψη",
        downloadedAction = "Λήφθηκε",
        downloadingAction = "Λήψη...",
        removeDownloadAction = "Κατάργηση λήψης",
    )
    AppLanguage.Hindi -> YouTubeDownloadUiCopy(
        downloadsTitle = "डाउनलोड",
        downloadsInProgress = "जारी डाउनलोड",
        noActiveDownloads = "कोई डाउनलोड जारी नहीं है",
        noDownloadedSongs = "अभी कोई डाउनलोड किया गया गाना नहीं",
        downloadAction = "डाउनलोड",
        downloadedAction = "डाउनलोड किया गया",
        downloadingAction = "डाउनलोड हो रहा है...",
        removeDownloadAction = "डाउनलोड हटाएं",
    )
    AppLanguage.Hungarian -> YouTubeDownloadUiCopy(
        downloadsTitle = "Letöltések",
        downloadsInProgress = "Folyamatban lévő letöltések",
        noActiveDownloads = "Nincs folyamatban lévő letöltés",
        noDownloadedSongs = "Még nincsenek letöltött dalok",
        downloadAction = "Letöltés",
        downloadedAction = "Letöltve",
        downloadingAction = "Letöltés...",
        removeDownloadAction = "Letöltés eltávolítása",
    )
    AppLanguage.Latvian -> YouTubeDownloadUiCopy(
        downloadsTitle = "Lejupielādes",
        downloadsInProgress = "Notiekošās lejupielādes",
        noActiveDownloads = "Nav notiekošu lejupielāžu",
        noDownloadedSongs = "Vēl nav lejupielādētu dziesmu",
        downloadAction = "Lejupielādēt",
        downloadedAction = "Lejupielādēts",
        downloadingAction = "Lejupielādē...",
        removeDownloadAction = "Noņemt lejupielādi",
    )
    AppLanguage.Lithuanian -> YouTubeDownloadUiCopy(
        downloadsTitle = "Atsisiuntimai",
        downloadsInProgress = "Vykstantys atsisiuntimai",
        noActiveDownloads = "Nėra vykstančių atsisiuntimų",
        noDownloadedSongs = "Dar nėra atsisiųstų dainų",
        downloadAction = "Atsisiųsti",
        downloadedAction = "Atsisiųsta",
        downloadingAction = "Atsisiunčiama...",
        removeDownloadAction = "Pašalinti atsisiuntimą",
    )
    AppLanguage.Malay -> YouTubeDownloadUiCopy(
        downloadsTitle = "Muat turun",
        downloadsInProgress = "Muat turun sedang berjalan",
        noActiveDownloads = "Tiada muat turun sedang berjalan",
        noDownloadedSongs = "Belum ada lagu dimuat turun",
        downloadAction = "Muat turun",
        downloadedAction = "Dimuat turun",
        downloadingAction = "Memuat turun...",
        removeDownloadAction = "Buang muat turun",
    )
    AppLanguage.Macedonian -> YouTubeDownloadUiCopy(
        downloadsTitle = "Преземања",
        downloadsInProgress = "Преземања во тек",
        noActiveDownloads = "Нема преземања во тек",
        noDownloadedSongs = "Сè уште нема преземени песни",
        downloadAction = "Преземи",
        downloadedAction = "Преземено",
        downloadingAction = "Се презема...",
        removeDownloadAction = "Отстрани преземање",
    )
    AppLanguage.Norwegian -> YouTubeDownloadUiCopy(
        downloadsTitle = "Nedlastinger",
        downloadsInProgress = "Pågående nedlastinger",
        noActiveDownloads = "Ingen pågående nedlastinger",
        noDownloadedSongs = "Ingen nedlastede sanger ennå",
        downloadAction = "Last ned",
        downloadedAction = "Lastet ned",
        downloadingAction = "Laster ned...",
        removeDownloadAction = "Fjern nedlasting",
    )
    AppLanguage.Slovak -> YouTubeDownloadUiCopy(
        downloadsTitle = "Stiahnuté",
        downloadsInProgress = "Prebiehajúce sťahovania",
        noActiveDownloads = "Žiadne prebiehajúce sťahovania",
        noDownloadedSongs = "Zatiaľ žiadne stiahnuté skladby",
        downloadAction = "Stiahnuť",
        downloadedAction = "Stiahnuté",
        downloadingAction = "Sťahuje sa...",
        removeDownloadAction = "Odstrániť stiahnuté",
    )
    AppLanguage.Serbian -> YouTubeDownloadUiCopy(
        downloadsTitle = "Преузимања",
        downloadsInProgress = "Преузимања у току",
        noActiveDownloads = "Нема преузимања у току",
        noDownloadedSongs = "Још нема преузетих песама",
        downloadAction = "Преузми",
        downloadedAction = "Преузето",
        downloadingAction = "Преузимање...",
        removeDownloadAction = "Уклони преузимање",
    )
    AppLanguage.Swedish -> YouTubeDownloadUiCopy(
        downloadsTitle = "Nedladdningar",
        downloadsInProgress = "Pågående nedladdningar",
        noActiveDownloads = "Inga pågående nedladdningar",
        noDownloadedSongs = "Inga nedladdade låtar än",
        downloadAction = "Ladda ner",
        downloadedAction = "Nedladdad",
        downloadingAction = "Laddar ner...",
        removeDownloadAction = "Ta bort nedladdning",
    )
    AppLanguage.Thai -> YouTubeDownloadUiCopy(
        downloadsTitle = "ดาวน์โหลด",
        downloadsInProgress = "กำลังดาวน์โหลด",
        noActiveDownloads = "ไม่มีการดาวน์โหลดที่กำลังทำงาน",
        noDownloadedSongs = "ยังไม่มีเพลงที่ดาวน์โหลด",
        downloadAction = "ดาวน์โหลด",
        downloadedAction = "ดาวน์โหลดแล้ว",
        downloadingAction = "กำลังดาวน์โหลด...",
        removeDownloadAction = "ลบการดาวน์โหลด",
    )
    AppLanguage.Urdu -> YouTubeDownloadUiCopy(
        downloadsTitle = "ڈاؤن لوڈز",
        downloadsInProgress = "جاری ڈاؤن لوڈز",
        noActiveDownloads = "کوئی ڈاؤن لوڈ جاری نہیں ہے",
        noDownloadedSongs = "ابھی تک کوئی ڈاؤن لوڈ گانا نہیں",
        downloadAction = "ڈاؤن لوڈ",
        downloadedAction = "ڈاؤن لوڈ شدہ",
        downloadingAction = "ڈاؤن لوڈ ہو رہا ہے...",
        removeDownloadAction = "ڈاؤن لوڈ ہٹائیں",
    )
}

internal fun retryDownloadLabel(language: AppLanguage): String = when (language) {
    AppLanguage.English -> "Retry download"
    AppLanguage.Portuguese -> "Tentar novamente"
    AppLanguage.Spanish -> "Reintentar descarga"
    AppLanguage.French -> "Réessayer le téléchargement"
    AppLanguage.German -> "Download wiederholen"
    AppLanguage.Italian -> "Riprova download"
    AppLanguage.Japanese -> "ダウンロードを再試行"
    AppLanguage.Korean -> "다운로드 다시 시도"
    AppLanguage.ChineseSimplified -> "重试下载"
    AppLanguage.Russian -> "Повторить загрузку"
    AppLanguage.Ukrainian -> "Повторити завантаження"
    AppLanguage.Polish -> "Ponów pobieranie"
    AppLanguage.Dutch -> "Download opnieuw proberen"
    AppLanguage.Albanian -> "Provo përsëri shkarkimin"
    AppLanguage.Bosnian -> "Pokušaj ponovo preuzeti"
    AppLanguage.Bulgarian -> "Опитай изтеглянето отново"
    AppLanguage.Catalan -> "Torna a intentar la baixada"
    AppLanguage.Finnish -> "Yritä latausta uudelleen"
    AppLanguage.Romanian -> "Reîncearcă descărcarea"
    AppLanguage.Slovenian -> "Znova poskusi prenos"
    AppLanguage.Indonesian -> "Coba lagi unduhan"
    AppLanguage.Punjabi -> "ਡਾਊਨਲੋਡ ਦੁਬਾਰਾ ਕੋਸ਼ਿਸ਼ ਕਰੋ"
    AppLanguage.Croatian -> "Pokušaj ponovno preuzeti"
    AppLanguage.Czech -> "Zkusit stáhnout znovu"
    AppLanguage.Danish -> "Prøv download igen"
    AppLanguage.Bengali -> "পুনরায় ডাউনলোডের চেষ্টা করুন"
    AppLanguage.Estonian -> "Proovi allalaadimist uuesti"
    AppLanguage.Greek -> "Επανάληψη λήψης"
    AppLanguage.Hindi -> "डाउनलोड पुनः प्रयास करें"
    AppLanguage.Hungarian -> "Letöltés újrapróbálása"
    AppLanguage.Latvian -> "Mēģināt lejupielādi vēlreiz"
    AppLanguage.Lithuanian -> "Bandyti atsisiųsti dar kartą"
    AppLanguage.Malay -> "Cuba muat turun semula"
    AppLanguage.Macedonian -> "Обиди се повторно"
    AppLanguage.Norwegian -> "Prøv nedlasting på nytt"
    AppLanguage.Slovak -> "Skúsiť stiahnuť znova"
    AppLanguage.Serbian -> "Покушај поново преузимање"
    AppLanguage.Swedish -> "Försök ladda ner igen"
    AppLanguage.Thai -> "ลองดาวน์โหลดอีกครั้ง"
    AppLanguage.Urdu -> "ڈاؤن لوڈ دوبارہ کوشش کریں"
}

internal fun retryAllFailedLabel(language: AppLanguage): String = when (language) {
    AppLanguage.English -> "Retry all"
    AppLanguage.Portuguese -> "Tentar todos novamente"
    AppLanguage.Spanish -> "Reintentar todo"
    AppLanguage.French -> "Tout réessayer"
    AppLanguage.German -> "Alle wiederholen"
    AppLanguage.Italian -> "Riprova tutto"
    AppLanguage.Japanese -> "すべて再試行"
    AppLanguage.Korean -> "모두 다시 시도"
    AppLanguage.ChineseSimplified -> "全部重试"
    AppLanguage.Russian -> "Повторить все"
    AppLanguage.Ukrainian -> "Повторити все"
    AppLanguage.Polish -> "Ponów wszystko"
    AppLanguage.Dutch -> "Alles opnieuw proberen"
    AppLanguage.Albanian -> "Provo të gjitha përsëri"
    AppLanguage.Bosnian -> "Pokušaj sve ponovo"
    AppLanguage.Bulgarian -> "Опитай всички отново"
    AppLanguage.Catalan -> "Torna-ho a intentar tot"
    AppLanguage.Finnish -> "Yritä kaikkia uudelleen"
    AppLanguage.Romanian -> "Reîncearcă toate"
    AppLanguage.Slovenian -> "Znova poskusi vse"
    AppLanguage.Indonesian -> "Coba semua lagi"
    AppLanguage.Punjabi -> "ਸਭ ਦੁਬਾਰਾ ਕੋਸ਼ਿਸ਼ ਕਰੋ"
    AppLanguage.Croatian -> "Pokušaj sve ponovno"
    AppLanguage.Czech -> "Zkusit vše znovu"
    AppLanguage.Danish -> "Prøv alle igen"
    AppLanguage.Bengali -> "সব পুনরায় চেষ্টা করুন"
    AppLanguage.Estonian -> "Proovi kõiki uuesti"
    AppLanguage.Greek -> "Επανάληψη όλων"
    AppLanguage.Hindi -> "सभी पुनः प्रयास करें"
    AppLanguage.Hungarian -> "Összes újrapróbálása"
    AppLanguage.Latvian -> "Mēģināt visu vēlreiz"
    AppLanguage.Lithuanian -> "Bandyti viską dar kartą"
    AppLanguage.Malay -> "Cuba semua semula"
    AppLanguage.Macedonian -> "Обиди се сè повторно"
    AppLanguage.Norwegian -> "Prøv alle på nytt"
    AppLanguage.Slovak -> "Skúsiť všetko znova"
    AppLanguage.Serbian -> "Покушај све поново"
    AppLanguage.Swedish -> "Försök alla igen"
    AppLanguage.Thai -> "ลองใหม่ทั้งหมด"
    AppLanguage.Urdu -> "سب دوبارہ کوشش کریں"
}

internal fun downloadFailedLabel(language: AppLanguage): String = when (language) {
    AppLanguage.English -> "Download failed"
    AppLanguage.Portuguese -> "Falha no download"
    AppLanguage.Spanish -> "Error al descargar"
    AppLanguage.French -> "Échec du téléchargement"
    AppLanguage.German -> "Download fehlgeschlagen"
    AppLanguage.Italian -> "Download non riuscito"
    AppLanguage.Japanese -> "ダウンロードに失敗しました"
    AppLanguage.Korean -> "다운로드 실패"
    AppLanguage.ChineseSimplified -> "下载失败"
    AppLanguage.Russian -> "Ошибка загрузки"
    AppLanguage.Ukrainian -> "Помилка завантаження"
    AppLanguage.Polish -> "Pobieranie nie powiodło się"
    AppLanguage.Dutch -> "Download mislukt"
    AppLanguage.Albanian -> "Shkarkimi dështoi"
    AppLanguage.Bosnian -> "Preuzimanje nije uspjelo"
    AppLanguage.Bulgarian -> "Изтеглянето не бе успешно"
    AppLanguage.Catalan -> "Ha fallat la baixada"
    AppLanguage.Finnish -> "Lataus epäonnistui"
    AppLanguage.Romanian -> "Descărcare eșuată"
    AppLanguage.Slovenian -> "Prenos ni uspel"
    AppLanguage.Indonesian -> "Unduhan gagal"
    AppLanguage.Punjabi -> "ਡਾਊਨਲੋਡ ਅਸਫਲ"
    AppLanguage.Croatian -> "Preuzimanje nije uspjelo"
    AppLanguage.Czech -> "Stahování selhalo"
    AppLanguage.Danish -> "Download mislykkedes"
    AppLanguage.Bengali -> "ডাউনলোড ব্যর্থ হয়েছে"
    AppLanguage.Estonian -> "Allalaadimine ebaõnnestus"
    AppLanguage.Greek -> "Η λήψη απέτυχε"
    AppLanguage.Hindi -> "डाउनलोड विफल"
    AppLanguage.Hungarian -> "Sikertelen letöltés"
    AppLanguage.Latvian -> "Lejupielāde neizdevās"
    AppLanguage.Lithuanian -> "Atsisiųsti nepavyko"
    AppLanguage.Malay -> "Muat turun gagal"
    AppLanguage.Macedonian -> "Преземањето не успеа"
    AppLanguage.Norwegian -> "Nedlasting mislyktes"
    AppLanguage.Slovak -> "Sťahovanie zlyhalo"
    AppLanguage.Serbian -> "Преузимање није успело"
    AppLanguage.Swedish -> "Nedladdningen misslyckades"
    AppLanguage.Thai -> "ดาวน์โหลดล้มเหลว"
    AppLanguage.Urdu -> "ڈاؤن لوڈ ناکام"
}

internal fun clearAllDownloadsLabel(language: AppLanguage): String = when (language) {
    AppLanguage.English -> "Clear all"
    AppLanguage.Portuguese -> "Limpar tudo"
    AppLanguage.Spanish -> "Borrar todo"
    AppLanguage.French -> "Tout effacer"
    AppLanguage.German -> "Alle löschen"
    AppLanguage.Italian -> "Cancella tutto"
    AppLanguage.Japanese -> "すべて削除"
    AppLanguage.Korean -> "모두 지우기"
    AppLanguage.ChineseSimplified -> "全部清除"
    AppLanguage.Russian -> "Очистить все"
    AppLanguage.Ukrainian -> "Очистити все"
    AppLanguage.Polish -> "Wyczyść wszystko"
    AppLanguage.Dutch -> "Alles wissen"
    AppLanguage.Albanian -> "Pastro të gjitha"
    AppLanguage.Bosnian -> "Obriši sve"
    AppLanguage.Bulgarian -> "Изчисти всички"
    AppLanguage.Catalan -> "Esborra-ho tot"
    AppLanguage.Finnish -> "Tyhjennä kaikki"
    AppLanguage.Romanian -> "Șterge tot"
    AppLanguage.Slovenian -> "Počisti vse"
    AppLanguage.Indonesian -> "Hapus semua"
    AppLanguage.Punjabi -> "ਸਭ ਸਾਫ਼ ਕਰੋ"
    AppLanguage.Croatian -> "Obriši sve"
    AppLanguage.Czech -> "Vymazat vše"
    AppLanguage.Danish -> "Ryd alle"
    AppLanguage.Bengali -> "সব মুছুন"
    AppLanguage.Estonian -> "Tühjenda kõik"
    AppLanguage.Greek -> "Εκκαθάριση όλων"
    AppLanguage.Hindi -> "सभी साफ़ करें"
    AppLanguage.Hungarian -> "Összes törlése"
    AppLanguage.Latvian -> "Notīrīt visu"
    AppLanguage.Lithuanian -> "Išvalyti viską"
    AppLanguage.Malay -> "Kosongkan semua"
    AppLanguage.Macedonian -> "Исчисти сè"
    AppLanguage.Norwegian -> "Tøm alle"
    AppLanguage.Slovak -> "Vymazať všetko"
    AppLanguage.Serbian -> "Обриши све"
    AppLanguage.Swedish -> "Rensa alla"
    AppLanguage.Thai -> "ล้างทั้งหมด"
    AppLanguage.Urdu -> "سب صاف کریں"
}
