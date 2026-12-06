"""Build the contents of mod-sources with the bundled NeoForge project."""
import os
import re
import shutil
import subprocess
import tempfile
from pathlib import Path
from zipfile import ZipFile

from builder import build


def prepare(source, project):
    java = project / "src/main/java"
    resources = project / "src/main/resources"
    java.mkdir(parents=True)
    resources.mkdir(parents=True)
    texts = []
    for path in sorted(source.rglob("*")):
        parts = path.relative_to(source).parts
        if not path.is_file() or any(p in {"build", ".git", ".gradle", "__MACOSX"} for p in parts):
            continue
        if "test" in parts and "src" in parts and parts.index("test") == parts.index("src") + 1:
            continue
        if "resources" in parts:
            dest = resources.joinpath(*parts[parts.index("resources") + 1:])
        elif path.suffix == ".java":
            text = path.read_text(encoding="utf-8-sig")
            texts.append(text)
            package = re.search(r"(?m)^\s*package\s+([\w.]+)\s*;", text)
            dest = java.joinpath(*(package[1].split(".") if package else []), path.name)
        elif any(p in {"assets", "data", "META-INF"} for p in parts):
            idx = next(i for i, p in enumerate(parts) if p in {"assets", "data", "META-INF"})
            dest = resources.joinpath(*parts[idx:])
        else:
            continue
        dest.parent.mkdir(parents=True, exist_ok=True)
        if dest.exists():
            raise ValueError(f"Два исходных файла с одним путём: {dest.name}")
        shutil.copyfile(path, dest)
    if not texts:
        raise ValueError("В mod-sources не найдены файлы .java.")
    descriptor = resources / "META-INF/neoforge.mods.toml"
    if descriptor.is_file():
        return
    constants = {}
    code = "\n".join(texts)
    for name, value in re.findall(r'\bString\s+(\w+)\s*=\s*"([a-z][a-z0-9_]{1,63})"', code):
        constants.setdefault(name, set()).add(value)
    ids = set()
    for expr in re.findall(r'@(?:net\.neoforged\.fml\.common\.)?Mod\s*\(\s*(?:value\s*=\s*)?("[a-z][a-z0-9_]{1,63}"|[\w.]+)', code):
        values = {expr[1:-1]} if expr.startswith('"') else constants.get(expr.split(".")[-1], set())
        if len(values) != 1:
            raise ValueError(f"Не удалось определить ID мода из @Mod({expr}).")
        ids.update(values)
    if not ids:
        raise ValueError('В исходнике нужен главный класс NeoForge с @Mod("id_мода").')
    descriptor.parent.mkdir(parents=True, exist_ok=True)
    descriptor.write_text('modLoader="javafml"\nloaderVersion="[4,)"\nlicense="All Rights Reserved"\n' +
                          "".join(f'[[mods]]\nmodId="{i}"\nversion="1.0.0"\ndisplayName="{i}"\n' for i in sorted(ids)))


def main():
    source = Path("mod-sources").resolve()
    temp = Path(os.environ["RUNNER_TEMP"])
    with tempfile.TemporaryDirectory(dir=temp) as work:
        work = Path(work)
        archives = [p for p in source.iterdir() if p.suffix.lower() == ".zip"]
        if archives:
            if len(archives) != 1 or any(source.rglob("*.java")):
                raise ValueError("Загрузите исходники одним ZIP или отдельными файлами.")
            source = work / "unpacked"
            with ZipFile(archives[0]) as archive:
                for entry in archive.infolist():
                    parts = Path(entry.filename.replace("\\", "/"))
                    if parts.is_absolute() or ".." in parts.parts:
                        raise ValueError("Недопустимый путь в ZIP.")
                    target = source / parts
                    if entry.filename.endswith(("/", "\\")):
                        target.mkdir(parents=True, exist_ok=True)
                    else:
                        target.parent.mkdir(parents=True, exist_ok=True)
                        with archive.open(entry) as src, target.open("xb") as dst:
                            shutil.copyfileobj(src, dst)
        wrappers = list(source.rglob("gradlew"))
        if len(wrappers) == 1 and any(wrappers[0].parent.glob("build.gradle*")):
            jar = build(wrappers[0].parent, work / "result", "1.21.1", "NeoForge", print)
        else:
            project = work / "project"
            shutil.copytree(Path(__file__).parent / "neoforge-project", project)
            prepare(source, project)
            subprocess.run(["gradle", "--no-daemon", "build"], cwd=project, check=True)
            jar = project / "build/libs/mod.jar"
        shutil.copyfile(jar, temp / "mod.jar")


if __name__ == "__main__":
    main()
