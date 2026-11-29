package org.luxverse.app.ui

/** Una pagina informativa dell'app: titolo e paragrafi, tutta nativa. */
data class InfoPage(val id: String, val title: String, val paragraphs: List<String>)

object InfoPages {

    val percorso = InfoPage(
        "percorso", "Percorso del rilascio",
        listOf(
            "Il catalogo nasce a mano: ogni strumento viene scritto, provato e pubblicato uno per uno. Nessuna pagina generata in serie.",
            "Le tappe: catalogo curato, chat AI, IA locale sul dispositivo, app nativa, poi i servizi per chi lavora (ticket, spazio personale).",
            "Quello che e' pronto si usa subito; quello che manca non viene mostrato come se ci fosse."
        )
    )

    val stato = InfoPage(
        "stato", "Stato dei servizi",
        listOf(
            "Sito, catalogo, chat AI e API sono online.",
            "La chat risponde tramite il motore del sito: se il motore e' occupato, l'app te lo dice invece di restare in attesa.",
            "L'IA locale gira sul telefono e non dipende dalla rete: serve solo il modello scaricato."
        )
    )

    val modello = InfoPage(
        "modello", "Quale IA puo' girare sul tuo dispositivo",
        listOf(
            "L'IA locale usa modelli compatti in formato GGUF, pensati per girare su telefono senza servizi esterni.",
            "Serve un dispositivo con almeno 6 GB di RAM per i modelli piccoli; con 8 GB si possono usare modelli piu' capaci.",
            "Il download del modello e' manuale e resta nella memoria dell'app: nessun dato esce dal telefono."
        )
    )

    val app = InfoPage(
        "app", "L'app",
        listOf(
            "Versione 2.0.0: app nativa, senza WebView. Ogni schermata e' costruita nell'app e parla con le API del sito.",
            "Palette nero, bianco e oro. Nessun tracciamento, nessuna pubblicita', nessun account.",
            "L'APK e' firmato e pubblicato nelle release del progetto."
        )
    )

    val assistenza = InfoPage(
        "assistenza", "Assistenza",
        listOf(
            "Per un problema scrivi a administration.luxverse@gmail.com indicando modello del telefono, versione dell'app e cosa stavi facendo.",
            "Se l'app non risponde, controlla la connessione: senza rete restano disponibili le pagine del progetto e l'IA locale.",
            "Le segnalazioni vengono lette dal team; non c'e' un numero di telefono e non si chiede mai la password."
        )
    )

    val privacy = InfoPage(
        "privacy", "Privacy",
        listOf(
            "L'app non ha account e non profila. Le richieste alla chat vengono inviate al sito per generare la risposta e non vengono usate per addestrare modelli.",
            "Le conversazioni restano sul dispositivo. Nessun dato viene venduto o condiviso con terzi.",
            "Non ci sono librerie di analytics, pubblicita' o tracciamento dentro l'APK."
        )
    )

    val termini = InfoPage(
        "terms", "Termini di servizio",
        listOf(
            "Il servizio e' gratuito e senza registrazione. Si usa cosi' com'e', senza garanzia di risultato.",
            "Non si puo' usare il servizio per attivita' illegali o per danneggiare altre persone o sistemi.",
            "Il progetto e' no profit: non ci sono abbonamenti, crediti o acquisti dentro l'app."
        )
    )

    val faq = InfoPage(
        "faq", "Domande frequenti",
        listOf(
            "Serve un account? No. Nessuna registrazione, nessun accesso.",
            "L'app funziona offline? Le pagine informative e l'IA locale si', la chat e il catalogo hanno bisogno di rete.",
            "I miei dati vengono salvati? Le chat restano sul telefono; il sito non conserva le conversazioni.",
            "Perche' tutto e' gratis? Il progetto e' no profit e non ha pubblicita'."
        )
    )

    val chiSiamo = InfoPage(
        "chi-siamo", "Chi siamo",
        listOf(
            "L.U.X. Verse e' un progetto indipendente e no profit: strumenti AI curati uno per uno, con una pagina propria per ognuno.",
            "Il lavoro e' editoriale prima che tecnico: si sceglie, si prova, si scrive. Niente cataloghi gonfiati.",
            "Il contratto quadro decennale 2026-2036 e' pubblico e consultabile dal sito."
        )
    )

    val contatti = InfoPage(
        "contatti", "Contatti",
        listOf(
            "Email: administration.luxverse@gmail.com",
            "Per questioni legali o di licenza: stessa casella, oggetto \"legale\".",
            "Non esistono altri canali ufficiali: se qualcuno chiede password o pagamenti a nome del progetto, non e' il progetto."
        )
    )

    val museo = InfoPage(
        "museo", "Museo",
        listOf(
            "Il museo raccoglie le tappe del progetto: le versioni, le scelte, quello che e' stato buttato e perche'.",
            "E' la memoria del lavoro, non una vetrina: si leggono le decisioni, non solo i risultati."
        )
    )

    val bacheca = InfoPage(
        "bacheca", "Bacheca",
        listOf("Gli avvisi del team: rilasci, manutenzioni, decisioni. In app arrivano dalla stessa bacheca del sito.")
    )

    val site = listOf(percorso, stato, modello, bacheca, museo)
    val project = listOf(chiSiamo, faq, assistenza, contatti)
    val legal = listOf(privacy, termini)

    val pages: List<InfoPage> = site + project + legal + listOf(app, percorso, stato, modello)
}
