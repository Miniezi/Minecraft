"""Запуск: python mod-builder/builder.py (Python 3.9+, Tk, JDK проекта)."""
import os
import queue
import shutil
import subprocess
import threading
import tempfile
from pathlib import Path
from zipfile import ZipFile, BadZipFile


def build(project, output, version, loader, report):
    wrapper = project / ("gradlew.bat" if os.name == "nt" else "gradlew")
    if not wrapper.is_file():
        raise ValueError("Выберите корневую папку проекта с Gradle Wrapper.")
    if not any((project / f"build.gradle{ext}").is_file() for ext in ("", ".kts")):
        raise ValueError("В папке исходника отсутствует build.gradle или build.gradle.kts.")
    props = (project / "gradle.properties")
    settings = {}
    if props.is_file():
        for line in props.read_text(encoding="utf-8-sig").splitlines():
            key, sep, value = line.partition("=")
            if sep:
                settings[key.strip()] = value.strip()
    if settings.get("minecraft_version") != version:
        raise ValueError("Версия должна совпадать с minecraft_version в gradle.properties проекта.")
    scripts = "\n".join(p.read_text(encoding="utf-8-sig") for p in project.glob("*.gradle*") if p.is_file()).lower()
    signatures = {"Forge": ("net.minecraftforge.gradle", "net.minecraftforge:forge"), "NeoForge": ("net.neoforged.",)}
    if not any(marker in scripts for marker in signatures[loader]):
        raise ValueError("Gradle-проект не содержит настройки выбранного загрузчика.")
    output.mkdir(parents=True, exist_ok=True)
    libs = project / "build" / "libs"
    if output.resolve() == libs.resolve() or libs.resolve() in output.resolve().parents:
        raise ValueError("Выберите папку результата за пределами build/libs.")
    command = [str(wrapper)] if os.name == "nt" else ["sh", str(wrapper)]
    with subprocess.Popen(command + ["build", "--console=plain"], cwd=project,
                          stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
                          text=True, errors="replace") as process:
        for line in process.stdout:
            report(line)
        if process.wait():
            raise ValueError("Gradle завершился с ошибкой. Подробности в журнале.")
    jars = []
    for path in libs.glob("*.jar"):
        if path.stem.endswith(("-sources", "-javadoc", "-dev", "-slim")):
            continue
        try:
            with ZipFile(path) as jar:
                names = jar.namelist()
                if any(n in names for n in ("META-INF/mods.toml", "META-INF/neoforge.mods.toml")):
                    jars.append(path)
        except BadZipFile:
            continue
    if len(jars) != 1:
        raise ValueError(f"В build/libs найдено подходящих JAR: {len(jars)}. Для сборки нужен один основной JAR. Проверьте старые файлы в этой папке.")
    dest = Path(tempfile.mkdtemp(prefix=f"{loader}-{version}-", dir=output))
    return shutil.copy2(jars[0], dest)


def main():
    import tkinter as tk
    from tkinter import filedialog, ttk, messagebox

    root = tk.Tk()
    root.title("Сборщик модов Minecraft")
    frame = ttk.Frame(root, padding=16)
    frame.pack(fill="both", expand=True)
    frame.columnconfigure(1, weight=1)
    frame.rowconfigure(5, weight=1)
    project, output, version, loader = [tk.StringVar() for _ in range(4)]
    version.set("1.21.1")
    loader.set("NeoForge")
    def browse(var):
        path = filedialog.askdirectory()
        if path:
            var.set(path)
    for row, (label, var) in enumerate([("Исходный проект", project), ("Папка результата", output)]):
        ttk.Label(frame, text=label).grid(row=row, column=0, sticky="w")
        ttk.Entry(frame, textvariable=var, width=48).grid(row=row, column=1, sticky="ew")
        ttk.Button(frame, text="Обзор…", command=lambda v=var: browse(v)).grid(row=row, column=2)
    for row, (label, var, choices, state) in enumerate([
        ("Minecraft", version, ("1.20.1", "1.20.4", "1.21.1"), "normal"),
        ("Загрузчик", loader, ("Forge", "NeoForge"), "readonly")], 2):
        ttk.Label(frame, text=label).grid(row=row, column=0, sticky="w")
        ttk.Combobox(frame, textvariable=var, values=choices, state=state).grid(row=row, column=1, sticky="w")
    log = tk.Text(frame, height=16, width=80, wrap="word")
    log.grid(row=5, column=0, columnspan=3, sticky="nsew")
    events = queue.Queue()
    def start():
        if not all(v.get().strip() for v in (project, output, version)):
            messagebox.showwarning("Настройки", "Укажите обе папки и версию Minecraft.")
            return
        args = (Path(project.get()).resolve(), Path(output.get()).resolve(), version.get().strip(), loader.get())
        button.state(["disabled"])
        log.delete("1.0", "end")
        def worker():
            try:
                path = build(*args, lambda s: events.put(("log", s)))
                events.put(("done", f"Готовый мод: {path}"))
            except Exception as exc:
                events.put(("error", str(exc)))
        threading.Thread(target=worker, daemon=True).start()
    def refresh():
        while not events.empty():
            kind, msg = events.get()
            log.insert("end", msg if kind == "log" else msg + "\n")
            log.see("end")
            if kind != "log":
                button.state(["!disabled"])
        root.after(100, refresh)
    button = ttk.Button(frame, text="Собрать мод", command=start)
    button.grid(row=4, column=1, pady=8)
    refresh()
    root.mainloop()


if __name__ == "__main__":
    main()
