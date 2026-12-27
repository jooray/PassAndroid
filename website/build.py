#!/usr/bin/env python3
"""Generate localized static pages for cypherpunk.today/passandroid-nu (EN, SK, CS, ES, DE)."""
import os

LOCALES = {
    "en": {
        "dir": "",
        "lang": "en",
        "title": "PassAndroid-NU: Offline pass wallet for Android",
        "meta_desc": "PassAndroid-NU is an open-source Android wallet for .pkpass, .pkpasses, .espass, PDF, and image tickets. Runs offline without Google Play Services.",
        "nav_features": "Features",
        "nav_support": "Support",
        "nav_upstream": "Credits",
        "hero_h2": "Your tickets are on your phone, no internet needed.",
        "hero_p": "PassAndroid-NU stores your <code>.pkpass</code>, <code>.pkpasses</code>, <code>.espass</code>, PDF, and image tickets locally on Android. It runs offline without Google Play Services or an account.",
        "cta_primary": "Get on ZapStore",
        "cta_secondary": "Source on GitHub",
        "nostr_h": "Updates on Nostr",
        "nostr_p": "PassAndroid-NU posts release updates on Nostr. Your browser loads the latest notes directly from the relays without cookies.",
        "nostr_profile": "Profile on njump.me",
        "demo_time": "Today · 11:20",
        "demo_pill": "Scan Mode · Light &amp; Full Brightness",
        "demo_note": "Switches to Light Mode and full brightness when you open a pass, even if the app runs in Dark Mode.",
        "f1_h": "The screen lights up for scanning",
        "f1_p": "Browse your passes in Material 3 Dark Mode. Open any pass or fullscreen barcode and the screen switches to Light Mode at maximum brightness so optical scanners read it reliably.",
        "f2_h": "Broad ticket support",
        "f2_p": "Opens <code>.pkpass</code> files, multi-pass <code>.pkpasses</code> bundles, <code>.espass</code> files, plus PDFs (rendered on a white background) and images. Generates QR, Aztec, PDF417, Code 39, and Code 128 barcodes.",
        "f3_h": "Local storage and backup",
        "f3_p": "All passes stay on your phone, free of Google Play Services and analytics. Export your entire wallet to a single ZIP file and restore it on a new device offline.",
        "f4_h": "A pass from a photo",
        "f4_p": "Photograph a paper ticket or another screen. The app finds the QR code or barcode in the picture and draws it again, sharp enough to scan, in the same place. You can also show just the code or the original photo. It works with screenshots too.",
        "sup_h": "Support PassAndroid-NU",
        "sup_p": "PassAndroid-NU is free GPLv3 software funded by its users. If it helped you at an airport gate or venue door, you can chip in with EUR, USD, or Bitcoin Lightning sats.",
        "shots_h": "Screenshots",
        "shot1_cap": "The list of passes in dark mode",
        "shot2_cap": "Open a file, take a photo, or create your own pass",
        "shot3_cap": "Offline ZIP backup, restore, and settings",
        "shot4_cap": "A photographed ticket with its code redrawn",
        "footer_fork": "Forked from",
        "footer_support": "Support project",
    },
    "sk": {
        "dir": "sk",
        "lang": "sk",
        "title": "PassAndroid-NU: Offline peňaženka na lístky pre Android",
        "meta_desc": "PassAndroid-NU je open-source Android peňaženka na .pkpass, .pkpasses, .espass, PDF a obrázkové lístky. Funguje offline bez Google Play Services.",
        "nav_features": "Funkcie",
        "nav_support": "Podpora",
        "nav_upstream": "Poďakovanie",
        "hero_h2": "Lístky máš v telefóne aj bez internetu.",
        "hero_p": "PassAndroid-NU ukladá tvoje <code>.pkpass</code>, <code>.pkpasses</code>, <code>.espass</code>, PDF a obrázkové lístky priamo v telefóne. Funguje úplne offline a nepotrebuje Google Play Services ani účet.",
        "cta_primary": "Stiahnuť zo ZapStore",
        "cta_secondary": "Zdrojový kód na GitHube",
        "nostr_h": "Novinky na Nostri",
        "nostr_p": "PassAndroid-NU publikuje novinky na Nostri. Tvoj prehliadač načíta najnovšie príspevky priamo z relayov bez cookies.",
        "nostr_profile": "Profil na njump.me",
        "demo_time": "Dnes · 11:20",
        "demo_pill": "Scan Mode · Svetlý režim a plný jas",
        "demo_note": "Pri otvorení passu prepne na svetlý režim a plný jas, aj keď zvyšok appky používaš v tmavom režime.",
        "f1_h": "Pri skenovaní sa displej rozsvieti",
        "f1_p": "Zoznam passov prehliadaš v tmavom Material 3 režime. Keď otvoríš lístok alebo čiarový kód na celú obrazovku, displej sa prepne do svetlého režimu s maximálnym jasom, aby ho čítačka hneď zachytila.",
        "f2_h": "Bežné formáty lístkov",
        "f2_p": "Otvára súbory <code>.pkpass</code>, balíky viacerých lístkov <code>.pkpasses</code>, <code>.espass</code>, aj PDF (vykreslené na bielom pozadí) a obrázky. Podporuje kódy QR, Aztec, PDF417, Code 39 a Code 128.",
        "f3_h": "Lokálne dáta a záloha",
        "f3_p": "Všetky lístky ostávajú v zariadení bez Google Play Services a analytiky. Celú peňaženku vieš offline zálohovať do jedného ZIP súboru a obnoviť na novom telefóne.",
        "f4_h": "Pass z fotky",
        "f4_p": "Odfoť papierový lístok alebo inú obrazovku. Appka na fotke nájde QR či čiarový kód a na to isté miesto ho nakreslí nanovo, ostrý a čitateľný pre skener. Zobraziť si môžeš aj samotný kód alebo pôvodnú fotku. Funguje to aj so screenshotmi.",
        "sup_h": "Podporiť PassAndroid-NU",
        "sup_p": "PassAndroid-NU je slobodný softvér pod licenciou GPLv3 financovaný používateľmi. Ak ti ušetril čas na letisku alebo pri vstupe, môžeš prispieť v EUR, USD alebo v satoshi cez Bitcoin Lightning.",
        "shots_h": "Screenshoty",
        "shot1_cap": "Zoznam lístkov v tmavom režime",
        "shot2_cap": "Otvor súbor, odfoť lístok alebo si vytvor vlastný pass",
        "shot3_cap": "Offline ZIP záloha, obnova a nastavenia",
        "shot4_cap": "Odfotený lístok s prekresleným kódom",
        "footer_fork": "Fork projektu",
        "footer_support": "Podporiť projekt",
    },
    "cs": {
        "dir": "cs",
        "lang": "cs",
        "title": "PassAndroid-NU: Offline peněženka na lístky pro Android",
        "meta_desc": "PassAndroid-NU je open-source Android peněženka pro .pkpass, .pkpasses, .espass, PDF a obrázkové vstupenky. Funguje offline bez Google Play Services.",
        "nav_features": "Funkce",
        "nav_support": "Podpora",
        "nav_upstream": "Poděkování",
        "hero_h2": "Lístky máš v telefonu i bez internetu.",
        "hero_p": "PassAndroid-NU ukládá tvé <code>.pkpass</code>, <code>.pkpasses</code>, <code>.espass</code>, PDF a obrázkové lístky přímo v telefonu. Funguje zcela offline a nepotřebuje Google Play Services ani účet.",
        "cta_primary": "Stáhnout ze ZapStore",
        "cta_secondary": "Zdrojový kód na GitHubu",
        "nostr_h": "Novinky na Nostru",
        "nostr_p": "PassAndroid-NU publikuje novinky na Nostru. Tvůj prohlížeč načte nejnovější příspěvky přímo z relayů bez cookies.",
        "nostr_profile": "Profil na njump.me",
        "demo_time": "Dnes · 11:20",
        "demo_pill": "Scan Mode · Světlý režim a plný jas",
        "demo_note": "Při otevření passu přepne do světlého režimu a na plný jas, i když zbytek aplikace používáš v tmavém režimu.",
        "f1_h": "Při skenování se displej rozsvítí",
        "f1_p": "Seznam passů prohlížíš v tmavém Material 3 režimu. Jakmile otevřeš lístek nebo čárový kód na celou obrazovku, displej přepne do světlého režimu s maximálním jasem, aby ho čtečka hned přečetla.",
        "f2_h": "Běžné formáty lístků",
        "f2_p": "Otevírá soubory <code>.pkpass</code>, balíky více lístků <code>.pkpasses</code>, <code>.espass</code> i PDF (vykreslené na bílém pozadí) a obrázky. Podporuje kódy QR, Aztec, PDF417, Code 39 a Code 128.",
        "f3_h": "Lokální data a záloha",
        "f3_p": "Všechny lístky zůstávají v zařízení bez Google Play Services a analytiky. Celou peněženku můžeš offline zazálohovat do jednoho ZIP souboru a obnovit na novém telefonu.",
        "f4_h": "Pass z fotky",
        "f4_p": "Vyfoť papírový lístek nebo jinou obrazovku. Aplikace na fotce najde QR nebo čárový kód a na stejné místo ho nakreslí znovu, ostrý a čitelný pro čtečku. Zobrazit si můžeš i samotný kód nebo původní fotku. Funguje to i se screenshoty.",
        "sup_h": "Podpořit PassAndroid-NU",
        "sup_p": "PassAndroid-NU je svobodný software pod licencí GPLv3 financovaný uživateli. Pokud ti ušetřil čas na letišti nebo u vstupu, můžeš přispět v EUR, USD nebo v satoshi přes Bitcoin Lightning.",
        "shots_h": "Snímky obrazovky",
        "shot1_cap": "Seznam lístků v tmavém režimu",
        "shot2_cap": "Otevři soubor, vyfoť lístek nebo si vytvoř vlastní pass",
        "shot3_cap": "Offline ZIP záloha, obnova a nastavení",
        "shot4_cap": "Vyfocený lístek s překresleným kódem",
        "footer_fork": "Fork projektu",
        "footer_support": "Podpořit projekt",
    },
    "es": {
        "dir": "es",
        "lang": "es",
        "title": "PassAndroid-NU: Cartera de pases sin conexión para Android",
        "meta_desc": "PassAndroid-NU es una cartera Android open-source para .pkpass, .pkpasses, .espass, PDF e imágenes. Funciona sin conexión y sin Google Play Services.",
        "nav_features": "Funciones",
        "nav_support": "Apoyar",
        "nav_upstream": "Créditos",
        "hero_h2": "Tus pases en el teléfono, también sin conexión.",
        "hero_p": "PassAndroid-NU guarda tus archivos <code>.pkpass</code>, <code>.pkpasses</code>, <code>.espass</code>, PDF e imágenes directamente en tu teléfono Android. Funciona sin conexión y no requiere Google Play Services ni cuenta.",
        "cta_primary": "Descargar en ZapStore",
        "cta_secondary": "Código en GitHub",
        "nostr_h": "Novedades en Nostr",
        "nostr_p": "PassAndroid-NU publica avisos de versiones en Nostr. Tu navegador carga las notas directamente desde los relays sin cookies.",
        "nostr_profile": "Perfil en njump.me",
        "demo_time": "Hoy · 11:20",
        "demo_pill": "Modo escaneo · Claro y brillo máximo",
        "demo_note": "Cambia al modo claro y brillo máximo cuando abres un pase, incluso si usas la app en modo oscuro.",
        "f1_h": "La pantalla se ilumina al escanear",
        "f1_p": "Explora tus pases en modo oscuro Material 3. Al abrir un pase o el código a pantalla completa, la pantalla cambia a modo claro con brillo máximo para que el lector lo lea a la primera.",
        "f2_h": "Formatos habituales",
        "f2_p": "Abre archivos <code>.pkpass</code>, paquetes <code>.pkpasses</code>, <code>.espass</code>, además de PDF (sobre fondo blanco) e imágenes. Genera códigos QR, Aztec, PDF417, Code 39 y Code 128.",
        "f3_h": "Almacenamiento local y copia ZIP",
        "f3_p": "Todos los pases permanecen en tu dispositivo, sin Google Play Services ni analíticas. Puedes exportar la cartera completa a un archivo ZIP y restaurarla sin conexión en otro teléfono.",
        "f4_h": "Un pase a partir de una foto",
        "f4_p": "Haz una foto a una entrada en papel o a otra pantalla. La app encuentra el código QR o de barras y lo vuelve a dibujar en el mismo sitio, nítido para el lector. También puedes ver solo el código o la foto original. Funciona también con capturas de pantalla.",
        "sup_h": "Apoyar PassAndroid-NU",
        "sup_p": "PassAndroid-NU es software libre GPLv3 financiado por sus usuarios. Si te ayudó en el aeropuerto o en un evento, puedes contribuir en EUR, USD o sats por Bitcoin Lightning.",
        "shots_h": "Capturas de pantalla",
        "shot1_cap": "La lista de pases en modo oscuro",
        "shot2_cap": "Abre un archivo, haz una foto o crea tu propio pase",
        "shot3_cap": "Copia ZIP sin conexión, restauración y ajustes",
        "shot4_cap": "Una entrada fotografiada con el código redibujado",
        "footer_fork": "Fork de",
        "footer_support": "Apoyar el proyecto",
    },
    "de": {
        "dir": "de",
        "lang": "de",
        "title": "PassAndroid-NU: Offline-Wallet für Pässe auf Android",
        "meta_desc": "PassAndroid-NU ist eine Open-Source-Wallet für .pkpass, .pkpasses, .espass, PDF- und Bildtickets auf Android. Funktioniert offline ohne Google Play Services.",
        "nav_features": "Funktionen",
        "nav_support": "Unterstützen",
        "nav_upstream": "Danksagung",
        "hero_h2": "Deine Tickets auf dem Handy, auch ohne Netz.",
        "hero_p": "PassAndroid-NU speichert deine <code>.pkpass</code>-, <code>.pkpasses</code>-, <code>.espass</code>-, PDF- und Bildtickets lokal auf deinem Android-Gerät. Die App läuft offline ohne Google Play Services und ohne Konto.",
        "cta_primary": "Auf ZapStore laden",
        "cta_secondary": "Quellcode auf GitHub",
        "nostr_h": "Neuigkeiten auf Nostr",
        "nostr_p": "PassAndroid-NU veröffentlicht Release-Hinweise auf Nostr. Dein Browser lädt die neuesten Beiträge direkt von den Relays ohne Cookies.",
        "nostr_profile": "Profil auf njump.me",
        "demo_time": "Heute · 11:20",
        "demo_pill": "Scan-Modus · Hell &amp; volle Helligkeit",
        "demo_note": "Wechselt beim Öffnen eines Passes automatisch auf Hell-Modus und volle Helligkeit, auch wenn die App im Dark Mode läuft.",
        "f1_h": "Beim Scannen wird das Display hell",
        "f1_p": "Die Passliste siehst du im dunklen Material-3-Design. Sobald du einen Pass oder Vollbild-Barcode öffnest, schaltet das Display auf Hell-Modus und maximale Helligkeit, damit Scanner den Code zuverlässig lesen.",
        "f2_h": "Gängige Ticketformate",
        "f2_p": "Öffnet <code>.pkpass</code>-Dateien, Mehrfach-Pakete <code>.pkpasses</code>, <code>.espass</code> sowie PDFs (auf weißem Hintergrund) und Bilder. Erzeugt QR, Aztec, PDF417, Code 39 und Code 128.",
        "f3_h": "Lokale Daten und Backup",
        "f3_p": "Alle Pässe bleiben auf deinem Gerät, ohne Google Play Services oder Telemetrie. Exportiere deine gesamte Wallet als ZIP-Datei und stelle sie offline auf einem neuen Smartphone wieder her.",
        "f4_h": "Ein Pass aus einem Foto",
        "f4_p": "Fotografiere ein Papierticket oder einen anderen Bildschirm. Die App findet den QR- oder Barcode im Bild und zeichnet ihn an derselben Stelle neu, scharf genug für den Scanner. Du kannst auch nur den Code oder das Originalfoto anzeigen. Das klappt auch mit Screenshots.",
        "sup_h": "PassAndroid-NU unterstützen",
        "sup_p": "PassAndroid-NU ist freie GPLv3-Software, die von ihren Nutzern getragen wird. Wenn sie dir am Flughafen oder Eingang geholfen hat, kannst du das Projekt in EUR, USD oder Bitcoin-Lightning-Sats unterstützen.",
        "shots_h": "Screenshots",
        "shot1_cap": "Die Passliste im Dark Mode",
        "shot2_cap": "Datei öffnen, Foto aufnehmen oder eigenen Pass erstellen",
        "shot3_cap": "Offline-ZIP-Backup, Wiederherstellung und Einstellungen",
        "shot4_cap": "Ein fotografiertes Ticket mit neu gezeichnetem Code",
        "footer_fork": "Fork von",
        "footer_support": "Projekt unterstützen",
    },
}

LANG_ORDER = ["en", "sk", "cs", "es", "de"]

def render_lang_nav(current_lang: str) -> str:
    in_subdir = LOCALES[current_lang]["dir"] != ""
    links = []
    for code in LANG_ORDER:
        target_dir = LOCALES[code]["dir"]
        if in_subdir:
            href = "../" if target_dir == "" else f"../{target_dir}/"
        else:
            href = "./" if target_dir == "" else f"{target_dir}/"
        cls = ' class="active"' if code == current_lang else ""
        links.append(f'<a href="{href}"{cls}>{code.upper()}</a>')
    return " ".join(links)

TEMPLATE = """<!DOCTYPE html>
<html lang="{lang}">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>{title}</title>
<meta name="description" content="{meta_desc}">
<link rel="canonical" href="{canonical_url}">
<link rel="alternate" hreflang="en" href="https://cypherpunk.today/passandroid-nu/">
<link rel="alternate" hreflang="sk" href="https://cypherpunk.today/passandroid-nu/sk/">
<link rel="alternate" hreflang="cs" href="https://cypherpunk.today/passandroid-nu/cs/">
<link rel="alternate" hreflang="es" href="https://cypherpunk.today/passandroid-nu/es/">
<link rel="alternate" hreflang="de" href="https://cypherpunk.today/passandroid-nu/de/">
<link rel="alternate" hreflang="x-default" href="https://cypherpunk.today/passandroid-nu/">
<link rel="icon" type="image/png" href="https://cypherpunk.today/passandroid-nu/img/icon-512.png">
<meta property="og:type" content="website">
<meta property="og:site_name" content="PassAndroid-NU">
<meta property="og:title" content="{title}">
<meta property="og:description" content="{meta_desc}">
<meta property="og:url" content="{canonical_url}">
<meta property="og:image" content="https://cypherpunk.today/passandroid-nu/img/og.jpg">
<meta property="og:image:width" content="1200">
<meta property="og:image:height" content="630">
<meta name="twitter:card" content="summary_large_image">
<meta name="twitter:title" content="{title}">
<meta name="twitter:description" content="{meta_desc}">
<meta name="twitter:image" content="https://cypherpunk.today/passandroid-nu/img/og.jpg">
<style>
  :root {{
    --bg: #111318;
    --surface: #1B1F28;
    --surface-high: #242936;
    --outline: #32394A;
    --ink: #F3F4F6;
    --muted: #9CA3AF;
    --amber: #F59E0B;
    --amber-ink: #111318;
    --amber-bg: #3B2808;
    --amber-fg: #FCD34D;
    --radius: 16px;
  }}
  * {{ box-sizing: border-box; margin: 0; padding: 0; }}
  body {{
    background: var(--bg);
    color: var(--ink);
    font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
    line-height: 1.55;
    font-variant-numeric: tabular-nums;
  }}
  a {{ color: var(--amber); text-decoration: none; }}
  a:hover {{ text-decoration: underline; }}
  .wrap {{ max-width: 960px; margin: 0 auto; padding: 28px 20px 72px; }}
  header {{
    display: flex; align-items: center; justify-content: space-between;
    padding-bottom: 24px; border-bottom: 1px solid var(--outline);
    gap: 16px; flex-wrap: wrap;
  }}
  .brand {{ display: flex; align-items: center; gap: 12px; }}
  .brand h1 {{ font-size: 22px; font-weight: 800; letter-spacing: -0.02em; }}
  .brand h1 span {{ color: var(--amber); }}
  .nav-group {{ display: flex; align-items: center; gap: 20px; flex-wrap: wrap; }}
  .nav-links {{ display: flex; gap: 16px; font-size: 14px; font-weight: 600; }}
  .nav-links a {{ color: var(--muted); }}
  .nav-links a:hover {{ color: var(--ink); text-decoration: none; }}
  .lang-switch {{ display: flex; gap: 6px; font-size: 12px; font-weight: 700; }}
  .lang-switch a {{ color: var(--muted); padding: 4px 7px; border-radius: 6px; border: 1px solid transparent; }}
  .lang-switch a.active {{ color: var(--amber-ink); background: var(--amber); }}
  .lang-switch a:hover:not(.active) {{ border-color: var(--outline); color: var(--ink); text-decoration: none; }}

  .hero {{
    padding: 56px 0 44px;
    display: grid; grid-template-columns: 1.25fr 0.95fr; gap: 36px; align-items: center;
  }}
  @media (max-width: 780px) {{ .hero {{ grid-template-columns: 1fr; padding: 36px 0; }} }}
  .hero h2 {{
    font-size: clamp(32px, 5vw, 46px); line-height: 1.1; font-weight: 800;
    letter-spacing: -0.03em; margin-bottom: 18px;
  }}
  .hero p {{ color: var(--muted); font-size: 17px; max-width: 52ch; margin-bottom: 28px; }}
  .cta-row {{ display: flex; gap: 12px; flex-wrap: wrap; }}
  .btn {{
    display: inline-flex; align-items: center; gap: 8px;
    padding: 13px 22px; border-radius: 14px; font-weight: 700; font-size: 15px;
    border: 1px solid var(--outline);
  }}
  .btn-primary {{ background: var(--amber); color: var(--amber-ink); border-color: var(--amber); }}
  .btn-primary:hover {{ filter: brightness(1.06); text-decoration: none; }}
  .btn-secondary {{ background: var(--surface); color: var(--ink); }}
  .btn-secondary:hover {{ background: var(--surface-high); text-decoration: none; }}

  .stub-demo {{
    background: var(--surface); border: 1px solid var(--outline);
    border-radius: var(--radius); padding: 18px 20px;
  }}
  .stub-title {{ font-size: 18px; font-weight: 700; }}
  .stub-badge {{
    display: inline-block; margin-top: 8px; padding: 4px 10px; border-radius: 8px;
    background: var(--amber-bg); color: var(--amber-fg); font-size: 12px; font-weight: 700;
  }}
  .perf {{ border: none; border-top: 1px dashed var(--outline); margin: 16px 0; }}
  .scan-preview {{
    background: #FFFFFF; color: #111318; border-radius: 12px; padding: 14px 16px;
    display: flex; align-items: center; justify-content: space-between; gap: 12px;
  }}
  .scan-pill {{
    display: inline-block; background: #FEF3C7; color: #92400E;
    border-radius: 999px; padding: 3px 10px; font-size: 11px; font-weight: 700;
    margin-bottom: 4px;
  }}
  .scan-preview p {{ font-size: 12px; color: #525B6E; margin: 0; }}
  .bars {{ display: flex; gap: 3px; height: 34px; align-items: stretch; }}
  .bars i {{ display: block; background: #111318; width: 3px; }}
  .bars i.w {{ width: 6px; }}

  .grid {{
    display: grid; grid-template-columns: repeat(2, 1fr); gap: 16px;
    margin: 24px 0 48px;
  }}
  @media (max-width: 780px) {{ .grid {{ grid-template-columns: 1fr; }} }}
  .card {{
    background: var(--surface); border: 1px solid var(--outline);
    border-radius: var(--radius); padding: 20px;
  }}
  .card h3 {{ font-size: 16px; font-weight: 700; margin-bottom: 8px; }}
  .card p {{ font-size: 14px; color: var(--muted); }}

  .shots {{ margin: 8px 0 48px; }}
  .shots h2 {{ font-size: 22px; font-weight: 800; margin-bottom: 18px; }}
  .shots-grid {{
    display: grid; grid-template-columns: repeat(4, 1fr); gap: 18px;
  }}
  @media (max-width: 780px) {{ .shots-grid {{ grid-template-columns: repeat(2, 1fr); gap: 12px; }} }}
  .shot {{
    background: var(--surface); border: 1px solid var(--outline);
    border-radius: var(--radius); padding: 12px; display: flex; flex-direction: column; gap: 10px;
  }}
  .shot img {{
    width: 100%; height: auto; border-radius: 10px; display: block;
    border: 1px solid var(--outline);
  }}
  .shot figcaption {{ font-size: 13px; color: var(--muted); }}

  .support-box {{
    background: var(--surface); border: 1px solid var(--outline);
    border-radius: var(--radius); padding: 28px; margin-bottom: 48px;
  }}
  .support-box h2 {{ font-size: 22px; font-weight: 800; margin-bottom: 8px; }}
  .support-box > p {{ color: var(--muted); font-size: 15px; margin-bottom: 20px; max-width: 60ch; }}
  .donate input[type="radio"] {{ position: absolute; opacity: 0; pointer-events: none; }}
  .donate-tabs {{ display: inline-flex; gap: 6px; background: var(--bg); padding: 4px; border-radius: 12px; border: 1px solid var(--outline); margin-bottom: 16px; }}
  .donate-tabs label {{
    padding: 7px 14px; border-radius: 8px; font-size: 13px; font-weight: 700;
    color: var(--muted); cursor: pointer;
  }}
  #dc-eur:checked ~ .donate-tabs label[for="dc-eur"],
  #dc-usd:checked ~ .donate-tabs label[for="dc-usd"],
  #dc-sats:checked ~ .donate-tabs label[for="dc-sats"] {{
    background: var(--amber); color: var(--amber-ink);
  }}
  .pane {{ display: none; gap: 10px; flex-wrap: wrap; }}
  #dc-eur:checked ~ .pane-eur,
  #dc-usd:checked ~ .pane-usd,
  #dc-sats:checked ~ .pane-sats {{ display: flex; }}
  .pane button {{
    background: var(--surface-high); color: var(--ink); border: 1px solid var(--outline);
    padding: 11px 20px; border-radius: 12px; font-size: 15px; font-weight: 700;
    cursor: pointer; font-variant-numeric: tabular-nums;
  }}
  .pane button:hover {{ border-color: var(--amber); color: var(--amber); }}

  .nostr-box {{
    background: var(--surface); border: 1px solid var(--outline);
    border-radius: var(--radius); padding: 28px; margin-bottom: 48px;
  }}
  .nostr-box h2 {{ font-size: 22px; font-weight: 800; margin-bottom: 8px; }}
  .nostr-box > p {{ color: var(--muted); font-size: 15px; margin-bottom: 18px; max-width: 60ch; }}
  .nostr-links {{
    list-style: none; display: flex; gap: 18px; flex-wrap: wrap;
    margin-top: 16px; padding-top: 14px; border-top: 1px solid var(--outline);
    font-size: 13px; color: var(--muted);
  }}

  footer {{
    border-top: 1px solid var(--outline); padding-top: 24px;
    font-size: 13px; color: var(--muted); display: flex; justify-content: space-between;
    flex-wrap: wrap; gap: 12px;
  }}
</style>
</head>
<body>
<div class="wrap">
  <header>
    <div class="brand">
      <svg width="34" height="34" viewBox="0 0 108 108" fill="none" aria-hidden="true" xmlns="http://www.w3.org/2000/svg">
        <path d="M26,28 L82,28 C85.3,28 88,30.7 88,34 L88,48 C84.7,48 82,50.7 82,54 C82,57.3 84.7,60 88,60 L88,74 C88,77.3 85.3,80 82,80 L26,80 C22.7,80 20,77.3 20,74 L20,60 C23.3,60 26,57.3 26,54 C26,50.7 23.3,48 20,48 L20,34 C20,30.7 22.7,28 26,28 Z" fill="#F59E0B"/>
        <rect x="32" y="37" width="31" height="6" rx="3" fill="#111318"/>
        <circle cx="73" cy="40" r="3" fill="#111318"/>
        <rect x="32" y="61" width="4" height="11" fill="#111318"/>
        <rect x="39" y="61" width="2" height="11" fill="#111318"/>
        <rect x="44" y="61" width="5" height="11" fill="#111318"/>
        <rect x="52" y="61" width="3" height="11" fill="#111318"/>
        <rect x="58" y="61" width="5" height="11" fill="#111318"/>
        <rect x="66" y="61" width="3" height="11" fill="#111318"/>
        <rect x="72" y="61" width="4" height="11" fill="#111318"/>
      </svg>
      <h1>PassAndroid<span>-NU</span></h1>
    </div>
    <div class="nav-group">
      <nav class="nav-links">
        <a href="#features">{nav_features}</a>
        <a href="#support">{nav_support}</a>
        <a href="https://github.com/jooray/PassAndroid">GitHub</a>
        <a href="https://github.com/ligi/PassAndroid">{nav_upstream}</a>
      </nav>
      <nav class="lang-switch" aria-label="Language">{lang_nav}</nav>
    </div>
  </header>

  <section class="hero">
    <div>
      <h2>{hero_h2}</h2>
      <p>{hero_p}</p>
      <div class="cta-row">
        <a class="btn btn-primary" href="https://zapstore.dev/apps/today.cypherpunk.passandroid.nu">{cta_primary}</a>
        <a class="btn btn-secondary" href="https://github.com/jooray/PassAndroid">{cta_secondary}</a>
      </div>
    </div>

    <div class="stub-demo">
      <div class="stub-title">VIE → FRA · OS 121</div>
      <div class="stub-badge">{demo_time}</div>
      <hr class="perf">
      <div class="scan-preview">
        <div>
          <span class="scan-pill">{demo_pill}</span>
          <p>{demo_note}</p>
        </div>
        <div class="bars" aria-hidden="true"><i class="w"></i><i></i><i class="w"></i><i></i><i></i><i class="w"></i></div>
      </div>
    </div>
  </section>

  <section id="features" class="grid">
    <div class="card">
      <h3>{f1_h}</h3>
      <p>{f1_p}</p>
    </div>
    <div class="card">
      <h3>{f2_h}</h3>
      <p>{f2_p}</p>
    </div>
    <div class="card">
      <h3>{f4_h}</h3>
      <p>{f4_p}</p>
    </div>
    <div class="card">
      <h3>{f3_h}</h3>
      <p>{f3_p}</p>
    </div>
  </section>

  <section id="screenshots" class="shots">
    <h2>{shots_h}</h2>
    <div class="shots-grid">
      <figure class="shot">
        <img src="{img_prefix}img/screen-list.webp" alt="{shot1_cap}" loading="lazy" width="600" height="1313">
        <figcaption>{shot1_cap}</figcaption>
      </figure>
      <figure class="shot">
        <img src="{img_prefix}img/screen-add.webp?v=3.10.0" alt="{shot2_cap}" loading="lazy" width="600" height="1313">
        <figcaption>{shot2_cap}</figcaption>
      </figure>
      <figure class="shot">
        <img src="{img_prefix}img/screen-photo.webp" alt="{shot4_cap}" loading="lazy" width="600" height="1313">
        <figcaption>{shot4_cap}</figcaption>
      </figure>
      <figure class="shot">
        <img src="{img_prefix}img/screen-drawer.webp" alt="{shot3_cap}" loading="lazy" width="600" height="1313">
        <figcaption>{shot3_cap}</figcaption>
      </figure>
    </div>
  </section>

  <section id="support" class="support-box">
    <h2>{sup_h}</h2>
    <p>{sup_p}</p>
    <div class="donate">
      <input type="radio" name="dc" id="dc-eur" aria-label="EUR" checked>
      <input type="radio" name="dc" id="dc-usd" aria-label="USD">
      <input type="radio" name="dc" id="dc-sats" aria-label="sats">
      <div class="donate-tabs">
        <label for="dc-eur">EUR</label>
        <label for="dc-usd">USD</label>
        <label for="dc-sats">sats</label>
      </div>
      <form class="pane pane-eur" method="get" action="https://hackyourself.io/support/s/passandroid-nu">
        <input type="hidden" name="lang" value="{lang}">
        <input type="hidden" name="ref" value="web">
        <input type="hidden" name="currency" value="EUR">
        <button name="amount" value="5">5 €</button>
        <button name="amount" value="10">10 €</button>
        <button name="amount" value="25">25 €</button>
      </form>
      <form class="pane pane-usd" method="get" action="https://hackyourself.io/support/s/passandroid-nu">
        <input type="hidden" name="lang" value="{lang}">
        <input type="hidden" name="ref" value="web">
        <input type="hidden" name="currency" value="USD">
        <button name="amount" value="5">5 $</button>
        <button name="amount" value="10">10 $</button>
        <button name="amount" value="25">25 $</button>
      </form>
      <form class="pane pane-sats" method="get" action="https://hackyourself.io/support/s/passandroid-nu">
        <input type="hidden" name="lang" value="{lang}">
        <input type="hidden" name="ref" value="web">
        <input type="hidden" name="currency" value="SATS">
        <button name="amount" value="10000">10 000</button>
        <button name="amount" value="25000">25 000</button>
        <button name="amount" value="50000">50 000</button>
      </form>
    </div>
  </section>

  <section id="nostr" class="nostr-box">
    <h2>{nostr_h}</h2>
    <p>{nostr_p}</p>
    <div class="nostr-feed" data-nostr-live data-nprofile="nprofile1qqsf5a69eqk7n2td9tdfj58fn7vn6vmlua3m60jz98nyn3hnl29k8jspr3mhxue69uhkummnw3ezucmewp5x2unsw4hxktn5dajxz7gpzemhxue69uhhyetvv9ujuurjd9kkzmpwdejhghvfdjy" data-limit="4" data-lang="{lang}" data-layout="list" data-relays="wss://nostr.cypherpunk.today,wss://relay.primal.net"></div>
    <ul class="nostr-links">
      <li><a href="https://njump.me/nprofile1qqsf5a69eqk7n2td9tdfj58fn7vn6vmlua3m60jz98nyn3hnl29k8jspr3mhxue69uhkummnw3ezucmewp5x2unsw4hxktn5dajxz7gpzemhxue69uhhyetvv9ujuurjd9kkzmpwdejhghvfdjy">{nostr_profile}</a></li>
      <li>passandroid-nu@cypherpunk.today</li>
      <li>Zaps: passandroid-nu@pay.cypherpunk.today</li>
    </ul>
  </section>

  <footer>
    <span>PassAndroid-NU · GPL-3.0 · <a href="https://github.com/jooray/PassAndroid">GitHub</a> · {footer_fork} <a href="https://github.com/ligi/PassAndroid">PassAndroid (ligi)</a> · <a href="https://hackyourself.io/support/s/passandroid-nu?ref=web&amp;lang={lang}">{footer_support}</a></span>
    <span><a href="https://cypherpunk.today/passandroid-nu">cypherpunk.today/passandroid-nu</a></span>
  </footer>
</div>
<script src="{img_prefix}nostr-live.js?v=1.1.0" defer></script>
</body>
</html>
"""

def main():
    base = os.path.dirname(os.path.abspath(__file__))
    for code, data in LOCALES.items():
        out_dir = os.path.join(base, data["dir"]) if data["dir"] else base
        os.makedirs(out_dir, exist_ok=True)
        img_prefix = "../" if data["dir"] else ""
        canonical_url = f"https://cypherpunk.today/passandroid-nu/{data['dir']}/" if data["dir"] else "https://cypherpunk.today/passandroid-nu/"
        html = TEMPLATE.format(**data, lang_nav=render_lang_nav(code), img_prefix=img_prefix, canonical_url=canonical_url)
        out_path = os.path.join(out_dir, "index.html")
        with open(out_path, "w", encoding="utf-8") as f:
            f.write(html)
        print("Wrote", out_path)

if __name__ == "__main__":
    main()
