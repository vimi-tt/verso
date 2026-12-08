package elovaire.music.droidbeauty.app.ui.screens.library.recap

import elovaire.music.droidbeauty.app.data.youtube.RecapListenerArchetype
import elovaire.music.droidbeauty.app.data.youtube.RecapListenerProfile
import elovaire.music.droidbeauty.app.domain.model.AppLanguage

internal data class RecapProfileCopy(
    val name: String,
    val criterion: String,
    val traits: List<String>,
)

internal data class RecapCopy(
    val openingBrandTop: String,
    val openingBrandBottom: String,
    val openingSubtitle: String,
    val brandTag: String,
    val reducedBadge: String,
    val reducedRemainingHours: (Long) -> String,
    val insufficientTitle: String,
    val insufficientBody: (Int) -> String,
    val minutesUnit: String,
    val daysAndMoviesComparison: (Long, Long) -> String,
    val peakDayHighlight: (String, Long) -> String,
    val quizQuestion: String,
    val quizCorrect: String,
    val quizWrong: String,
    val numberOneLabel: String,
    val playsCount: (Int) -> String,
    val topTracksTitle: String,
    val topArtistSubtitle: (Int) -> String,
    val metricTimeTogether: String,
    val metricDistinctTracks: String,
    val metricFirstHeard: String,
    val metricPeakMonth: String,
    val topArtistsTitle: String,
    val topAlbumsTitle: String,
    val albumsTapHint: String,
    val albumDistinctTracks: (Int) -> String,
    val genresLeadLine: (String) -> String,
    val monthlyTitle: String,
    val monthlyPeakLabel: (String, Long) -> String,
    val musicalAgeTitle: String,
    val musicalAgeYearsLabel: String,
    val musicalAgeFormula: (Int) -> String,
    val profileTitle: String,
    val summaryTopArtists: String,
    val summaryTopTracks: String,
    val summaryMinutesLabel: String,
    val summaryTopGenreLabel: String,
    val summaryProfileLabel: String,
    val shareLabel: String,
    val saveImageLabel: String,
    val createPlaylistLabel: String,
    val replayLabel: String,
    val playlistName: String,
    val playlistCreatedToast: String,
    val savedToast: String,
    val saveErrorToast: String,
    val debugButton: String,
    val watermark: String,
    // Accessibility descriptions
    val cdClose: String,
    val cdMute: String,
    val cdUnmute: String,
    val cdShareSlide: String,
    val cdManualAdvanceOn: String,
    val cdManualAdvanceOff: String,
    val monthShorts: List<String>,
    val monthFullNames: List<String>,
    val profileFor: (RecapListenerProfile) -> RecapProfileCopy,
)

internal fun recapCopy(language: AppLanguage, year: Int): RecapCopy {
    val isPt = language == AppLanguage.Portuguese
    val isEs = language == AppLanguage.Spanish
    val isFr = language == AppLanguage.French

    val monthsShortPt = listOf("Jan", "Fev", "Mar", "Abr", "Mai", "Jun", "Jul", "Ago", "Set", "Out", "Nov", "Dez")
    val monthsFullPt = listOf("janeiro", "fevereiro", "março", "abril", "maio", "junho", "julho", "agosto", "setembro", "outubro", "novembro", "dezembro")

    val monthsShortEs = listOf("Ene", "Feb", "Mar", "Abr", "May", "Jun", "Jul", "Ago", "Sep", "Oct", "Nov", "Dic")
    val monthsFullEs = listOf("enero", "febrero", "marzo", "abril", "mayo", "junio", "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre")

    val monthsShortFr = listOf("Jan", "Fév", "Mar", "Avr", "Mai", "Jun", "Jul", "Aoû", "Sep", "Oct", "Nov", "Déc")
    val monthsFullFr = listOf("janvier", "février", "mars", "avril", "mai", "juin", "juillet", "août", "septembre", "octobre", "novembre", "décembre")

    val monthsShortEn = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    val monthsFullEn = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")

    return when {
        isPt -> RecapCopy(
            openingBrandTop = "VERSO",
            openingBrandBottom = "ENCORE",
            openingSubtitle = "Um Encore só seu, feito no seu aparelho",
            brandTag = "#VERSOENCORE",
            reducedBadge = "Versão reduzida",
            reducedRemainingHours = { mins ->
                val hrs = ((mins + 59) / 60).coerceAtLeast(1)
                "Faltam cerca de ${hrs}h de música para o Encore completo"
            },
            insufficientTitle = "Histórico ainda curto",
            insufficientBody = { missing -> "Ouça mais $missing faixa(s) por pelo menos 30s para liberar seu Encore" },
            minutesUnit = "minutos ouvindo",
            daysAndMoviesComparison = { days, movies ->
                if (days >= 1L) "$days dias inteiros — isso dá $movies filmes seguidos"
                else "Isso dá $movies filmes seguidos sem pausa"
            },
            peakDayHighlight = { date, mins -> "Seu dia mais intenso foi $date, com $mins minutos" },
            quizQuestion = "Qual foi a música que você mais ouviu?",
            quizCorrect = "Na mosca! Essa foi a sua nº 1",
            quizWrong = "Quase. Foi esta",
            numberOneLabel = "Sua música nº 1",
            playsCount = { count -> "$count reproduções" },
            topTracksTitle = "TOP MÚSICAS",
            topArtistSubtitle = { y -> "Sua história de $y com" },
            metricTimeTogether = "Tempo juntos",
            metricDistinctTracks = "Faixas ouvidas",
            metricFirstHeard = "Primeira vez",
            metricPeakMonth = "Mês de pico",
            topArtistsTitle = "TOP ARTISTAS",
            topAlbumsTitle = "TOP ÁLBUNS",
            albumsTapHint = "Toque para abrir a lista",
            albumDistinctTracks = { count -> "$count faixas ouvidas" },
            genresLeadLine = { genre -> "Você viveu de $genre" },
            monthlyTitle = "EVOLUÇÃO DO ANO",
            monthlyPeakLabel = { monthShort, mins -> "$monthShort • ${mins}m" },
            musicalAgeTitle = "Idade musical",
            musicalAgeYearsLabel = "anos",
            musicalAgeFormula = { medianYear -> "Baseada nos anos de lançamento das suas músicas (mediana $medianYear)" },
            profileTitle = "Perfil de ouvinte",
            summaryTopArtists = "Top artistas",
            summaryTopTracks = "Top músicas",
            summaryMinutesLabel = "Minutos ouvidos",
            summaryTopGenreLabel = "Gênero principal",
            summaryProfileLabel = "Perfil",
            shareLabel = "Compartilhar",
            saveImageLabel = "Salvar imagem",
            createPlaylistLabel = "Playlist Top do ano",
            replayLabel = "Rever",
            playlistName = "Top do ano $year",
            playlistCreatedToast = "Playlist \"Top do ano $year\" criada",
            savedToast = "Imagem 1080×1920 salva na galeria",
            saveErrorToast = "Não foi possível salvar a imagem",
            debugButton = "Debug",
            watermark = "Verso Encore $year",
            cdClose = "Fechar Encore",
            cdMute = "Silenciar áudio",
            cdUnmute = "Ativar áudio",
            cdShareSlide = "Compartilhar esta tela",
            cdManualAdvanceOn = "Avanço manual ativado",
            cdManualAdvanceOff = "Ativar avanço manual",
            monthShorts = monthsShortPt,
            monthFullNames = monthsFullPt,
            profileFor = { profile ->
                when (profile.archetype) {
                    RecapListenerArchetype.NIGHT_OWL -> RecapProfileCopy(
                        name = "Noturno",
                        criterion = "${profile.nightSharePercent}% das suas reproduções aconteceram entre 22h e 4h",
                        traits = listOf("Trilha da madrugada", "Foco silencioso", "Clima introspectivo"),
                    )
                    RecapListenerArchetype.LOOP_DEVOTEE -> RecapProfileCopy(
                        name = "Fiel",
                        criterion = "Sua faixa nº 1 concentrou ${profile.topTrackSharePercent}% das reproduções",
                        traits = listOf("Repeat sem culpa", "Apego às favoritas", "Ritual sonoro"),
                    )
                    RecapListenerArchetype.MARATHONER -> RecapProfileCopy(
                        name = "Maratonista",
                        criterion = "Sua maior sessão seguida durou ${profile.longestSessionMinutes} minutos",
                        traits = listOf("Sessões longas", "Fluxo contínuo", "Imersão total"),
                    )
                    RecapListenerArchetype.ALBUM_EXPLORER -> RecapProfileCopy(
                        name = "Explorador",
                        criterion = "Você mergulhou em ${profile.metricValue} faixas do seu álbum nº 1",
                        traits = listOf("Álbum inteiro", "Curiosidade ativa", "Escuta profunda"),
                    )
                    RecapListenerArchetype.DISCOVERY_CURATOR -> RecapProfileCopy(
                        name = "Explorador",
                        criterion = "Você ouviu ${profile.distinctArtistsCount} artistas diferentes neste ano",
                        traits = listOf("Radar ligado", "Novas vozes", "Repertório amplo"),
                    )
                    RecapListenerArchetype.STEADY_LISTENER -> RecapProfileCopy(
                        name = "Constante",
                        criterion = "${profile.distinctTracksCount} músicas diferentes espalhadas pelo ano",
                        traits = listOf("Ritmo equilibrado", "Companhia diária", "Gosto versátil"),
                    )
                }
            },
        )
        isEs -> RecapCopy(
            openingBrandTop = "VERSO",
            openingBrandBottom = "ENCORE",
            openingSubtitle = "Un Encore solo tuyo, creado en tu dispositivo",
            brandTag = "#VERSOENCORE",
            reducedBadge = "Versión reducida",
            reducedRemainingHours = { mins ->
                val hrs = ((mins + 59) / 60).coerceAtLeast(1)
                "Faltan unas ${hrs}h de música para el Encore completo"
            },
            insufficientTitle = "Historial aún corto",
            insufficientBody = { missing -> "Escucha $missing canción(es) más por al menos 30s para abrir tu Encore" },
            minutesUnit = "minutos escuchando",
            daysAndMoviesComparison = { days, movies ->
                if (days >= 1L) "$days días enteros — equivale a $movies películas seguidas"
                else "Equivale a $movies películas seguidas sin pausa"
            },
            peakDayHighlight = { date, mins -> "Tu día más intenso fue el $date, con $mins minutos" },
            quizQuestion = "¿Cuál fue la canción que más escuchaste?",
            quizCorrect = "¡Exacto! Esa fue tu nº 1",
            quizWrong = "Casi. Fue esta",
            numberOneLabel = "Tu canción nº 1",
            playsCount = { count -> "$count reproducciones" },
            topTracksTitle = "TOP CANCIONES",
            topArtistSubtitle = { y -> "Tu historia de $y con" },
            metricTimeTogether = "Tiempo juntos",
            metricDistinctTracks = "Canciones",
            metricFirstHeard = "Primera vez",
            metricPeakMonth = "Mes pico",
            topArtistsTitle = "TOP ARTISTAS",
            topAlbumsTitle = "TOP ÁLBUMES",
            albumsTapHint = "Toca para abrir la lista",
            albumDistinctTracks = { count -> "$count pistas escuchadas" },
            genresLeadLine = { genre -> "Viviste de $genre" },
            monthlyTitle = "EVOLUCIÓN DEL AÑO",
            monthlyPeakLabel = { monthShort, mins -> "$monthShort • ${mins}m" },
            musicalAgeTitle = "Edad musical",
            musicalAgeYearsLabel = "años",
            musicalAgeFormula = { medianYear -> "Basada en los años de lanzamiento de tus canciones (mediana $medianYear)" },
            profileTitle = "Perfil de oyente",
            summaryTopArtists = "Top artistas",
            summaryTopTracks = "Top canciones",
            summaryMinutesLabel = "Minutos escuchados",
            summaryTopGenreLabel = "Género principal",
            summaryProfileLabel = "Perfil",
            shareLabel = "Compartir",
            saveImageLabel = "Guardar imagen",
            createPlaylistLabel = "Playlist Top del año",
            replayLabel = "Ver de nuevo",
            playlistName = "Top del año $year",
            playlistCreatedToast = "Playlist \"Top del año $year\" creada",
            savedToast = "Imagen 1080×1920 guardada en la galería",
            saveErrorToast = "No se pudo guardar la imagen",
            debugButton = "Debug",
            watermark = "Verso Encore $year",
            cdClose = "Cerrar Encore",
            cdMute = "Silenciar audio",
            cdUnmute = "Activar audio",
            cdShareSlide = "Compartir esta pantalla",
            cdManualAdvanceOn = "Avance manual activado",
            cdManualAdvanceOff = "Activar avance manual",
            monthShorts = monthsShortEs,
            monthFullNames = monthsFullEs,
            profileFor = { profile ->
                when (profile.archetype) {
                    RecapListenerArchetype.NIGHT_OWL -> RecapProfileCopy(
                        name = "Nocturno",
                        criterion = "${profile.nightSharePercent}% de tus reproducciones fueron entre las 22h y las 4h",
                        traits = listOf("Banda sonora nocturna", "Calma y foco", "Atmósfera íntima"),
                    )
                    RecapListenerArchetype.LOOP_DEVOTEE -> RecapProfileCopy(
                        name = "Fiel",
                        criterion = "Tu canción nº 1 reunió el ${profile.topTrackSharePercent}% de tus reproducciones",
                        traits = listOf("Repeat constante", "Lealtad sonora", "Favoritas eternas"),
                    )
                    RecapListenerArchetype.MARATHONER -> RecapProfileCopy(
                        name = "Maratonista",
                        criterion = "Tu sesión más larga duró ${profile.longestSessionMinutes} minutos sin pausa",
                        traits = listOf("Sesiones largas", "Flujo continuo", "Inmersión total"),
                    )
                    RecapListenerArchetype.ALBUM_EXPLORER -> RecapProfileCopy(
                        name = "Explorador",
                        criterion = "Escuchaste ${profile.metricValue} pistas distintas de tu álbum nº 1",
                        traits = listOf("Álbum completo", "Curiosidad activa", "Escucha profunda"),
                    )
                    RecapListenerArchetype.DISCOVERY_CURATOR -> RecapProfileCopy(
                        name = "Explorador",
                        criterion = "Escuchaste ${profile.distinctArtistsCount} artistas diferentes este año",
                        traits = listOf("Radar encendido", "Voces nuevas", "Repertorio amplio"),
                    )
                    RecapListenerArchetype.STEADY_LISTENER -> RecapProfileCopy(
                        name = "Constante",
                        criterion = "${profile.distinctTracksCount} canciones distintas a lo largo del año",
                        traits = listOf("Ritmo equilibrado", "Compañía diaria", "Gusto versátil"),
                    )
                }
            },
        )
        isFr -> RecapCopy(
            openingBrandTop = "VERSO",
            openingBrandBottom = "ENCORE",
            openingSubtitle = "Un Encore rien qu'à vous, créé sur votre appareil",
            brandTag = "#VERSOENCORE",
            reducedBadge = "Version réduite",
            reducedRemainingHours = { mins ->
                val hrs = ((mins + 59) / 60).coerceAtLeast(1)
                "Encore environ ${hrs}h d'écoute pour l'Encore complet"
            },
            insufficientTitle = "Historique encore court",
            insufficientBody = { missing -> "Écoutez encore $missing titre(s) pendant 30s pour débloquer votre Encore" },
            minutesUnit = "minutes d'écoute",
            daysAndMoviesComparison = { days, movies ->
                if (days >= 1L) "$days jours entiers — l'équivalent de $movies films d'affilée"
                else "L'équivalent de $movies films d'affilée"
            },
            peakDayHighlight = { date, mins -> "Votre jour record fut le $date, avec $mins minutes" },
            quizQuestion = "Quel titre avez-vous le plus écouté ?",
            quizCorrect = "Bien vu ! C'était votre nº 1",
            quizWrong = "Presque. C'était celui-ci",
            numberOneLabel = "Votre titre nº 1",
            playsCount = { count -> "$count écoutes" },
            topTracksTitle = "TOP TITRES",
            topArtistSubtitle = { y -> "Votre histoire $y avec" },
            metricTimeTogether = "Temps ensemble",
            metricDistinctTracks = "Titres écoutés",
            metricFirstHeard = "Première fois",
            metricPeakMonth = "Mois record",
            topArtistsTitle = "TOP ARTISTES",
            topAlbumsTitle = "TOP ALBUMS",
            albumsTapHint = "Touchez pour déplier la liste",
            albumDistinctTracks = { count -> "$count titres écoutés" },
            genresLeadLine = { genre -> "Vous avez vibré au rythme du $genre" },
            monthlyTitle = "ÉVOLUTION DE L'ANNÉE",
            monthlyPeakLabel = { monthShort, mins -> "$monthShort • ${mins}m" },
            musicalAgeTitle = "Âge musical",
            musicalAgeYearsLabel = "ans",
            musicalAgeFormula = { medianYear -> "Basé sur les années de sortie de vos titres (médiane $medianYear)" },
            profileTitle = "Profil d'auditeur",
            summaryTopArtists = "Top artistes",
            summaryTopTracks = "Top titres",
            summaryMinutesLabel = "Minutes écoutées",
            summaryTopGenreLabel = "Genre principal",
            summaryProfileLabel = "Profil",
            shareLabel = "Partager",
            saveImageLabel = "Enregistrer",
            createPlaylistLabel = "Playlist Top de l'année",
            replayLabel = "Revoir",
            playlistName = "Top de l'année $year",
            playlistCreatedToast = "Playlist \"Top de l'année $year\" créée",
            savedToast = "Image 1080×1920 enregistrée",
            saveErrorToast = "Impossible d'enregistrer l'image",
            debugButton = "Debug",
            watermark = "Verso Encore $year",
            cdClose = "Fermer Encore",
            cdMute = "Couper le son",
            cdUnmute = "Activer le son",
            cdShareSlide = "Partager cet écran",
            cdManualAdvanceOn = "Avance manuelle activée",
            cdManualAdvanceOff = "Activer l'avance manuelle",
            monthShorts = monthsShortFr,
            monthFullNames = monthsFullFr,
            profileFor = { profile ->
                when (profile.archetype) {
                    RecapListenerArchetype.NIGHT_OWL -> RecapProfileCopy(
                        name = "Nocturne",
                        criterion = "${profile.nightSharePercent}% de vos écoutes ont eu lieu entre 22h et 4h",
                        traits = listOf("Ambiance nocturne", "Écoute apaisée", "Nuits musicales"),
                    )
                    RecapListenerArchetype.LOOP_DEVOTEE -> RecapProfileCopy(
                        name = "Fidèle",
                        criterion = "Votre titre nº 1 représente ${profile.topTrackSharePercent}% de vos écoutes",
                        traits = listOf("En boucle", "Attachement fort", "Classiques perso"),
                    )
                    RecapListenerArchetype.MARATHONER -> RecapProfileCopy(
                        name = "Marathonien",
                        criterion = "Votre plus longue session a duré ${profile.longestSessionMinutes} minutes",
                        traits = listOf("Longues sessions", "Flux continu", "Immersion totale"),
                    )
                    RecapListenerArchetype.ALBUM_EXPLORER -> RecapProfileCopy(
                        name = "Explorateur",
                        criterion = "Vous avez exploré ${profile.metricValue} titres de votre album nº 1",
                        traits = listOf("Albums entiers", "Curiosité active", "Écoute profonde"),
                    )
                    RecapListenerArchetype.DISCOVERY_CURATOR -> RecapProfileCopy(
                        name = "Explorateur",
                        criterion = "Vous avez écouté ${profile.distinctArtistsCount} artistes différents cette année",
                        traits = listOf("Radar ouvert", "Nouvelles voix", "Large répertoire"),
                    )
                    RecapListenerArchetype.STEADY_LISTENER -> RecapProfileCopy(
                        name = "Constant",
                        criterion = "${profile.distinctTracksCount} titres différents tout au long de l'année",
                        traits = listOf("Rythme équilibré", "Compagnon quotidien", "Goût varié"),
                    )
                }
            },
        )
        else -> RecapCopy(
            // English copy: strictly no trailing periods per AGENTS.md
            openingBrandTop = "VERSO",
            openingBrandBottom = "ENCORE",
            openingSubtitle = "An Encore made just for you, right on your device",
            brandTag = "#VERSOENCORE",
            reducedBadge = "Reduced Encore",
            reducedRemainingHours = { mins ->
                val hrs = ((mins + 59) / 60).coerceAtLeast(1)
                "About ${hrs}h more listening unlocks the full Encore"
            },
            insufficientTitle = "Not enough history yet",
            insufficientBody = { missing -> "Listen to $missing more track(s) for at least 30s to unlock your Encore" },
            minutesUnit = "minutes listened",
            daysAndMoviesComparison = { days, movies ->
                if (days >= 1L) "$days full days — that is $movies movies back to back"
                else "That is $movies movies back to back"
            },
            peakDayHighlight = { date, mins -> "Your biggest day was $date, with $mins minutes" },
            quizQuestion = "Which song did you play the most?",
            quizCorrect = "Spot on! That was your #1",
            quizWrong = "Close. It was this one",
            numberOneLabel = "Your #1 song",
            playsCount = { count -> "$count plays" },
            topTracksTitle = "TOP TRACKS",
            topArtistSubtitle = { y -> "Your $y story with" },
            metricTimeTogether = "Time spent together",
            metricDistinctTracks = "Tracks heard",
            metricFirstHeard = "First heard",
            metricPeakMonth = "Peak month",
            topArtistsTitle = "TOP ARTISTS",
            topAlbumsTitle = "TOP ALBUMS",
            albumsTapHint = "Tap to fan out the list",
            albumDistinctTracks = { count -> "$count tracks heard" },
            genresLeadLine = { genre -> "You lived on $genre" },
            monthlyTitle = "YEAR IN MOTION",
            monthlyPeakLabel = { monthShort, mins -> "$monthShort • ${mins}m" },
            musicalAgeTitle = "Musical age",
            musicalAgeYearsLabel = "years",
            musicalAgeFormula = { medianYear -> "Based on the release years of your songs (median $medianYear)" },
            profileTitle = "Listener profile",
            summaryTopArtists = "Top artists",
            summaryTopTracks = "Top tracks",
            summaryMinutesLabel = "Minutes listened",
            summaryTopGenreLabel = "Top genre",
            summaryProfileLabel = "Profile",
            shareLabel = "Share",
            saveImageLabel = "Save image",
            createPlaylistLabel = "Top of the Year playlist",
            replayLabel = "Replay",
            playlistName = "Top of the Year $year",
            playlistCreatedToast = "Created \"Top of the Year $year\" playlist",
            savedToast = "Saved 1080×1920 image to gallery",
            saveErrorToast = "Could not save image",
            debugButton = "Debug",
            watermark = "Verso Encore $year",
            cdClose = "Close Encore",
            cdMute = "Mute audio",
            cdUnmute = "Unmute audio",
            cdShareSlide = "Share this screen",
            cdManualAdvanceOn = "Manual advance enabled",
            cdManualAdvanceOff = "Enable manual advance",
            monthShorts = monthsShortEn,
            monthFullNames = monthsFullEn,
            profileFor = { profile ->
                when (profile.archetype) {
                    RecapListenerArchetype.NIGHT_OWL -> RecapProfileCopy(
                        name = "Night Owl",
                        criterion = "${profile.nightSharePercent}% of your listening happened between 10 PM and 4 AM",
                        traits = listOf("After-hours soundtrack", "Quiet focus", "Late-night atmosphere"),
                    )
                    RecapListenerArchetype.LOOP_DEVOTEE -> RecapProfileCopy(
                        name = "Loyalist",
                        criterion = "Your #1 song made up ${profile.topTrackSharePercent}% of all plays",
                        traits = listOf("Guilt-free repeat", "Deep favorites", "Signature anthem"),
                    )
                    RecapListenerArchetype.MARATHONER -> RecapProfileCopy(
                        name = "Marathoner",
                        criterion = "Your longest non-stop session lasted ${profile.longestSessionMinutes} minutes",
                        traits = listOf("Long sessions", "Unbroken flow", "Full immersion"),
                    )
                    RecapListenerArchetype.ALBUM_EXPLORER -> RecapProfileCopy(
                        name = "Explorer",
                        criterion = "You heard ${profile.metricValue} different tracks from your #1 album",
                        traits = listOf("Full-album listener", "Active curiosity", "Deep cuts"),
                    )
                    RecapListenerArchetype.DISCOVERY_CURATOR -> RecapProfileCopy(
                        name = "Explorer",
                        criterion = "You listened to ${profile.distinctArtistsCount} different artists this year",
                        traits = listOf("Always discovering", "Fresh voices", "Wide catalog"),
                    )
                    RecapListenerArchetype.STEADY_LISTENER -> RecapProfileCopy(
                        name = "Steady",
                        criterion = "${profile.distinctTracksCount} different songs across the year",
                        traits = listOf("Balanced rhythm", "Daily companion", "Versatile taste"),
                    )
                }
            },
        )
    }
}
