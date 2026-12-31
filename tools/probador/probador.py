#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Probador de Joad Cosmetics (Windows y Linux).

Un doble clic (Probar-Windows.bat o probar-linux.sh) y esto:
 1. Descarga lo que falte desde fuentes oficiales: Minecraft 1.21.11 + Fabric (Mojang/Fabric meta, vía portablemc),
    Fabric API (Modrinth), el jar de prueba de Joad Cosmetics (GitHub releases de joadmc) y ffmpeg (GitHub BtbN).
 2. Usa un perfil APARTE ("Joad Pruebas 3.7.0") con su propia carpeta: no toca tus mundos, perfiles ni mods.
 3. Abre un mundo plano de prueba con el modo demo del mod (-Djoad.autotest=true), lo graba con ffmpeg y corta un clip
    por cosmético (vertical 1080x1920 y horizontal 1920x1080).
 4. Escribe el informe (pruebas pasó/falló, capturas, latest.log, clips) y lo sube como issue a joadmc/joad-mod
    con la etiqueta prueba-automatica. Luego abre el chat de Co.
Si duda en algo no pregunta: elige lo más seguro, lo anota en el informe y sigue.
"""
import datetime, hashlib, json, os, platform, re, shutil, subprocess, sys, tarfile, time, traceback, urllib.parse, urllib.request, webbrowser, zipfile
from pathlib import Path

REPO = "joadmc/joad-mod"
# Qué probar NO va fijo aquí: se lee al arrancar de este archivo del repo (Co lo cambia y Joad no baja nada nuevo).
CONFIG_URL = os.environ.get("JOAD_PRUEBAS_CONFIG") or "https://raw.githubusercontent.com/joadmc/joad-mod/pruebas/pruebas/config.json"
MC = "?"
CO_CHAT = "https://lovable.dev/chats/02f47aa1-e39e-557a-8df7-4eb8ffe6eb50"
PROFILE_NAME = "Joad Pruebas 3.7.0"
UA = {"User-Agent": "joad-probador/1.0 (github.com/joadmc/joad-mod)"}

HERE = Path(__file__).resolve().parent
IS_WIN = os.name == "nt"
NOTES = []          # decisiones tomadas solas (van al informe)
STATE = {"fase": "inicio"}


class Stop(Exception):
    """Parada a propósito (ya anotada en el informe)."""


def say(msg):
    print("» " + msg, flush=True)


def note(msg):
    NOTES.append(msg)
    say("(nota) " + msg)


def home_cfg_dir():
    base = Path(os.environ.get("APPDATA", Path.home())) if IS_WIN else Path(os.environ.get("XDG_CONFIG_HOME", Path.home() / ".config"))
    d = base / "joad-probador"
    d.mkdir(parents=True, exist_ok=True)
    return d


CFG_FILE = None


def load_cfg():
    global CFG_FILE
    CFG_FILE = home_cfg_dir() / "config.json"
    try:
        return json.loads(CFG_FILE.read_text("utf-8"))
    except Exception:
        return {}


def save_cfg(cfg):
    CFG_FILE.write_text(json.dumps(cfg, indent=2, ensure_ascii=False), "utf-8")


def http_json(url, data=None, headers=None, method=None):
    h = dict(UA); h.update(headers or {})
    body = None
    if data is not None:
        body = json.dumps(data).encode() if not isinstance(data, (bytes, str)) else (data.encode() if isinstance(data, str) else data)
        h.setdefault("Content-Type", "application/json")
    req = urllib.request.Request(url, data=body, headers=h, method=method)
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.loads(r.read().decode("utf-8") or "null")


def download(url, dest, what):
    dest = Path(dest)
    if dest.exists() and dest.stat().st_size > 0:
        return dest
    say(f"Descargando {what}…")
    dest.parent.mkdir(parents=True, exist_ok=True)
    tmp = dest.with_suffix(dest.suffix + ".part")
    req = urllib.request.Request(url, headers=UA)
    with urllib.request.urlopen(req, timeout=120) as r, open(tmp, "wb") as f:
        shutil.copyfileobj(r, f, 1 << 20)
    tmp.replace(dest)
    return dest


# ---------------- PC ----------------

def total_ram_gb():
    try:
        if IS_WIN:
            import ctypes
            class MS(ctypes.Structure):
                _fields_ = [("l", ctypes.c_ulong), ("load", ctypes.c_ulong), ("total", ctypes.c_ulonglong), ("avail", ctypes.c_ulonglong),
                            ("tp", ctypes.c_ulonglong), ("ap", ctypes.c_ulonglong), ("tv", ctypes.c_ulonglong), ("av", ctypes.c_ulonglong), ("ae", ctypes.c_ulonglong)]
            m = MS(); m.l = ctypes.sizeof(MS)
            ctypes.windll.kernel32.GlobalMemoryStatusEx(ctypes.byref(m))
            return m.total / 1024 ** 3
        for line in open("/proc/meminfo"):
            if line.startswith("MemTotal:"):
                return int(line.split()[1]) / 1024 ** 2
    except Exception:
        pass
    note("No pude leer la RAM de la PC; uso 2 GB para Minecraft (lo más seguro).")
    return 0.0


def mc_ram_gb(total):
    if total >= 15.5:   # 16 GB (Windows suele mostrar 15.8)
        return 4
    if total >= 7.5:    # 8 GB
        return 3
    return 2


def mc_ram_note(total, ram):
    return f"La PC tiene {total} GB de RAM: le doy {ram} GB a Minecraft (2 GB con menos de 8, 3 GB con 8, 4 GB con 16 o más)."


def find_modrinth(cfg):
    """Busca la Modrinth App solo para informar. No se escribe nada dentro de ella."""
    cands = []
    if cfg.get("modrinth_dir"):
        cands.append(Path(cfg["modrinth_dir"]))
    if IS_WIN:
        ad = Path(os.environ.get("APPDATA", ""))
        cands += [ad / "ModrinthApp", ad / "com.modrinth.theseus"]
    else:
        h = Path.home()
        cands += [h / ".local/share/ModrinthApp", h / ".local/share/com.modrinth.theseus",
                  h / ".var/app/com.modrinth.ModrinthApp/data/ModrinthApp"]
    for c in cands:
        if (c / "profiles").is_dir():
            return c
    return None


# ---------------- descargas ----------------

def sha256(p):
    h = hashlib.sha256()
    with open(p, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def load_remote_config():
    """Lee pruebas/config.json del repo. Si no hay internet usa la última copia buena (y lo anota)."""
    cache = home_cfg_dir() / "pruebas_config.json"
    try:
        req = urllib.request.Request(CONFIG_URL + (f"?t={int(time.time())}" if CONFIG_URL.startswith("http") else ""), headers=dict(UA, **{"Cache-Control": "no-cache"}))
        with urllib.request.urlopen(req, timeout=30) as r:
            raw = r.read().decode("utf-8")
        conf = json.loads(raw)
        cache.write_text(raw, "utf-8")
        say(f"Configuración de la prueba: {conf.get('nombre', '')}")
        return conf
    except Exception as e:
        if cache.exists():
            note(f"No pude leer la configuración del repo ({e}); uso la última que bajé.")
            return json.loads(cache.read_text("utf-8"))
        raise RuntimeError(f"No pude leer la configuración de la prueba en {CONFIG_URL}: {e}")


def get_test_jar(tools, conf):
    j = conf["joad_jar"]
    name, want = j["archivo"], j["sha256"].lower().strip()
    dest = tools / "joad" / want[:12] / name
    if dest.exists() and sha256(dest) != want:
        dest.unlink()
    download(j["url"], dest, f"Joad Cosmetics de prueba ({name})")
    got = sha256(dest)
    if got != want:
        bad = dest.with_name(dest.name + ".no-coincide")
        dest.replace(bad)
        note(f"El jar de Joad Cosmetics descargado NO coincide con el sha256 de la configuración (esperado {want}, salió {got}). No lo usé: quedó apartado como {bad.name}.")
        raise Stop("sha256 del jar de Joad Cosmetics no coincide")
    return dest


def get_fabric_api(tools, conf):
    want = str(conf.get("fabric_api", "auto"))
    q = urllib.parse.urlencode({"game_versions": json.dumps([MC]), "loaders": json.dumps(["fabric"])})
    vers = http_json(f"https://api.modrinth.com/v2/project/fabric-api/version?{q}")
    if want != "auto":
        vers = [x for x in vers if x["version_number"] == want] or vers
        if vers and vers[0]["version_number"] != want:
            note(f"No encontré Fabric API {want} en Modrinth; uso la más nueva para {MC}.")
    rel = [x for x in vers if x.get("version_type") == "release"]
    v = (rel or vers)[0]
    f = next((x for x in v["files"] if x.get("primary")), v["files"][0])
    dest = download(f["url"], tools / f["filename"], f"Fabric API {v['version_number']} (Modrinth)")
    sha512 = f.get("hashes", {}).get("sha512")
    if sha512:
        h = hashlib.sha512(dest.read_bytes()).hexdigest()
        if h != sha512:
            dest.unlink()
            note("Fabric API descargada no coincide con el hash de Modrinth; la borré y no la usé.")
            raise RuntimeError("hash de Fabric API no coincide")
    return dest


def has_grab(ff):
    try:
        out = subprocess.run([str(ff), "-hide_banner", "-devices"], capture_output=True, text=True, timeout=30).stdout
        return ("gdigrab" in out) if IS_WIN else ("x11grab" in out)
    except Exception:
        return False


def get_ffmpeg(tools):
    sysff = shutil.which("ffmpeg")
    if sysff and has_grab(sysff):
        return Path(sysff)
    d = tools / "ffmpeg"
    exe = next(iter(d.rglob("ffmpeg.exe" if IS_WIN else "ffmpeg")), None) if d.exists() else None
    if exe and exe.is_file():
        return exe
    if IS_WIN:
        arc = download("https://github.com/BtbN/FFmpeg-Builds/releases/download/latest/ffmpeg-master-latest-win64-gpl.zip", tools / "ffmpeg.zip", "ffmpeg (GitHub BtbN)")
        zipfile.ZipFile(arc).extractall(d)
    else:
        arc = download("https://github.com/BtbN/FFmpeg-Builds/releases/download/latest/ffmpeg-master-latest-linux64-gpl.tar.xz", tools / "ffmpeg.tar.xz", "ffmpeg (GitHub BtbN)")
        with tarfile.open(arc) as t:
            t.extractall(d)
    exe = next(p for p in d.rglob("ffmpeg.exe" if IS_WIN else "ffmpeg") if p.is_file())
    if not IS_WIN:
        exe.chmod(0o755)
    return exe


def portablemc_cmd():
    exe = shutil.which("portablemc")
    if exe:
        return [exe]
    return [sys.executable, "-c", "import sys;from portablemc._cli import main;sys.exit(main())"]


# ---------------- perfil aparte ----------------

def prepare_instance(inst, jars, lang="es_es"):
    mods = inst / "mods"
    mods.mkdir(parents=True, exist_ok=True)
    keep = {Path(j).name for j in jars}
    for old in mods.glob("*.jar"):       # solo dentro del perfil de pruebas
        if old.name not in keep:
            old.unlink()
    for j in jars:
        dst = mods / Path(j).name
        if not dst.exists() or dst.stat().st_size != Path(j).stat().st_size:
            shutil.copy2(j, dst)
    world = inst / "saves" / "JoadDemo"
    if world.exists():
        shutil.rmtree(world)               # mundo de prueba nuevo cada vez (es del perfil de pruebas)
    shutil.copytree(HERE / "mundo" / "JoadDemo", world)
    opts = inst / "options.txt"
    if not opts.exists():
        opts.write_text("\n".join([
            "onboardAccessibility:false", "pauseOnLostFocus:false", f"lang:{lang}", "renderDistance:8",
            "tutorialStep:none", "skipMultiplayerWarning:true", "narrator:0", "fullscreen:true",
            "soundCategory_master:0.0", "guiScale:3", "joinedFirstServer:true", ""]), "utf-8")


# ---------------- grabación ----------------

def start_recording(ff, out):
    if IS_WIN:
        src = ["-f", "gdigrab", "-framerate", "30", "-draw_mouse", "0", "-i", "desktop"]
    else:
        disp = os.environ.get("DISPLAY", ":0")
        if os.environ.get("XDG_SESSION_TYPE") == "wayland":
            note("La sesión de Linux es Wayland: ffmpeg graba por XWayland y puede salir negro. Si pasa, entra con 'Xorg' en la pantalla de inicio de sesión.")
        src = ["-f", "x11grab", "-framerate", "30", "-draw_mouse", "0", "-i", disp]
    cmd = [str(ff), "-hide_banner", "-loglevel", "error", "-y", *src,
           "-vf", "scale=w='min(1920,iw)':h='min(1080,ih)':force_original_aspect_ratio=decrease,scale=trunc(iw/2)*2:trunc(ih/2)*2", "-c:v", "libx264", "-preset", "ultrafast", "-crf", "20", "-pix_fmt", "yuv420p", str(out)]
    p = subprocess.Popen(cmd, stdin=subprocess.PIPE)
    return p, time.time()


def stop_recording(p):
    if p is None:
        return
    try:
        p.stdin.write(b"q"); p.stdin.flush()
        p.wait(timeout=60)
    except Exception:
        p.kill()


def vertical_filter(kind):
    """Vertical 1080x1920: el personaje se recorta al centro; las pantallas del mod caben enteras sobre un fondo borroso."""
    if kind in ("try", "crate", "mission"):
        return ("split[a][b];[a]scale=1080:1920:force_original_aspect_ratio=increase,crop=1080:1920,boxblur=20:2[bg];"
                "[b]scale=1080:-2[fg];[bg][fg]overlay=0:(H-h)/2")
    return "crop=ih*9/16:ih,scale=1080:1920"


def cut_clips(ff, video, rec0, report, outdir):
    clips = []
    hdir, vdir, cdir = outdir / "clips" / "horizontal", outdir / "clips" / "vertical", outdir / "capturas"
    for d in (hdir, vdir, cdir):
        d.mkdir(parents=True, exist_ok=True)
    for n, s in enumerate(report.get("segments", [])):
        if s["kind"] in ("intro", "lang", "save"):
            continue
        start = s["start_ms"] / 1000 - rec0
        dur = (s["end_ms"] - s["start_ms"]) / 1000
        if start < 0 or dur < 1.5:
            continue
        name = re.sub(r"[^a-zA-Z0-9_.-]", "_", f"{n:03d}_{s['kind']}_{s['id']}")
        if s["kind"] in ("cosmetic", "emote", "fly", "try", "crate", "mission"):
            ss, t = start + 0.4, dur - 0.8
            h, v = hdir / f"{name}.mp4", vdir / f"{name}.mp4"
            subprocess.run([str(ff), "-hide_banner", "-loglevel", "error", "-y", "-ss", f"{ss:.2f}", "-i", str(video), "-t", f"{t:.2f}",
                            "-vf", "scale=1920:1080:force_original_aspect_ratio=increase,crop=1920:1080", "-an", "-c:v", "libx264", "-crf", "20", "-pix_fmt", "yuv420p", str(h)])
            subprocess.run([str(ff), "-hide_banner", "-loglevel", "error", "-y", "-ss", f"{ss:.2f}", "-i", str(video), "-t", f"{t:.2f}",
                            "-vf", vertical_filter(s["kind"]), "-an", "-c:v", "libx264", "-crf", "20", "-pix_fmt", "yuv420p", str(v)])
            for c in (h, v):
                if c.exists():
                    clips.append({"file": str(c), "mb": round(c.stat().st_size / 1e6, 2), "id": s["id"]})
        # una captura a la mitad de cada tramo
        png = cdir / f"{name}.png"
        if not png.exists():
            subprocess.run([str(ff), "-hide_banner", "-loglevel", "error", "-y", "-ss", f"{start + dur / 2:.2f}", "-i", str(video),
                            "-frames:v", "1", "-vf", "scale=960:-2", str(png)])
    return clips


# ---------------- informe y GitHub ----------------

def build_markdown(info, report, clips, log_tail, errors):
    checks = report.get("checks", [])
    ok = sum(1 for c in checks if c["ok"])
    lines = [f"## Prueba automática · {info.get('prueba') or 'Joad Cosmetics'} · Fabric {MC}",
             "", f"- Fecha: {info['fecha']}", f"- PC: {info['so']} · RAM {info['ram_gb']} GB · Minecraft con {info['mc_ram']} GB",
             f"- Resultado: **{ok}/{len(checks)} pruebas pasaron**" + ("" if report.get("done") else " · ⚠️ la demo NO terminó (ver log)"),
             f"- Fase alcanzada: {info['fase']}"]
    if info["ram_gb"] and info["ram_gb"] < 6:
        lines.append(f"- ⚠️ La PC tiene menos de 6 GB de RAM ({info['ram_gb']} GB): el juego puede ir lento y los clips trabarse.")
    if NOTES:
        lines += ["", "### Decisiones que tomó el probador solo"] + [f"- {n}" for n in NOTES]
    lines += ["", "### Pruebas", "| | Prueba | Detalle |", "|---|---|---|"]
    for c in checks:
        lines.append(f"| {'✅' if c['ok'] else '❌'} | {c['name']} | {c['detail']} |")
    if errors:
        lines += ["", "### Errores en el log (Joad)", "```", *errors[:40], "```"]
    total = sum(c["mb"] for c in clips)
    lines += ["", f"### Clips ({len(clips)} archivos, {total:.1f} MB) — quedan en la PC, no se suben",
              f"Carpeta: `{info['carpeta']}`"]
    for c in clips[:200]:
        lines.append(f"- `{Path(c['file']).parent.name}/{Path(c['file']).name}` · {c['mb']} MB")
    lines += ["", "<details><summary>Últimas líneas de latest.log</summary>", "", "```", *log_tail, "```", "</details>"]
    md = "\n".join(lines)
    return md[:60000]


def github_token(cfg):
    tokf = home_cfg_dir() / "github_token"
    if tokf.exists():
        return tokf.read_text().strip()
    cid = cfg.get("github_client_id") or (json.loads((HERE / "probador.json").read_text("utf-8")).get("github_client_id") if (HERE / "probador.json").exists() else "")
    if not cid:
        return None
    d = http_json("https://github.com/login/device/code", f"client_id={cid}&scope=public_repo", {"Accept": "application/json", "Content-Type": "application/x-www-form-urlencoded"})
    say(f"Para subir el informe a GitHub: en el navegador pon el código  {d['user_code']}  (solo esta vez).")
    try:
        webbrowser.open(d["verification_uri"])
    except Exception:
        pass
    end = time.time() + d.get("expires_in", 900)
    while time.time() < end:
        time.sleep(d.get("interval", 5) + 1)
        r = http_json("https://github.com/login/oauth/access_token",
                      f"client_id={cid}&device_code={d['device_code']}&grant_type=urn:ietf:params:oauth:grant-type:device_code",
                      {"Accept": "application/json", "Content-Type": "application/x-www-form-urlencoded"})
        if r.get("access_token"):
            tokf.write_text(r["access_token"])
            try:
                tokf.chmod(0o600)
            except Exception:
                pass
            return r["access_token"]
        if r.get("error") not in ("authorization_pending", "slow_down"):
            note(f"GitHub no dio permiso ({r.get('error')}).")
            return None
    return None


def publish_issue(cfg, title, body):
    tok = None
    try:
        tok = github_token(cfg)
    except Exception as e:
        note(f"No pude iniciar sesión en GitHub: {e}")
    if tok:
        try:
            r = http_json(f"https://api.github.com/repos/{REPO}/issues", {"title": title, "body": body, "labels": ["prueba-automatica"]},
                          {"Authorization": f"Bearer {tok}", "Accept": "application/vnd.github+json"})
            say("Informe subido: " + r["html_url"])
            return r["html_url"]
        except Exception as e:
            note(f"No se pudo crear el issue con la API ({e}); abro el formulario de GitHub ya rellenado.")
    short = body if len(body) < 6000 else body[:6000] + "\n\n…(el informe completo está en informe.md, en la carpeta de resultados)"
    url = f"https://github.com/{REPO}/issues/new?" + urllib.parse.urlencode({"title": title, "labels": "prueba-automatica", "body": short})
    say("Se abrirá GitHub con el informe ya escrito: solo pulsa «Submit new issue».")
    webbrowser.open(url)
    return url


# ---------------- principal ----------------

def main():
    cfg = load_cfg()
    stamp = datetime.datetime.now().strftime("%Y-%m-%d_%H-%M")
    base = Path(cfg.get("base_dir") or (HERE / "datos"))
    tools, inst = base / "descargas", base / "perfil" / PROFILE_NAME
    out = HERE / "resultados" / stamp
    out.mkdir(parents=True, exist_ok=True)
    ram = round(total_ram_gb(), 1)
    info = {"fecha": stamp, "so": f"{platform.system()} {platform.release()}", "ram_gb": ram, "mc_ram": mc_ram_gb(ram), "carpeta": str(out), "fase": "", "prueba": ""}
    report, clips, log_tail, errors, rec, video = {}, [], [], [], None, out / "grabacion_completa.mp4"
    try:
        note(mc_ram_note(ram, info["mc_ram"]))
        STATE["fase"] = "buscar Modrinth App"
        mr = find_modrinth(cfg)
        if mr:
            note(f"Encontré la Modrinth App en {mr}. No la toco: el perfil '{PROFILE_NAME}' vive aparte en {inst} para no mezclar nada con tus perfiles, mundos ni mods. "
                 "Se juega con un nombre sin conexión ('JoadPrueba'): la Modrinth App no deja que otro programa use tu cuenta, y para probar en un mundo local no hace falta.")
        else:
            note(f"No encontré la Modrinth App; da igual: el perfil de pruebas vive aparte en {inst}.")
        STATE["fase"] = "leer configuración"
        conf = load_remote_config()
        global MC
        MC = conf["minecraft"]
        loader = conf.get("loader", "fabric")
        if loader != "fabric":
            raise RuntimeError(f"Por ahora el probador solo sabe probar Fabric (la configuración pide {loader}).")
        info["prueba"] = conf.get("nombre", "")
        STATE["fase"] = "descargas"
        tools.mkdir(parents=True, exist_ok=True)
        jar = get_test_jar(tools, conf)
        fapi = get_fabric_api(tools, conf)
        ff = get_ffmpeg(tools)
        if not has_grab(ff):
            note("Este ffmpeg no puede grabar la pantalla; habrá informe pero no clips.")
            ff_ok = False
        else:
            ff_ok = True
        STATE["fase"] = "preparar perfil"
        prepare_instance(inst, [jar, fapi])
        cfg.setdefault("base_dir", str(base)); save_cfg(cfg)
        STATE["fase"] = "instalar y abrir Minecraft"
        say(f"Abriendo Minecraft {MC} con Fabric ({info['mc_ram']} GB de RAM). La primera vez descarga ~600 MB; no toques el teclado mientras graba.")
        log = inst / "logs" / "latest.log"
        if log.exists():
            log.unlink()
        cmd = portablemc_cmd() + ["--main-dir", str(base / "minecraft"), "start", f"fabric:{MC}", "--mc-dir", str(inst),
                                  "-u", os.environ.get("JOAD_PRUEBAS_NOMBRE", "JoadPrueba"), "--join-world", "JoadDemo",
                                  f"--jvm-arg=-Xmx{info['mc_ram']}G", f"--jvm-arg=-Xms1G", "--jvm-arg=-Djoad.autotest=true"]
        for a in conf.get("jvm_args_demo", []):
            cmd.append(f"--jvm-arg={a}")
        extra = os.environ.get("JOAD_DEMO_ARGS", "")
        for a in extra.split():
            cmd.append(f"--jvm-arg={a}")
        with open(out / "launcher.log", "w", encoding="utf-8", errors="replace") as lf:
            mcp = subprocess.Popen(cmd, stdout=lf, stderr=subprocess.STDOUT)
            rec0 = None
            deadline = time.time() + 3 * 3600
            while mcp.poll() is None and time.time() < deadline:
                time.sleep(0.5)
                if rec is None and ff_ok and log.exists():
                    try:
                        if "[JoadDemo] START" in log.read_text("utf-8", errors="replace"):
                            rec, rec0 = start_recording(ff, video)
                            STATE["fase"] = "grabando la demo"
                            say("Grabando…")
                    except Exception:
                        pass
            if mcp.poll() is None:
                note("Minecraft no terminó en 3 horas; lo cerré.")
                mcp.kill()
        stop_recording(rec)
        STATE["fase"] = "leer informe"
        rj = inst / "joad-demo" / "report.json"
        if rj.exists():
            report = json.loads(rj.read_text("utf-8"))
            shutil.copy2(rj, out / "report.json")
        else:
            note("El mod no dejó report.json: Minecraft se cerró antes de terminar la demo.")
        if rec is not None and video.exists() and report:
            STATE["fase"] = "cortar clips"
            say("Cortando clips…")
            clips = cut_clips(ff, video, rec0, report, out)
        STATE["fase"] = "terminado" if report.get("done") else STATE["fase"]
    except Stop as e:
        note(f"Paré la prueba: {e}.")
    except Exception:
        note("El probador se trabó: " + traceback.format_exc(limit=3).replace("\n", " | "))
    finally:
        info["fase"] = STATE["fase"]
        for src in [inst / "logs" / "latest.log", *sorted((inst / "crash-reports").glob("*.txt"))[-1:]] if inst.exists() else []:
            try:
                shutil.copy2(src, out / src.name)
            except Exception:
                pass
        try:
            text = (inst / "logs" / "latest.log").read_text("utf-8", errors="replace").splitlines()
            log_tail = text[-150:]
            errors = [l[:300] for l in text if ("ERROR" in l or "Exception" in l) and ("joad" in l.lower() or "Joad" in l)]
        except Exception:
            pass
        md = build_markdown(info, report, clips, log_tail, errors)
        (out / "informe.md").write_text(md, "utf-8")
        ok = report.get("done") and all(c["ok"] for c in report.get("checks", []))
        title = f"Prueba automática {info['fecha']}: " + ("todo bien ✅" if ok else "hay fallos ❌" if report else "se trabó ⚠️")
        url = None
        try:
            url = publish_issue(cfg, title, md)
        except Exception as e:
            note(f"No se pudo subir a GitHub: {e}")
        say(f"Resultados en: {out}")
        try:
            webbrowser.open(CO_CHAT)
        except Exception:
            pass
        if url and "/issues/new?" not in url:
            say("Listo, el informe está en GitHub.")
        else:
            say("Listo. Solo falta pulsar «Submit new issue» en la página de GitHub que se abrió.")
        try:
            if IS_WIN:
                os.startfile(str(out))
        except Exception:
            pass


if __name__ == "__main__":
    main()
